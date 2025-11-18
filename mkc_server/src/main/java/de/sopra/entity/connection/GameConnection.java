package de.sopra.entity.connection;

import de.sopra.game.Game;
import de.sopra.entity.config.Player;
import de.sopra.entity.config.Role;
import de.sopra.game.repository.GameConnectionRepository;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.java_websocket.WebSocket;

import java.util.UUID;

/**
 * Data class for player connections to specific game.
 *
 * @see         Game
 * @see         WebSocket
 * @see         GameConnectionRepository
 */
@Data
@AllArgsConstructor
public class GameConnection {
    public final UUID playerID;
    public final UUID reconnectToken;
    public final Player player;
    public WebSocket webSocket;
    public int strikes;
    public long lastTextMessageSent;

    public GameConnection(UUID playerID, UUID reconnectToken, String name, Role role, WebSocket webSocket) {
        this.playerID = playerID;
        this.reconnectToken = reconnectToken;
        this.player = new Player(role, name, null);
        this.webSocket = webSocket;
        strikes = 0;
        this.lastTextMessageSent = 0;
    }
}
