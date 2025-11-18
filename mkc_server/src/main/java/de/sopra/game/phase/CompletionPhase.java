package de.sopra.game.phase;

import de.sopra.entity.config.*;
import de.sopra.entity.connection.GameConnection;
import de.sopra.entity.gamestate.*;
import de.sopra.entity.messages.server.game.OptCompletionMessage;
import de.sopra.entity.messages.server.game.OptSupplyEventMessage;
import de.sopra.entity.messages.server.game.PlayerDesertion;
import de.sopra.entity.messages.server.general.ErrorMessage;
import de.sopra.entity.messages.server.general.InvalidMessage;
import de.sopra.entity.messages.server.stats.PlayerStat;
import de.sopra.game.repository.GameRepository;
import de.sopra.entity.messages.server.general.MessageType;
import de.sopra.entity.messages.server.general.ServerMessage;
import de.sopra.game.observer.Broadcaster;
import de.sopra.game.service.StatService;
import de.sopra.util.Errors;
import lombok.Getter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


import java.util.*;
/**
 * Represents the completion phase of the game, where players' actions are resolved and territories are updated.
 *
 */

public class CompletionPhase implements GamePhase{

    final static Logger logger = LoggerFactory.getLogger(CompletionPhase.class);
    final MessageType allowedMessageType = null;
    private final GameRepository gameRepository;
    private final Broadcaster broadcaster;
    private final StatService statService;
    GameState gameState;
    BoardConfig boardConfig;
    GameConfig gameConfig;
    @Getter
    OptCompletionMessage optCompletionMessage;

    public CompletionPhase(GameRepository gameRepository, Broadcaster broadcaster, StatService statService) {
        this.gameRepository = gameRepository;
        this.broadcaster = broadcaster;

        gameState = gameRepository.getGameState();
        this.statService = statService;
        gameState.nextPhase = getNextPhase();
        boardConfig = gameRepository.getBoardConfig();
        gameConfig = gameRepository.getGameConfig();
        this.optCompletionMessage = new OptCompletionMessage(new HashMap<>(), new HashMap<>());
    }

    @Override
    public GamePhase nextPhase() {
        return new SupplyPhase(gameRepository, broadcaster, statService);
    }

    @Override
    public Phase getPhase() {
        return Phase.COMPLETION;
    }

    @Override
    public Phase getNextPhase() { return Phase.SUPPLY; }

    @Override
    public boolean allowedMessage(MessageType messageType) {
        return false;
    }

    @Override
    public long getTimeout() {
        return 1L;
    }

    @Override
    public ServerMessage onMessage(String jsonMessage, MessageType messageType, GameConnection gameConnection) {
        if(messageType == MessageType.FIGHT_REQUEST) {
            return new ErrorMessage(Errors.PHASE_ENDED.MESSAGE);
        }

        return new InvalidMessage(jsonMessage);
    }

    @Override
    public void resolve() {
//        setPlayersInactive(); //Standard says this should be here. I don't think that.
        handleDesertionOfUnits();
        updateConqueredTerritories();
        setPlayersInactive();

        broadcaster.broadcast(optCompletionMessage);

        Winner winner = getWinner();
        if (winner != null){
            gameRepository.saveWinner(winner);
            gameState.nextPhase = Phase.COMPLETION;
        }

        gameState.currentRound++;
        gameRepository.saveGameState(gameState);
    }


    /**
     * Sets players to inactive if they have no units left and have not conquered any territories.
     */
    public void setPlayersInactive(){

        for (PlayerGameState playerGameState: gameState.players){
            if (!hasUnits(playerGameState) && !hasConqueredTerritories(playerGameState.playerID)){
                playerGameState.isActive = false;
            }
        }

    }

    /**
     * Checks if the player has any units left.
     *
     * @param player The player whose units are being checked.
     * @return true if the player has units left, false otherwise.
     */
    public boolean hasUnits(PlayerGameState player){

        int sum = getAmountOfUnits(player);
        return sum != 0;

    }

    /**
     * Checks if the specified player has conquered any territories.
     *
     * This method evaluates whether the player identified by the provided UUID has any territories marked as conquered under their ID in the game state.
     * It counts all territories that are flagged as conquered by this player and returns true if the count is non-zero,
     * indicating that the player has at least one conquered territory.
     *
     * @param playerId The unique identifier of the player to check for conquered territories.
     * @return boolean True if the player has conquered one or more territories, false otherwise.
     */
    public boolean hasConqueredTerritories(UUID playerId){

        int territories = (int) gameState.territories.stream()
                .filter(territoryGameState -> territoryGameState.conquered.equals(playerId.toString()))
                .count();

        return territories > 0;

    }

    /**
     * Updates the conquered territories data for all territories in the game.
     *
     * This method iterates through each territory, checking and updating the conqueror if changed.
     * It updates the territory's conqueror record, increments the conqueror's count of conquered territories, and logs
     * the conquest in both the statistics service and an optional message. This ensures that territory ownership is current and accurate.
     */
    public void updateConqueredTerritories(){

        for (TerritoryGameState territoryGameState: gameState.territories){

            UUID conqueror = getConqueror(territoryGameState.territoryID);

            if(conqueror == null || territoryGameState.conquered.equals(conqueror.toString())) {
                continue;
            }

            //remove old conqueror
            try {
                PlayerGameState loserGameState = getPlayer(UUID.fromString(territoryGameState.conquered));
                if(loserGameState == null) {
                    logger.debug("Player with ID [{}] not found", UUID.fromString(territoryGameState.conquered));
                } else {
                    loserGameState.conqueredTerritories--;
                }
            } catch (IllegalArgumentException ignored) {}


            // add new conqueror
            PlayerGameState conquerorGameState = getPlayer(conqueror);
            if(conquerorGameState == null) {
                logger.debug("Player with ID [{}] not found", UUID.fromString(territoryGameState.conquered));
            } else {
                territoryGameState.conquered = conqueror.toString();
                conquerorGameState.conqueredTerritories++;
            }

            //adds to statistics
            statService.notify(conqueror, PlayerStat.TERRITORIES_CONQUERED, 1);

            //adds to Opt Message
            if (!optCompletionMessage.playerConquers.containsKey(conqueror)){
                optCompletionMessage.playerConquers.put(conqueror, new ArrayList<>());
            }

            optCompletionMessage.playerConquers.get(conqueror).add(territoryGameState.territoryID);
        }
    }

    /**
     * Identifies the conqueror of a given territory based on unit count.
     *
     * This method determines which player, if any, has the majority control of a specified territory by counting the units each player has deployed there.
     * It checks if only one player has the highest count of units, and then further verifies if the unit count meets the capture thresholds defined for different types of territories (e.g., gold mines).
     * If these conditions are met, the player's UUID is returned as the conqueror.
     *
     * @param territory The territory ID to check for conquest.
     * @return UUID The UUID of the conquering player, or null if the territory is contested or the unit count is insufficient for conquest.
     */
    public UUID getConqueror(int territory) {
        TerritoryGameState territoryGameState = getTerritoryGameState(territory);

        // gets maximum of units from all players in territory
        int maximum = territoryGameState.units.stream().mapToInt(unit -> unit.toasts + unit.dumbas + unit.koobras)
                .max().orElse(0);

        if (maximum==0){
            return null;
        }

        // gets all players with the maximum amount of units in that territory
        List<UnitGameState> players = territoryGameState.units.stream()
                .filter(unitGameState -> unitGameState.toasts +unitGameState.dumbas +unitGameState.koobras == maximum)
                .toList();
        // if two players have the same amount of units, the territory remains as before
        if (players.size() > 1){
            return null;
        }
        //UUID of player with max units
        UUID playerId = players.get(0).playerID;
        //Check conquer conditions depending on territory
        if (territoryGameState.goldMine){
            if (maximum >= gameConfig.captureThresholdGoldMine){
                return playerId;
            }
        } else {
            if (maximum >= gameConfig.captureThreshold){
                return  playerId;
            }
        }
        return null;
    }

    /**
     * Processes the desertion of units for all players with deserting units.
     *
     * This method first identifies players who have units deserting according to the supply event message.
     * For each player identified, it calculates the number of deserting units for each unit type (TOASTS, DUMBAS, KOOBRAS) and removes these units from the player's forces.
     */
    public void handleDesertionOfUnits(){
        OptSupplyEventMessage optSupplyEventMessage = gameRepository.getOptSupplyEventMessage();

        //find all Players with deserting units
        List<UUID> players = optSupplyEventMessage.playerSupply.entrySet().stream()
                .filter(entry -> entry.getValue().desertation)
                .map(Map.Entry::getKey)
                .toList();

        for (UUID playerId: players){
            int toasts = calculateDesertingUnits(UnitType.TOASTS, playerId);
            removeDesertingUnits(playerId, toasts, UnitType.TOASTS);
            int dumbas = calculateDesertingUnits(UnitType.DUMBAS, playerId);
            removeDesertingUnits(playerId, dumbas, UnitType.DUMBAS);
            int koobras = calculateDesertingUnits(UnitType.KOOBRAS, playerId);
            removeDesertingUnits(playerId, koobras, UnitType.KOOBRAS);
        }
    }

    /**
     * Removes a specified number of deserting units of a particular type for a given player.
     *
     * For each unit to be removed, it randomly selects one of the player's territories that has at least one unit of the specified type,
     * deducts one unit from that territory, and updates both the game state and statistical records. Each desertion is also recorded in an optional completion message.
     *
     * @param playerId The UUID of the player whose units are deserting.
     * @param unitsToRemove The number of units to remove.
     * @param unitType The type of unit that is deserting (e.g., TOASTS, DUMBAS, KOOBRAS).
     */
    public void removeDesertingUnits(UUID playerId, int unitsToRemove, UnitType unitType){
        if (unitsToRemove == 0){
            return;
        }
        Random random = new Random();

        PlayerGameState player = getPlayer(playerId);
        if(player == null) {
            logger.debug("Player with ID [{}] not found", playerId);
            return;
        }

        for (int i = 0; i < unitsToRemove; i++){
            //gets List of all territories in which player has more than one unit of unitType
            List<TerritoryGameState> filteredTerritories = gameState.territories.stream()
                    .filter(territory -> territory.units.stream()
                            .anyMatch(unit -> unit.playerID.equals(playerId) && getAmountOfUnitType(unit,unitType) >= 1))
                    .toList();
            //selects random territory from list

            if(filteredTerritories.isEmpty()) continue;

            TerritoryGameState randomTerritory = filteredTerritories.get(random.nextInt(filteredTerritories.size()));
            //subtracts one unit from player units in selected territory
            randomTerritory.units.stream()
                    .filter(unit -> unit.playerID.equals(playerId))
                    .findFirst()
                    .ifPresent(unit -> removeUnit(unit, unitType, 1));
            //subtract one unit from player in unitsAll in GameState
            player.unitsAll.put(unitType, player.unitsAll.get(unitType)-1);
            //add unit to optMessage
            addUnitToOptMessage(playerId, randomTerritory.territoryID, unitType);
            //add unit to statistic
            statService.notify(playerId, PlayerStat.UNITS_DESERTED, 1);
        }

    }

    /**
     * Deducts a specified amount of units of a certain type from a unit's count.
     *
     * This method adjusts the count of units within a UnitGameState object based on the unit type specified.
     * It directly modifies the unit count by subtracting the specified amount.
     *
     * @param unit The unit game state from which units are to be deducted.
     * @param unitType The type of unit to be deducted.
     * @param amount The number of units to deduct.
     */
    private void removeUnit(UnitGameState unit, UnitType unitType, int amount) {
        switch (unitType){
            case KOOBRAS:
                 unit.koobras -= amount;
                 break;
            case DUMBAS:
                 unit.dumbas -= amount;
                 break;
            case TOASTS:
                 unit.toasts -= amount;
                 break;
            default:
                break;
        }
    }

    /**
     * Retrieves the count of units of a specified type in a given unit game state.
     *
     * @param unit The unit game state from which the unit count is retrieved.
     * @param unitType The type of unit whose count is to be retrieved.
     * @return int The count of the specified type of unit, or 0 if the unit type is unrecognized.
     */
    private int getAmountOfUnitType(UnitGameState unit, UnitType unitType) {

        switch (unitType){
            case KOOBRAS:
                return unit.koobras;
            case DUMBAS:
                return unit.dumbas;
            case TOASTS:
                return unit.toasts;
            default:
                return 0;
        }
    }

    /**
     * Records a unit addition to the opt completion message for desertions.
     *
     * @param playerId The UUID of the player associated with the desertion.
     * @param territoryId The ID of the territory where the desertion is recorded.
     * @param unitType The type of unit that is being recorded as deserted.
     */
    public void addUnitToOptMessage(UUID playerId, int territoryId, UnitType unitType ){
        if (!optCompletionMessage.playerDesertion.containsKey(territoryId)){
            optCompletionMessage.playerDesertion.put(territoryId, new HashMap<>());
        }
        if (!optCompletionMessage.playerDesertion.get(territoryId).containsKey(playerId)){
            PlayerDesertion playerDesertion = new PlayerDesertion(new HashMap<>());
            playerDesertion.playerDesertion.put(UnitType.DUMBAS, 0);
            playerDesertion.playerDesertion.put(UnitType.TOASTS, 0);
            playerDesertion.playerDesertion.put(UnitType.KOOBRAS, 0);
            optCompletionMessage.playerDesertion.get(territoryId).put(playerId, playerDesertion);
        }
        int value = optCompletionMessage.playerDesertion.get(territoryId).get(playerId).playerDesertion.get(unitType);
        optCompletionMessage.playerDesertion.get(territoryId).get(playerId).playerDesertion.put(unitType, value+1);
    }

    /**
     * Calculates the number of deserting units of a specific type for a given player.
     *
     * This method computes the total number of units that are deserting based on a desertion modifier specific to each unit type.
     * It multiplies the player's total unit count of the specified type by this modifier to determine how many units are deserting.
     *
     * @param unitType The type of unit for which desertions are being calculated.
     * @param playerId The UUID of the player whose units are deserting.
     * @return int The number of units calculated to be deserting.
     */
    public int calculateDesertingUnits(UnitType unitType, UUID playerId){
        PlayerGameState player = getPlayer(playerId);
        if(player == null) {
            logger.debug("Player with ID [{}] not found", playerId);
            return 0;
        }
        int unit = player.unitsAll.get(unitType);
        return (int) ( unit * gameConfig.desertionModifier.get(unitType));
    }

    /**
     * Retrieves the game state of a specific player by their UUID.
     *
     * @param playerId The UUID of the player whose game state is to be retrieved.
     * @return PlayerGameState The game state of the specified player, or null if the player does not exist.
     */
    public PlayerGameState getPlayer(UUID playerId){
        return gameState.players.stream()
                .filter(playerGameState -> playerGameState.playerID.equals(playerId))
                .findFirst()
                .orElse(null);
    }

    /**
     * Retrieves the game state of a specific territory by its ID.
     *
     * @param territory The ID of the territory whose game state is to be retrieved.
     * @return TerritoryGameState The game state of the specified territory, or null if the territory does not exist.
     */
    public TerritoryGameState getTerritoryGameState(int territory){
        return gameState.territories.stream()
                .filter(territoryGameState -> territoryGameState.territoryID == territory)
                .findFirst()
                .orElse(null);
    }

    /**
     * Calculates the total number of units for a given player.
     *
     * @param player The PlayerGameState object of the player whose total unit count is needed.
     * @return int The total number of units across all types for the specified player.
     */
    public int getAmountOfUnits(PlayerGameState player){
        return player.unitsAll.values().stream().mapToInt(Integer::intValue).sum();
    }

    /**
     * Determines the winner of the game based on a sequence of conditions.
     *
     * This method sequentially checks various conditions to determine the game winner.
     * It first checks a specific winning condition and, if no winner is found, evaluates further based on the game round conditions.
     * If it's the final round, it determines the winner by comparing territory ownership, unit counts, and coin holdings among players.
     * If still unresolved, a random player from the top contenders is selected. Returns null if no winner is determined or if the game is not in its final round.
     *
     * @return PlayerGameState The game state of the winning player, or null if there is no winner yet or conditions do not favor a conclusive result.
     */
    public Winner getWinner(){

        PlayerGameState conqueredAll = checkFirstWinningCondition();
        if (conqueredAll != null){
            return new Winner(conqueredAll.playerID, WinCondition.CONQUERED_ALL);
        }

        if (gameState.currentRound < gameConfig.maxRounds) {
            return null;
        }

        List<PlayerGameState> winnerGameState = getPlayersWithMostTerritories();
        Winner winner = new Winner();

        if (winnerGameState.size() == 1){
            winner.setPlayerID(winnerGameState.get(0).playerID);
            winner.setWinCondition(WinCondition.MOST_TERRITORIES);
            return winner;
        }

        if ((winnerGameState = getPlayersWithMostUnits(winnerGameState)).size() == 1){
            winner.setPlayerID(winnerGameState.get(0).playerID);
            winner.setWinCondition(WinCondition.MOST_UNITS);
            return winner;
        }

        if ((winnerGameState = getPlayersWithMostCoins(winnerGameState)).size() == 1){
            winner.setPlayerID(winnerGameState.get(0).playerID);
            winner.setWinCondition(WinCondition.MOST_COINS);
            return winner;
        }

        winner.setPlayerID(getRandomPlayer(winnerGameState));
        winner.setWinCondition(WinCondition.RANDOM);
        return winner;
    }

    /**
     * Evaluates the primary winning condition based on territory conquest.
     *
     * This method counts all non-neutral territories and checks if any player has conquered that exact number of territories.
     * If such a player exists, it implies that they have control over all contestable territories, meeting the primary winning condition.
     * If no player meets this criterion, the method returns null.
     *
     * @return PlayerGameState The game state of the player who meets the winning condition, or null if no player currently satisfies this condition.
     */
    public PlayerGameState checkFirstWinningCondition(){
        int territoriesConquered = (int) gameState.territories.stream()
                .filter(territoryGameState -> !territoryGameState.conquered.equals("NEUTRAL"))
                .count();

        return gameState.players.stream()
                .filter(playerGameState -> playerGameState.conqueredTerritories == territoriesConquered)
                .findFirst()
                .orElse(null);
    }

    /**
     * Identifies players who have conquered the most territories.
     *
     * This method calculates the maximum number of territories conquered by any player and then retrieves all players who have conquered that many territories.
     * It returns a list of these players, useful for determining lead positions or resolving ties in game outcomes.
     *
     * @return List<PlayerGameState> A list of players who have conquered the most territories.
     */
    public List<PlayerGameState> getPlayersWithMostTerritories(){
        int max = gameState.players.stream()
                .mapToInt(value -> value.conqueredTerritories)
                .max()
                .orElse(0);

        return gameState.players.stream()
                .filter(playerGameState -> playerGameState.conqueredTerritories == max)
                .toList();
    }

    /**
     * Filters a list of players to identify those with the highest total unit count.
     *
     * @param players The list of players to evaluate.
     * @return List<PlayerGameState> A list of players who have the maximum number of units.
     */
    public List<PlayerGameState> getPlayersWithMostUnits(List<PlayerGameState> players){
         int max = players.stream().mapToInt(this::getAmountOfUnits).max().orElse(0);
         return  players.stream()
                 .filter(playerGameState -> getAmountOfUnits(playerGameState)==max)
                 .toList();
    }

    /**
     * Identifies players with the highest number of coins from a given list.
     *
     * This method calculates the maximum coin count any player in the provided list has and selects those who match this maximum.
     *
     * @param players The list of players to evaluate for their coin count.
     * @return List<PlayerGameState> A list of players tied for the highest number of coins.
     */
    public List<PlayerGameState> getPlayersWithMostCoins(List<PlayerGameState> players){
        int max = players.stream().mapToInt(value -> value.playerCoins).max().orElse(0);
        return players.stream().filter(playerGameState -> playerGameState.playerCoins == max).toList();

    }

    /**
     * Selects a random player from a list of players.
     *
     * This method uses a random number generator to pick a player from a provided list.
     *
     * @param players The list of players from which to select randomly.
     * @return PlayerGameState The randomly selected player's game state.
     */
    public UUID getRandomPlayer(List<PlayerGameState> players){
        Random random = new Random();
        return players.get(random.nextInt(players.size())).playerID;
    }

}
