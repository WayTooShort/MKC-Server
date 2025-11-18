package de.sopra.entity.messages.server.game;

import de.sopra.entity.messages.server.general.MessageType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
/**
 * Represents a supply event in the game, sent by the server at the end of the supply phase, containing
 * information about player supplies.
 */

@AllArgsConstructor
@NoArgsConstructor
@Data
public class OptSupplyEventMessage implements GameEvent {
    final public MessageType messageType = MessageType.OPT_SUPPLY_EVENT;
    public Map<UUID, PlayerSupply> playerSupply = new HashMap<>();
}