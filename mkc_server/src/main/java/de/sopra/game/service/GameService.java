package de.sopra.game.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import de.sopra.application.MKCServer;
import de.sopra.entity.config.*;
import de.sopra.entity.config.Character;
import de.sopra.entity.gamestate.GameState;
import de.sopra.entity.gamestate.PlayerGameState;
import de.sopra.entity.gamestate.TerritoryGameState;
import de.sopra.entity.gamestate.UnitGameState;
import de.sopra.entity.messages.server.chat.TextBroadcastMessage;
import de.sopra.entity.messages.client.lobby.CharacterChosenMessage;
import de.sopra.entity.messages.client.lobby.ReconnectMessage;
import de.sopra.entity.messages.client.chat.TextMessage;
import de.sopra.entity.messages.server.general.ErrorMessage;
import de.sopra.entity.messages.server.general.InvalidMessage;
import de.sopra.entity.messages.server.general.MessageType;
import de.sopra.entity.messages.server.general.ServerMessage;
import de.sopra.entity.messages.server.lobby.ConnectedMessage;
import de.sopra.entity.messages.server.lobby.LobbyInfoMessage;
import de.sopra.entity.messages.server.stats.PlayerStat;
import de.sopra.game.observer.GameEndObserver;
import de.sopra.entity.connection.GameConnection;
import de.sopra.entity.messages.server.game.GameEndMessage;
import de.sopra.entity.messages.server.game.GameStartMessage;
import de.sopra.entity.messages.client.game.PauseRequestMessage;
import de.sopra.game.Game;
import de.sopra.game.repository.GameConnectionRepository;
import de.sopra.util.Errors;
import de.sopra.util.MessageParser;
import org.java_websocket.WebSocket;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
/**
 * Handling of all game-related messages. Implements the logic for the lobby.
 */

public class GameService {

    final static Logger logger = LoggerFactory.getLogger(GameService.class);
    private final GameConnectionRepository gameConnectionRepository;
    private final StatService statService;
    private Game game;

    /**
     * Constructs a new GameService with the specified lobby, game end observer, and game connection repository.
     * Initializes the GameService with a new Game instance using the provided parameters.
     *
     * @param lobby The lobby associated with the game.
     * @param gameEndObserver The observer for game end events.
     * @param gameConnectionRepository The repository for game connections.
     */
    public GameService(Lobby lobby, GameEndObserver gameEndObserver, GameConnectionRepository gameConnectionRepository) {
        this.gameConnectionRepository = gameConnectionRepository;
        this.statService = new StatService();
        this.game = new Game(lobby, this::initialGameState, gameEndObserver, this::broadcastMessage, statService);
    }

    private GameState initialGameState() {
        try {
            List<GameConnection> gameConnections = gameConnectionRepository.getAllPlayerConnections();
            GameConfig gameConfig = game.lobby.getGameConfig();
            BoardConfig boardConfig = game.lobby.getBoardConfig();

            ArrayList<PlayerGameState> playerGameStates = new ArrayList<>();
            ArrayList<TerritoryGameState> territoryGameStates = new ArrayList<>();
            ArrayList<TerritoryGameState> startTerritories = new ArrayList<>();

            //initialise TerritoryGameStates
            for (Territory territory : boardConfig.territories) {
                TerritoryGameState tgs = new TerritoryGameState(
                        territory.id,
                        "NEUTRAL",
                        territory.goldMine,
                        new ArrayList<>()
                );
                if (territory.startField) {
                    startTerritories.add(tgs);
                } else {
                    territoryGameStates.add(tgs);
                }
            }

            //initialise PlayerGameStates and startTerritories
            for (GameConnection gameConnection : gameConnections) {
                playerGameStates.add(new PlayerGameState(
                        gameConnection.playerID,
                        gameConnection.player.name,
                        gameConnection.player.character,
                        boardConfig.startCoins,
                        true,
                        1,
                        gameConfig.startUnits
                ));
                TerritoryGameState startTerritory = startTerritories.get(0);
                startTerritory.conquered = gameConnection.playerID.toString();
                startTerritory.units.add(new UnitGameState(
                        gameConnection.playerID,
                        /*
                         * Is this pretty? No.
                         * Is this maintainable? No.
                         *
                         * Why is it like this?
                         * I don't know. Ask the Teams that wanted to leave it like this instead of changing it into
                         * a reliable data structure. Also, special thanks to the tutors that oversee decisions
                         * made in standard meetings.
                         *
                         * For everyone getting here because some small change regarding units lead him down a
                         * path of errors and problems only to find that this code isn't working anymore:
                         * Hi, and I am sorry.
                         */
                        gameConfig.startUnits.get(UnitType.TOASTS),
                        gameConfig.startUnits.get(UnitType.DUMBAS),
                        gameConfig.startUnits.get(UnitType.KOOBRAS)
                ));
                territoryGameStates.add(startTerritory);
                startTerritories.remove(startTerritory);
            }

            //add remaining startTerritories
            territoryGameStates.addAll(startTerritories);
            GameState initialGameState = new GameState(
                    1,
                    Phase.MOVEMENT, //will be set to correct value at start of game in game class
                    game.lobby.getLobbyID(),
                    false,
                    playerGameStates,
                    territoryGameStates
            );

            logger.debug("Initialised GameState: {}", initialGameState);

            return initialGameState;
        } catch(Exception e) {
            return null;
        }
    }

    /**
     * Processes a "PauseRequest" message from a player.
     * Validates the request and updates the game's paused state accordingly.
     *
     * @param jsonMessage The JSON message received from the client.
     * @param webSocket The WebSocket connection through which the message was received.
     * @return A ServerMessage representing the response to the client's "PauseRequest" message, or null if the request was successful.
     */
    public ServerMessage onPauseRequestMessage(String jsonMessage, WebSocket webSocket) {

        //pre-requisites
        GameConnection gameConnection = gameConnectionRepository.getGameConnection(webSocket);
        PauseRequestMessage pauseRequestMessage = MessageParser.deserialize(jsonMessage, PauseRequestMessage.class);
        boolean running = isGameRunning();
        boolean paused = game.isPaused();

        //invalid
        if(!running ||pauseRequestMessage == null || gameConnection == null || gameConnection.playerID == null) {
            return new InvalidMessage(jsonMessage);
        }

        if(paused == pauseRequestMessage.pause) {
            return new ErrorMessage(Errors.ACTION_INVALID.MESSAGE);
        }

        if(gameConnection.player.type != Role.PLAYER) {
            return new ErrorMessage(Errors.ACTION_INVALID.MESSAGE);
        }

        game.setPaused(pauseRequestMessage.pause);

        logger.trace("PauseRequest successful for [{}]", webSocket.getRemoteSocketAddress());
        return null;
    }

    /**
     * Processes a phase-related message from a player during the game.
     * Validates the request and delegates handling to the game instance.
     *
     * @param jsonMessage The JSON message received from the client.
     * @param messageType The type of the game message.
     * @param webSocket The WebSocket connection through which the message was received.
     * @return A ServerMessage representing the response to the client's phase-related message.
     */
    public ServerMessage onPhaseMessage(String jsonMessage, MessageType messageType, WebSocket webSocket) {

        //pre-requisites
        boolean running = isGameRunning();
        boolean paused = game.isPaused();
        GameConnection gameConnection = gameConnectionRepository.getGameConnection(webSocket);

        //invalid
        if(!running || gameConnection == null || gameConnection.playerID == null) {
            return new InvalidMessage(jsonMessage);
        }

        if(paused) {
            return new ErrorMessage(Errors.GAME_PAUSED.MESSAGE);
        }

        return game.onPhaseMessage(jsonMessage, messageType, gameConnection);
    }

    /**
     * Processes a "CharacterChosen" message from a player during lobby setup.
     * Validates the request and adds the chosen character to the player.
     * If all players have chosen characters and the game is ready to start, initiates the game.
     *
     * @param jsonMessage The JSON message received from the client.
     * @param webSocket The WebSocket connection through which the message was received.
     * @return A ServerMessage representing the response to the client's "CharacterChosen" message, or null if the character selection was successful.
     */
    public ServerMessage onCharacterChosenMessage(String jsonMessage, WebSocket webSocket) {

        //pre-requisites
        boolean running = isGameRunning();
        GameConnection gameConnection = gameConnectionRepository.getGameConnection(webSocket);
        CharacterChosenMessage characterChosenMessage = MessageParser
                .deserialize(jsonMessage, CharacterChosenMessage.class);

        //invalid
        if(running || gameConnection == null || gameConnection.playerID == null || characterChosenMessage == null) {
            return new InvalidMessage(jsonMessage);
        }

        //check character available
        if(characterUnavailable(characterChosenMessage.character)) {
            return new ErrorMessage(Errors.CHARACTER_TAKEN.MESSAGE);
        }

        addCharacterToPlayer(gameConnection, characterChosenMessage.character);
        broadcastLobbyInfoMessage();
        if(gameReadyToStart()) {
            startGame();
        }

        logger.trace("CharacterChosen successful for [{}]", webSocket.getRemoteSocketAddress());
        return null;
    }

    /**
     * Processes a "Reconnect" message from a player attempting to reconnect to a game.
     * Validates the request and handles the player's reconnection to the game.
     *
     * @param reconnectMessage The ReconnectMessage containing playerID and reconnectToken.
     * @param webSocket The WebSocket connection through which the message was received.
     * @return A ServerMessage representing the response to the client's "Reconnect" message.
     */
    public ServerMessage onReconnectMessage(ReconnectMessage reconnectMessage, WebSocket webSocket) {
        boolean running = isGameRunning();
        GameConnection gameConnection = gameConnectionRepository.getReconnection(reconnectMessage.playerID, reconnectMessage.reconnectToken);

        if(!running || gameConnection == null) {
            return new InvalidMessage(MessageParser.serialize(reconnectMessage));
        }

        gameConnectionRepository.removeReConnection(gameConnection);
        gameConnectionRepository.removeConnection(gameConnection);

        gameConnection.webSocket = webSocket;

        gameConnectionRepository.addReConnection(gameConnection);
        gameConnectionRepository.addConnection(gameConnection);
        game.setPlayerIsActive(gameConnection.playerID, true);

        broadcastLobbyInfoMessage();

        return null;
    }

    /**
     * Processes a chat message sent by a player.
     * Validates the message and broadcasts it to all players in the game.
     *
     * @param jsonMessage The JSON message received from the client.
     * @param webSocket The WebSocket connection through which the message was received.
     * @return A ServerMessage representing the response to the client's chat message, or null if the message was successfully broadcast.
     */
    public ServerMessage onChatMessage(String jsonMessage, WebSocket webSocket) {

        TextMessage textMessage = MessageParser.deserialize(jsonMessage, TextMessage.class);
        GameConnection gameConnection = gameConnectionRepository.getGameConnection(webSocket);

        if(textMessage == null || gameConnection == null) {
            return new InvalidMessage(jsonMessage);
        }

        long currentTime = System.currentTimeMillis();
        if(currentTime - gameConnection.getLastTextMessageSent() < getLobby().getGameConfig().getChatTimeout()) {
            return new ErrorMessage(Errors.CHAT_TIMEOUT.MESSAGE);
        }

        gameConnection.lastTextMessageSent = currentTime;

        if(MKCServer.badWordsUrl != null && !BadWordsService.isSafeForWork(textMessage.message, MKCServer.badWordsUrl)) {
            return new ErrorMessage("Message contains profanity.");
        }

        broadcastMessage(
                new TextBroadcastMessage(
                        gameConnection.player.name,
                        textMessage.message
                )
        );

        if(gameConnection.playerID != null) {
            statService.notify(gameConnection.playerID, PlayerStat.MESSAGES_SENT, 1);
        }

        logger.trace("ChatMessage successful for [{}]", webSocket.getRemoteSocketAddress());
        return null;
    }

    /**
     * Adds a new connection to the game.
     *
     * @param webSocket The WebSocket connection to add.
     * @param role The role of the player associated with the connection.
     * @param name The name of the player associated with the connection.
     */
    public void addConnection(WebSocket webSocket, Role role, String name) {

        GameConnection gameConnection = (role == Role.SPECTATOR)
                ? new GameConnection(null, null, name, role, webSocket)
                : new GameConnection(UUID.randomUUID(), UUID.randomUUID(), name, role, webSocket);

        gameConnectionRepository.addConnection(gameConnection);

        if(role != Role.SPECTATOR) {
            gameConnectionRepository.addReConnection(gameConnection);
        }

        webSocket.send(MessageParser.serialize(
                        new ConnectedMessage(gameConnection.reconnectToken, gameConnection.playerID)
        ));

        if (role != Role.SPECTATOR){
            getLobby().players++;
        }

        broadcastLobbyInfoMessage();
    }

    /**
     * Checks if the game is ready to start.
     *
     * @return True if the game is ready to start, false otherwise.
     */
    public boolean gameReadyToStart() {
        List<Player> players = gameConnectionRepository.getAllPlayers();
        for(Player player : players) {
            if(player.character == null) {
                return false;
            }
        }

        if(game.lobby.boardConfig.minPlayers > players.size()) {
            return false;
        }

        logger.trace("Game ready to start: [{}]", game.lobby.lobbyID);
        return true;
    }

    /**
     * Adds a character to the player associated with the given game connection.
     *
     * @param gameConnection The game connection representing the player.
     * @param character The character to add to the player.
     */
    private void addCharacterToPlayer(GameConnection gameConnection, Character character) {
        gameConnection.player.character = character;
        gameConnectionRepository.updateConnection(gameConnection.webSocket, gameConnection);
    }

    /**
     * Checks if the specified character is unavailable.
     *
     * @param character The character to check availability for.
     * @return True if the character is unavailable, false otherwise.
     */
    public boolean characterUnavailable(Character character) {
        List<Character> availableCharacters = gameConnectionRepository.getAvailableCharacters();
        return !availableCharacters.contains(character);
    }

    /**
     * Checks if the specified player name is already taken.
     *
     * @param name The player name to check.
     * @return True if the name is already taken, false otherwise.
     */
    public boolean checkPlayerNames(String name) {
        List<String> names = gameConnectionRepository.getNames();
        return names.contains(name);
    }

    /**
     * Checks if the game is currently running.
     *
     * @return True if the game is running, false otherwise.
     */
    public boolean isGameRunning() {
        return game.lobby.gameRunning;
    }

    /**
     * Broadcasts a message to all WebSocket connections.
     *
     * @param message The message to broadcast.
     */
    public void broadcastMessage(Object message) {
        List<WebSocket> webSockets = gameConnectionRepository.getAllWebsockets();
        try {
            String jsonMessage = new ObjectMapper().writeValueAsString(message);
            logger.debug("Broadcast sent: {}", jsonMessage);
            for(WebSocket webSocket : webSockets) {
                webSocket.send(jsonMessage);
            }
        } catch (Exception e) {
            logger.error("{}: {}: {}", e.getClass(), e.getCause(), e.getMessage());
        }
    }

    /**
     * Broadcasts the lobby information message to all WebSocket connections.
     */
    private void broadcastLobbyInfoMessage() {
        broadcastMessage(getLobbyInfoMessage());
    }

    /**
     * Retrieves the lobby information message containing player and spectator details, and available characters.
     *
     * @return The LobbyInfoMessage containing lobby information.
     */
    private LobbyInfoMessage getLobbyInfoMessage() {
        List<Player> players = gameConnectionRepository.getAllPlayers();
        List<String> spectators = gameConnectionRepository.getAllSpectators();
        List<Character> availableCharacters = gameConnectionRepository.getAvailableCharacters();
        return new LobbyInfoMessage(spectators, players, availableCharacters);
    }

    /**
     * Handles disconnection of a WebSocket connection.
     * If the game is running, adds the disconnected player to the list of players eligible for reconnection.
     * Removes the connection from the repository and broadcasts updated lobby information.
     *
     * @param webSocket The WebSocket connection that has been disconnected.
     */
    public void onDisconnect(WebSocket webSocket) {
        GameConnection gameConnection = gameConnectionRepository.getGameConnection(webSocket);
        boolean running = isGameRunning();

        if(gameConnection == null) return;

        if(gameConnection.player.type != Role.SPECTATOR) {
            if(running) {
//                gameConnectionRepository.addReConnection(gameConnection);
                game.setPlayerIsActive(gameConnection.playerID, false);
            } else {
                getLobby().players--;
            }
        }

        gameConnectionRepository.removeConnection(gameConnection);
        broadcastLobbyInfoMessage();
    }

    /**
     * Handles an error condition with the WebSocket connection.
     * If the connection belongs to a spectator, forcibly disconnects them.
     * Otherwise, increments the number of strikes for the player associated with the connection.
     * If the number of strikes exceeds the maximum allowed strikes, forcibly disconnects the player.
     *
     * @param webSocket The WebSocket connection to handle.
     */
    public void handleError(WebSocket webSocket) {
        GameConnection gameConnection = gameConnectionRepository.getGameConnection(webSocket);

        if(gameConnection.player.type == Role.SPECTATOR) {
            forceDisconnect(gameConnection);
            return;
        }

        gameConnection.strikes++;

        if(gameConnection.strikes > game.lobby.gameConfig.maxErrorStrikes) {
            forceDisconnect(gameConnection);
            return;
        }

        gameConnectionRepository.updateConnection(gameConnection.webSocket, gameConnection);
    }

    /**
     * Handles an invalid WebSocket connection by forcibly disconnecting the associated player, if any.
     *
     * @param webSocket The WebSocket connection to handle.
     */
    public void handleInvalid(WebSocket webSocket) {
        GameConnection gameConnection = gameConnectionRepository.getGameConnection(webSocket);
        if(gameConnection != null) {
            forceDisconnect(gameConnection);
        }
    }

    /**
     * Forcibly disconnects the specified game connection.
     * Removes the connection from the repository, closes the WebSocket, and broadcasts updated lobby information.
     *
     * @param gameConnection The game connection to forcibly disconnect.
     */
    public void forceDisconnect(GameConnection gameConnection) {
        gameConnectionRepository.removeConnection(gameConnection);
        gameConnectionRepository.removeReConnection(gameConnection);
        game.setPlayerIsActive(gameConnection.playerID, false);
        gameConnection.webSocket.close();
        broadcastLobbyInfoMessage();
    }

    /**
     * Retrieves the lobby associated with the game.
     *
     * @return The Lobby object associated with the game.
     */
    public Lobby getLobby() {
        return game.lobby;
    }

    /**
     * Terminates the game, closing all connections and releasing resources.
     */
    public void terminate() {
        logger.info("Terminating game with ID [{}]", game.lobby.lobbyID);
        game.terminate();
    }

    /**
     * Starts the game, notifying all players and spectators.
     */
    public void startGame() {
        logger.info("Starting game with ID [{}]", game.lobby.lobbyID);
        game.startGame();
        broadcastMessage(new GameStartMessage());
    }

    /**
     * Ends the game, broadcasting the game end message to all players and spectators,
     * closing all WebSocket connections, and terminating the game.
     */
    public void endGame() {
        logger.info("Initiating game end for [{}]", game.lobby.lobbyID);
        GameEndMessage gameEndMessage = game.getGameEndMessage();
        broadcastMessage(gameEndMessage);

        List<WebSocket> webSockets = gameConnectionRepository.getAllWebsockets();
        gameConnectionRepository.removeAll();

        for (WebSocket webSocket : webSockets) {
            webSocket.close();
        }
        terminate();
    }

    /**
     * Sets the game instance for debugging purposes only.
     *
     * @param game The game instance to set.
     */
    public void debugOnlySetGame(Game game) {
        this.game = game;
    }
}
