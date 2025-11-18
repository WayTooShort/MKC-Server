package de.sopra.entity.messages.server.game;

import de.sopra.entity.config.UnitType;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Map;
/**
 * Represents the successful recruitments and is used by OptRecruitEventMessage.
 */
@NoArgsConstructor
@AllArgsConstructor
@ToString

public class RecruitRequest {
    public int territoryID;
    public Map<UnitType, Integer> units;
}
