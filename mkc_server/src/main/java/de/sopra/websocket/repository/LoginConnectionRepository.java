package de.sopra.websocket.repository;

import de.sopra.game.controller.GameController;
import de.sopra.game.Game;
import de.sopra.entity.messages.server.general.MessageType;
import de.sopra.entity.config.Lobby;
import org.java_websocket.WebSocket;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.UUID;

/**
 * Intermediary for active games and active connections on the connection side.
 *
 * @see         WebSocket
 * @see         MessageType
 */
public class LoginConnectionRepository {
    final static Logger logger = LoggerFactory.getLogger(LoginConnectionRepository.class);
    final static HashMap<WebSocket, GameController> connections = new HashMap<>();
    final static HashMap<UUID, GameController> games = new HashMap<>();

    public LoginConnectionRepository() {}

    /**
     * Exits the application, terminating all active games.
     *
     * This method iterates through the list
     * of active games and terminates each one by invoking the {@link Game#terminate()} method. It
     * also logs the termination of each game with its associated lobby ID.
     */
    public void exit() {
        for(WebSocket webSocket : connections.keySet()) {
            webSocket.close();
        }
        for(GameController gameController : games.values()) {
            gameController.terminate();
        }
    }

    /**
     * Retrieves the game controller associated with the provided WebSocket connection.
     *
     * @param webSocket The WebSocket connection for which to retrieve the game controller.
     * @return The GameController associated with the WebSocket connection, or null if no GameController is associated.
     */
    public GameController getGameControllerFromWebSocket(WebSocket webSocket) {
        if(connections.containsKey(webSocket)) {
            logger.trace("Controller found for connection [{}]", webSocket.getRemoteSocketAddress());
            return connections.get(webSocket);
        }
        logger.trace("No Controller found for connection [{}]", webSocket.getRemoteSocketAddress());
        return null;
    }

    /**
     * Retrieves the game controller associated with the specified lobby ID.
     *
     * @param lobbyID The ID of the lobby for which to retrieve the game controller.
     * @return The GameController associated with the specified lobby ID, or null if no GameController is associated.
     */
    public GameController getGameControllerFromLobbyID(UUID lobbyID) {
        if(games.containsKey(lobbyID)) {
            logger.trace("Controller found for id [{}]", lobbyID);
            return games.get(lobbyID);
        }
        logger.trace("No Controller found for id [{}]", lobbyID);
        return null;
    }

    /**
     * Adds a game controller to the repository, associating it with the specified lobby ID.
     *
     * @param gameController The GameController to add to the repository.
     * @param lobbyID The ID of the lobby to associate with the GameController.
     */
    public void addGame(GameController gameController, UUID lobbyID) {
        logger.trace("Add game from repo: [{}]", lobbyID);
        games.put(lobbyID, gameController);
    }

    /**
     * Removes the game controller associated with the specified lobby ID from the repository.
     *
     * @param lobbyID The ID of the lobby whose game controller to remove from the repository.
     */
    public void removeGame(UUID lobbyID) {
        logger.trace("Remove game from repo: [{}]", lobbyID);
        games.remove(lobbyID);
    }

    /**
     * Associates the provided WebSocket connection with the specified game controller in the repository.
     *
     * @param gameController The GameController to associate the WebSocket connection with.
     * @param webSocket The WebSocket connection to associate with the GameController.
     */
    public void addConnection(GameController gameController, WebSocket webSocket) {
        logger.trace("Add connection [{}] to game [{}]", webSocket.getRemoteSocketAddress(), gameController.getLobby().lobbyID);
        connections.put(webSocket, gameController);
    }

    /**
     * Disassociates the provided WebSocket connection from its associated game controller in the repository.
     *
     * @param webSocket The WebSocket connection to disassociate from its GameController.
     */
    public void removeConnection(WebSocket webSocket) {
        GameController gameController = getGameControllerFromWebSocket(webSocket);
        logger.trace("Remove connection [{}] from game [{}]", webSocket.getRemoteSocketAddress(), gameController.getLobby().lobbyID);
        connections.remove(webSocket);
    }

    /**
     * Retrieves a list of lobbies currently active in the system.
     *
     * @return An ArrayList containing the active lobbies.
     */
    public ArrayList<Lobby> getLobbies() {
        ArrayList<Lobby> lobbies = new ArrayList<Lobby>(games.values().stream().map(GameController::getLobby).toList());
        logger.trace("Retrieving lobbies, amount found: [{}]", lobbies.size());
        return lobbies;
    }
}
