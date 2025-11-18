package de.sopra.entity.config;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NonNull;

/**
 * Represents the configuration of a unit in the game, including its name, recruiting cost, maintenance cost, and fighting power.
 */
@Data
public class UnitGameConfig {
    @JsonProperty(required = true) public String name;
    @JsonProperty(required = true) public int recruitingCost;
    @JsonProperty(required = true) public int maintenanceCost;
    @JsonProperty(required = true) public int fightingPower;

    @JsonCreator
    public UnitGameConfig(@NonNull String name, int recruitingCost, int maintenanceCost, int fightingPower){
        this.name = name;
        this.recruitingCost = recruitingCost;
        this.maintenanceCost = maintenanceCost;
        this.fightingPower = fightingPower;
    }
}
