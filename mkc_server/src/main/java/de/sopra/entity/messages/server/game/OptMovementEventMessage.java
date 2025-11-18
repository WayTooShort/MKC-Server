package de.sopra.entity.messages.server.game;

import de.sopra.entity.messages.server.general.MessageType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
/**
 * Represents movement event in the game, sent by the server at the end of the movement phase, containing all successful movements.
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
public class OptMovementEventMessage implements GameEvent {
    final public MessageType messageType = MessageType.OPT_MOVEMENT_EVENT;
    public Map<UUID, ArrayList<MovementRequest>> playerMovement = new HashMap<>();
}
