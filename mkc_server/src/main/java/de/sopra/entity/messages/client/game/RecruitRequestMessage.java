package de.sopra.entity.messages.client.game;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import de.sopra.entity.config.UnitType;
import de.sopra.entity.messages.server.general.MessageType;
import lombok.*;

import java.util.Map;

/**
 * Represents a message sent by a client to request the recruitment of units in a territory, including the territory ID and the map of units to be recruited.
 */
@NoArgsConstructor
@Data
public class RecruitRequestMessage {
     final public MessageType messageType = MessageType.RECRUIT_REQUEST;
     @NonNull @JsonProperty(required = true) public int territoryID;
     @NonNull @JsonProperty(required = true) public Map<UnitType, Integer> units;

     @JsonCreator
     public RecruitRequestMessage(int territoryID, @NonNull Map<UnitType, Integer> units){
          this.territoryID = territoryID;
          this.units = units;
     }


}