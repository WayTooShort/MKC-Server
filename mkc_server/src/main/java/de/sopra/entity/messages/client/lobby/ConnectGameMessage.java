package de.sopra.entity.messages.client.lobby;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import de.sopra.entity.messages.server.general.MessageType;
import de.sopra.entity.config.Role;
import lombok.*;

import java.util.UUID;
/**
 * Represents a message sent by a client to connect to a game lobby, including the player's name, role, and the lobby ID.
 */
@Data
@NoArgsConstructor
public class ConnectGameMessage {
    final public MessageType messageType = MessageType.CONNECT_GAME;
    @NonNull @JsonProperty(required = true) public String name;
    @NonNull @JsonProperty(required = true) public Role role;
    @NonNull @JsonProperty(required = true) public UUID lobbyID;

    @JsonCreator
    public ConnectGameMessage(@NonNull String name,  Role role, @NonNull UUID lobbyID){
        this.name = name;
        this.role = role;
        this.lobbyID = lobbyID;
    }
}
