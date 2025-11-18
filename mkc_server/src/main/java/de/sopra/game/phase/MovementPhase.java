package de.sopra.game.phase;

import de.sopra.entity.config.*;

import java.util.*;

import de.sopra.entity.connection.GameConnection;
import de.sopra.entity.gamestate.GameState;
import de.sopra.entity.gamestate.TerritoryGameState;
import de.sopra.entity.gamestate.UnitGameState;
import de.sopra.entity.messages.client.game.MovementRequestMessage;
import de.sopra.entity.messages.server.game.MovementRequest;
import de.sopra.entity.messages.server.game.OptMovementEventMessage;
import de.sopra.entity.messages.server.general.ErrorMessage;
import de.sopra.entity.messages.server.general.InvalidMessage;
import de.sopra.entity.messages.server.general.ServerMessage;
import de.sopra.game.repository.GameRepository;
import de.sopra.entity.messages.server.general.MessageType;
import de.sopra.game.observer.Broadcaster;
import de.sopra.game.service.StatService;
import de.sopra.util.Errors;
import de.sopra.util.MessageParser;
import de.sopra.websocket.service.MessageService;
import lombok.Getter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
/**
 * Represents the movement phase of the game, where players' actions are resolved and units and territories are updated.
 *
 */
public class MovementPhase implements GamePhase{

    final static Logger logger = LoggerFactory.getLogger(MessageService.class);
    final MessageType allowedMessageType = MessageType.MOVEMENT_REQUEST;
    GameConfig gameConfig;
    BoardConfig boardConfig;
    //GameState where old units get removed and placed where the player wants to put ist
    @Getter
    GameState gameState;
    public OptMovementEventMessage optMovementEventMessage;
    // GameState to see if player movement is possible (here the units only get removed)
    GameState gameStateRemove;

    HashMap<Integer, ArrayList<Integer>> adjacencyList = new HashMap<>();

    private final GameRepository gameRepository;
    private final Broadcaster broadcaster;
    private final StatService statService;

    public MovementPhase(GameRepository gameRepository, Broadcaster broadcaster, StatService statService) {
        this.gameRepository = gameRepository;
        this.broadcaster = broadcaster;
        this.statService = statService;
        initialise();
    }

    public void initialise(){
        gameState = gameRepository.getGameState();
        //cool method to copy gameState by value and creating a new reference
        String gameStateCopy = MessageParser.serialize(gameState);
        gameStateRemove = MessageParser.deserialize(gameStateCopy, GameState.class);

        gameState.nextPhase = getNextPhase();

        this.boardConfig = gameRepository.getBoardConfig();
        this.gameConfig = gameRepository.getGameConfig();
        this.optMovementEventMessage = new OptMovementEventMessage();
        createAdjacencyList();
    }

    @Override
    public GamePhase nextPhase() {
        return new FightPhase(gameRepository, broadcaster, statService);
    }

    @Override
    public Phase getPhase() {
        return Phase.MOVEMENT;
    }

    @Override
    public Phase getNextPhase() { return Phase.FIGHT; }

    @Override
    public boolean allowedMessage(MessageType messageType) {
        return messageType == allowedMessageType;
    }

    @Override
    public long getTimeout() { return gameRepository.getGameConfig().roundTimeout.get(Phase.MOVEMENT); }

    /**
     * Handles the processing of movement requests sent by players.
     *
     * This method validates the received message, ensuring it matches the expected message type and format.
     * It verifies the validity of the specified territories, checks if they are neighbors, and confirms that the player has sufficient units to perform the movement.
     * It also ensures that the number of units moved does not exceed the maximum allowed for the destination territory.
     * After validation, it updates the game state by subtracting units from the source territory and adding them to the destination territory.
     * Additionally, it updates the OPT message to reflect the movement. If any validation checks fail, appropriate error messages are returned.
     * If the message is valid and processed successfully, null is returned.
     *
     * @param jsonMessage The JSON message received from the player.
     * @param messageType The type of message received.
     * @param gameConnection The game connection associated with the player.
     * @return ServerMessage An error message if the message is invalid, otherwise null.
     */
    @Override
    public ServerMessage onMessage(String jsonMessage, MessageType messageType, GameConnection gameConnection) {

        if(messageType == MessageType.RECRUIT_REQUEST) {
            return new ErrorMessage(Errors.PHASE_ENDED.MESSAGE);
        }

        //checks if its right messageType
        if (messageType != allowedMessageType){
            logger.debug("Wrong type");
            return new InvalidMessage(jsonMessage);
        }
        MovementRequestMessage movementRequestMessage = MessageParser.deserialize(jsonMessage, MovementRequestMessage.class);
        //checks if message has the right format
        if (movementRequestMessage == null){
            logger.debug("Wrong format");
            return new InvalidMessage(jsonMessage);
        }
        UUID playerId = gameConnection.playerID;
        //checks if the territories exist
        if (!areTerritoriesValid(movementRequestMessage)){
            logger.debug("Invalid territories");
            return new InvalidMessage(jsonMessage);
        }
        //check if territories are neighbors
        if (!isNeighbor(movementRequestMessage.fromID, movementRequestMessage.toID)) {
            logger.debug("No neighbors");
            return new ErrorMessage("The selected territories must be neighbors.");
        }

        //check if player has enough units to move with gameStateRemove
        ArrayList<String> missingUnitsList = getMissingUnitList(playerId, movementRequestMessage, gameStateRemove);
        if (missingUnitsList == null){
            logger.debug("No units");
            return new ErrorMessage("No units found. Please select a different territory to move from.");
        }
        if (!missingUnitsList.isEmpty()) {
            String missingUnits = joinWithCommas(missingUnitsList);
            logger.debug("Not enough units");
            return new ErrorMessage("Not enough " + missingUnits + " to complete this move.");
        }

        //checks if player doesn't move to many units to destination field with gameState
        int unitsToMove = 0;
        for (Integer amount : movementRequestMessage.units.values()){
            unitsToMove += amount;
        }

        int availableToMove = getAvailableUnitsToMove(playerId,movementRequestMessage.toID,gameState);

        if(unitsToMove > availableToMove){
            logger.debug("Too much Units to move");
            return new ErrorMessage("Max " + availableToMove + " units can me moved to this territory.");
        }

        //subtracts units moved from previous territory
        subtractUnits(playerId, movementRequestMessage, gameState);
        subtractUnits(playerId,movementRequestMessage,gameStateRemove);
        //adds units moved to destination territory
        addUnits(playerId, movementRequestMessage, gameState);

        addToOptMessage(playerId, movementRequestMessage);

        return null;
    }

    /**
     * Resolves the game state after processing movement requests.
     *
     * This method broadcasts the movement event message to inform all players about the recent movements.
     * It then saves the updated game state to the repository and broadcasts the latest game state to all players.
     */
    @Override
    public void resolve() {
        broadcaster.broadcast(optMovementEventMessage);
        gameRepository.saveGameState(gameState);
//        broadcaster.broadcast(gameRepository.getGameState());
    }

    /**
     * Calculates the number of available units that a player can move to a specified territory.
     *
     * This method determines the maximum number of units that a player can move to the specified territory based on the territory's current occupancy and configuration.
     * It retrieves the current number of units belonging to the player in the specified territory from the game state.
     * Depending on whether the territory is a gold mine or not, it calculates and returns the difference between the maximum unit threshold for the territory and the current number of units.
     *
     * @param playerId The UUID of the player.
     * @param territoryId The ID of the destination territory.
     * @param gameState The current state of the game.
     * @return int The number of available units that the player can move to the specified territory.
     */
    public int getAvailableUnitsToMove(UUID playerId, int territoryId, GameState gameState){
        int currentAmount = countUnitsOfPlayerInTerritory(playerId, territoryId, gameState);
        TerritoryGameState territoryGameState = getTerritoryGameState(territoryId,gameState);
        if (territoryGameState.goldMine) {
            return  gameConfig.maxUnitThresholdGoldMine - currentAmount;

        } else {
            return gameConfig.maxUnitThreshold - currentAmount;
        }
    }

    /**
     * Checks if the specified territories in a movement request are valid.
     *
     * This method verifies whether both the source and destination territories specified in a movement request message exist and are valid within the current game state.
     * It retrieves the territory game state for both the source and destination territories using their IDs and checks if they are not null, indicating their existence and validity.
     *
     * @param movementRequestMessage The movement request message containing the IDs of the source and destination territories.
     * @return boolean True if both the source and destination territories are valid, false otherwise.
     */
    public boolean areTerritoriesValid(MovementRequestMessage movementRequestMessage){
        TerritoryGameState toId = getTerritoryGameState(movementRequestMessage.toID, gameState);
        TerritoryGameState fromId = getTerritoryGameState(movementRequestMessage.fromID, gameState);


        return (toId != null) && (fromId != null);
    }

    /**
     * Removes a player from a specified territory in the game state.
     *
     * @param playerId The UUID of the player to be removed from the territory.
     * @param territoryId The ID of the territory from which the player is to be removed.
     * @param gameState The current state of the game.
     */
    public void removePlayerFromTerritory(UUID playerId, int territoryId, GameState gameState){
        TerritoryGameState territoryGameState = getTerritoryGameState(territoryId, gameState);
        UnitGameState unitGameState = getUnitsOfPlayerInTerritory(playerId,territoryId, gameState);
        territoryGameState.units.remove(unitGameState);
    }

    /**
     * Adds a player to a specified territory in the game state.
     *
     * This method creates a new unit game state for the specified player with initial unit counts and adds it to the units list of the specified territory in the game state.
     * It retrieves the territory game state using the territory ID from the game state. It then creates a new unit game state for the player with initial unit counts and adds it to the units list of the territory game state.
     *
     * @param playerId The UUID of the player to be added to the territory.
     * @param territoryId The ID of the territory to which the player is to be added.
     * @param gameState The current state of the game.
     * @return UnitGameState The unit game state representing the added player in the territory.
     */
    public UnitGameState addPlayerToTerritory(UUID playerId, int territoryId, GameState gameState){
        TerritoryGameState territoryGameState = getTerritoryGameState(territoryId, gameState);
        UnitGameState newPlayer = new UnitGameState(playerId, 0, 0,0);
        territoryGameState.units.add(newPlayer);
        return  newPlayer;

    }

    /**
     * Adds a movement request to the OPT movement event message for a player.
     *
     * This method constructs a movement request object from the provided movement request message and adds it to the OPT movement event message for the specified player.
     * It retrieves the source and destination territory IDs along with the units to be moved from the movement request message.
     * It then creates a new movement request object with these details and adds it to the player's movement requests in the OPT movement event message.
     * If the player does not already have movement requests in the OPT message, a new list is created to store them.
     *
     * @param playerId The UUID of the player for whom the movement request is added to the OPT message.
     * @param movementRequestMessage The movement request message containing the source and destination territory IDs and units to be moved.
     */
    public void addToOptMessage(UUID playerId, MovementRequestMessage movementRequestMessage) {
        MovementRequest movementRequest = new MovementRequest(movementRequestMessage.fromID, movementRequestMessage.toID, new HashMap<>());
        movementRequest.units.put(UnitType.TOASTS, movementRequestMessage.units.getOrDefault(UnitType.TOASTS,0));
        movementRequest.units.put(UnitType.DUMBAS, movementRequestMessage.units.getOrDefault(UnitType.DUMBAS,0));
        movementRequest.units.put(UnitType.KOOBRAS, movementRequestMessage.units.getOrDefault(UnitType.KOOBRAS,0));

        if (!optMovementEventMessage.playerMovement.containsKey(playerId)){
            optMovementEventMessage.playerMovement.put(playerId,new ArrayList<MovementRequest>());
        }
        optMovementEventMessage.playerMovement.get(playerId).add(movementRequest);
    }


    /**
     * Adds units to the destination territory specified in the movement request message for a player.
     *
     * This method adds the specified units to the destination territory "toID" in the provided movement request message for the specified player.
     * It retrieves the unit counts from the movement request message and updates the corresponding unit counts in the unit game state of the player for the destination territory in the game state.
     * If the player does not already have units in the destination territory, a new unit game state is created and added to represent the player in the territory.
     *
     * @param playerId The UUID of the player for whom units are added to the destination territory.
     * @param movementRequestMessage The movement request message containing the units to be added and the destination territory ID.
     * @param gameState The current state of the game.
     */
    public void addUnits(UUID playerId, MovementRequestMessage movementRequestMessage, GameState gameState){
        Map<UnitType, Integer> unitsToMove = movementRequestMessage.units;

        UnitGameState unitGameState = getUnitsOfPlayerInTerritory(playerId, movementRequestMessage.toID, gameState);
        if (unitGameState == null){
            unitGameState = addPlayerToTerritory(playerId, movementRequestMessage.toID, gameState);
        }
        unitGameState.dumbas += unitsToMove.getOrDefault(UnitType.DUMBAS,0);
        unitGameState.toasts += unitsToMove.getOrDefault(UnitType.TOASTS,0);
        unitGameState.koobras += unitsToMove.getOrDefault(UnitType.KOOBRAS,0);
    }

    /**
     * Subtracts units from the source territory specified in the movement request message for a player.
     *
     * This method subtracts the specified units from the source territory "fromID" in the provided movement request message for the specified player.
     * It retrieves the unit counts from the movement request message and updates the corresponding unit counts in the unit game state of the player for the source territory in the game state.
     * If the player no longer has any units in the source territory after subtraction, the player is removed from the territory.
     *
     * @param playerId The UUID of the player from whom units are subtracted from the source territory.
     * @param movementRequestMessage The movement request message containing the units to be subtracted and the source territory ID.
     * @param gameState The current state of the game.
     */
    public void subtractUnits(UUID playerId, MovementRequestMessage movementRequestMessage, GameState gameState){
        Map<UnitType, Integer> unitsToMove = movementRequestMessage.units;

        UnitGameState unitGameState = getUnitsOfPlayerInTerritory(playerId, movementRequestMessage.fromID, gameState);
        unitGameState.dumbas -= unitsToMove.getOrDefault(UnitType.DUMBAS,0);
        unitGameState.toasts -=  unitsToMove.getOrDefault(UnitType.TOASTS,0);
        unitGameState.koobras -= unitsToMove.getOrDefault(UnitType.KOOBRAS,0);

        if (countUnitsOfPlayerInTerritory(playerId, movementRequestMessage.fromID, gameState) <= 0){
            removePlayerFromTerritory(playerId, movementRequestMessage.fromID, gameState);
        }
    }


    /**
     * Checks if the given player has enough units of each type to move from the specified territory.
     *
     * This method checks if the specified player has enough units of each type to move from the specified territory "fromID" according to the provided movement request message.
     * It compares the unit counts in the unit game state of the player for the territory with the requested units to move. If the player has insufficient units of any type, the name of the unit type is added
     * to the missing units list. If the player is not in the specified territory, null is returned. If the player has enough units of each type or if no units are requested to move, an empty list is returned.
     *
     * @param playerId The UUID of the player for whom missing units are checked.
     * @param movementRequestMessage The movement request message containing the requested units to move and the source territory ID.
     * @param gameState The current state of the game.
     * @return An ArrayList containing the names of unit types for which the player has insufficient units, or null if the player is not in the specified territory, or an empty list if the player has enough units of each type or if no units are requested to move.
     */
    public ArrayList<String> getMissingUnitList(UUID playerId, MovementRequestMessage movementRequestMessage, GameState gameState){
        UnitGameState unitGameState = getUnitsOfPlayerInTerritory(playerId, movementRequestMessage.fromID, gameState);
        Map<UnitType, Integer> unitsToMove = movementRequestMessage.units;
        ArrayList<String> missingUnitsList = new ArrayList<>();

        //if unitGameState is null, it means the player is not in the territory
        if (unitGameState == null){
            return null;
        } else {
            if (unitGameState.toasts < unitsToMove.getOrDefault(UnitType.TOASTS,0)) {
                missingUnitsList.add("Toasts");
            }

            if (unitGameState.dumbas < unitsToMove.getOrDefault(UnitType.DUMBAS,0)) {
                missingUnitsList.add("Dumbas");
            }

            if (unitGameState.koobras < unitsToMove.getOrDefault(UnitType.KOOBRAS,0)) {
                missingUnitsList.add("Koobras");
            }
        }

        return missingUnitsList;
    }
    /**
     * Joins the elements of the given list into a single string, separating them with commas and using "and" before the last element.
     *
     * This method joins the elements of the provided list into a single string, separating them with commas.
     * It inserts "and" before the last element for grammatical correctness. If the list contains only one element, that element is returned as the result.
     * If the list contains two elements, they are joined with " and ". If the list contains more than two elements, each element is separated by a comma except for the last two elements, which are separated by " and ".
     *
     * @param list The list of strings to be joined.
     * @return A string containing the elements of the list joined with commas and "and" before the last element.
     */
    public String joinWithCommas(ArrayList<String> list) {
        StringBuilder result = new StringBuilder();

        for (int i = 0; i < list.size(); i++) {
            if (i < list.size() - 2) {
                result.append(list.get(i)).append(", ");
            } else if (i == list.size() - 2) {
                result.append(list.get(i)).append(" and ");
            } else {
                result.append(list.get(i));
            }
        }

        return result.toString();
    }

    /**
     * Creates an adjacency list based on the territory connections defined in the board configuration and saves it in the game data.
     *
     * This method reads the territory connections defined in the board configuration and constructs an adjacency list representing the connections between territories.
     * It then saves this adjacency list in the game data. Each territory is represented by its unique identifier, and the adjacency list contains lists of neighboring territories for each territory.
     */
    public void createAdjacencyList(){

        int[][] territoryConnections = gameRepository.getBoardConfig().territoryConnections;
        if(territoryConnections == null) {
            return; //test case only
        }
//        HashMap<Integer, ArrayList<Integer>> adjacencyList = gameRepository.getAdjacencyList();
        for (int i = 0; i < territoryConnections.length; i++) {
           addEdge(territoryConnections[i][0], territoryConnections[i][1], adjacencyList);
        }
//        this.adjacencyList = adjacencyList;
    }

    /**
     * Adds an edge between two territories to the adjacency list.
     *
     * This method adds an edge between the specified territories to the adjacency list. It ensures that both territories are present in the adjacency list and then updates their neighbor
     * lists accordingly. If either territory is not already in the adjacency list, it is added along with its neighbor list.
     *
     * @param first The unique identifier of the first territory.
     * @param second The unique identifier of the second territory.
     * @param adjacencyList The adjacency list representing connections between territories.
     */
    private void addEdge(int first, int second, HashMap<Integer, ArrayList<Integer>> adjacencyList ) {

        if (!adjacencyList.containsKey(first)){
            adjacencyList.put(first,new ArrayList<>());
        }
        adjacencyList.get(first).add(second);

        if (!adjacencyList.containsKey(second)){
            adjacencyList.put(second,new ArrayList<>(first));
        }
        adjacencyList.get(second).add(first);
    }

    /**
     * Checks if two territories are neighbors.
     *
     * This method checks if the specified territories are neighbors by examining the adjacency list. It retrieves the adjacency list from the game repository and checks if the listof neighbors for the current territory contains the destination territory.
     *
     * @param current The unique identifier of the current territory.
     * @param destination The unique identifier of the destination territory.
     * @return {@code true} if the territories are neighbors, {@code false} otherwise.
     */
    public boolean isNeighbor(int current, int destination){
        return adjacencyList.get(current).contains(destination);
    }

    /**
     * Counts the total number of units of all types owned by a player in a specified territory.
     *
     * This method retrieves the UnitGameState for the specified player and territory from the game state. It then calculates the total number of units by summing the counts of all unit types owned by the player in that territory.
     *
     * @param playerId The unique identifier of the player.
     * @param territoryId The unique identifier of the territory.
     * @param gameState The current state of the game.
     * @return The total number of units owned by the player in the specified territory.
     */
    public int countUnitsOfPlayerInTerritory(UUID playerId, int territoryId, GameState gameState) {

        UnitGameState unitGameState = getUnitsOfPlayerInTerritory(playerId, territoryId, gameState);
        if (unitGameState == null){
            return 0;
        }
        return unitGameState.dumbas + unitGameState.koobras + unitGameState.toasts;
    }

    /**
     * Retrieves the TerritoryGameState corresponding to the specified territory ID from the provided GameState.
     *
     * This method searches through the list of territories in the game state to find the one with the matching territory ID. If found, it returns the TerritoryGameState object representing that territory; otherwise, it returns null.
     *
     * @param territoryId The unique identifier of the territory.
     * @param gameState The current state of the game.
     * @return The TerritoryGameState object corresponding to the specified territory ID, or null if not found.
     */
    public TerritoryGameState getTerritoryGameState(int territoryId,GameState gameState) {

        return gameState.territories.stream()
                .filter(t -> t.territoryID == territoryId)
                .findFirst()
                .orElse(null);
    }

    /**
     * Retrieves the UnitGameState corresponding to the specified player ID and territory ID from the provided GameState.
     *
     * This method searches for the specified player's units within the specified territory in the game state. If found, it returns the UnitGameState object representing those units; otherwise, it returns null.
     *
     * @param playerID The unique identifier of the player.
     * @param territoryId The unique identifier of the territory.
     * @param gameState The current state of the game.
     * @return The UnitGameState object corresponding to the specified player and territory, or null if not found.
     */
    public UnitGameState getUnitsOfPlayerInTerritory(UUID playerID, int territoryId, GameState gameState){
        TerritoryGameState territoryGameState = getTerritoryGameState(territoryId, gameState);

        if (territoryGameState != null){
            return territoryGameState.units.stream()
                    .filter(u -> u.playerID.equals(playerID))
                    .findFirst()
                    .orElse(null);
        }

        return null;
    }

}
