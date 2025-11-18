package de.sopra.websocket.repository;

import de.sopra.entity.config.BoardConfig;
import de.sopra.entity.config.GameConfig;
import de.sopra.entity.config.Lobby;
import de.sopra.game.controller.GameController;

import org.java_websocket.WebSocket;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;


public class LoginConnectionRepositoryTest {
    // can add a game to the repository
    @Test
    public void test_add_game_to_repository() {
        // Arrange
        LoginConnectionRepository repository = new LoginConnectionRepository();
        GameController gameController = mock(GameController.class);
        UUID lobbyID = UUID.randomUUID();

        // Act
        repository.addGame(gameController, lobbyID);

        // Assert
        GameController result = repository.getGameControllerFromLobbyID(lobbyID);
        assertEquals(gameController, result);
    }

    // can handle no game controller found for a WebSocket
    @Test
    public void test_no_game_controller_found_for_websocket() {
        // Arrange
        LoginConnectionRepository repository = new LoginConnectionRepository();
        WebSocket webSocket = mock(WebSocket.class);

        // Act
        GameController result = repository.getGameControllerFromWebSocket(webSocket);

        // Assert
        assertNull(result);
    }

    // can remove a game from the repository
    @Test
    public void test_removeGameFromRepository() {
        // Create a new instance of LoginConnectionRepository
        LoginConnectionRepository repository = new LoginConnectionRepository();

        // Create a GameController and a UUID for the lobby ID
        GameController gameController = mock(GameController.class);
        UUID lobbyID = UUID.randomUUID();

        // Add the game to the repository
        repository.addGame(gameController, lobbyID);

        // Remove the game from the repository
        repository.removeGame(lobbyID);

        // Check that the game is no longer in the repository
        assertNull(repository.getGameControllerFromLobbyID(lobbyID));
    }

    // can add a connection to a game
    @Test
    public void test_addConnectionToGame() {
        // Create a new instance of LoginConnectionRepository
        LoginConnectionRepository repository = new LoginConnectionRepository();

        // Create a new GameController and WebSocket
        GameController gameController = mock(GameController.class);
        WebSocket webSocket = mock(WebSocket.class);
        Lobby lobby = mock(Lobby.class);
        when(gameController.getLobby()).thenReturn(lobby);

        // Add the connection to the game
        repository.addConnection(gameController, webSocket);

        // Assert that the connection was added successfully
        assertEquals(gameController, repository.getGameControllerFromWebSocket(webSocket));
    }

    // can remove a connection from a game
    @Test
    public void test_remove_connection_from_game() {
        // Create a new instance of LoginConnectionRepository
        LoginConnectionRepository repository = new LoginConnectionRepository();

        // Create a mock GameController and WebSocket
        GameController gameController = mock(GameController.class);
        WebSocket webSocket = mock(WebSocket.class);
        Lobby lobby = mock(Lobby.class);
        when(gameController.getLobby()).thenReturn(lobby);

        // Add the connection to the game
        repository.addConnection(gameController, webSocket);

        // Remove the connection from the game
        repository.removeConnection(webSocket);

        // Verify that the connection is no longer in the repository
        assertNull(repository.getGameControllerFromWebSocket(webSocket));
    }

    // can retrieve a game controller from a WebSocket
    @Test
    public void test_retrieve_game_controller_from_websocket() {
        // Create a LoginConnectionRepository object
        LoginConnectionRepository repository = new LoginConnectionRepository();

        // Create a GameController object
        GameController gameController = mock(GameController.class);

        // Create a WebSocket object
        WebSocket webSocket = mock(WebSocket.class);
        Lobby lobby = mock(Lobby.class);
        when(gameController.getLobby()).thenReturn(lobby);

        // Add the GameController to the repository with the WebSocket
        repository.addConnection(gameController, webSocket);

        // Retrieve the GameController from the repository using the WebSocket
        GameController retrievedController = repository.getGameControllerFromWebSocket(webSocket);

        // Assert that the retrieved GameController is the same as the original GameController
        assertEquals(gameController, retrievedController);
    }

    // can retrieve a game controller from a lobby ID
    @Test
    public void test_retrieve_game_controller_from_lobby_id() {
        // Create a LoginConnectionRepository object
        LoginConnectionRepository repository = new LoginConnectionRepository();

        // Create a GameController object
        GameController gameController = mock(GameController.class);

        // Create a Lobby object
        Lobby lobby = new Lobby();
        lobby.lobbyID = UUID.randomUUID();

        // Add the gameController to the repository with the lobbyID
        repository.addGame(gameController, lobby.lobbyID);

        // Retrieve the gameController from the repository using the lobbyID
        GameController retrievedGameController = repository.getGameControllerFromLobbyID(lobby.lobbyID);

        // Assert that the retrieved gameController is the same as the original gameController
        assertEquals(gameController, retrievedGameController);
    }

    // can retrieve a list of lobbies
    @Test
    public void test_retrieve_lobbies() {
        LoginConnectionRepository repository = new LoginConnectionRepository();
        ArrayList<Lobby> lobbies = repository.getLobbies();
        assertNotNull(lobbies);
        assertEquals(0, lobbies.size());
    
        // Add some lobbies to the repository
        Lobby lobby1 = new Lobby(UUID.randomUUID(), 2, 4, false, new BoardConfig(), new GameConfig());
        Lobby lobby2 = new Lobby(UUID.randomUUID(), 3, 6, true, new BoardConfig(), new GameConfig());
        repository.addGame(new GameController(lobby1, null), lobby1.lobbyID);
        repository.addGame(new GameController(lobby2, null), lobby2.lobbyID);
    
        lobbies = repository.getLobbies();
        assertNotNull(lobbies);
        assertEquals(2, lobbies.size());
        assertTrue(lobbies.contains(lobby1));
        assertTrue(lobbies.contains(lobby2));
    }

    // can handle no game controller found for a lobby ID
    @Test
    public void test_no_game_controller_found_for_lobby_id() {
        LoginConnectionRepository repository = new LoginConnectionRepository();
        UUID lobbyID = UUID.randomUUID();
        GameController gameController = repository.getGameControllerFromLobbyID(lobbyID);
        assertNull(gameController);
    }
}