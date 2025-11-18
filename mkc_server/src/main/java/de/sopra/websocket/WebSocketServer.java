package de.sopra.websocket;
import java.net.InetSocketAddress;

import de.sopra.entity.messages.server.general.ErrorMessage;
import de.sopra.entity.messages.server.general.InvalidMessage;
import de.sopra.entity.messages.server.general.ServerMessage;
import de.sopra.application.MKCServer;
import de.sopra.websocket.repository.LoginConnectionRepository;
import de.sopra.websocket.controller.MessageController;
import de.sopra.util.MessageParser;
import org.java_websocket.WebSocket;
import org.java_websocket.handshake.ClientHandshake;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Handles WebSocket Server implementation.
 *
 * @see         org.java_websocket.server.WebSocketServer
 * @see         MKCServer
 */
public class WebSocketServer extends org.java_websocket.server.WebSocketServer {

    final static Logger logger = LoggerFactory.getLogger(WebSocketServer.class);
    private final MessageController messageController;
    private final int port;
    private final Object lock = new Object();

    /**
     * Default constructor.
     *
     * @param address uri to connect to
     * @see         WebSocket
     * @see         LoginConnectionRepository
     * @see         MKCServer
     */
    public WebSocketServer(InetSocketAddress address, LoginConnectionRepository loginConnectionRepository) {
        super(address);
        this.port = address.getPort();
        this.messageController = new MessageController(loginConnectionRepository);
    }

    /**
     * Executed when the WebSocket connects to a client.
     *
     * @param conn websocket connection
     * @param handshake handshake
     * @see         WebSocket
     * @see         MKCServer
     */
    @Override
    public void onOpen(WebSocket conn, ClientHandshake handshake) {
        logger.debug("New Connection: [{}]", conn.getRemoteSocketAddress());
    }

    /**
     * Executed when the WebSocket disconnects a client.
     *
     * @param conn websocket connection
     * @param reason disconnect reason
     * @param remote remote (?)
     * @see         WebSocket
     * @see         WebSocketServer
     */
    @Override
    public void onClose(WebSocket conn, int code, String reason, boolean remote) {
        synchronized (lock) {
            messageController.onDisconnect(conn);
            logger.debug("Connection closed: [{}]", conn.getRemoteSocketAddress());
        }
    }

    /**
     * Executed when the WebSocket receives a message.
     *
     * @param webSocket websocket connection
     * @param jsonMessage message from client in json
     * @see         WebSocket
     * @see         WebSocketServer
     */
    @Override
    public void onMessage(WebSocket webSocket, String jsonMessage) {

        try {
            logger.debug("Message received:" + jsonMessage);

            ServerMessage answer = messageController.onMessage(jsonMessage, webSocket);

            //if null then message has broadcast status
            if(answer == null) return;

            sendMessage(webSocket, answer);

            //if invalid client gets disconnected
            if (answer.getClass() == InvalidMessage.class) {
                messageController.handleInvalidMessage(webSocket); //TODO uncomment for prod
            }

            //if error check strikes
            if (answer.getClass() == ErrorMessage.class) {
                messageController.handleErrorMessage(webSocket);
            }
        } catch (Exception e) {
            logger.error(e.getMessage());
        }
    }

    /**
     * Executed when the WebSocket has an error.
     *
     * @param conn websocket connection
     * @param ex thrown exception
     * @see         WebSocket
     * @see         WebSocketServer
     */
    @Override
    public void onError(WebSocket conn, Exception ex) {
        logger.error("An Error has occurred at " + (conn != null ? conn.getRemoteSocketAddress() : "unknown address") + ": " + ex.getMessage());
    }

    /**
     * Executed when the WebSocket starts.
     *
     * @see         WebSocket
     * @see         WebSocketServer
     */
    @Override
    public void onStart() {
        logger.info("Websocket Server started successfully: ws://localhost:" + port);
    }

    public void sendMessage(WebSocket webSocket, ServerMessage message) {
        if(!webSocket.isOpen()) return;
        try {
            String jsonMessage = MessageParser.serialize(message);
            logger.debug("Message sent:" + jsonMessage);
            webSocket.send(jsonMessage);
        } catch (Exception e) {
            logger.error(e.getMessage());
        }
    }

    public void exit() throws InterruptedException {
        logger.info("WebSocket Server closed");
        this.stop();
    }
}
