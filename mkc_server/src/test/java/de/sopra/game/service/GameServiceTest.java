package de.sopra.game.service;

import de.sopra.entity.config.*;
import de.sopra.entity.config.Character;
import de.sopra.entity.connection.GameConnection;
import de.sopra.entity.messages.client.chat.TextMessage;
import de.sopra.entity.messages.client.game.PauseRequestMessage;
import de.sopra.entity.messages.client.lobby.CharacterChosenMessage;
import de.sopra.entity.messages.client.lobby.ReconnectMessage;
import de.sopra.entity.messages.server.chat.TextBroadcastMessage;
import de.sopra.entity.messages.server.general.ErrorMessage;
import de.sopra.entity.messages.server.general.InvalidMessage;
import de.sopra.entity.messages.server.general.MessageType;
import de.sopra.entity.messages.server.general.ServerMessage;
import de.sopra.entity.messages.server.lobby.LobbyInfoMessage;
import de.sopra.game.Game;
import de.sopra.game.repository.GameConnectionRepository;

import de.sopra.util.MessageParser;
import org.java_websocket.WebSocket;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.Mockito;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
//
//
public class GameServiceTest {
    // GameService can successfully handle a PauseRequestMessage when the game is running, the message is valid, and the player is a Role.PLAYER
    @Test
    public void test_handle_pause_request_message_success() {
        // Arrange
        GameConnectionRepository gameConnectionRepository = mock(GameConnectionRepository.class);
        Lobby lobby = new Lobby(UUID.randomUUID(), 0, 0, false, null, null);
        GameService gameService = new GameService(lobby, null, gameConnectionRepository);
        Game game = mock(Game.class);
        gameService.debugOnlySetGame(game);
        WebSocket webSocket = mock(WebSocket.class);
        Player player = new Player(Role.PLAYER, "", Character.MARIUS);
        UUID playerID = UUID.randomUUID();
        GameConnection gameConnection = new GameConnection(playerID,UUID.randomUUID(), player, webSocket, 0, 0);
        GameService gameServiceSpy = Mockito.spy(gameService);

        when(gameConnectionRepository.getGameConnection(webSocket)).thenReturn(gameConnection);
        when(game.isPaused()).thenReturn(false);
        doReturn(true).when(gameServiceSpy).isGameRunning();

        PauseRequestMessage pauseRequestMessage = new PauseRequestMessage(true);
        String jsonMessage = MessageParser.serialize(pauseRequestMessage);

        // Act
        ServerMessage result = gameServiceSpy.onPauseRequestMessage(jsonMessage, webSocket);

        // Assert
        assertNull(result);
    }


    // GameService returns an InvalidMessage when the game is not running and a PauseRequestMessage is received
    @Test
    public void test_handle_pause_request_message_invalid_because_game_not_running() {
        // Arrange
        GameConnectionRepository gameConnectionRepository = mock(GameConnectionRepository.class);
        Lobby lobby = new Lobby(UUID.randomUUID(), 0, 0, false, null, null);
        GameService gameService = new GameService(lobby, null, gameConnectionRepository);
        Game game = mock(Game.class);
        gameService.debugOnlySetGame(game);
        WebSocket webSocket = mock(WebSocket.class);
        Player player = new Player(Role.PLAYER, "", Character.MARIUS);
        UUID playerID = UUID.randomUUID();
        GameConnection gameConnection = new GameConnection(playerID,UUID.randomUUID(), player, webSocket, 0, 0);
        GameService gameServiceSpy = Mockito.spy(gameService);

        when(gameConnectionRepository.getGameConnection(webSocket)).thenReturn(gameConnection);
        when(game.isPaused()).thenReturn(false);
        doReturn(false).when(gameServiceSpy).isGameRunning();

        PauseRequestMessage pauseRequestMessage = new PauseRequestMessage(true);
        String jsonMessage = MessageParser.serialize(pauseRequestMessage);

        // Act
        ServerMessage result = gameServiceSpy.onPauseRequestMessage(jsonMessage, webSocket);

        // Assert
        assertTrue(result instanceof InvalidMessage);
    }

    // GameService returns an Error Message when the game is paused and a PauseRequestMessage wants to pause
    @Test
    public void test_handle_pause_request_message_error_because_paused_not_match() {
        // Arrange
        GameConnectionRepository gameConnectionRepository = mock(GameConnectionRepository.class);
        Lobby lobby = new Lobby(UUID.randomUUID(), 0, 0, false, null, null);
        GameService gameService = new GameService(lobby, null, gameConnectionRepository);
        Game game = mock(Game.class);
        gameService.debugOnlySetGame(game);
        WebSocket webSocket = mock(WebSocket.class);
        Player player = new Player(Role.PLAYER, "", Character.MARIUS);
        UUID playerID = UUID.randomUUID();
        GameConnection gameConnection = new GameConnection(playerID,UUID.randomUUID(), player, webSocket, 0, 0);
        GameService gameServiceSpy = Mockito.spy(gameService);

        when(gameConnectionRepository.getGameConnection(webSocket)).thenReturn(gameConnection);
        when(game.isPaused()).thenReturn(true);
        doReturn(true).when(gameServiceSpy).isGameRunning();

        PauseRequestMessage pauseRequestMessage = new PauseRequestMessage(true);
        String jsonMessage = MessageParser.serialize(pauseRequestMessage);

        // Act
        ServerMessage result = gameServiceSpy.onPauseRequestMessage(jsonMessage, webSocket);

        // Assert
        Mockito.verify(game, never()).setPaused(any(Boolean.class));
        Mockito.verify(gameServiceSpy, never()).broadcastMessage(any(ServerMessage.class));
        assertTrue(result instanceof ErrorMessage);
    }

    // GameService returns an Error Message when the game is paused spectator
    @Test
    public void test_handle_pause_request_message_error_because_role_spectator() {
        // Arrange
        GameConnectionRepository gameConnectionRepository = mock(GameConnectionRepository.class);
        Lobby lobby = new Lobby(UUID.randomUUID(), 0, 0, false, null, null);
        GameService gameService = new GameService(lobby, null, gameConnectionRepository);
        Game game = mock(Game.class);
        gameService.debugOnlySetGame(game);
        WebSocket webSocket = mock(WebSocket.class);
        Player player = new Player(Role.SPECTATOR, "", Character.MARIUS);
        UUID playerID = UUID.randomUUID();
        GameConnection gameConnection = new GameConnection(playerID,UUID.randomUUID(), player, webSocket, 0, 0);
        GameService gameServiceSpy = Mockito.spy(gameService);

        when(gameConnectionRepository.getGameConnection(webSocket)).thenReturn(gameConnection);
        when(game.isPaused()).thenReturn(false);
        doReturn(true).when(gameServiceSpy).isGameRunning();

        PauseRequestMessage pauseRequestMessage = new PauseRequestMessage(true);
        String jsonMessage = MessageParser.serialize(pauseRequestMessage);

        // Act
        ServerMessage result = gameServiceSpy.onPauseRequestMessage(jsonMessage, webSocket);

        // Assert
        Mockito.verify(game, never()).setPaused(any(Boolean.class));
        Mockito.verify(gameServiceSpy, never()).broadcastMessage(any(ServerMessage.class));
        assertTrue(result instanceof ErrorMessage);
    }

    // GameService returns an Error Message when the game is paused ai
    @Test
    public void test_handle_pause_request_message_error_because_role_ai() {
        // Arrange
        GameConnectionRepository gameConnectionRepository = mock(GameConnectionRepository.class);
        Lobby lobby = new Lobby(UUID.randomUUID(), 0, 0, false, null, null);
        GameService gameService = new GameService(lobby, null, gameConnectionRepository);
        Game game = mock(Game.class);
        gameService.debugOnlySetGame(game);
        WebSocket webSocket = mock(WebSocket.class);
        Player player = new Player(Role.AI, "", Character.MARIUS);
        UUID playerID = UUID.randomUUID();
        GameConnection gameConnection = new GameConnection(playerID,UUID.randomUUID(), player, webSocket, 0, 0);
        GameService gameServiceSpy = Mockito.spy(gameService);

        when(gameConnectionRepository.getGameConnection(webSocket)).thenReturn(gameConnection);
        when(game.isPaused()).thenReturn(false);
        doReturn(true).when(gameServiceSpy).isGameRunning();

        PauseRequestMessage pauseRequestMessage = new PauseRequestMessage(true);
        String jsonMessage = MessageParser.serialize(pauseRequestMessage);

        // Act
        ServerMessage result = gameServiceSpy.onPauseRequestMessage(jsonMessage, webSocket);

        // Assert
        Mockito.verify(game, never()).setPaused(any(Boolean.class));
        Mockito.verify(gameServiceSpy, never()).broadcastMessage(any(ServerMessage.class));
        assertTrue(result instanceof ErrorMessage);
    }

    // GameService returns an Error Message when the game is unpaused by someone else
    @Test
    public void test_handle_pause_request_message_error_because_player_id_not_match() {
        // Arrange
        GameConnectionRepository gameConnectionRepository = mock(GameConnectionRepository.class);
        Lobby lobby = new Lobby(UUID.randomUUID(), 0, 0, false, null, null);
        GameService gameService = new GameService(lobby, null, gameConnectionRepository);
        Game game = mock(Game.class);
        gameService.debugOnlySetGame(game);
        WebSocket webSocket = mock(WebSocket.class);
        Player player = new Player(Role.AI, "", Character.MARIUS);
        UUID playerID = UUID.randomUUID();
        GameConnection gameConnection = new GameConnection(playerID,UUID.randomUUID(), player, webSocket, 0, 0);
        GameService gameServiceSpy = Mockito.spy(gameService);

        when(gameConnectionRepository.getGameConnection(webSocket)).thenReturn(gameConnection);
        when(game.isPaused()).thenReturn(true);
        doReturn(true).when(gameServiceSpy).isGameRunning();

        PauseRequestMessage pauseRequestMessage = new PauseRequestMessage(false);
        String jsonMessage = MessageParser.serialize(pauseRequestMessage);

        // Act
        ServerMessage result = gameServiceSpy.onPauseRequestMessage(jsonMessage, webSocket);

        // Assert
        Mockito.verify(game, never()).setPaused(any(Boolean.class));
        Mockito.verify(gameServiceSpy, never()).broadcastMessage(any(ServerMessage.class));
        assertTrue(result instanceof ErrorMessage);
    }

    // GameService can successfully handle a PhaseMessage when the game is running, the message is valid, and the player is connected
    @Test
    public void test_handle_phase_message_successfully() {
        // Arrange
        GameConnectionRepository gameConnectionRepository = mock(GameConnectionRepository.class);
        Lobby lobby = new Lobby(UUID.randomUUID(), 0, 0, false, null, null);
        GameService gameService = new GameService(lobby, null, gameConnectionRepository);
        Game game = mock(Game.class);
        gameService.debugOnlySetGame(game);
        WebSocket webSocket = mock(WebSocket.class);
        GameConnection gameConnection = new GameConnection(UUID.randomUUID(), UUID.randomUUID(), null, webSocket, 0, 0);
        GameService gameServiceSpy = Mockito.spy(gameService);
        MessageType messageType = MessageType.MOVEMENT_REQUEST;

        String jsonMessage = "jsonMessage";

        doReturn(true).when(gameServiceSpy).isGameRunning();
        when(game.isPaused()).thenReturn(false);
        when(gameConnectionRepository.getGameConnection(webSocket)).thenReturn(gameConnection);
        when(game.onPhaseMessage(jsonMessage, messageType, gameConnection)).thenReturn(null);

        // Act
        ServerMessage result = gameServiceSpy.onPhaseMessage(jsonMessage, messageType, webSocket);

        // Assert
        Mockito.verify(game).onPhaseMessage(
                jsonMessage, messageType, gameConnection
        );
        assertNull(result);
    }

    // GameService can successfully handle a CharacterChosenMessage when the game is not running, the message is valid, and the character is available
    @Test
    public void test_handleCharacterChosenMessage_Success() {
        // Arrange
        GameConnectionRepository gameConnectionRepository = mock(GameConnectionRepository.class);
        Lobby lobby = new Lobby(UUID.randomUUID(), 0, 0, false, null, null);
        GameService gameService = new GameService(lobby, null, gameConnectionRepository);
        Game game = mock(Game.class);
        gameService.debugOnlySetGame(game);
        WebSocket webSocket = mock(WebSocket.class);
        Player player = new Player(Role.PLAYER, "", null);
        UUID playerID = UUID.randomUUID();
        GameConnection gameConnection = new GameConnection(playerID,UUID.randomUUID(), player, webSocket, 0, 0);
        GameService gameServiceSpy = Mockito.spy(gameService);
        Character character = Character.BU_HU;

        when(gameConnectionRepository.getGameConnection(webSocket)).thenReturn(gameConnection);
        doReturn(false).when(gameServiceSpy).isGameRunning();
        doReturn(false).when(gameServiceSpy).gameReadyToStart();
        doReturn(false).when(gameServiceSpy).characterUnavailable(character);

        CharacterChosenMessage characterChosenMessage = new CharacterChosenMessage(character);
        String jsonMessage = MessageParser.serialize(characterChosenMessage);

        // Act
        ServerMessage result = gameServiceSpy.onCharacterChosenMessage(jsonMessage, webSocket);

        // Assert
        Mockito.verify(gameServiceSpy).broadcastMessage(
                any(LobbyInfoMessage.class)
        );
        assertNull(result);
    }

    // GameService can successfully handle a ReconnectMessage when the game is running, the message is valid, and the player can be reconnected
    @Test
    public void test_handle_reconnect_message_successfully() {
        // Arrange
        GameConnectionRepository gameConnectionRepository = mock(GameConnectionRepository.class);
        Lobby lobby = new Lobby(UUID.randomUUID(), 0, 0, false, null, null);
        GameService gameService = new GameService(lobby, null, gameConnectionRepository);
        Game game = mock(Game.class);
        gameService.debugOnlySetGame(game);
        WebSocket webSocket = mock(WebSocket.class);
        UUID playerID = UUID.randomUUID();
        UUID reconnectToken = UUID.randomUUID();
        GameConnection gameConnection = mock(GameConnection.class);
        GameService gameServiceSpy = Mockito.spy(gameService);

        when(gameConnectionRepository.getReconnection(playerID, reconnectToken)).thenReturn(gameConnection);
        doReturn(true).when(gameServiceSpy).isGameRunning();

        ReconnectMessage reconnectMessage = new ReconnectMessage(UUID.randomUUID(), playerID, reconnectToken);

        // Act
        ServerMessage result = gameServiceSpy.onReconnectMessage(reconnectMessage, webSocket);

        // Assert
        assertNull(result);
    }

    // GameService can successfully handle a ChatMessage when the message is valid and the player is connected
    @Test
    public void test_handle_valid_chat_message() {
        // Arrange
        GameConnectionRepository gameConnectionRepository = mock(GameConnectionRepository.class);
        GameConfig gameConfig = mock(GameConfig.class);
        Lobby lobby = new Lobby(UUID.randomUUID(), 0, 0, false, null, null);
        GameService gameService = new GameService(lobby, null, gameConnectionRepository);
        Game game = mock(Game.class);
        Lobby lobbyMock = mock(Lobby.class);
        gameService.debugOnlySetGame(game);
        WebSocket webSocket = mock(WebSocket.class);
        Player player = new Player(Role.PLAYER, "name", Character.MARIUS);
        GameConnection gameConnection = new GameConnection(UUID.randomUUID(), UUID.randomUUID(), player, webSocket, 0, 0);
        GameService gameServiceSpy = Mockito.spy(gameService);

        when(gameConnectionRepository.getGameConnection(webSocket)).thenReturn(gameConnection);
        when(gameServiceSpy.getLobby()).thenReturn(lobbyMock);
        when(lobbyMock.getGameConfig()).thenReturn(gameConfig);
        when(gameConfig.getChatTimeout()).thenReturn(Integer.MAX_VALUE);

        TextMessage textMessage = new TextMessage("message");
        String jsonMessage = MessageParser.serialize(textMessage);

        // Act
        ServerMessage result = gameServiceSpy.onChatMessage(jsonMessage, webSocket);

        // Assert
        Mockito.verify(gameServiceSpy).broadcastMessage(
                eq(new TextBroadcastMessage(gameConnection.player.name, textMessage.message))
        );
        assertNull(result);
    }

    // GameService can successfully add a connection when the role is a spectator or player
    @ParameterizedTest
    @EnumSource(Role.class)
    public void test_addConnection_success(Role role) {
        // Arrange
        GameConnectionRepository gameConnectionRepository = mock(GameConnectionRepository.class);
        Lobby lobby = new Lobby(UUID.randomUUID(), 0, 0, false, null, null);
        GameService gameService = new GameService(lobby, null, gameConnectionRepository);
        Game game = mock(Game.class);
        gameService.debugOnlySetGame(game);
        WebSocket webSocket = mock(WebSocket.class);
        GameService gameServiceSpy = Mockito.spy(gameService);
        String name = "name";
        when(gameServiceSpy.getLobby()).thenReturn(lobby);


        when(gameServiceSpy.getLobby()).thenReturn(lobby);


        // Act
        gameServiceSpy.addConnection(webSocket, role, name);

        // Assert
        Mockito.verify(webSocket).send(any(String.class));
        Mockito.verify(gameServiceSpy).broadcastMessage(any(LobbyInfoMessage.class));
    }
}