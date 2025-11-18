package de.sopra.entity.connection;

import de.sopra.game.controller.GameController;
import de.sopra.game.Game;
import de.sopra.websocket.repository.LoginConnectionRepository;
import lombok.Data;
import org.java_websocket.WebSocket;

/**
 * Data class for unfinished login requests.
 *
 * @see         Game
 * @see         WebSocket
 * @see         LoginConnectionRepository
 */
@Data
public class LoginConnection {
    public GameController gameController;
    public Game game;
    public WebSocket webSocket;
    public int strikes;

    public LoginConnection(WebSocket webSocket) {
        this.webSocket = webSocket;
    }
}
