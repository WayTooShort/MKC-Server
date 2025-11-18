package de.sopra.entity.messages.server.lobby;

import de.sopra.entity.config.Lobby;
import de.sopra.entity.messages.server.general.MessageType;
import de.sopra.entity.messages.server.general.ServerMessage;
import lombok.*;

import java.util.List;
/**
 * Represents a message sent by the server to greet a client upon connection, including a list of available lobbies.
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
public class HelloClientMessage implements ServerMessage {
    final public MessageType messageType = MessageType.HELLO_CLIENT;
    public List<Lobby> lobbies;
}
