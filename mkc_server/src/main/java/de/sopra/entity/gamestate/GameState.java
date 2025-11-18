package de.sopra.entity.gamestate;

import com.fasterxml.jackson.annotation.JsonProperty;
import de.sopra.entity.config.Phase;
import de.sopra.entity.messages.server.general.MessageType;
import de.sopra.entity.messages.server.general.ServerMessage;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.UUID;

/**
 * Represents the state of the game, including the current round number, the next game phase, the lobby identifier,
 * the list of player states, and the list of territory states.
 */

@AllArgsConstructor
@NoArgsConstructor
@Data
public class GameState implements ServerMessage {

    final public MessageType messageType = MessageType.GAMESTATE;
    public int currentRound;
    public Phase nextPhase;
    public UUID lobbyID;
    @JsonProperty("isPaused")
    public boolean isPaused;
    public ArrayList<PlayerGameState> players;
    public ArrayList<TerritoryGameState> territories;
}
