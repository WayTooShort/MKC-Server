package de.sopra.websocket.controller;

import de.sopra.entity.messages.server.general.InvalidMessage;
import de.sopra.entity.messages.server.general.MessageType;
import de.sopra.entity.messages.server.general.ServerMessage;
import de.sopra.websocket.repository.LoginConnectionRepository;
import de.sopra.util.MessageParser;
import de.sopra.websocket.service.MessageService;
import org.java_websocket.WebSocket;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
/**
 * Manages and routes WebSocket messages based on their types. Filters connect and login messages.
 *
 * @see MessageService
 */

public class MessageController {

    final static Logger logger = LoggerFactory.getLogger(MessageController.class);
    private final MessageService messageService;

    /**
     * Constructs a new MessageController with the provided LoginConnectionRepository.
     * Initializes the MessageController with a new MessageService instance using the given LoginConnectionRepository.
     *
     * @param loginConnectionRepository The LoginConnectionRepository instance to be used by the MessageController.
     */
    public MessageController(LoginConnectionRepository loginConnectionRepository) {
        this.messageService = new MessageService(loginConnectionRepository);
    }

    /**
     * Processes an incoming message from the client.
     * Determines the type of the message and delegates handling accordingly.
     *
     * @param jsonMessage The JSON message received from the client.
     * @param webSocket The WebSocket connection through which the message was received.
     * @return A ServerMessage representing the response to the client's message.
     */
    public ServerMessage onMessage(String jsonMessage, WebSocket webSocket) {

        //get messageType
        MessageType messageType = MessageParser.getMessageType(jsonMessage);
        if(messageType == null) {
            logger.trace("Invalid message type detected");
            return new InvalidMessage(jsonMessage);
        }

        logger.trace("Message type found: [{}]", messageType);

        return switch (messageType) {
            case HELLO_SERVER -> handleHelloServerMessage(jsonMessage, webSocket);
            case CONNECT_GAME -> handleConnectGameMessage(jsonMessage, webSocket);
            case RECONNECT -> handleReconnectMessage(jsonMessage, webSocket);
            default -> handleOtherMessages(jsonMessage, messageType, webSocket);
        };
    }

    /**
     * Handles an invalid message received from the client.
     *
     * @param webSocket The WebSocket connection through which the invalid message was received.
     */
    public void handleInvalidMessage(WebSocket webSocket) {
        logger.trace("Reacting to invalid message from: [{}]", webSocket.getRemoteSocketAddress());
        messageService.handleInvalid(webSocket);
    }

    /**
     * Handles an error message received from the client.
     *
     * @param webSocket The WebSocket connection through which the error message was received.
     */
    public void handleErrorMessage(WebSocket webSocket) {
        logger.trace("Reacting to error message from: [{}]", webSocket.getRemoteSocketAddress());
        messageService.handleError(webSocket);
    }

    /**
     * Handles disconnection of a WebSocket by delegating to the MessageService.
     *
     * @param webSocket The WebSocket connection that has been disconnected.
     */
    public void onDisconnect(WebSocket webSocket) {
        messageService.onDisconnect(webSocket);
    }

    /**
     * Handles the "HelloServer" message by delegating to the MessageService.
     *
     * @param jsonMessage The JSON message received from the client.
     * @param webSocket The WebSocket connection through which the message was received.
     * @return A ServerMessage representing the response to the client's "HelloServer" message.
     */
    private ServerMessage handleHelloServerMessage(String jsonMessage, WebSocket webSocket) {
        return messageService.onHelloServerMessage(jsonMessage, webSocket);
    }

    /**
     * Handles the "ConnectGame" message by delegating to the MessageService.
     *
     * @param jsonMessage The JSON message received from the client.
     * @param webSocket The WebSocket connection through which the message was received.
     * @return A ServerMessage representing the response to the client's "ConnectGame" message.
     */
    private ServerMessage handleConnectGameMessage(String jsonMessage, WebSocket webSocket) {
        return messageService.onConnectGameMessage(jsonMessage, webSocket);
    }

    /**
     * Handles the "Reconnect" message by delegating to the MessageService.
     *
     * @param jsonMessage The JSON message received from the client.
     * @param webSocket The WebSocket connection through which the message was received.
     * @return A ServerMessage representing the response to the client's "Reconnect" message.
     */
    private ServerMessage handleReconnectMessage(String jsonMessage, WebSocket webSocket) {
        return messageService.onReconnectMessage(jsonMessage, webSocket);
    }

    /**
     * Handles messages other than "HelloServer", "ConnectGame", and "Reconnect" by delegating to the MessageService.
     *
     * @param jsonMessage The JSON message received from the client.
     * @param messageType The type of the game message.
     * @param webSocket The WebSocket connection through which the message was received.
     * @return A ServerMessage representing the response to the client's message.
     */
    private ServerMessage handleOtherMessages(String jsonMessage, MessageType messageType, WebSocket webSocket) {
        return messageService.onGameMessage(jsonMessage, messageType, webSocket);
    }
}
