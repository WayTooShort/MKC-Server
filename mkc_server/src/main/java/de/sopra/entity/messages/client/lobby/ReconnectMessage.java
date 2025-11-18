package de.sopra.entity.messages.client.lobby;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import de.sopra.entity.messages.server.general.MessageType;
import lombok.*;

import java.util.UUID;

/**
 * Represents a message sent by a client to request reconnection to a game lobby, including the lobby ID, player ID, and reconnect token.
 */
@Data
public class ReconnectMessage {
    final public MessageType messageType = MessageType.RECONNECT;
    @NonNull @JsonProperty(required = true) public UUID lobbyID;
    @NonNull @JsonProperty(required = true) public UUID playerID;
    @NonNull @JsonProperty(required = true) public UUID reconnectToken;

    @JsonCreator
    public ReconnectMessage(@NonNull UUID lobbyID, @NonNull UUID playerID, @NonNull UUID reconnectToken){
        this.lobbyID = lobbyID;
        this.playerID = playerID;
        this.reconnectToken = reconnectToken;
    }
}
