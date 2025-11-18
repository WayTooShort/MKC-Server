package de.sopra.game.phase;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import de.sopra.entity.config.*;
import de.sopra.entity.connection.GameConnection;
import de.sopra.entity.gamestate.GameState;
import de.sopra.entity.gamestate.PlayerGameState;
import de.sopra.entity.gamestate.TerritoryGameState;
import de.sopra.entity.gamestate.UnitGameState;
import de.sopra.entity.messages.client.game.RecruitRequestMessage;
import de.sopra.entity.messages.server.game.OptRecruitEventMessage;
import de.sopra.entity.messages.server.game.RecruitRequest;
import de.sopra.entity.messages.server.general.ErrorMessage;
import de.sopra.entity.messages.server.general.InvalidMessage;
import de.sopra.entity.messages.server.general.ServerMessage;
import de.sopra.entity.messages.server.stats.PlayerStat;
import de.sopra.game.repository.GameRepository;
import de.sopra.entity.messages.server.general.MessageType;
import de.sopra.game.observer.Broadcaster;
import de.sopra.game.service.StatService;
import de.sopra.util.Errors;
import de.sopra.util.MessageParser;
/**
 * Represents the recruit phase of the game, where players' actions are resolved and units and territories are updated.
 *
 */
public class RecruitPhase implements GamePhase {
    final MessageType allowedMessageType = MessageType.RECRUIT_REQUEST;
    int costTOASTS;
    int costDUMBAS;
    int costKOOBRAS;
    final int maxUnitThreshold;
    final int maxUnitThresholdGoldMine;
    GameConfig gameConfig;
    BoardConfig boardConfig;
    GameState gameState;
    OptRecruitEventMessage optRecruitEventMessage;
    private final GameRepository gameRepository;
    private final Broadcaster broadcaster;
    private final StatService statService;

    public RecruitPhase(GameRepository gameRepository, Broadcaster broadcaster, StatService statService) {
        this.gameRepository = gameRepository;
        this.broadcaster = broadcaster;
        this.statService = statService;

        gameState = gameRepository.getGameState();
        this.boardConfig = gameRepository.getBoardConfig();
        this.gameConfig = gameRepository.getGameConfig();
        this.optRecruitEventMessage = new OptRecruitEventMessage();

        //loads cost for units and max. amount of units per player per territory from GameConfig
        costTOASTS = gameConfig.units[0].recruitingCost;
        costDUMBAS = gameConfig.units[1].recruitingCost;
        costKOOBRAS = gameConfig.units[2].recruitingCost;
        maxUnitThreshold = gameConfig.maxUnitThreshold;
        maxUnitThresholdGoldMine = gameConfig.maxUnitThresholdGoldMine;
    }

    @Override
    public GamePhase nextPhase() {
        return new MovementPhase(gameRepository, broadcaster, statService);
    }

    @Override
    public Phase getPhase() {
        return Phase.RECRUIT;
    }

    @Override
    public Phase getNextPhase() { return Phase.MOVEMENT; }

    @Override
    public boolean allowedMessage(MessageType messageType) {
        return messageType == allowedMessageType;
    }

    @Override
    public long getTimeout() {
        return gameConfig.roundTimeout.get(Phase.RECRUIT);
    }

    /**
     * Processes a recruit request message received from a player.
     *
     * This method verifies the validity of the message, including its type and format, and then checks if the given territory exists.
     * It calculates the total cost for recruiting the requested units and checks if the player has enough coins and if the territory has enough capacity to recruit the units.
     * If all conditions are met, it deducts the required coins from the player's coin supply and adds the recruited units to both the player's overall units and the units in the specified territory.
     * Additionally, it updates the statistical service to notify that units have been recruited. Finally, it adds the recruit request message to the optimization message for further processing.
     *
     * @param jsonMessage The JSON message received from the player.
     * @param messageType The type of message received.
     * @param gameConnection The connection associated with the player sending the message.
     * @return An error message if any validation fails, otherwise null.
     */
    @Override
    public ServerMessage onMessage(String jsonMessage, MessageType messageType, GameConnection gameConnection) {

        if(messageType == MessageType.FIGHT_REQUEST) {
            return new ErrorMessage(Errors.PHASE_ENDED.MESSAGE);
        }

        //checks if its right messageType
        if (messageType != allowedMessageType){
            return new InvalidMessage(jsonMessage);
        }
        RecruitRequestMessage recruitRequestMessage = MessageParser.deserialize(jsonMessage, RecruitRequestMessage.class);
        //checks if message has the right format
        if (recruitRequestMessage == null){
            return new InvalidMessage(jsonMessage);
        }

        int territoryID = recruitRequestMessage.territoryID;
        TerritoryGameState territoryGameState = getTerritoryGameState(territoryID, gameState);

        //territory doesn't exist
        if (territoryGameState == null){
            return new InvalidMessage(jsonMessage);
        }

        UUID playerID = gameConnection.playerID;

        //player doesn't own territory
        if(!territoryGameState.conquered.equals(playerID.toString())) {
            return new ErrorMessage("This is not your territory.");
        }

        int additionalUnits = recruitRequestMessage.units.values().stream().mapToInt(Number::intValue).sum(); //calculate amount of requested units

        int totalCost = calculateTotalCost(recruitRequestMessage.units); //calculate total cost for request

        //test if player has enough coins
        if (!checkCoins(playerID, totalCost)) {
            return new ErrorMessage("You don't have enough coins to purchase these units."); //not enough coins to purchase units
        }

        //test if capacity of territory is exceeded
        if (!checkCapacity(playerID, territoryID, additionalUnits)) {
            return new ErrorMessage("The territory does not have enough capacity to recruit these units."); // capacity exceeded
        }

        //subtract the coins from players coin supply and actualize the units in PlayerGameState
        PlayerGameState playerState = gameState.players.stream()
                .filter(player -> player.playerID.equals(playerID))
                .findFirst()
                .orElse(null);

        if (playerState != null) {
            playerState.playerCoins -= totalCost; // subtract coins
            HashMap<UnitType, Integer> updatedUnitsAll = new HashMap<>();
            playerState.unitsAll.forEach((unitType, count) -> {
                updatedUnitsAll.put(unitType, count + recruitRequestMessage.units.getOrDefault(unitType, 0));
            });
            playerState.unitsAll = updatedUnitsAll; //add units to unitsAll
        }

        //add the units in UnitGameState
        UnitGameState unitGameState = getUnitsPerPlayerInTerritory(playerID, territoryGameState);

        if(unitGameState == null) {
            unitGameState = new UnitGameState(playerID, 0, 0,0);
            territoryGameState.units.add(unitGameState);
        }

        unitGameState.toasts += recruitRequestMessage.units.getOrDefault(UnitType.TOASTS, 0);
        unitGameState.dumbas += recruitRequestMessage.units.getOrDefault(UnitType.DUMBAS, 0);
        unitGameState.koobras += recruitRequestMessage.units.getOrDefault(UnitType.KOOBRAS, 0);



        addToOptMessage(playerID, recruitRequestMessage);
        statService.notify(playerID, PlayerStat.UNITS_RECRUITED,additionalUnits);

        return null;
    }

    private boolean isMessageValid(RecruitRequestMessage recruitRequestMessage) {
        return getTerritoryGameState(recruitRequestMessage.territoryID, gameState) != null;
    }

    /**
     * Resolves the recruit events by broadcasting the optimization recruit event message, saving the updated game state to the repository, and broadcasting the updated game state to all connected clients.
     */
    @Override
    public void resolve() {
        broadcaster.broadcast(optRecruitEventMessage);
        gameState.nextPhase = getNextPhase();
        gameRepository.saveGameState(gameState);
//        broadcaster.broadcast(gameRepository.getGameState());
    }

    /**
     * Checks if the player has enough coins to purchase the units.
     *
     * @param playerID   The UUID of the player.
     * @param totalCost  The total cost of the units to be purchased.
     * @return           True if the player has enough coins, false otherwise.
     */
    public boolean checkCoins(UUID playerID, int totalCost){
        //finds the right playerState in order to get number of coins the player owns
        PlayerGameState playerState = gameState.players.stream()
                .filter(player -> player.playerID.equals(playerID))
                .findFirst()
                .orElse(null);

        return playerState != null && playerState.playerCoins >= totalCost;
    }

    /**
     * Checks if adding units from a recruit request does not exceed territory capacity.
     *
     * @param playerId         The UUID of the player.
     * @param territoryId      The ID of the territory to check.
     * @param additionalUnits  The number of additional units to be added.
     * @return                 True if adding the units does not exceed territory capacity, false otherwise.
     */
    public boolean checkCapacity(UUID playerId, int territoryId, int additionalUnits) {
        int currentUnitCount = countUnitsPerPlayerInTerritory(playerId, territoryId);
        int totalUnits = currentUnitCount + additionalUnits;

        boolean hasGoldMine = hasGoldMine(territoryId);
        int territoryThreshold = hasGoldMine ? maxUnitThresholdGoldMine : maxUnitThreshold;

        return totalUnits <= territoryThreshold;
    }

    /**
     * Calculates the total cost for the units in the recruitment request.
     *
     * @param unitsToRecruit  A map containing the unit types and the number of units to recruit for each type.
     * @return                The total cost for recruiting the specified units.
     */
    public int calculateTotalCost(Map<UnitType, Integer> unitsToRecruit) {
        int totalCost = 0;
        for (Map.Entry<UnitType, Integer> entry : unitsToRecruit.entrySet()) {
            int unitCost = switch (entry.getKey()) {
                case TOASTS -> costTOASTS;
                case DUMBAS -> costDUMBAS;
                case KOOBRAS -> costKOOBRAS;
            };
            totalCost += unitCost * entry.getValue();
        }
        return totalCost;
    }

    /**
     * Counts the total number of units for a specific player within a specified territory.
     * <p>
     * This method first retrieves the territory game state for the given territory ID. If the territory does not exist, it returns 0. It then
     * obtains the game state of the units for the specified player within that territory. If no units are found for that player, it returns 0.
     * If units are present, it sums and returns the total count of units.
     * </p>
     *
     * @param playerId the unique identifier of the player whose units are being counted
     * @param territoryId the identifier of the territory where the units are located
     * @return the total number of units for the player in the specified territory, or 0 if the territory or units do not exist
     */
    public int countUnitsPerPlayerInTerritory(UUID playerId, int territoryId) {

        TerritoryGameState territory = getTerritoryGameState(territoryId, gameState);
        if (territory == null){
            return 0;
        }
        UnitGameState unitGameState = getUnitsPerPlayerInTerritory(playerId, territory);
        if (unitGameState == null){
            return 0;
        }

        return unitGameState.dumbas + unitGameState.koobras + unitGameState.toasts;

    }

    /**
     * Retrieves the game state for a specific territory.
     * <p>
     * This method iterates through the list of territories in the provided game state and returns the state of the territory
     * identified by the given territory ID. If no territory matches the specified ID, the method returns null.
     * </p>
     *
     * @param territoryId the unique identifier of the territory whose game state is sought
     * @param gameState the current overall game state containing all territories
     * @return the game state of the specified territory, or null if no matching territory is found
     */
    public TerritoryGameState getTerritoryGameState(int territoryId, GameState gameState) {

        for (TerritoryGameState territory : gameState.territories) {
            if (territory.territoryID == territoryId) {
                return territory;
            }
        }
        return null;
    }

    /**
     * Retrieves the unit game state for a specific player within a territory.
     * <p>
     * This method iterates through the units within a given territory game state, searching for units that belong to the specified player by comparing
     * player IDs. If a match is found, it returns the corresponding unit game state, which includes details such as unit types and quantities. If no units
     * owned by the player are found within the territory, the method returns null.
     * </p>
     *
     * @param playerID the unique identifier of the player whose units are being searched for
     * @param territories the territory game state containing the list of units
     * @return the unit game state for the specified player in the given territory, or null if the player has no units there
     */
    public UnitGameState getUnitsPerPlayerInTerritory(UUID playerID, TerritoryGameState territories){
        for (UnitGameState unitsPerTerritory: territories.units){
            if (unitsPerTerritory.playerID.equals(playerID)){
                return unitsPerTerritory;
            }
        }
        return null;
    }

    /**
     * Checks if a specified territory contains a gold mine.
     * <p>
     * This method retrieves the configuration for a territory identified by the given territory ID using the `getTerritoryBoardConfig` method.
     * If the territory configuration is not found (i.e., the method returns null), it directly returns false, indicating no gold mine is present.
     * </p>
     *
     * @param territoryID the identifier of the territory to check for a gold mine
     * @return true if the territory contains a gold mine, false otherwise
     */
    public boolean hasGoldMine(int territoryID){
        Territory territory = getTerritoryBoardConfig(territoryID);
        if (territory == null){
            return false;
        }
        return territory.goldMine;
    }

    /**
     * Retrieves the configuration for a specific territory from the board configuration.
     * <p>
     * This method iterates through the list of territories in the board configuration. For each territory, it checks if the territory's ID matches
     * the provided territoryId. If a match is found, it returns the corresponding territory object. If no matching territory is found, the method returns null.
     * </p>
     *
     * @param territoryId the identifier of the territory whose configuration is sought
     * @return the configuration of the specified territory, or null if the territory is not found
     */
    public Territory getTerritoryBoardConfig(int territoryId) {

        for (Territory territory : boardConfig.territories) {
            if (territory.id == territoryId) {
                return territory;
            }
        }
        return null;
    }

    /**
     * Adds a recruit request to the optimization event message for the specified player.
     *
     * @param playerID               The ID of the player making the recruit request.
     * @param recruitRequestMessage The recruit request message containing the territory ID and units to recruit.
     */
    public void addToOptMessage(UUID playerID, RecruitRequestMessage recruitRequestMessage) {
        RecruitRequest recruitRequest = new RecruitRequest(recruitRequestMessage.territoryID, recruitRequestMessage.units);
        if(!optRecruitEventMessage.playerRecruit.containsKey(playerID)){
            optRecruitEventMessage.playerRecruit.put(playerID, new ArrayList<RecruitRequest>());
        }
        optRecruitEventMessage.playerRecruit.get(playerID).add(recruitRequest);
    }
}
