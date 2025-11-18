package de.sopra.entity.messages.server.general;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
/**
 * Represents a message sent by the server to notify clients about an invalid message received, including the invalid message content.
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
public class InvalidMessage implements ServerMessage {
    final public MessageType messageType = MessageType.INVALID_MESSAGE;
    public String invalidMessage;
}
