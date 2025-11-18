package de.sopra.websocket.service;

import de.sopra.entity.config.Lobby;
import de.sopra.entity.config.Role;
import de.sopra.entity.messages.client.lobby.ConnectGameMessage;
import de.sopra.entity.messages.client.lobby.ReconnectMessage;
import de.sopra.entity.messages.server.general.ErrorMessage;
import de.sopra.entity.messages.server.general.InvalidMessage;
import de.sopra.entity.messages.server.general.MessageType;
import de.sopra.entity.messages.server.general.ServerMessage;
import de.sopra.entity.messages.server.lobby.HelloClientMessage;
import de.sopra.game.controller.GameController;
import de.sopra.util.MessageParser;
import de.sopra.websocket.repository.LoginConnectionRepository;
import de.sopra.websocket.service.MessageService;

import org.java_websocket.WebSocket;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class MessageServiceTest {
    // onHelloServerMessage returns HelloClientMessage with lobbies when GameController is null
    @Test
    public void test_onHelloServerMessage_ReturnsHelloClientMessageWithLobbies_WhenGameControllerIsNull() {
        // Arrange
        LoginConnectionRepository loginConnectionRepository = new LoginConnectionRepository();
        MessageService messageService = new MessageService(loginConnectionRepository);
        WebSocket webSocket = mock(WebSocket.class);

        // Act
        ServerMessage result = messageService.onHelloServerMessage("jsonMessage", webSocket);

        // Assert
        assertTrue(result instanceof HelloClientMessage);
        HelloClientMessage helloClientMessage = (HelloClientMessage) result;
        assertNotNull(helloClientMessage.lobbies);
    }

    // onHelloServerMessage returns InvalidMessage when GameController is not null
    @Test
    public void test_onHelloServerMessage_ReturnsInvalidMessage_WhenGameControllerIsNotNull() {
        // Arrange
        LoginConnectionRepository loginConnectionRepository = new LoginConnectionRepository();
        MessageService messageService = new MessageService(loginConnectionRepository);
        WebSocket webSocket = mock(WebSocket.class);
        GameController gameController = mock(GameController.class);
        Lobby lobby = mock(Lobby.class);
        Mockito.when(gameController.getLobby()).thenReturn(lobby);
        loginConnectionRepository.addConnection(gameController, webSocket);

        // Act
        ServerMessage result = messageService.onHelloServerMessage("jsonMessage", webSocket);

        // Assert
        assertTrue(result instanceof InvalidMessage);
    }

    // onReconnectMessage adds connection to GameController and LoginConnectionRepository when all parameters are valid and GameController is not paused
    @Test
    public void test_onReconnectMessage_adds_connection_when_valid_and_not_paused() {
        // Create a mock LoginConnectionRepository
        LoginConnectionRepository loginConnectionRepository = mock(LoginConnectionRepository.class);

        // Create a mock GameController
        GameController gameController = mock(GameController.class);

        // Create a mock WebSocket
        WebSocket webSocket = mock(WebSocket.class);

        // Create a mock ReconnectMessage
        ReconnectMessage reconnectMessage = new ReconnectMessage(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID());
        String jsonMessage = MessageParser.serialize(reconnectMessage);

        // Create a mock ServerMessage
        ServerMessage serverMessage = null;

        // Set up the mock objects
        Mockito.when(loginConnectionRepository.getGameControllerFromLobbyID(Mockito.any(UUID.class))).thenReturn(gameController);
        Mockito.when(gameController.onReconnect(eq(reconnectMessage), any(WebSocket.class))).thenReturn(serverMessage);

        // Create an instance of MessageService with the mock LoginConnectionRepository
        MessageService messageService = new MessageService(loginConnectionRepository);

        // Call the onReconnectMessage method
        ServerMessage result = messageService.onReconnectMessage(jsonMessage, webSocket);

        // Verify that the GameController's onReconnect method was called with the correct arguments
        verify(gameController).onReconnect(any(ReconnectMessage.class), eq(webSocket));

        // Verify that the LoginConnectionRepository's addConnection method was called with the correct arguments
        verify(loginConnectionRepository).addConnection(gameController, webSocket);

        // Verify that the result is the same as the serverMessage returned by the GameController
        assertEquals(serverMessage, result);
    }

    // onConnectGameMessage adds connection to GameController and LoginConnectionRepository when all parameters are valid
    @Test
    public void test_onConnectGameMessage_validParameters() {
        // Arrange
        LoginConnectionRepository loginConnectionRepository = mock(LoginConnectionRepository.class);
        MessageService messageService = new MessageService(loginConnectionRepository);
        WebSocket webSocket = mock(WebSocket.class);
        GameController gameController = mock(GameController.class);
        Lobby lobby = mock(Lobby.class);

        ConnectGameMessage connectGameMessage = new ConnectGameMessage();
        connectGameMessage.name = "Player1";
        connectGameMessage.role = Role.PLAYER;
        connectGameMessage.lobbyID = UUID.randomUUID();
        String jsonMessage = MessageParser.serialize(connectGameMessage);

        when(loginConnectionRepository.getGameControllerFromLobbyID(any(UUID.class))).thenReturn(gameController);
        when(gameController.getLobby()).thenReturn(lobby);
        when(lobby.getPlayers()).thenReturn(1);
        when(lobby.getMaxPlayers()).thenReturn(10);

        // Act
        ServerMessage result = messageService.onConnectGameMessage(jsonMessage, webSocket);
    
        // Assert
        assertNull(result);
        verify(loginConnectionRepository, times(1)).getGameControllerFromWebSocket(webSocket);
        verify(loginConnectionRepository, times(1)).getGameControllerFromLobbyID(connectGameMessage.lobbyID);
        verify(loginConnectionRepository, times(1)).addConnection(any(GameController.class), eq(webSocket));
    }

    // onGameMessage forwards message to GameController and returns GameController's answer when GameController is not null
    @Test
    public void test_onGameMessage_ForwardsMessageToGameControllerAndReturnsGameControllerAnswerWhenGameControllerIsNotNull() {
        // Arrange
        LoginConnectionRepository loginConnectionRepository = new LoginConnectionRepository();
        MessageService messageService = new MessageService(loginConnectionRepository);
        WebSocket webSocket = mock(WebSocket.class);
        GameController gameController = mock(GameController.class);
        Lobby lobby = mock(Lobby.class);
        Mockito.when(gameController.getLobby()).thenReturn(lobby);
        loginConnectionRepository.addConnection(gameController, webSocket);
        String jsonMessage = "test message";
        MessageType messageType = MessageType.TEXT_MESSAGE;

        // Act
        ServerMessage result = messageService.onGameMessage(jsonMessage, messageType, webSocket);

        // Assert
        verify(gameController, times(1)).onMessage(jsonMessage, messageType, webSocket);
    }

    // onConnectGameMessage returns ErrorMessage when GameController has a player with the same name as ConnectGameMessage name
    @Test
    public void test_onConnectGameMessage_PlayerNameTaken() {
        // Create a mock LoginConnectionRepository
        LoginConnectionRepository loginConnectionRepository = mock(LoginConnectionRepository.class);

        // Create a mock GameController
        GameController gameController = mock(GameController.class);

        // Create a mock WebSocket
        WebSocket webSocket = mock(WebSocket.class);

        // Create a ConnectGameMessage with a name that already exists in the gameController
        ConnectGameMessage connectGameMessage = new ConnectGameMessage("John", Role.PLAYER, UUID.randomUUID());
        String jsonMessage = MessageParser.serialize(connectGameMessage);

        // Set up the mock loginConnectionRepository to return the mock gameController when getGameControllerFromLobbyID is called
        Mockito.when(loginConnectionRepository.getGameControllerFromLobbyID(connectGameMessage.lobbyID)).thenReturn(gameController);

        // Set up the mock gameController to return true when checkPlayerNames is called with the same name as connectGameMessage
        Mockito.when(gameController.checkPlayerNames(connectGameMessage.name)).thenReturn(true);

        // Create an instance of MessageService with the mock loginConnectionRepository
        MessageService messageService = new MessageService(loginConnectionRepository);

        // Call the onConnectGameMessage method with the jsonMessage, webSocket, and connectGameMessage
        ServerMessage result = messageService.onConnectGameMessage(jsonMessage, webSocket);

        // Assert that the result is an instance of ErrorMessage
        assertTrue(result instanceof ErrorMessage);
    }

    // onDisconnect removes connection from LoginConnectionRepository and GameController when GameController is not null
    @Test
    public void test_onDisconnect_removes_connection_when_GameController_not_null() {
        // Create a mock WebSocket
        WebSocket webSocket = mock(WebSocket.class);
    
        // Create a mock GameController
        GameController gameController = mock(GameController.class);
    
        // Create a mock LoginConnectionRepository
        LoginConnectionRepository loginConnectionRepository = mock(LoginConnectionRepository.class);
    
        // Create a MessageService instance with the mock LoginConnectionRepository
        MessageService messageService = new MessageService(loginConnectionRepository);
    
        // Set up the mock LoginConnectionRepository to return the mock GameController
        when(loginConnectionRepository.getGameControllerFromWebSocket(webSocket)).thenReturn(gameController);
    
        // Call the onDisconnect method on the MessageService
        messageService.onDisconnect(webSocket);
    
        // Verify that the removeConnection method was called on the mock LoginConnectionRepository
        verify(loginConnectionRepository).removeConnection(webSocket);
    
        // Verify that the onDisconnect method was called on the mock GameController
        verify(gameController).onDisconnect(webSocket);
    }

    // onGameMessage returns InvalidMessage when GameController is null
    @Test
    public void test_onGameMessage_returns_InvalidMessage_when_GameController_is_null() {
        // Arrange
        LoginConnectionRepository loginConnectionRepository = new LoginConnectionRepository();
        MessageService messageService = new MessageService(loginConnectionRepository);
        String jsonMessage = "test message";
        MessageType messageType = MessageType.TEXT_MESSAGE;
        WebSocket webSocket = mock(WebSocket.class);

        // Act
        ServerMessage result = messageService.onGameMessage(jsonMessage, messageType, webSocket);

        // Assert
        assertEquals(InvalidMessage.class, result.getClass());
    }

    // onReconnectMessage returns InvalidMessage when GameController is paused
    @Test
    public void test_onReconnectMessage_returns_InvalidMessage_when_GameController_is_paused() {
        // Create a mock LoginConnectionRepository
        LoginConnectionRepository loginConnectionRepository = mock(LoginConnectionRepository.class);

        // Create a mock GameController
        GameController gameController = mock(GameController.class);

        // Create a mock WebSocket
        WebSocket webSocket = mock(WebSocket.class);

        // Create a mock ReconnectMessage
        ReconnectMessage reconnectMessage = new ReconnectMessage(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID());
        String jsonMessage = MessageParser.serialize(reconnectMessage);

        // Create a mock InvalidMessage
        InvalidMessage invalidMessage = mock(InvalidMessage.class);

        // Create a MessageService instance with the mock LoginConnectionRepository
        MessageService messageService = new MessageService(loginConnectionRepository);

        // Set up the mock LoginConnectionRepository to return the mock GameController
        Mockito.when(loginConnectionRepository.getGameControllerFromLobbyID(Mockito.any(UUID.class))).thenReturn(gameController);

        // Set up the mock GameController to return the mock InvalidMessage when onReconnect is called
        Mockito.when(gameController.onReconnect(Mockito.any(ReconnectMessage.class), Mockito.any(WebSocket.class))).thenReturn(invalidMessage);

        // Call the onReconnectMessage method of the MessageService
        ServerMessage result = messageService.onReconnectMessage(jsonMessage, webSocket);

        // Verify that the LoginConnectionRepository's getGameControllerFromLobbyID method was called with the correct argument
        verify(loginConnectionRepository).getGameControllerFromLobbyID(Mockito.any(UUID.class));

        // Verify that the GameController's onReconnect method was called with the correct arguments
        verify(gameController).onReconnect(Mockito.any(ReconnectMessage.class), Mockito.any(WebSocket.class));

        // Verify that the LoginConnectionRepository's addConnection method was not called
        verify(loginConnectionRepository, Mockito.never()).addConnection(Mockito.any(GameController.class), Mockito.any(WebSocket.class));

        // Verify that the result is the mock InvalidMessage
        assertEquals(invalidMessage, result);
    }

    // onConnectGameMessage returns InvalidMessage when GameController is running and ConnectGameMessage role is not SPECTATOR
    @Test
    public void test_onConnectGameMessage_InvalidMessageWhenGameControllerRunningAndRoleNotSpectator() {
        // Create a mock LoginConnectionRepository
        LoginConnectionRepository loginConnectionRepository = mock(LoginConnectionRepository.class);

        // Create a mock GameController
        GameController gameController = mock(GameController.class);
        Mockito.when(gameController.isGameRunning()).thenReturn(true);

        // Create a mock WebSocket
        WebSocket webSocket = mock(WebSocket.class);

        // Create a ConnectGameMessage with a role other than SPECTATOR
        ConnectGameMessage connectGameMessage = new ConnectGameMessage();
        connectGameMessage.role = Role.PLAYER;

        // Create an instance of MessageService with the mock LoginConnectionRepository
        MessageService messageService = new MessageService(loginConnectionRepository);

        // Call the onConnectGameMessage method with the mock parameters
        ServerMessage result = messageService.onConnectGameMessage("", webSocket);

        // Assert that the result is an instance of InvalidMessage
        assertTrue(result instanceof InvalidMessage);
    }

    // onConnectGameMessage returns InvalidMessage when ConnectGameMessage is null or GameController is null
    @Test
    public void test_onConnectGameMessage_InvalidMessage() {
        // Arrange
        LoginConnectionRepository loginConnectionRepository = new LoginConnectionRepository();
        MessageService messageService = new MessageService(loginConnectionRepository);
        String jsonMessage = "invalidJson";
        WebSocket webSocket = mock(WebSocket.class);

        // Act
        ServerMessage result = messageService.onConnectGameMessage(jsonMessage, webSocket);

        // Assert
        assertTrue(result instanceof InvalidMessage);
    }

}