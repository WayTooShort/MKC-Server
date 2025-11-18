package de.sopra.game.repository;

import de.sopra.entity.gamestate.GameState;
import de.sopra.entity.config.Lobby;
import de.sopra.entity.gamestate.Winner;
import de.sopra.entity.messages.server.game.OptSupplyEventMessage;


/** this class stores all the data needed for a Game
 */
public class GameData {
    public final Lobby lobby;
    public GameState gameState;
    public OptSupplyEventMessage optSupplyEventMessage;
    public Winner winner;

    public GameData(Lobby lobby) {
        super();
        this.lobby = lobby;
    }
}
