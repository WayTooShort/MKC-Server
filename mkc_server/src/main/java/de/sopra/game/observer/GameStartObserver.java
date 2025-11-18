package de.sopra.game.observer;

import de.sopra.entity.gamestate.GameState;

public interface GameStartObserver {
    GameState initialGameState();
}
