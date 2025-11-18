package de.sopra.entity.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Represents a territory in the game.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Territory {
    @JsonProperty(required = true) public int id;
    @JsonProperty(required = true) public TerrainType terrain;
    @JsonProperty(required = true) public boolean goldMine;
    @JsonProperty(required = true) public boolean startField;


}
