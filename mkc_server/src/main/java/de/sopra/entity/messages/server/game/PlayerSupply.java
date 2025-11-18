package de.sopra.entity.messages.server.game;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
/**
 * Represents the change in suppy and is used by OptSupplyEventMessage.
 */
@NoArgsConstructor
@AllArgsConstructor
@Data
public class PlayerSupply {
    public int coinsGained;
    public boolean desertation;
}

