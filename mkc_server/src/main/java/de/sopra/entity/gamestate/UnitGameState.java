package de.sopra.entity.gamestate;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;
/**
 * Represents the state of units in a territory, including the player identifier and the count of each type of unit present.
 */
@NoArgsConstructor
@AllArgsConstructor
@Data
public class UnitGameState {
    public UUID playerID;
    @JsonProperty("TOASTS")
    public int toasts;
    @JsonProperty("DUMBAS")
    public int dumbas;
    @JsonProperty("KOOBRAS")
    public int koobras;
}
