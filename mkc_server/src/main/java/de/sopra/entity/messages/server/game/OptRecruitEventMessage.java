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
 * Represents recruit event in the game, sent by the server at the end of the recruit phase, containing all successful recruitments.
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
public class OptRecruitEventMessage implements GameEvent {
     final public MessageType messageType = MessageType.OPT_RECRUIT_EVENT;
     public Map<UUID, ArrayList<RecruitRequest>> playerRecruit = new HashMap<>();
}
