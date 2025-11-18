package de.sopra.entity.messages.server.general;

import lombok.ToString;
/**
 * Represents the types of messages that can be sent between the server and clients.
 */
@ToString
public enum MessageType {
    TEXT_MESSAGE,
    TEXT_BROADCAST,
    ERROR,
    INVALID_MESSAGE,
    LOBBY_INFO,
    HELLO_SERVER,
    HELLO_CLIENT,
    CONNECT_GAME,
    CONNECTED,
    GAME_START,
    GAME_END,
    RECONNECT,
    GAMESTATE,
    CHARACTER_CHOSEN,
    PAUSE_REQUEST,
    PAUSED,
    OPT_SUPPLY_EVENT,
    RECRUIT_REQUEST,
    END_REQUEST,
    OPT_RECRUIT_EVENT,
    MOVEMENT_REQUEST,
    OPT_MOVEMENT_EVENT,
    FIGHT_REQUEST,
    OPT_FIGHT_EVENT,
    OPT_COMPLETION;
}
