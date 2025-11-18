package de.sopra.entity.gamestate;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
/**
 * Represents the state of a territory in the game, including its identifier, conqueror, presence of a gold mine, and
 * list of units present in the territory.
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TerritoryGameState {
    public int territoryID;
    public String conquered;
    public boolean goldMine;
    public ArrayList<UnitGameState> units;
}
