package de.sopra.util;

public enum Errors {
    NAME_TAKEN("Name already taken"),
    GAME_RUNNING("Game already running."),
    GAME_NOT_EXIST("Game doesn't exist."),
    CHAT_TIMEOUT("Sent too many messages."),
    CONNECTION_NOT_EXIST("Connection doesn't exist."),
    CHARACTER_TAKEN("Character already taken."),
    GAME_PAUSED("Game is paused."),
    PHASE_ENDED("Phase has already finished."),
    MAX_PLAYERS_REACHED("Max Player Count reached."),
    PHASE_ALREADY_SKIPPED("Phase already skipped by you."),
    SKIP_WRONG_PHASE("Skipping wrong phase."),
    ACTION_INVALID("Action not allowed.");

    public final String MESSAGE;

    private Errors(String message) {
        this.MESSAGE = message;
    }
}
