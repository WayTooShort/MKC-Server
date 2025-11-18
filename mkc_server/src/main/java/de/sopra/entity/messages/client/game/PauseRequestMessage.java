package de.sopra.entity.messages.client.game;

import com.fasterxml.jackson.annotation.JsonProperty;
import de.sopra.entity.messages.server.general.MessageType;
import lombok.*;

/**
 * Represents a message sent by a client to request pausing or resuming the game, including a flag indicating whether to pause or resume.
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
public class PauseRequestMessage {
    final public MessageType messageType = MessageType.PAUSE_REQUEST;
    @NonNull @JsonProperty(required = true) public boolean pause;
}
