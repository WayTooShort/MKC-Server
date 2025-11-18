package de.sopra.entity.messages.server.general;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
/**
 * Represents an error message sent by the server to notify clients about an error, including the reason for the error.
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
public class ErrorMessage implements ServerMessage {
    final public MessageType messageType = MessageType.ERROR;
    public String reason;
}
