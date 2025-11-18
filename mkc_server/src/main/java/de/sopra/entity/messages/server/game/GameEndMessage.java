package de.sopra.entity.messages.server.game;

import de.sopra.entity.messages.server.stats.GlobalStatDisplay;
import de.sopra.entity.messages.server.stats.PlayerStatDisplay;
import de.sopra.entity.messages.server.general.MessageType;
import de.sopra.entity.messages.server.general.ServerMessage;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.UUID;
/**
 * Represents a message sent by the server to signal the end of the game, including the winner's UUID and
 * displays of global and player statistics.
 */

@AllArgsConstructor
@NoArgsConstructor
@Data
public class GameEndMessage implements ServerMessage {

    final public MessageType messageType = MessageType.GAME_END;
    public UUID winner;
    public ArrayList<GlobalStatDisplay> globalStats;
    public ArrayList<PlayerStatDisplay> playerStats;
}
