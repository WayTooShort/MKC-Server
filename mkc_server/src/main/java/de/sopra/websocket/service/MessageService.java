package de.sopra.websocket.service;

import de.sopra.entity.messages.client.lobby.ConnectGameMessage;
import de.sopra.entity.messages.client.lobby.ReconnectMessage;
import de.sopra.entity.messages.server.general.ErrorMessage;
import de.sopra.entity.messages.server.general.InvalidMessage;
import de.sopra.entity.messages.server.general.MessageType;
import de.sopra.entity.messages.server.general.ServerMessage;
import de.sopra.game.controller.GameController;
import de.sopra.entity.messages.server.game.PausedMessage;
import de.sopra.entity.config.Role;
import de.sopra.util.Errors;
import de.sopra.websocket.repository.LoginConnectionRepository;
import de.sopra.util.MessageParser;
import de.sopra.entity.messages.server.lobby.HelloClientMessage;
import de.sopra.entity.config.Lobby;
import org.java_websocket.WebSocket;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
/**
 * Manages WebSocket message processing and client connections within the server.
 *
 * @see LoginConnectionRepository
 * @see GameController
 */

public class MessageService {

    final static Logger logger = LoggerFactory.getLogger(MessageService.class);
    private final LoginConnectionRepository loginConnectionRepository;

    /**
     * Constructs a new MessageService with the provided LoginConnectionRepository.
     * Initializes the MessageService with the given LoginConnectionRepository instance, which will be used for handling login connections.
     *
     * @param loginConnectionRepository The LoginConnectionRepository instance to be used by the MessageService.
     */
    public MessageService(LoginConnectionRepository loginConnectionRepository) {
        this.loginConnectionRepository = loginConnectionRepository;
    }

    /**
     * Processes the incoming "HelloServer" message from the client.
     * Checks if the provided WebSocket is associated with a game controller in the LoginConnectionRepository.
     * If the WebSocket is associated with a game controller, returns an InvalidMessage indicating an error.
     * Otherwise, retrieves the list of lobbies from the LoginConnectionRepository and creates a HelloClientMessage
     * containing the list of lobbies to send back to the client.
     *
     * @param jsonMessage The JSON message received from the client.
     * @param webSocket The WebSocket connection through which the message was received.
     * @return A ServerMessage representing the response to the client's "HelloServer" message.
     */
    public ServerMessage onHelloServerMessage(String jsonMessage, WebSocket webSocket) {
        GameController gameControllerNull = loginConnectionRepository.getGameControllerFromWebSocket(webSocket);

        if(gameControllerNull != null) {
            return new InvalidMessage(jsonMessage);
        }

        List<Lobby> lobbies = loginConnectionRepository.getLobbies();

        logger.trace("HelloServer successful for [{}]", webSocket.getRemoteSocketAddress());
        return new HelloClientMessage(lobbies);
    }

    /**
     * Processes the incoming "ConnectGame" message from the client.
     * Deserializes the JSON message into a ConnectGameMessage object and retrieves the associated game controller from the LoginConnectionRepository.
     * If the message is invalid or the WebSocket is already associated with a game controller, returns an InvalidMessage.
     * If the specified lobbyID does not correspond to an existing game controller, returns an InvalidMessage.
     * If the game is already running and the role is not spectator, returns an InvalidMessage.
     * If the player name is already taken, returns an ErrorMessage with the appropriate error message.
     * Otherwise, adds the connection to the game controller and the LoginConnectionRepository and logs the successful connection.
     *
     * @param jsonMessage The JSON message received from the client.
     * @param webSocket The WebSocket connection through which the message was received.
     * @return A ServerMessage representing the response to the client's "ConnectGame" message, or null if the connection was successful.
     */
    public ServerMessage onConnectGameMessage(String jsonMessage, WebSocket webSocket) {

        //pre-requisites
        ConnectGameMessage connectGameMessage = MessageParser.deserialize(jsonMessage, ConnectGameMessage.class);
        GameController gameControllerNull = loginConnectionRepository.getGameControllerFromWebSocket(webSocket);

        //invalid
        if(connectGameMessage == null || gameControllerNull != null) {
            return new InvalidMessage(jsonMessage);
        }

        GameController gameController = loginConnectionRepository
                .getGameControllerFromLobbyID(connectGameMessage.lobbyID);

        if(gameController == null) {
            return new InvalidMessage(jsonMessage);
        }

        //check game already running and role
        if(connectGameMessage.role != Role.SPECTATOR && gameController.isGameRunning()) {
            return new InvalidMessage(jsonMessage);
        }

        //check player names
        if(gameController.checkPlayerNames(connectGameMessage.name)) {
            return new ErrorMessage(Errors.NAME_TAKEN.MESSAGE);
        }

        if(connectGameMessage.role != Role.SPECTATOR && gameController.getLobby().getPlayers() >= gameController.getLobby().getMaxPlayers()) {
            return new ErrorMessage(Errors.MAX_PLAYERS_REACHED.MESSAGE);
        }

        gameController.addConnection(webSocket, connectGameMessage);
        loginConnectionRepository.addConnection(gameController, webSocket);

        logger.trace("ConnectGame successful for [{}]", webSocket.getRemoteSocketAddress());
        return null;
    }

    /**
     * Processes the incoming "Reconnect" message from the client.
     * Deserializes the JSON message into a ReconnectMessage object and retrieves the associated game controller from the LoginConnectionRepository.
     * If the message is invalid or the specified lobbyID does not correspond to an existing game controller, returns an InvalidMessage.
     * Otherwise, delegates the reconnection handling to the game controller and checks if the response is a PausedMessage or null.
     * If the response is valid (null or PausedMessage), adds the connection to the game controller in the LoginConnectionRepository.
     * Logs the successful reconnection.
     *
     * @param jsonMessage The JSON message received from the client.
     * @param webSocket The WebSocket connection through which the message was received.
     * @return A ServerMessage representing the response to the client's "Reconnect" message, or null if the reconnection was successful without errors.
     */
    public ServerMessage onReconnectMessage(String jsonMessage, WebSocket webSocket) {

        //pre-requisites
        ReconnectMessage reconnectMessage = MessageParser.deserialize(jsonMessage, ReconnectMessage.class);

        //invalid
        if(reconnectMessage == null) {
            return new InvalidMessage(jsonMessage);
        }

        GameController gameController = loginConnectionRepository
                .getGameControllerFromLobbyID(reconnectMessage.lobbyID);

        if(gameController == null) {
            return new InvalidMessage(jsonMessage);
        }

        ServerMessage gameAnswer = gameController
                .onReconnect(reconnectMessage, webSocket);

        //Reconnect message was valid
        if(gameAnswer == null || gameAnswer.getClass() == PausedMessage.class) {
            loginConnectionRepository.addConnection(gameController, webSocket);
        }

        logger.trace("Reconnect successful for [{}]", webSocket.getRemoteSocketAddress());
        return gameAnswer;
    }

    /**
     * Processes an incoming game-related message from the client.
     * Retrieves the associated game controller from the LoginConnectionRepository based on the provided WebSocket.
     * If no game controller is associated with the WebSocket, returns an InvalidMessage.
     * Forwards the message with the specified type to the corresponding game controller for further processing.
     *
     * @param jsonMessage The JSON message received from the client.
     * @param messageType The type of the game message.
     * @param webSocket The WebSocket connection through which the message was received.
     * @return A ServerMessage representing the response to the client's game message, or an InvalidMessage if the associated game controller is not found.
     */
    public ServerMessage onGameMessage(String jsonMessage, MessageType messageType, WebSocket webSocket) {

        //pre-requisites
        GameController gameController = loginConnectionRepository.getGameControllerFromWebSocket(webSocket);

        //invalid
        if(gameController == null) {
            return new InvalidMessage(jsonMessage);
        }

        logger.trace("Forwarding message with type [{}] to game with ID [{}] for [{}]",
                messageType, gameController.getLobby().lobbyID, webSocket.getRemoteSocketAddress());
        return gameController.onMessage(jsonMessage, messageType, webSocket);
    }

    /**
     * Handles an invalid WebSocket connection.
     * Retrieves the associated game controller from the LoginConnectionRepository based on the provided WebSocket.
     * If no game controller is associated with the WebSocket, closes the WebSocket connection.
     * Otherwise, delegates handling of the invalid connection to the game controller.
     *
     * @param webSocket The WebSocket connection to handle.
     */
    public void handleInvalid(WebSocket webSocket) {
        GameController gameController = loginConnectionRepository.getGameControllerFromWebSocket(webSocket);
        if(gameController == null) {
            webSocket.close();
            return;
        }
        gameController.handleInvalid(webSocket);
    }

    /**
     * Handles an error condition with the WebSocket connection.
     * Retrieves the associated game controller from the LoginConnectionRepository based on the provided WebSocket.
     * If no game controller is associated with the WebSocket, closes the WebSocket connection.
     * Otherwise, delegates handling of the error to the game controller.
     *
     * @param webSocket The WebSocket connection to handle.
     */
    public void handleError(WebSocket webSocket) {

        GameController gameController = loginConnectionRepository.getGameControllerFromWebSocket(webSocket);
        if(gameController == null) {
            webSocket.close();
            return;
        }

        gameController.handleError(webSocket);
    }

    /**
     * Handles disconnection of a WebSocket.
     * Retrieves the associated game controller from the LoginConnectionRepository based on the provided WebSocket.
     * If no game controller is associated with the WebSocket, returns without further action.
     * Otherwise, removes the WebSocket connection from the LoginConnectionRepository and delegates disconnection handling to the game controller.
     *
     * @param webSocket The WebSocket connection that has been disconnected.
     */
    public void onDisconnect(WebSocket webSocket) {

        GameController gameController = loginConnectionRepository.getGameControllerFromWebSocket(webSocket);

        if(gameController == null) return;
        loginConnectionRepository.removeConnection(webSocket);
        gameController.onDisconnect(webSocket);
    }
}
