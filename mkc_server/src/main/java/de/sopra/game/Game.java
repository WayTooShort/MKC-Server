package de.sopra.game;

import de.sopra.entity.config.Phase;
import de.sopra.entity.gamestate.PlayerGameState;
import de.sopra.entity.gamestate.Winner;
import de.sopra.entity.messages.client.game.EndRequestMessage;
import de.sopra.entity.messages.server.general.ErrorMessage;
import de.sopra.entity.messages.server.general.InvalidMessage;
import de.sopra.entity.messages.server.general.MessageType;
import de.sopra.entity.messages.server.general.ServerMessage;
import de.sopra.game.observer.GameStartObserver;
import de.sopra.game.phase.GamePhase;
import de.sopra.game.phase.SupplyPhase;
import de.sopra.game.repository.GameRepository;
import de.sopra.game.observer.Broadcaster;
import de.sopra.game.observer.GameEndObserver;
import de.sopra.game.service.StatService;
import de.sopra.entity.connection.GameConnection;
import de.sopra.entity.gamestate.GameState;
import de.sopra.entity.messages.server.game.GameEndMessage;
import de.sopra.entity.messages.server.stats.GlobalStatDisplay;
import de.sopra.entity.messages.server.stats.PlayerStatDisplay;
import de.sopra.entity.config.Lobby;
import de.sopra.util.Errors;
import de.sopra.util.MessageParser;
import lombok.Getter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

/** this class contains the game run
 * it handles incoming messages (either forward it to the current phase
 * or handles messages itself)
 */
public class Game implements Runnable {

    final static Logger logger = LoggerFactory.getLogger(Game.class);

    public final Lobby lobby;
    private final GameStartObserver gameStartObserver;
    private final GameEndObserver gameEndObserver;
    private final StatService statService;
    private final GameRepository gameRepository;
    private final Broadcaster broadcaster;
    private volatile GamePhase phase; //current phase
    @Getter
    private volatile boolean paused;
    private boolean pauseRequested;
    private final Thread gameThread;
    private Winner winner;
    private final Object phaseLock = new Object();
    private final Object pauseLock = new Object();
    private long gameStartTime;
    private long pauseStartTime;
    private final HashMap<UUID, Boolean> playerSkips = new HashMap<UUID, Boolean>();


    public Game(Lobby lobby, GameStartObserver gameStartObserver, GameEndObserver gameEndObserver, Broadcaster broadcaster, StatService statService) {
        this.lobby = lobby;
        this.pauseRequested = false;
        this.gameStartObserver = gameStartObserver;
        this.gameEndObserver = gameEndObserver;
        this.broadcaster = broadcaster;
        this.gameRepository = new GameRepository(lobby);
        this.statService = statService;
        this.gameThread = new Thread(this);
    }

    /**
     * Starts the game and initializes its first phase based on the initial game state.
     * <p>
     * This method activates the game in the lobby, fetches the initial game state via a game start observer,
     * and checks if the state is null. If null, it ends the game. Otherwise, it saves the initial game state
     * in the game repository and initializes player skip flags. It also sets the game phase (commented for
     * either production or debug environments) and starts the main game thread while logging the start time
     * and game ID.
     * </p>
     *
     */
    public void startGame() {

        lobby.gameRunning = true;

        GameState initalGameState = gameStartObserver.initialGameState();
        if(initalGameState == null) {
            endGame();
            return;
        }
        initalGameState.nextPhase = Phase.SUPPLY;
        gameRepository.saveGameState(initalGameState);

        synchronized (phaseLock) {
            this.phase = new SupplyPhase(gameRepository, broadcaster, statService);
        }

        for(PlayerGameState playerGameState : initalGameState.players) {
            playerSkips.put(playerGameState.playerID, false);
        }

        broadcastGameState(initalGameState);
        gameStartTime = System.currentTimeMillis();
        gameThread.start();

        logger.info("Game with ID [{}] has started at [{}]", lobby.lobbyID, gameStartTime);
    }

    private void endGame() {
        gameEndObserver.onGameEnd();
    }

    /**
     * Executes the main game loop sequence.
     * <p>
     * This method broadcasts the initial game state to all players, then enters the main game loop where the gameplay progresses,
     * and finally ends the game once the loop completes.
     * </p>
     */
    public void run() {
        try {
            gameLoop();
            endGame();
        } catch (InterruptedException e) {
            gameRepository.dispose();
            logger.debug("Game Thread interrupted.");
        }
    }

    /**
     * Executes the main game loop until a winner is determined.
     *
     * <p>
     * This method continuously checks for a pause, waits for a pause if requested, starts the next phase, waits for the phase timeout,
     * resolves the game turn, and repeats the loop until a winner is declared.
     * </p>
     *
     * @throws InterruptedException if the thread is interrupted while waiting.
     */
    private void gameLoop() throws InterruptedException {

        while(winner == null) {

            long t0 = System.currentTimeMillis();

            checkForPause();
            waitForPause();
            startNextPhase();
            waitForTimeout(phase.getTimeout());

            logger.debug("Total timeout of phase [{}] was {} ms", phase.getPhase(), (System.currentTimeMillis() - t0));

            resolve();
        }
    }

    /**
     * Checks if a pause is requested and handles it accordingly.
     *
     * <p>
     * If a pause is requested, this method sets the game state to paused, records the pause start time,
     * and broadcasts the updated game state.
     * </p>
     */
    private void checkForPause() {

        if(!pauseRequested) {
            return;
        }

        synchronized (pauseLock) {
            setPauseRequestedValue(false);
            setPausedValue(true);
            pauseStartTime = System.currentTimeMillis();
        }

        synchronized (phaseLock) {
            GameState gameState = gameRepository.getGameState();
            gameState.nextPhase = phase.getPhase();
            gameState.isPaused = true;
            broadcastGameState(gameState);
        }

        logger.debug("Pause started for game [{}]", lobby.lobbyID);
    }

    /**
     * Waits for any game pauses or additional waiting time before continuing.
     *
     * @throws InterruptedException if the game thread or other critical components are not ready or null
     */
    private synchronized void waitForPause() throws InterruptedException {
        while(paused) {
            wait();
        }
    }

    /**
     * Starts the next phase of the game.
     *
     * <p>
     * This method sets the next phase in the game state, resumes the game if paused, and broadcasts the updated game state.
     * </p>
     */
    private void startNextPhase() {
        synchronized (phaseLock) {
            GameState gameState = gameRepository.getGameState();
            gameState.nextPhase = phase.getPhase();
            gameState.isPaused = false;
            broadcastGameState(gameState);
        }
    }

    /**
     * Waits for a specified timeout period.
     * <p>
     * This synchronized method uses the `wait` method to pause the current thread for the duration specified by the `timeout` parameter.
     * If the thread is interrupted during the wait, it catches the `InterruptedException` and logs the interruption.
     * </p>
     *
     * @param timeout the duration in milliseconds for which the thread should wait
     * @throws InterruptedException if the game thread or other critical components are not ready or null
     */
    private synchronized void waitForTimeout(long timeout) throws InterruptedException {
        wait(timeout);
    }

    /**
     * Skips the timeout by notifying any waiting threads.
     */
    private synchronized void skipTimeout() {
        notify();
    }

    private void resolve() {
        synchronized (pauseLock) {
            synchronized (phaseLock) {
                long t0 = System.currentTimeMillis();
                Phase currentPhase = phase.getPhase();

                //resolve phase
                phase.resolve();

                GameState gameState = gameRepository.getGameState();

                //clear player skips
                playerSkips.clear();
                for(PlayerGameState playerGameState : gameState.players) {
                    if (playerGameState.isActive) {
                        playerSkips.put(playerGameState.playerID, false);
                    }
                }

                //check for winner
                if(currentPhase == Phase.COMPLETION) {
                    winner = gameRepository.getWinner();
                }

                phase = phase.nextPhase();

                logger.debug("Resolved phase {} in {} ms", currentPhase.name(), (System.currentTimeMillis() - t0));
            }
        }
    }

    /**
     * Broadcasts the current game state to all players.
     * <p>
     * This method retrieves the current game state from the game repository and uses a broadcaster to send this state to all players.
     * It is essential for keeping players updated about the ongoing status of the game.
     * </p>
     */
    private void broadcastGameState(GameState gameState) {
        broadcaster.broadcast(gameState);
    }

    /**
     * Sets the game's paused state based on the received message.
     * <p>
     * This method determines whether to pause or unpause the game based on the `paused` field of the `PausedMessage` object.
     * If the game is to be paused, it invokes the `pause` method. If the game is to be unpaused,
     * it  calls the `unpause` method.
     * </p>
     *
     * @param paused the boolean containing the pause status
     */
    public void setPaused(boolean paused) {
        if (paused) {
            pause();
        } else {
            unpause();
        }
    }

    /**
     * Initiates a pause in the game based on a pause message.
     * <p>
     * This method sets the game's pauseRequested status to true. It logs the start time of the pause.
     * </p>
     *
     */
    private void pause() {
        synchronized (pauseLock) {
            setPauseRequestedValue(true);
        }
    }

    /**
     * Resumes the game from a paused state and adjusts for the total pause duration.
     * <p>
     * This method calculates the total duration of the pause and resets
     * the pause-related variables. It sets the game's paused status to false and
     * logs the duration of the pause.
     * </p>
     */
    private void unpause() {

        long totalPauseTime = System.currentTimeMillis() - pauseStartTime;
        pauseStartTime = 0L;

        synchronized (pauseLock) {
            setPausedValue(false);
        }

        skipTimeout();

        logger.debug("Pause ended for game [{}] after {} ms", lobby.lobbyID, totalPauseTime);
    }

    /**
     * Terminates the game and cleans up resources.
     * <p>
     * This method disposes of the game state managed by the game repository and interrupts the game thread if it is not null.
     * This is necessary to ensure that all game resources are properly cleaned up when the game is no longer needed or when it must be
     * terminated prematurely, preventing resource leaks and ensuring that the system's resources are freed up.
     * </p>
     */
    public void terminate() {
        if(gameThread != null) {
            gameThread.interrupt();
        }
    }

    /**
     * Processes a phase-related message based on the type and forwards it appropriately.
     * <p>
     * This method evaluates the message type and, if it is an END_REQUEST, handles it via the onEndRequest method. For other types of messages,
     * it synchronizes on the phaseLock to ensure thread safety and delegates the message to the current game phase's onMessage method.
     * </p>
     *
     * @param jsonMessage the JSON formatted string message received from a client
     * @param messageType the type of message being processed
     * @param gameConnection the connection object associated with the client that sent the message
     * @return a ServerMessage object that may contain a response based on the message processing
     */
    public ServerMessage onPhaseMessage(String jsonMessage, MessageType messageType, GameConnection gameConnection) {

        for(PlayerGameState playerGameState : gameRepository.getGameState().players) {
            if(playerGameState.playerID == gameConnection.playerID && !playerGameState.isActive) {
                return new InvalidMessage(jsonMessage);
            }
        }

        if(messageType == MessageType.END_REQUEST) {
            return onEndRequest(jsonMessage, gameConnection);
        }

        synchronized (phaseLock) {
            return phase.onMessage(jsonMessage, messageType, gameConnection);
        }
    }

    /**
     * Handles an end request from a client during a specific game phase.
     * <p>
     * This method first deserializes the JSON message into an EndRequestMessage object. If deserialization fails, it returns an InvalidMessage.
     * It then checks if the current phase matches the requested phase to end; if not, it returns an error message. The method checks if the player
     * has already skipped this phase and returns an error if true. If all players have skipped the phase, it calls skipTimeout to proceed.
     * </p>
     *
     * @param jsonMessage the JSON string containing the end request
     * @param gameConnection the connection to the player sending the request
     * @return a ServerMessage indicating the outcome of the request or null if the phase successfully ends
     */
    private ServerMessage onEndRequest(String jsonMessage, GameConnection gameConnection) {

        EndRequestMessage endRequestMessage = MessageParser.deserialize(jsonMessage, EndRequestMessage.class);
        if(endRequestMessage == null) {
            return new InvalidMessage(jsonMessage);
        }

        synchronized (phaseLock) {
            if(phase.getPhase() != endRequestMessage.phase) {
                return new ErrorMessage(Errors.SKIP_WRONG_PHASE.MESSAGE);
            }

            if(!playerSkips.containsKey(gameConnection.playerID)) {
                playerSkips.put(gameConnection.playerID, true);
            }

            if(playerSkips.get(gameConnection.playerID)) {
                return new ErrorMessage(Errors.PHASE_ALREADY_SKIPPED.MESSAGE);
            }

            playerSkips.put(gameConnection.playerID, true);

            if(playerSkips.containsValue(false)) {
                return null;
            }
        }

        skipTimeout();

        return null;
    }

    /**
     * Constructs a message indicating the end of the game along with the game's global and player-specific statistics.
     * <p>
     * This method retrieves global statistics relevant to the winner's win condition and the players in the lobby, as well as player-specific statistics
     * based on the game's final state. It then creates and returns a GameEndMessage populated with the winner's player ID, global statistics, and player
     * statistics.
     * </p>
     *
     * @return a GameEndMessage containing the winner's ID and statistical summaries of the game
     */
    public GameEndMessage getGameEndMessage() {

        ArrayList<GlobalStatDisplay> globalStats = null;
        ArrayList<PlayerStatDisplay> playerStats = null;

        try {
            globalStats = statService.getGlobalStatsSummary(winner.getWinCondition(), lobby.players);
            playerStats = statService.getPlayerStatsSummary(gameRepository.getGameState());
        } catch (Exception e) {
            logger.info("Error generating Game End Message.");
            broadcaster.broadcast(new ErrorMessage("An unexpected Error has occurred while generating statistics."));
        }

        return new GameEndMessage(
                winner.getPlayerID(),
                globalStats,
                playerStats
        );
    }

    /**
     * Sets the game's paused state in a thread-safe manner.
     *
     * @param paused a boolean value indicating whether the game should be paused (true) or resumed (false)
     */
    private void setPausedValue(boolean paused) {
        this.paused = paused;
    }

    /**
     * Sets the game's pauseRequested state in a thread-safe manner.
     *
     */
    private void setPauseRequestedValue(boolean pauseRequested) {
        this.pauseRequested = pauseRequested;
    }

    /**
     * Updates a player's active status within the game and adjusts their ability to skip phases.
     * <p>
     * This method synchronizes on the phaseLock to ensure thread safety when updating the game state. It retrieves the current game state and iterates
     * through the list of players to find and update the active status of the specified player. If the player is set to active, their skip status is reset
     * to false; if set to inactive, their skip status is removed from tracking. The game state is then saved back to the repository to persist the changes.
     * </p>
     *
     * @param playerID the unique identifier of the player whose active status is to be updated
     * @param isActive a boolean value indicating whether the player should be considered active (true) or inactive (false)
     */
    public void setPlayerIsActive(UUID playerID, boolean isActive) {

        if(!lobby.isGameRunning()) {
            return;
        }

        synchronized (phaseLock) {

            GameState gameState = gameRepository.getGameState();

            for (PlayerGameState player : gameState.players) {
                if(player.playerID == playerID){
                    player.isActive = isActive;
                    break;
                }
            }

            if(isActive) {
                playerSkips.put(playerID, false);
            } else {
                playerSkips.remove(playerID);
            }

            gameRepository.saveGameState(gameState);
        }
    }
}
