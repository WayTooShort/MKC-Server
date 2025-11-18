package de.sopra.entity.messages.server.lobby;

import de.sopra.entity.messages.server.general.MessageType;
import de.sopra.entity.messages.server.general.ServerMessage;
import de.sopra.entity.config.Character;
import de.sopra.entity.config.Player;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
/**
 * Represents a message sent by the server to provide information about a lobby, including the list of spectators, players, and available characters.
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
public class LobbyInfoMessage implements ServerMessage {
    final public MessageType messageType = MessageType.LOBBY_INFO;
    public List<String> spectators;
    public List<Player> players;
    public List<Character> availableCharacters;
}
