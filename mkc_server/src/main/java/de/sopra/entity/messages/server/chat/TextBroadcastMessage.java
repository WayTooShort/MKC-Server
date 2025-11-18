package de.sopra.entity.messages.server.chat;

import de.sopra.entity.messages.server.general.MessageType;
import lombok.*;
/**
 * Represents a broadcast message sent by the server to all clients in the chat, including the sender's name and the message content.
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
public class TextBroadcastMessage {
    final public MessageType messageType = MessageType.TEXT_BROADCAST;
    @NonNull public String name;
    @NonNull public String message;
}
