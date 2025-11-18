package de.sopra.websocket.controller;

import de.sopra.entity.messages.server.general.InvalidMessage;
import de.sopra.entity.messages.server.general.ServerMessage;
import de.sopra.entity.messages.server.lobby.HelloClientMessage;
import de.sopra.websocket.repository.LoginConnectionRepository;
import org.java_websocket.WebSocket;
import org.junit.jupiter.api.Test;

import org.mockito.Mockito;


import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

public class MessageControllerTest {

    @Test
    public void test_onMessage_correctly_identifies_hello_server() {
        // Create a mock LoginConnectionRepository
        LoginConnectionRepository loginConnectionRepository = mock(LoginConnectionRepository.class);

        // Create a MessageController instance with the mock LoginConnectionRepository
        MessageController messageController = new MessageController(loginConnectionRepository);

        // Create a mock WebSocket
        WebSocket webSocket = mock(WebSocket.class);

        // Create a sample JSON message with a known message type
        String jsonMessage = "{\"messageType\":\"HELLO_SERVER\"}";

        // Call the onMessage method with the sample JSON message and mock WebSocket
        ServerMessage result = messageController.onMessage(jsonMessage, webSocket);

        // Verify that the appropriate message handler was called
        Mockito.verify(loginConnectionRepository).getGameControllerFromWebSocket(webSocket);
        Mockito.verify(loginConnectionRepository).getLobbies();

        // Assert that the result is of the expected type
        assertTrue(result instanceof HelloClientMessage);
    }

    // onMessage method should return an InvalidMessage object when given a message with an unknown message type
    @Test
    public void test_onMessage_returns_InvalidMessage_for_unknown_message_type() {
        // Create a mock LoginConnectionRepository
        LoginConnectionRepository loginConnectionRepository = mock(LoginConnectionRepository.class);
    
        // Create a MessageController instance with the mock LoginConnectionRepository
        MessageController messageController = new MessageController(loginConnectionRepository);
    
        // Create a mock WebSocket
        WebSocket webSocket = mock(WebSocket.class);
    
        // Create a sample JSON message with an unknown message type
        String jsonMessage = "{\"messageType\":\"UNKNOWN_MESSAGE\"}";
    
        // Call the onMessage method with the sample JSON message and mock WebSocket
        ServerMessage result = messageController.onMessage(jsonMessage, webSocket);
    
        // Verify that the appropriate message handler was not called
        Mockito.verify(loginConnectionRepository, Mockito.never()).getGameControllerFromWebSocket(webSocket);
        Mockito.verify(loginConnectionRepository, Mockito.never()).getLobbies();
    
        // Assert that the result is of the expected type
        assertTrue(result instanceof InvalidMessage);
    }

    @Test
    public void test_invalid_json_message() {
        // Create a mock WebSocket
        WebSocket webSocket = mock(WebSocket.class);

        // Create a mock LoginConnectionRepository
        LoginConnectionRepository loginConnectionRepository = mock(LoginConnectionRepository.class);

        // Create a MessageController instance with the mock LoginConnectionRepository
        MessageController messageController = new MessageController(loginConnectionRepository);

        // Define the invalid JSON message
        String jsonMessage = "invalid json";

        // Call the onMessage method with the invalid JSON message
        ServerMessage result = messageController.onMessage(jsonMessage, webSocket);

        // Assert that the result is an instance of InvalidMessage
        assertTrue(result instanceof InvalidMessage);

        // Assert that the invalidMessage field of the InvalidMessage is equal to the input jsonMessage
        assertEquals(jsonMessage, ((InvalidMessage) result).invalidMessage);
    }
}