package de.sopra.entity.config;

import de.sopra.entity.config.BoardConfig;
import de.sopra.entity.config.GameConfig;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;
/**
 * Represents a lobby in the game, including its unique identifier, number of players, maximum players allowed,
 * game running status, and associated board and game configurations.
 */

@AllArgsConstructor
@NoArgsConstructor
@Data
public class Lobby {
    public UUID lobbyID;
    public int players;
    public int maxPlayers;
    public boolean gameRunning;
    public BoardConfig boardConfig;
    public GameConfig gameConfig;
}
