package de.sopra.entity.messages.client.lobby;

import com.fasterxml.jackson.annotation.JsonProperty;
import de.sopra.entity.messages.server.general.MessageType;
import de.sopra.entity.config.Character;
import lombok.*;
/**
 * Represents a message sent by a client to notify the server of the character chosen by the player.
 */


@Data
@AllArgsConstructor
@NoArgsConstructor
public class CharacterChosenMessage {
    final public MessageType messageType = MessageType.CHARACTER_CHOSEN;
    @NonNull @JsonProperty(required = true) public Character character;



}
