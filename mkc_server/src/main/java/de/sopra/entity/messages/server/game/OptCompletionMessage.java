package de.sopra.entity.messages.server.game;

import de.sopra.entity.messages.server.general.MessageType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.ArrayList;
import java.util.Map;
import java.util.UUID;
/**
 * Represents a completion message in the game, sent by the server at the end of the completion phase, containing
 * information about territories conquered by players and desertions.
 */

@AllArgsConstructor
@NoArgsConstructor
@Data
@ToString
public class OptCompletionMessage implements GameEvent {
    final public MessageType messageType = MessageType.OPT_COMPLETION;
    public Map<UUID, ArrayList<Integer>> playerConquers;
    public Map<Integer, Map<UUID, PlayerDesertion>> playerDesertion;
}
