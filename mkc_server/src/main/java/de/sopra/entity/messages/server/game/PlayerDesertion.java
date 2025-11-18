package de.sopra.entity.messages.server.game;


import de.sopra.entity.config.UnitType;
import lombok.Data;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Map;
/**
 * Represents the desertions and is used by OptCompletionMessage.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class PlayerDesertion {
    public Map<UnitType, Integer> playerDesertion;


}
