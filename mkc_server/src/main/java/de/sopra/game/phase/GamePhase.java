package de.sopra.game.phase;

import de.sopra.entity.config.Phase;
import de.sopra.entity.connection.GameConnection;
import de.sopra.entity.messages.server.general.MessageType;
import de.sopra.entity.messages.server.general.ServerMessage;
/**
 * Represents a phase of the game and defines the behavior for handling messages and transitioning to the next phase.
 *
 */

public interface GamePhase {

    MessageType allowedMessageType = null;

    GamePhase nextPhase();
    Phase getPhase();
    Phase getNextPhase();
    boolean allowedMessage(MessageType messageType);
    long getTimeout();
    ServerMessage onMessage(String jsonMessage, MessageType messageType, GameConnection gameConnection);
    void resolve();
}
