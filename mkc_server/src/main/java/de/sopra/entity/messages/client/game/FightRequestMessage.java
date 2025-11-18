package de.sopra.entity.messages.client.game;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import de.sopra.entity.messages.server.general.MessageType;
import lombok.*;

import java.util.UUID;

/**
 * Represents a message sent by a client to initiate a fight in a territory, including the territory ID and defender ID.
 */
@Data
public class FightRequestMessage {
    final public MessageType messageType = MessageType.FIGHT_REQUEST;
    @NonNull
    @JsonProperty(required = true)
    public int territoryID;
    @NonNull
    @JsonProperty(required = true)
    public UUID defenderID;

    @JsonCreator
    public FightRequestMessage(int territoryID, @NonNull UUID defenderID) {
        this.defenderID = defenderID;
        this.territoryID = territoryID;
    }

}