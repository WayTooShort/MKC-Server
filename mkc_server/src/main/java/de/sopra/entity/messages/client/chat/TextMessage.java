package de.sopra.entity.messages.client.chat;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import de.sopra.entity.messages.server.general.MessageType;
import lombok.*;

/**
 * Represents a text message sent by a client in the chat, including the message content.
 */
@Data
public class TextMessage {
    final public MessageType messageType = MessageType.TEXT_MESSAGE;
    @NonNull @JsonProperty(required = true) public String message;

    @JsonCreator
    public TextMessage(@NonNull String message){
        this.message = message;
    }
}
