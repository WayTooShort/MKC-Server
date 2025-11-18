package de.sopra.game.controller;

import de.sopra.game.observer.GameEndObserver;
import de.sopra.entity.messages.client.lobby.ConnectGameMessage;
import de.sopra.entity.messages.server.general.MessageType;
import de.sopra.entity.messages.client.lobby.ReconnectMessage;
import de.sopra.entity.messages.server.general.ServerMessage;
import de.sopra.game.repository.GameConnectionRepository;
import de.sopra.game.service.GameService;
import de.sopra.entity.config.Lobby;
import org.java_websocket.WebSocket;
/**
 * Routes messages to destination. Filters Game and Lobby messages.
 */

public class GameController {

    final GameService gameService;

    public GameController(Lobby lobby, GameEndObserver gameEndObserver) {
        this.gameService = new GameService(lobby, gameEndObserver, new GameConnectionRepository());
    }

    public ServerMessage onMessage(String jsonMessage, MessageType messageType, WebSocket webSocket) {

        return switch (messageType) {
            case TEXT_MESSAGE -> handleChatMessage(jsonMessage, webSocket);
            case CHARACTER_CHOSEN -> handleCharacterChosenMessage(jsonMessage, webSocket);
            case PAUSE_REQUEST -> handlePauseRequestMessage(jsonMessage, webSocket);
            default -> handleOtherMessages(jsonMessage, messageType, webSocket);
        };
    }

    private ServerMessage handleChatMessage(String jsonMessage, WebSocket webSocket) {
        return gameService.onChatMessage(jsonMessage, webSocket);
    }

    private ServerMessage handleCharacterChosenMessage(String jsonMessage, WebSocket webSocket) {
        return gameService.onCharacterChosenMessage(jsonMessage, webSocket);
    }

    private ServerMessage handlePauseRequestMessage(String jsonMessage, WebSocket webSocket) {
        return gameService.onPauseRequestMessage(jsonMessage, webSocket);
    }

    private ServerMessage handleOtherMessages(String jsonMessage, MessageType messageType, WebSocket webSocket) {
        return gameService.onPhaseMessage(jsonMessage, messageType, webSocket);
    }

    public ServerMessage onReconnect(ReconnectMessage reconnectMessage, WebSocket webSocket) {
        return gameService.onReconnectMessage(reconnectMessage, webSocket);
    }

    public boolean isGameRunning() {
        return gameService.isGameRunning();
    }

    public Lobby getLobby() {
        return gameService.getLobby();
    }

    public void addConnection(WebSocket webSocket, ConnectGameMessage connectGameMessage) {
        gameService.addConnection(webSocket, connectGameMessage.role, connectGameMessage.name);
    }

    public boolean checkPlayerNames(String name) {
        return gameService.checkPlayerNames(name);
    }

    public void onDisconnect(WebSocket webSocket) {
        gameService.onDisconnect(webSocket);
    }

    public void handleError(WebSocket webSocket) {
        gameService.handleError(webSocket);
    }

    public void handleInvalid(WebSocket webSocket) {
        gameService.handleInvalid(webSocket);
    }

    public void endGame() {
        gameService.endGame();
    }

    public void terminate() {
        gameService.terminate();
    }
}
