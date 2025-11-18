package de.sopra.entity.messages.client.game;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import de.sopra.entity.config.UnitType;
import de.sopra.entity.messages.server.general.MessageType;
import lombok.*;

import java.util.Map;

/**
 * Represents a message sent by a client to request the movement of units from one territory to another, including
 * the IDs of the source and destination territories, and the map of units to be moved.
 */

@Data
public class MovementRequestMessage {
    final public MessageType messageType = MessageType.MOVEMENT_REQUEST;
    @NonNull @JsonProperty(required = true) public int fromID;
    @NonNull @JsonProperty(required = true) public int toID;
    @NonNull @JsonProperty(required = true) public Map<UnitType, Integer> units;

    @JsonCreator
    public MovementRequestMessage(int fromID, int toID, @NonNull Map<UnitType, Integer> units) {
        this.fromID = fromID;
        this.toID = toID;
        this.units = units;
    }




//    private MovementRequestMessage() {}
}