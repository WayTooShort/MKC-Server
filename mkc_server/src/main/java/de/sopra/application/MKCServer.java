package de.sopra.application;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.InetSocketAddress;
import java.util.Arrays;
import java.util.UUID;

import com.fasterxml.jackson.module.paramnames.ParameterNamesModule;
import de.sopra.entity.config.BoardConfig;
import de.sopra.entity.config.GameConfig;
import de.sopra.game.controller.GameController;
import de.sopra.util.AsciiArt;
import de.sopra.websocket.repository.LoginConnectionRepository;
import de.sopra.websocket.WebSocketServer;
import de.sopra.entity.config.Lobby;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Paths;
/**
 * Central server management class for loading configurations, starting the websocket and starting and stopping
 * the lobby.
 *
 */

public abstract class MKCServer {

    public static String badWordsUrl;
    private static GameConfig gameConfig;
    private static BoardConfig boardConfig;
    private static LoginConnectionRepository loginConnectionRepository;
    private static WebSocketServer webSocketServer;
    final static Logger logger = LoggerFactory.getLogger(MKCServer.class);

    /**
     * Loads a GameConfig object from the specified file path using Jackson ObjectMapper.
     *
     * @param filePath the path to the file containing the GameConfig JSON representation
     * @return the loaded GameConfig object
     * @throws IOException if an I/O error occurs while reading the file
     */
    public static GameConfig loadGameConfig(String filePath) throws IOException {
        logger.info("Loading Game Config from [{}]", filePath);
        ObjectMapper mapper = new ObjectMapper().registerModule(new ParameterNamesModule(JsonCreator.Mode.PROPERTIES));
        return mapper.readValue(Paths.get(filePath).toFile(), GameConfig.class);
    }

    /**
     * Loads a BoardConfig object from the specified file path using Jackson ObjectMapper.
     *
     * @param filePath the path to the file containing the BoardConfig JSON representation
     * @return the loaded BoardConfig object
     * @throws IOException if an I/O error occurs while reading the file
     */
    public static BoardConfig loadBoardConfig(String filePath) throws IOException {
        logger.info("Loading Board Config from [{}]", filePath);
        ObjectMapper mapper = new ObjectMapper().registerModule(new ParameterNamesModule(JsonCreator.Mode.PROPERTIES));
        return mapper.readValue(Paths.get(filePath).toFile(), BoardConfig.class);
    }


    /**
     * Starts a new lobby with a unique ID, creates a Lobby object with the specified parameters,
     * and initiates a new Game associated with this lobby. Upon game completion, it recursively
     * starts a new lobby. It adds the created game to the active games list and logs the
     * initialization of the lobby with its unique ID.
     */
    public static void startLobby() {
        UUID lobbyID = UUID.randomUUID();
        int maxPlayers = calculateMaxPlayers(boardConfig);
        Lobby lobby = new Lobby(lobbyID, 0, maxPlayers,false, boardConfig, gameConfig);
        GameController gameController = new GameController(lobby, () -> {
            startLobby();
            stopLobby(lobbyID);
        });
        loginConnectionRepository.addGame(gameController, lobbyID);
        logger.info("Lobby started with ID: [{}]", lobbyID);
    }

    /**
     * Calculates the maximum number of players allowed on the board based on the provided board configuration.
     *
     * @param boardConfig the board configuration containing territories and their properties
     * @return the maximum number of players allowed on the board
     */
    private static int calculateMaxPlayers(BoardConfig boardConfig) {
        return (int) Arrays.stream(boardConfig.territories).filter(territory -> territory.startField).count();
    }

    /**
     * Stops the lobby by ending the game associated with the given lobby ID and removing it from the repository.
     *
     * @param lobbyID the unique identifier of the lobby to be stopped
     */
    public static void stopLobby(UUID lobbyID) {
        GameController gameController = loginConnectionRepository.getGameControllerFromLobbyID(lobbyID);
        gameController.endGame();
        loginConnectionRepository.removeGame(lobbyID);
    }


    /**
     * Starts the server on the specified port and initializes the game and board configurations
     * by loading them from the provided file paths. It then creates a new LoginConnectionService
     * instance and starts a WebSocket server. After that, it initiates the first lobby and logs
     * the completion of the initial startup along with an ASCII art representation. It also
     * notifies that the server is ready and provides instructions for terminating the process.
     *
     * @param port the port number on which the server will listen
     * @param pathToGameConfig the file path to the game configuration JSON file
     * @param pathToBoardConfig the file path to the board configuration JSON file
     * @throws IOException if an I/O error occurs while reading the configuration files
     */
    public static void start(int port, String pathToGameConfig, String pathToBoardConfig, String bwUrl) throws IOException {
        badWordsUrl = bwUrl;
        gameConfig = loadGameConfig(pathToGameConfig);
        boardConfig = loadBoardConfig(pathToBoardConfig);
        loginConnectionRepository = new LoginConnectionRepository();

        webSocketServer = new WebSocketServer(new InetSocketAddress(port), loginConnectionRepository);
        webSocketServer.start();
        startLobby();
        logger.info(AsciiArt.getTeamDoh());
        logger.info("Initial startup complete. Server ready!");
        logger.info("Type \"exit\" to terminate process...");
    }

    /**
     * Exits the server gracefully by terminating all active connections and stopping the WebSocket server.
     *
     * It first instructs the LoginConnectionService to exit, which terminates all active games and closes
     * associated connections. Then, it calls the exit method of the WebSocket server to stop listening
     * for incoming connections. This method may throw an InterruptedException if an error occurs while
     * attempting to exit.
     *
     * @throws InterruptedException if an error occurs while exiting
     */
    public static void exit() throws InterruptedException {
        loginConnectionRepository.exit();
        webSocketServer.exit();
    }
}
