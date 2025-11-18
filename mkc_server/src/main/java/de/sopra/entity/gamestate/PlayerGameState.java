package de.sopra.entity.gamestate;

import com.fasterxml.jackson.annotation.JsonProperty;
import de.sopra.entity.config.Character;
import de.sopra.entity.config.UnitType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;
import java.util.UUID;
/**
 * Represents the state of a player in the game, including their identifier, name, selected character, number of coins,
 * activity status, conquered territories count, and the map of their units.
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PlayerGameState {
    public UUID playerID;
    public String name;
    public Character character;
    public int playerCoins;
    @JsonProperty("isActive")
    public boolean isActive;
    public int conqueredTerritories;
    public Map<UnitType, Integer> unitsAll;
}
