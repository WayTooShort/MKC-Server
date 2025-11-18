package de.sopra.entity.config;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

/**
 * Represents the configuration of a game board, including its name, territories, connections between territories,
 * starting coins, and minimum number of players.
 */
@Data
@NoArgsConstructor
public class BoardConfig {
    @JsonProperty(required = true) public String name;
    @JsonProperty(required = true) public Territory[] territories;
    @JsonProperty(required = true) public int[][] territoryConnections;
    @JsonProperty(required = true) public int startCoins;
    @JsonProperty(required = true) public int minPlayers;

    @JsonCreator
    public BoardConfig(@NonNull String name, @NonNull Territory[] territories, @NonNull int[][] territoryConnections, int startCoins, int minPlayers){
        this.name = name;
        this.territories = territories;
        this.territoryConnections = territoryConnections;
        this.startCoins = startCoins;
        this.minPlayers = minPlayers;
    }
}
