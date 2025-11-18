package de.sopra.util;


public enum Vars {
    PORT("4444"),
    PAUSE_TIMEOUT("3000"),
    GAME_DATA_DIR("GameData"),
    FIGHTS_WON("Won Fights"),
    FIGHTS_LOST("Lost Fights"),
    UNITS_LOST("Lost Units"),
    UNITS_RECRUITED("Recruited Units"),
    UNITS_DESERTED("Deserted Units"),
    TERRITORIES_CONQUERED("Conquered Territories"),
    GOLD_TOTAL("Total Gold"),
    WIN_CONDITION("Win Condition"),
    PLAYER_COUNT("Player Count"),
    METRIC("Player Metric"),
    MESSAGES_SENT("Sent Messages");

    public final String VALUE;

    private Vars(String value) {
        this.VALUE = value;
    }

    public static String get(String var) {
        for (Vars e : Vars.values()) {
            if (e.name().equals(var)) {
                return e.VALUE;
            }
        }
        return null;
    }
}
