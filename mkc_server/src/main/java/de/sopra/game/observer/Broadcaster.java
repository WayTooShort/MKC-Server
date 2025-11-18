package de.sopra.game.observer;

import de.sopra.entity.messages.server.general.ServerMessage;

public interface Broadcaster {
    void broadcast(ServerMessage serverMessage);
}
