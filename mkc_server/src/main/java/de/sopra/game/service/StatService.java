package de.sopra.game.service;

import de.sopra.entity.config.WinCondition;
import de.sopra.entity.gamestate.GameState;
import de.sopra.entity.gamestate.PlayerGameState;
import de.sopra.entity.messages.server.stats.GlobalStatDisplay;
import de.sopra.entity.messages.server.stats.PlayerStat;
import de.sopra.entity.messages.server.stats.PlayerStatDisplay;
import de.sopra.util.Vars;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.UUID;
/**
 * Manages and aggregates statistics for players and game-wide metrics within the system.
 */
public class StatService {
    private final HashMap<PlayerStat, HashMap<UUID, Integer>> stats;

    /**
     * Constructs a new StatService with an empty statistics map.
     */
    public StatService() {
        stats = new HashMap<>();
    }

    /**
     * Notifies the system of a change in a player's statistic by updating the corresponding statistic map.
     *
     * This method increments the specified player's statistic by the provided amount and updates the
     * statistic map accordingly. It ensures thread safety by synchronizing on the method itself.
     *
     * @param playerID   the UUID of the player whose statistic is being updated
     * @param playerStat the type of player statistic being updated
     * @param amount     the amount by which the player's statistic is incremented
     */
    public synchronized void notify(UUID playerID, PlayerStat playerStat, int amount) {
        HashMap<UUID, Integer> map = getStat(playerStat);
        int old = getValue(map, playerID);

        map.put(playerID, old+amount);
        stats.put(playerStat, map);
    }


    /**
     * Retrieves a summary of player statistics in the form of a list of PlayerStatDisplay objects.
     *
     * This method iterates through each PlayerStat enum value, retrieves the corresponding statistic
     * value from the environment variables, and creates a PlayerStatDisplay object with the statistic
     * name and value. The generated list provides a summary of player statistics.
     *
     * @return an ArrayList of PlayerStatDisplay objects representing the summary of player statistics
     */
    public ArrayList<PlayerStatDisplay> getPlayerStatsSummary(GameState gameState) {
        HashMap<UUID, Integer> playerMetrics = getPlayerMetrics(gameState);
        ArrayList<PlayerStatDisplay> stats = new ArrayList<>();
        stats.add(new PlayerStatDisplay(Vars.METRIC.VALUE, playerMetrics));
        for(PlayerStat playerStat : PlayerStat.values()) {
            stats.add(new PlayerStatDisplay(Vars.get(playerStat.name()), getStat(playerStat)));
        }
        return stats;
    }

    /**
     * Calculates and returns player metrics based on the provided game state.
     *
     * @param gameState the current state of the game containing player information
     * @return a HashMap containing player IDs mapped to their respective metrics
     */
    private HashMap<UUID, Integer> getPlayerMetrics(GameState gameState) {
        HashMap<UUID, Integer> playerMetrics = new HashMap<>();
        for(PlayerGameState playerGameState : gameState.players) {
            playerMetrics.put(playerGameState.playerID, calculateMetricForPlayer(gameState, playerGameState));
        }
        return playerMetrics;
    }

    /**
     * Calculates the metric for a player based on their territories, gold mines, army strength, and coins.
     *
     * @param gameState the current state of the game containing territory and player information
     * @param playerGameState the state of the player within the game
     * @return the calculated metric value for the player
     */
    private int calculateMetricForPlayer(GameState gameState, PlayerGameState playerGameState) {

        if(!playerGameState.isActive) {
            return 0;
        }

        int territoriesGoldmine = (int) gameState.territories.stream()
                .filter(t -> t.conquered.equals(playerGameState.playerID.toString()) && t.goldMine)
                .count();
        int territories = (int) gameState.territories.stream()
                .filter(t -> t.conquered.equals(playerGameState.playerID.toString()) && !t.goldMine)
                .count();

        int armyStrength = playerGameState.unitsAll.values().stream().reduce(0, Integer::sum);
        int playerCoins = playerGameState.playerCoins;

        return territories * 1000 + territoriesGoldmine * 10000 + armyStrength * 100 + playerCoins * 75;
    }

    /**
     * Retrieves a summary of global statistics in the form of a list of GlobalStatDisplay objects.
     *
     * This method iterates through each PlayerStat enum value, retrieves the corresponding total
     * statistic value by summing up the statistics of all players, and creates a GlobalStatDisplay
     * object with the statistic name and total value. The generated list provides a summary of global
     * statistics.
     *
     * @return an ArrayList of GlobalStatDisplay objects representing the summary of global statistics
     */
    public ArrayList<GlobalStatDisplay> getGlobalStatsSummary(WinCondition winCondition, int playerCount) {

        ArrayList<GlobalStatDisplay> stats = new ArrayList<>();
        GlobalStatDisplay winConditionStat = new GlobalStatDisplay(Vars.WIN_CONDITION.VALUE, winCondition.name());
        GlobalStatDisplay playerCountStat = new GlobalStatDisplay(Vars.PLAYER_COUNT.VALUE, Integer.toString(playerCount));

        stats.add(winConditionStat);
        stats.add(playerCountStat);

        for(PlayerStat playerStat : PlayerStat.values()) {
            stats.add(new GlobalStatDisplay(Vars.get(playerStat.name()), Integer.toString(getSum(playerStat))));
        }
        return stats;
    }

    /**
     * Retrieves the statistic map associated with the specified player statistic.
     * If the statistic map exists in the internal stats map, it is returned. Otherwise,
     * an empty HashMap is returned.
     *
     * @param playerStat the player statistic for which the statistic map is retrieved
     * @return the statistic
    */
    private HashMap<UUID, Integer> getStat(PlayerStat playerStat) {
        if(stats.containsKey(playerStat)) {
            return stats.get(playerStat);
        }

        return new HashMap<>();
    }

    /**
     * Calculates the total sum of the specified player statistic across all players.
     * If the statistic map exists in the internal stats map, it calculates the sum
     * of all values in the map. Otherwise, it returns 0.
     *
     * @param playerStat the player statistic for which the total sum is calculated
     * @return the total sum of the specified player statistic across all players
     */
    private int getSum(PlayerStat playerStat) {
        if(stats.containsKey(playerStat)) {
            HashMap<UUID, Integer> map =  stats.get(playerStat);
            return map.values().stream().reduce(0, Integer::sum);
        }
        return 0;
    }

    /**
     * Retrieves the value associated with the specified player ID from the given map.
     * If the player ID exists in the map, its associated value is returned. Otherwise,
     * it returns 0.
     *
     * @param map       the map containing player IDs and their associated values
     * @param playerID  the UUID of the player whose value is to be retrieved
     * @return the value associated with the specified player ID, or 0 if the player ID is not found
     */
    private int getValue(HashMap<UUID, Integer> map, UUID playerID) {
        if(map.containsKey(playerID)) {
            return map.get(playerID);
        }

        return 0;
    }
}
