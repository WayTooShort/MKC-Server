package de.sopra.entity.messages.client.lobby;

import de.sopra.entity.messages.server.general.MessageType;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Represents a greeting message sent by a client to the server upon connection.
 */
@NoArgsConstructor
@Data
public class HelloServerMessage {
    public final MessageType messageType = MessageType.HELLO_SERVER;
}
