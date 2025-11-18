package de.sopra.game.repository;

import de.sopra.entity.connection.GameConnection;
import de.sopra.entity.messages.server.general.MessageType;
import de.sopra.entity.config.Character;
import de.sopra.entity.config.Player;
import de.sopra.entity.config.Role;
import org.java_websocket.WebSocket;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

/**
 * Intermediary for active games and active connections on the game side.
 *
 * @see         WebSocket
 * @see         MessageType
 */
public class GameConnectionRepository {

    final static Logger logger = LoggerFactory.getLogger(GameConnectionRepository.class);
    final private HashMap<WebSocket, GameConnection> connections = new HashMap<>();
    final private HashMap<UUID, GameConnection> reConnections = new HashMap<>();

    public GameConnectionRepository() {}

    /**
     * Retrieves a list of all WebSocket connections in the game.
     *
     * @return A list containing all WebSocket connections.
     */
    public List<WebSocket> getAllWebsockets() {
        return new ArrayList<WebSocket>(connections.keySet());
    }

    /**
     * Retrieves the GameConnection associated with a player attempting to reconnect using the provided player ID and reconnect token.
     *
     * @param playerID The ID of the player attempting to reconnect.
     * @param reconnectToken The reconnect token provided by the player.
     * @return The GameConnection associated with the player's reconnection attempt, or null if the reconnection is invalid.
     */
    public GameConnection getReconnection(UUID playerID, UUID reconnectToken) {
        if(!reConnections.containsKey(playerID)) {
            logger.trace("Reconnection invalid for player [{}]", playerID);
            return null;
        }

        GameConnection gameConnection = reConnections.get(playerID);
        if (!gameConnection.reconnectToken.equals(reconnectToken)) {
            logger.trace("Reconnection invalid for player [{}]", playerID);
            return null;
        }


        logger.trace("Reconnection retrieved for player [{}]", playerID);
        return gameConnection;
    }

    /**
     * Retrieves the GameConnection associated with the specified WebSocket connection.
     *
     * @param webSocket The WebSocket connection for which to retrieve the GameConnection.
     * @return The GameConnection associated with the WebSocket connection, or null if no GameConnection is associated.
     */
    public GameConnection getGameConnection(WebSocket webSocket) {
        if(connections.containsKey(webSocket)) {
            logger.trace("GameConnection retrieved for [{}]", webSocket.getRemoteSocketAddress());
            return connections.get(webSocket);
        }
        logger.trace("No GameConnection found for [{}]", webSocket.getRemoteSocketAddress());
        return null;
    }

    /**
     * Adds the specified GameConnection to the repository.
     *
     * @param gameConnection The GameConnection to add.
     */
    public void addConnection(GameConnection gameConnection) {
        logger.trace("Add GameConnection for [{}]", gameConnection.webSocket.getRemoteSocketAddress());
        connections.put(gameConnection.webSocket, gameConnection);
    }

    /**
     * Adds the specified GameConnection to the list of connections eligible for reconnection.
     *
     * @param gameConnection The GameConnection to add for reconnection.
     */
    public void addReConnection(GameConnection gameConnection) {
        logger.trace("Add Reconnection for [{}]", gameConnection.webSocket.getRemoteSocketAddress());
        reConnections.put(gameConnection.playerID, gameConnection);
    }

    /**
     * Removes the specified GameConnection from the repository.
     *
     * @param gameConnection The GameConnection to remove.
     */
    public void removeConnection(GameConnection gameConnection) {
        logger.trace("Remove Connection for [{}]", gameConnection.webSocket.getRemoteSocketAddress());
        connections.remove(gameConnection.webSocket, gameConnection);
    }

    /**
     * Removes the specified GameConnection from the list of connections eligible for reconnection.
     *
     * @param gameConnection The GameConnection to remove from reconnections.
     */
    public void removeReConnection(GameConnection gameConnection) {
        logger.trace("Remove Reconnection for [{}]", gameConnection.webSocket.getRemoteSocketAddress());
        reConnections.remove(gameConnection.playerID);
    }

    /**
     * Updates the specified GameConnection associated with the WebSocket connection.
     *
     * @param webSocket The WebSocket connection associated with the GameConnection to update.
     * @param gameConnection The updated GameConnection.
     */
    public void updateConnection(WebSocket webSocket, GameConnection gameConnection) {
        logger.trace("Update Connection for [{}]", gameConnection.webSocket.getRemoteSocketAddress());
        connections.remove(webSocket);
        connections.put(gameConnection.webSocket, gameConnection);
    }

    /**
     * Removes all GameConnections from both the main connections and reconnections repositories.
     */
    public void removeAll() {
        connections.clear();
        reConnections.clear();
    }

    /**
     * Retrieves the list of available characters that have not been chosen by players.
     *
     * @return A list of available characters.
     */
    public List<Character> getAvailableCharacters() {
        ArrayList<Character> characters = new ArrayList<>(List.of(Character.values()));
        for(GameConnection gameConnection : connections.values()) {
            if(gameConnection.player.character != null) {
                characters.remove(gameConnection.player.character);
            }
        }
        logger.trace("Retrieving available characters, amount found: [{}]", characters.size());
        return characters;
    }

    /**
     * Retrieves the list of player names that have been used.
     *
     * @return A list of player names.
     */
    public List<String> getNames() {
        ArrayList<String> names = new ArrayList<>();
        for(GameConnection gameConnection : connections.values()) {
            if(gameConnection.player.name != null) {
                names.add(gameConnection.player.name);
            }
        }
        logger.trace("Retrieving names used, amount found: [{}]", names.size());
        return names;
    }

    /**
     * Retrieves a list of all players connected to the game.
     *
     * @return A list containing all players.
     */
    public List<Player> getAllPlayers() {
        ArrayList<Player> players = new ArrayList<>();
        for(GameConnection gameConnection : connections.values()) {
            if(gameConnection.player.type != Role.SPECTATOR) {
                players.add(gameConnection.player);
            }
        }
        logger.trace("Retrieving players, amount found: [{}]", players.size());
        return players;
    }

    /**
     * Retrieves a list of all spectators connected to the game.
     *
     * @return A list containing all spectator names.
     */
    public List<String> getAllSpectators() {
        ArrayList<String> spectators = new ArrayList<>();
        for(GameConnection gameConnection : connections.values()) {
            if(gameConnection.player.type == Role.SPECTATOR) {
                spectators.add(gameConnection.player.name);
            }
        }
        logger.trace("Retrieving spectators, amount found: [{}]", spectators.size());
        return spectators;
    }

    public List<GameConnection> getAllPlayerConnections() {
        ArrayList<GameConnection> playerConnections = new ArrayList<>();
        for(GameConnection gameConnection : connections.values()) {
            if(gameConnection.player.type != Role.SPECTATOR) {
                playerConnections.add(gameConnection);
            }
        }
        logger.trace("Retrieving players, amount found: [{}]", playerConnections.size());
        return playerConnections;
    }
}
