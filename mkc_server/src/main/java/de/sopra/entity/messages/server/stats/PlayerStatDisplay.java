package de.sopra.entity.messages.server.stats;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;
import java.util.UUID;
/**
 * Represents a display of player statistics, including the display name and value for each player.
 */
@NoArgsConstructor
@AllArgsConstructor
@Data
public class PlayerStatDisplay {
    public String displayName;
    public Map<UUID, Integer> displayValue;
}
