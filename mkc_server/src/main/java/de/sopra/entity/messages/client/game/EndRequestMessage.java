package de.sopra.entity.messages.client.game;

import com.fasterxml.jackson.annotation.JsonProperty;
import de.sopra.entity.config.Phase;
import de.sopra.entity.messages.server.general.MessageType;
import lombok.*;

/**
 * Represents a message sent by a client to request the end of a player's turn during the recruitment, movement, or fight phase.
 * This message is solely used to end the player's turn.
 */


@Data
@NoArgsConstructor
@AllArgsConstructor
public class EndRequestMessage {
    final public MessageType messageType = MessageType.END_REQUEST;
    @JsonProperty(required = true) public Phase phase;
}