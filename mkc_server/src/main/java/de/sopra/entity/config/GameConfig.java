package de.sopra.entity.config;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import java.util.Map;

/**
 * Represents the configuration of a game, including various parameters.
 */
@Data
@NoArgsConstructor
public class GameConfig {
    @JsonProperty(required = true) public int maxRounds;
    @JsonProperty(required = true) public int captureThreshold;
    @JsonProperty(required = true) public int captureThresholdGoldMine;
    @JsonProperty(required = true) public int coinsPerTerritory;
    @JsonProperty(required = true) public int coinsPerTerritoryGoldMine;
    @JsonProperty(required = true) public UnitGameConfig[] units;
    @JsonProperty(required = true) public int maxUnitThreshold;
    @JsonProperty(required = true) public int maxUnitThresholdGoldMine;
    @JsonProperty(required = true) public Map<UnitType, Integer> startUnits;
    @JsonProperty(required = true) public Map<TerrainType, Map<UnitType, Float>> territoryModifier;
    @JsonProperty(required = true) public float defenderModifier;
    @JsonProperty(required = true) public float winnerModifier;
    @JsonProperty(required = true) public float loserModifier;
    @JsonProperty(required = true) public Map<TerrainType, Float> territoryDangerModifier;
    @JsonProperty(required = true) public Map<UnitType, Float> desertionModifier;
    @JsonProperty(required = true) public Map<Phase, Integer> roundTimeout;
    @JsonProperty(required = true) public int maxErrorStrikes;
    @JsonProperty(required = true) public int chatTimeout;

    @JsonCreator
    public GameConfig(int maxRounds, int captureThreshold, int captureThresholdGoldMine, int coinsPerTerritory, int coinsPerTerritoryGoldMine,
                      @NonNull UnitGameConfig[] units, int maxUnitThreshold, int maxUnitThresholdGoldmine, @NonNull Map<UnitType, Integer> startUnits,
                      @NonNull Map<TerrainType, Map<UnitType, Float>> territoryModifier, float defenderModifier, float winnerModifier, float loserModifier,
                      @NonNull Map<TerrainType, Float> territoryDangerModifier, @NonNull Map<UnitType, Float> desertionModifier, @NonNull Map<Phase, Integer> roundTimeout,
                      int maxErrorStrikes, int chatTimeout){
        this.maxRounds = maxRounds;
        this.captureThreshold = captureThreshold;
        this.captureThresholdGoldMine = captureThresholdGoldMine;
        this.coinsPerTerritory = coinsPerTerritory;
        this.coinsPerTerritoryGoldMine = coinsPerTerritoryGoldMine;
        this.units = units;
        this.maxUnitThreshold = maxUnitThreshold;
        this.maxUnitThresholdGoldMine = maxUnitThresholdGoldmine;
        this.startUnits = startUnits;
        this.territoryModifier = territoryModifier;
        this.defenderModifier = defenderModifier;
        this.winnerModifier = winnerModifier;
        this.loserModifier = loserModifier;
        this.territoryDangerModifier = territoryDangerModifier;
        this.desertionModifier = desertionModifier;
        this.roundTimeout = roundTimeout;
        this.maxErrorStrikes = maxErrorStrikes;
        this.chatTimeout = chatTimeout;
    }
}
