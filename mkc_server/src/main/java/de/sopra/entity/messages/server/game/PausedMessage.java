package de.sopra.entity.messages.server.game;

import de.sopra.entity.messages.server.general.MessageType;
import de.sopra.entity.messages.server.general.ServerMessage;
import lombok.*;

import java.util.UUID;
/**
 * Represents a message sent by the server to notify clients that the game has been paused or resumed, including the player's UUID and the pause status.
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
public class PausedMessage implements ServerMessage {
    final public MessageType messageType = MessageType.PAUSED;
    @NonNull public UUID playerID;
    @NonNull public boolean paused;
}
