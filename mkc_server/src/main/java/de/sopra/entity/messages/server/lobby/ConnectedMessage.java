package de.sopra.entity.messages.server.lobby;

import de.sopra.entity.messages.server.general.MessageType;
import de.sopra.entity.messages.server.general.ServerMessage;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;
/**
 * Represents a message sent by the server to notify clients that they are successfully connected to the server, including the reconnect token and player ID.
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
public class ConnectedMessage implements ServerMessage {
    final public MessageType messageType = MessageType.CONNECTED;
    public UUID reconnectToken;
    public UUID playerID;
}
