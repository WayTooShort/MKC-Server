package de.sopra.entity.messages.server.stats;

import lombok.ToString;
/**
 * Represents different statistics tracked for a player.
 */

@ToString
public enum PlayerStat {
    FIGHTS_WON,
    FIGHTS_LOST,
    UNITS_LOST,
    UNITS_RECRUITED,
    UNITS_DESERTED,
    TERRITORIES_CONQUERED,
    GOLD_TOTAL,
    MESSAGES_SENT
}
