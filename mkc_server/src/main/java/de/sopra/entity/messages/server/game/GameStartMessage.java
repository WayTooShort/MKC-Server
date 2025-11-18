package de.sopra.entity.messages.server.game;

import de.sopra.entity.messages.server.general.MessageType;
import lombok.Data;
import lombok.NoArgsConstructor;
/**
 * Represents a message sent by the server to signal the start of the game.
 */
@NoArgsConstructor
@Data
public class GameStartMessage {
    final public MessageType messageType = MessageType.GAME_START;
}
