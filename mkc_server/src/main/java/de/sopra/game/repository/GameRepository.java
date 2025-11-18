package de.sopra.game.repository;

import de.sopra.entity.config.BoardConfig;
import de.sopra.entity.config.GameConfig;
import de.sopra.entity.gamestate.GameState;
import de.sopra.entity.gamestate.Winner;
import de.sopra.entity.config.Lobby;
import de.sopra.entity.messages.server.game.OptSupplyEventMessage;
import one.microstream.afs.nio.types.NioFileSystem;
import one.microstream.concurrency.XThreads;
import one.microstream.storage.embedded.types.EmbeddedStorage;
import one.microstream.storage.embedded.types.EmbeddedStorageManager;

import java.nio.file.Paths;

/** this class contains the methods to access and modify data in GameData
* For every variable in GameDate there has to be a method to access its current value and
* if the variable can be edited there also has to be a method to save the changes
*  */
public class GameRepository {

    final EmbeddedStorageManager storageManager;

    private GameData storage() {
        return (GameData) (storageManager.root());
    }

    /**
     * Constructs a GameRepository instance with the provided lobby. Initializes the storage manager
     * for storing game data associated with the lobby using an embedded storage system.
     *
     * @param lobby the lobby associated with the game repository
     */
    public GameRepository(Lobby lobby) {
        final GameData root = new GameData(lobby);
        final String workingDir = Paths.get("").toAbsolutePath().toString();
        NioFileSystem fileSystem = NioFileSystem.New();

        this.storageManager = EmbeddedStorage
                .Foundation(fileSystem.ensureDirectoryPath(workingDir, "GameData", lobby.lobbyID.toString()))
                .onConnectionFoundation(f -> {
                    f.setReferenceFieldEagerEvaluator(new CustomEagerStoringFieldEvaluator());
                })
                .start(
                root
        );
    }

    public void dispose() {
        this.storageManager.shutdown();
    }

    /**
     * Retrieves the current GameState from the storage.
     *
     * @return the current GameState object
     * @throws NullPointerException if the GameState is not found or cannot be retrieved
     */
    public GameState getGameState() {
        try {
            return storage().gameState;
        } catch (Exception e) {
            throw new NullPointerException();
        }
    }

    /**
     * Saves the provided GameState to the storage.
     *
     * @param gameState the GameState to be saved
     */
    public void saveGameState(GameState gameState) {
        XThreads.executeSynchronized(() -> {
            storage().gameState = gameState;
            storageManager.store(storage().gameState);
        });
    }

    /**
     * Retrieves the current Winner from the storage.
     *
     * @return the current Winner object
     * @throws NullPointerException if the Winner is not found or cannot be retrieved
     */
    public Winner getWinner() {
        try {
            return storage().winner;
        } catch (Exception e) {
            throw new NullPointerException();
        }
    }

    /**
     * Saves the provided Winner to the storage.
     *
     * @param winner the Winner to be saved
     */
    public void saveWinner(Winner winner) {
        XThreads.executeSynchronized(() -> {
            storage().winner = winner;
            storageManager.store(storage().winner);
        });
    }

    /**
     * Retrieves the lobby associated with the game.
     *
     * @return The Lobby object associated with the game.
     */
    public Lobby getLobby() {
        return storage().lobby;
    }

    /**
     * Retrieves the board configuration associated with the game lobby.
     *
     * @return The BoardConfig object associated with the game lobby.
     */
    public BoardConfig getBoardConfig() {
        return storage().lobby.boardConfig;
    }

    /**
     * Retrieves the game configuration associated with the game lobby.
     *
     * @return The GameConfig object associated with the game lobby.
     */
    public GameConfig getGameConfig() {
        return storage().lobby.gameConfig;
    }


    /**
     * Retrieves the optional supply event message associated with the game.
     *
     * @return The optional supply event message.
     * @throws NullPointerException if the optional supply event message is not found.
     */
    public OptSupplyEventMessage getOptSupplyEventMessage() {
        try {
            return storage().optSupplyEventMessage;
        } catch (Exception e) {
            throw new NullPointerException();
        }
    }

    /**
     * Saves the provided optional supply event message to the game's storage.
     *
     * @param optSupplyEventMessage The optional supply event message to save.
     */
    public void saveOptSupplyEventMessage(OptSupplyEventMessage optSupplyEventMessage) {
        XThreads.executeSynchronized(() -> {
            storage().optSupplyEventMessage = optSupplyEventMessage;
            storageManager.store(storage().optSupplyEventMessage);
        });
    }
}
