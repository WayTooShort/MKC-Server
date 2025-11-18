package de.sopra.entity.messages.server.game;

import de.sopra.entity.config.UnitType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;

import java.util.Map;
/**
 * Represents the successful movements and is used by OptMovementEventMessage.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class MovementRequest {
    @NonNull public int toID;
    @NonNull public int fromID;
    @NonNull public Map<UnitType, Integer> units;
}
