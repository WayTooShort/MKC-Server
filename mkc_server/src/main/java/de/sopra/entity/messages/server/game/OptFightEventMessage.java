package de.sopra.entity.messages.server.game;

import de.sopra.entity.config.UnitType;
import de.sopra.entity.messages.server.general.MessageType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;
import java.util.UUID;
/**
 * Represents a fight event in the game, sent by the server at the end of every battle, containing information about
 * units lost and remaining for both the attacker and defender.
 */

@AllArgsConstructor
@NoArgsConstructor
@Data
public class OptFightEventMessage implements GameEvent {
    final public MessageType messageType = MessageType.OPT_FIGHT_EVENT;
    public int territoryID;
    public UUID attackerID;
    public UUID defenderID;
    public Map<UnitType, Integer> attackerUnitsLost;
    public Map<UnitType, Integer> defenderUnitsLost;
    public Map<UnitType, Integer> attackerUnitsRemaining;
    public Map<UnitType, Integer> defenderUnitsRemaining;
}
