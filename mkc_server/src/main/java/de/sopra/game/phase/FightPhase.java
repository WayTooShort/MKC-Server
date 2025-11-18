package de.sopra.game.phase;

import de.sopra.entity.config.*;
import de.sopra.entity.config.Character;
import de.sopra.entity.connection.GameConnection;
import de.sopra.entity.gamestate.GameState;
import de.sopra.entity.gamestate.PlayerGameState;
import de.sopra.entity.gamestate.TerritoryGameState;
import de.sopra.entity.gamestate.UnitGameState;
import de.sopra.entity.messages.client.game.FightRequestMessage;
import de.sopra.entity.messages.server.game.OptFightEventMessage;
import de.sopra.entity.messages.server.general.ErrorMessage;
import de.sopra.entity.messages.server.general.InvalidMessage;
import de.sopra.entity.messages.server.stats.PlayerStat;
import de.sopra.game.repository.GameRepository;
import de.sopra.entity.messages.server.general.MessageType;
import de.sopra.entity.messages.server.general.ServerMessage;
import de.sopra.game.observer.Broadcaster;
import de.sopra.game.service.StatService;
import de.sopra.util.Errors;
import de.sopra.util.MessageParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
/**
 * Represents the fight phase of the game, where players' actions are resolved and units and territories are updated.
 *
 */
public class FightPhase implements GamePhase{

    final static Logger logger = LoggerFactory.getLogger(FightPhase.class);
    final MessageType allowedMessageType = MessageType.FIGHT_REQUEST;
    private final GameRepository gameRepository;
    private final Broadcaster broadcaster;
    private final StatService statService;
    private final Map<Integer, Map<UUID, UUID>> territoryAttackers = new HashMap<>();
    private final Map<UUID, Character> totallyConvenientWorkaroundForAttackCharacter = new HashMap<>();
    private final Map<UnitType, Integer> unitPower;
    private final Map<Integer, TerrainType> territoryTerrainMap = new HashMap<>();
    private final Map<TerrainType, Map<UnitType, Float>> territoryModifiers;
    GameConfig gameConfig;
    BoardConfig boardConfig;
    GameState gameState;
    float defenderModifier;
    float winnerModifier;
    float loserModifier;
    private final Map<TerrainType, Float> territoryDangerModifiers;

    public FightPhase(GameRepository gameRepository, Broadcaster broadcaster, StatService statService) {
        this.gameRepository = gameRepository;
        this.broadcaster = broadcaster;
        this.statService = statService;

        gameState = gameRepository.getGameState();
        this.boardConfig = gameRepository.getBoardConfig();
        this.gameConfig = gameRepository.getGameConfig();
        this.unitPower = new HashMap<>();
        this.territoryModifiers = gameConfig.territoryModifier;
        defenderModifier = gameConfig.defenderModifier;
        winnerModifier = gameConfig.winnerModifier;
        loserModifier = gameConfig.loserModifier;

        //gets fightingPower for every unit
        for (UnitGameConfig unitConfig : gameConfig.units) {
            unitPower.put(UnitType.valueOf(unitConfig.name.toUpperCase()), unitConfig.fightingPower);
        }

        //gets TerrainType for every Terrain
        for (Territory territory : boardConfig.territories) {
            territoryTerrainMap.put(territory.id, territory.terrain);
        }

        territoryDangerModifiers = new HashMap<>(gameConfig.territoryDangerModifier);
    }

    @Override
    public GamePhase nextPhase() {
        return new CompletionPhase(gameRepository, broadcaster, statService);
    }

    @Override
    public Phase getPhase() {
        return Phase.FIGHT;
    }

    @Override
    public Phase getNextPhase() { return Phase.COMPLETION; }

    @Override
    public boolean allowedMessage(MessageType messageType) {
        return messageType == allowedMessageType;
    }

    @Override
    public long getTimeout() {
        return gameConfig.roundTimeout.get(Phase.FIGHT);
    }

    /**
     * Processes an incoming game message and determines the appropriate response based on game rules.
     *
     * This method first verifies if the received message is of the expected type. If not, it returns an invalid message error.
     * It then deserializes the message into a specific message class and validates the format.
     * If valid, it checks game-specific conditions such as whether the attacking player has units in the specified territory, whether the defender has units there,
     * and whether the attacker has previously attacked in that territory during the current round. Depending on these checks, it returns either an error message or records the attack.
     *
     * @param jsonMessage The JSON string of the incoming message.
     * @param messageType The type of the message, used to validate if the message can be processed.
     * @param gameConnection The connection details containing the player's ID.
     * @return ServerMessage The response to the message, which may indicate an error or success, or null if the attack proceeds without errors.
     */
    @Override
    public ServerMessage onMessage(String jsonMessage, MessageType messageType, GameConnection gameConnection) {

        if(messageType == MessageType.MOVEMENT_REQUEST) {
            return new ErrorMessage(Errors.PHASE_ENDED.MESSAGE);
        }

        //checks if its the right messageType
        if (messageType != allowedMessageType){
            return new InvalidMessage(jsonMessage);
        }
        FightRequestMessage fightRequestMessage = MessageParser.deserialize(jsonMessage, FightRequestMessage.class);
        //checks if message has the right format
        if (fightRequestMessage == null){
            return new InvalidMessage(jsonMessage);
        }
        UUID playerID = gameConnection.playerID;
        UUID defenderID = fightRequestMessage.defenderID;
        int territoryID = fightRequestMessage.territoryID;

        //throws Error if attacker = defender
        if(defenderID == playerID){
            return new ErrorMessage("You can not attack yourself.");
        }

        //throws Error if the attacker does not have units in the territory
        if(attackInvalid(playerID, defenderID, territoryID)){
            return new ErrorMessage("Fight not possible in this territory.");
        }

        //throws Error if the player has already attacked someone in this territory and adds player to attacker map if not
        if (checkAttacker(territoryID, playerID)) {
            return new ErrorMessage("You can only attack one opponent in this territory.");
        } else {
            totallyConvenientWorkaroundForAttackCharacter.put(playerID, gameConnection.player.character);
            addAttacker(territoryID, playerID, defenderID);
        }

        return null;
    }

    /**
     * Checks if a player is already listed as an attacker for a specific territory.
     *
     * This method ensures that the map tracking attackers for each territory is initialized and then checks if the specified player is already marked as an attacker for the given territory.
     * It prevents a player from attacking multiple opponents in the same territory within the same round, enforcing game rules about combat engagement.
     *
     * @param territoryID The ID of the territory being checked.
     * @param playerID The UUID of the player to check for existing attack records.
     * @return boolean True if the player is already listed as an attacker for the territory, false otherwise.
     */
    public boolean checkAttacker(int territoryID, UUID playerID) {
        territoryAttackers.putIfAbsent(territoryID, new HashMap<>()); //makes sure the Map for the territory exists
        return territoryAttackers.containsKey(territoryID) && territoryAttackers.get(territoryID).containsKey(playerID);  //attacker is already in the list
    }

    /**
     * Records a player as an attacker for a specific territory.
     *
     * This method adds the player's ID along with the defender's ID to the map of attackers for the specified territory.
     *
     * @param territoryID The ID of the territory where the attack is taking place.
     * @param playerID The UUID of the attacking player.
     * @param defenderID The UUID of the defending player.
     */
    private void addAttacker(int territoryID, UUID playerID, UUID defenderID) {
        territoryAttackers.get(territoryID).put(playerID, defenderID);
    }

    //calculates the amount of units a player has in one territory
    public boolean attackInvalid(UUID attackerID, UUID defenderID, int territoryId) {

        TerritoryGameState territory = getTerritoryGameState(territoryId, gameState);
        if (territory == null){
            return true;
        }

        UnitGameState unitGameStateAttacker = getUnitGameStateForPlayerInTerritory(attackerID, territory);
        UnitGameState unitGameStateDefender = getUnitGameStateForPlayerInTerritory(defenderID, territory);
        if (unitGameStateAttacker == null || unitGameStateDefender == null){
            return true;
        }

        if((unitGameStateAttacker.dumbas + unitGameStateAttacker.koobras + unitGameStateAttacker.toasts) <= 0) {
            return true;
        }

        if((unitGameStateDefender.dumbas + unitGameStateDefender.koobras + unitGameStateDefender.toasts) <= 0) {
            return true;
        }

        return false;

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
     * Retrieves the game state of a unit for a specific player within a given territory.
     * <p>
     * This method iterates through all unit game states within the specified territory game state. It checks each unit to see if it belongs to
     * the player identified by the provided player ID. If a match is found, the corresponding unit game state is returned. If no matching unit
     * is found within the territory for the specified player, the method returns null.
     * </p>
     *
     * @param playerID the unique identifier of the player whose unit game state is being searched for
     * @param territoryGameState the game state of the territory being examined, which includes all units present
     * @return the game state of the player's unit in the specified territory, or null if no such unit exists
     */
    public UnitGameState getUnitGameStateForPlayerInTerritory(UUID playerID, TerritoryGameState territoryGameState){
        for (UnitGameState unitGameState: territoryGameState.units){
            if (unitGameState.playerID.equals(playerID)){
                return unitGameState;
            }
        }
        return null;
    }

    /**
     * Resolves all combat interactions across territories within the game state.
     *
     * This method iterates through each territory, evaluating and resolving combats based on the list of attackers, defenders, and the terrain type of each territory.
     * It computes the strength of each combatant, determines combat outcomes, and adjusts unit counts accordingly. Combat results, including unit losses and remaining units, are encapsulated
     * in an event message and broadcasted. Post-combat, the updated game state is saved and broadcasted to all players.
     */
    @Override
    public void resolve() {
        for (TerritoryGameState territory : gameState.territories){ //iterate over every territory in GameState
            logger.debug("Resolving fights for territory {}", territory.territoryID);
            int territoryID = territory.territoryID;
            TerrainType terrainType = territoryTerrainMap.get(territoryID); //get TerrainType
            Map<UUID, UUID> attackers = territoryAttackers.get(territoryID); //get list of attackers
            float territoryDanger = territoryDangerModifiers.get(terrainType);

            while (attackers != null && !attackers.isEmpty()){
                UUID weakestAttackerID = identifyWeakestAttacker(attackers, territory, terrainType); //identify the attacker with lowest armystrength
                UUID defenderID = attackers.get(weakestAttackerID);

                attackers.remove(weakestAttackerID);

                float attackerStrength = calculateArmyStrength(weakestAttackerID, territory, terrainType);
                float defenderStrength = calculateArmyStrength(defenderID, territory, terrainType);

                //no fight because someone doesn't have units
                if(attackerStrength <= 0 || defenderStrength <= 0) {
                    continue;
                }

                defenderStrength *= defenderModifier;

                float amount = attackerStrength - defenderStrength;
                double attackerLoss;
                double defenderLoss;

                if (amount > 0){
                    statService.notify(weakestAttackerID, PlayerStat.FIGHTS_WON, 1);
                    statService.notify(defenderID, PlayerStat.FIGHTS_LOST, 1);
                    attackerLoss = (winnerModifier - (amount/attackerStrength) * winnerModifier) * attackerStrength * territoryDanger;
                    defenderLoss = (loserModifier + (amount/defenderStrength) * (1 - loserModifier)) * defenderStrength * territoryDanger;
                } else {
                    statService.notify(weakestAttackerID, PlayerStat.FIGHTS_LOST, 1);
                    statService.notify(defenderID, PlayerStat.FIGHTS_WON, 1);
                    amount *= -1;
                    attackerLoss = (loserModifier + (amount/attackerStrength) * (1 - loserModifier)) * attackerStrength * territoryDanger;
                    defenderLoss = (winnerModifier - (amount/defenderStrength) * winnerModifier) * defenderStrength * territoryDanger;
                }

                attackerLoss = triangularDistribution(attackerLoss/2, attackerLoss, attackerLoss);
                defenderLoss = triangularDistribution(defenderLoss/2, defenderLoss, defenderLoss);

                //this actually changes the UnitGameState in TerritoryGameState to the correct amount of units after fight
                Map<UnitType, Integer> attackerUnitsRemoved = reduceUnits(attackerLoss, getUnitGameStateForPlayerInTerritory(weakestAttackerID, territory));
                Map<UnitType, Integer> defenderUnitsRemoved = reduceUnits(defenderLoss, getUnitGameStateForPlayerInTerritory(defenderID, territory));

                statService.notify(weakestAttackerID, PlayerStat.UNITS_LOST,
                        attackerUnitsRemoved.values().stream().reduce(0, Integer::sum));
                statService.notify(defenderID, PlayerStat.UNITS_LOST,
                        defenderUnitsRemoved.values().stream().reduce(0, Integer::sum));

                updateGameStateAfterFight(weakestAttackerID, territoryID, attackerUnitsRemoved);
                updateGameStateAfterFight(defenderID, territoryID, defenderUnitsRemoved);

                // Create and send OptFightEventMessage for this fight
                OptFightEventMessage fightEventMessage = new OptFightEventMessage();
                fightEventMessage.setTerritoryID(territoryID);
                fightEventMessage.setAttackerID(weakestAttackerID);
                fightEventMessage.setDefenderID(defenderID);
                fightEventMessage.setAttackerUnitsLost(attackerUnitsRemoved);
                fightEventMessage.setDefenderUnitsLost(defenderUnitsRemoved);
                fightEventMessage.setAttackerUnitsRemaining(getRemainingUnits(getUnitGameStateForPlayerInTerritory(weakestAttackerID, territory)));
                fightEventMessage.setDefenderUnitsRemaining(getRemainingUnits(getUnitGameStateForPlayerInTerritory(defenderID, territory)));

                territory.units.removeIf(unitGameState -> (unitGameState.toasts+unitGameState.dumbas+unitGameState.koobras) <= 0);

                broadcaster.broadcast(fightEventMessage);
            }

        }
        gameState.nextPhase = getNextPhase();
        gameRepository.saveGameState(gameState);
//        broadcaster.broadcast(gameRepository.getGameState());
    }

    /**
     * Identifies the weakest attacker in a given territory based on army strength.
     *
     * This method evaluates the combat strength of each attacker in a specific territory, considering the terrain type's influence on combat efficacy.
     * It iterates over the attackers, calculating each one's strength, and identifies the attacker with the lowest strength.
     *
     * @param attackers A map of attacker IDs to their respective defender IDs in the territory.
     * @param territory The current territory game state being evaluated.
     * @param terrainType The type of terrain of the territory, which affects combat calculations.
     * @return UUID The UUID of the weakest attacker, or null if there are no attackers.
     */
    public UUID identifyWeakestAttacker(Map<UUID, UUID> attackers, TerritoryGameState territory, TerrainType terrainType) {
        UUID weakest = null;
        Character smolCharacter = null;
        float lowestStrength = Float.MAX_VALUE;
        for (UUID attackerID : attackers.keySet()) {
            float strength = calculateArmyStrength(attackerID, territory, terrainType);
            if (strength < lowestStrength) {
                lowestStrength = strength;
                weakest = attackerID;
                smolCharacter = totallyConvenientWorkaroundForAttackCharacter.get(attackerID);
            }
            if(smolCharacter != null && strength == lowestStrength
                    && totallyConvenientWorkaroundForAttackCharacter.get(attackerID).compareTo(smolCharacter) < 0
            ) {
                lowestStrength = strength;
                weakest = attackerID;
                smolCharacter = totallyConvenientWorkaroundForAttackCharacter.get(attackerID);
            }

        }
        return weakest;
    }

    /**
     * Calculates the total combat strength of a player's army in a specific territory, accounting for terrain modifiers.
     *
     * This method computes the strength of each unit type a player has in a territory and adjusts this based on terrain-specific modifiers that influence combat effectiveness.
     * It aggregates the adjusted strengths of all unit types to provide a total army strength.
     *
     * @param playerId The UUID of the player whose army strength is being calculated.
     * @param territory The TerritoryGameState that contains details about the units present.
     * @param terrainType The type of terrain of the territory, which affects unit strength calculations.
     * @return float The total computed strength of the player's army in the territory.
     */
    public float calculateArmyStrength(UUID playerId, TerritoryGameState territory, TerrainType terrainType) {
        float totalStrength = 0;
        UnitGameState unitState = getUnitGameStateForPlayerInTerritory(playerId, territory);
        if (unitState != null && territoryModifiers.containsKey(terrainType)) {
            Map<UnitType, Float> modifiersForTerrain = territoryModifiers.get(terrainType);

            //toasts
            if (modifiersForTerrain.containsKey(UnitType.TOASTS)) {
                float toastsStrength = unitPower.get(UnitType.TOASTS) * unitState.toasts;
                totalStrength += toastsStrength * modifiersForTerrain.get(UnitType.TOASTS);
            }
            //dumbas
            if (modifiersForTerrain.containsKey(UnitType.DUMBAS)) {
                float dumbasStrength = unitPower.get(UnitType.DUMBAS) * unitState.dumbas;
                totalStrength += dumbasStrength * modifiersForTerrain.get(UnitType.DUMBAS);
            }
            //koobras
            if (modifiersForTerrain.containsKey(UnitType.KOOBRAS)) {
                float koobrasStrength = unitPower.get(UnitType.KOOBRAS) * unitState.koobras;
                totalStrength += koobrasStrength * modifiersForTerrain.get(UnitType.KOOBRAS);
            }
        }
        return totalStrength;
    }

    /**
     * Generates a random number following a triangular distribution between specified bounds.
     *
     * This method generates a random number between 'a' and 'c' with a peak at 'b', creating a triangular distribution.
     * The probability density function is highest at 'b' and decreases linearly towards 'a' and 'c'.
     *
     * @param a The lower bound of the distribution.
     * @param b The peak value of the distribution.
     * @param c The upper bound of the distribution.
     * @return double A random number following a triangular distribution.
     */
    public double triangularDistribution(double a, double b, double c) {
        double F = (c - a) / (b - a);
        double rand = Math.random();
        if (rand < F) {
            return a + Math.sqrt(rand * (b - a) * (c - a));
        } else {
            return b - Math.sqrt((1 - rand) * (b - a) * (b - c));
        }
    }

    /**
     * Removes units from an army based on a given loss value, using a round-robin approach.
     *
     * This method removes units from an army according to a specified loss value, utilizing a round-robin strategy.
     * It iterates through the unit types in order of decreasing strength, removing units from each type proportionally to their strength until the loss value is depleted.
     * The removed units are tracked and returned as a map detailing the number of units removed per unit type.
     *
     * @param armyLoss The amount of army strength to be removed.
     * @param army The current state of the army from which units will be removed.
     * @return Map<UnitType, Integer> A map containing the number of units removed for each unit type.
     */
    public Map<UnitType, Integer> reduceUnits(double armyLoss, UnitGameState army) {
        Map<UnitType, Integer> units = new HashMap<>();
        units.put(UnitType.TOASTS, army.toasts);
        units.put(UnitType.DUMBAS, army.dumbas);
        units.put(UnitType.KOOBRAS, army.koobras);

        Map<UnitType, Integer> unitsRemoved = new HashMap<>();  //saves the amount of removed Units
        unitsRemoved.put(UnitType.TOASTS, 0);
        unitsRemoved.put(UnitType.DUMBAS, 0);
        unitsRemoved.put(UnitType.KOOBRAS, 0);

        // list of Units sorted from strongest to weakest fightingPower
        List<UnitType> unitOrder = Arrays.asList(UnitType.KOOBRAS, UnitType.DUMBAS, UnitType.TOASTS);
        unitOrder.sort((a, b) -> unitPower.get(b) - unitPower.get(a));

        while (armyLoss > 0) {
            double smallestStrength = Double.MAX_VALUE;

            for (UnitType currentUnit : unitOrder) {
                if (units.get(currentUnit) > 0) {
                    double unitStrength = unitPower.get(currentUnit);
                    smallestStrength = Math.min(smallestStrength, unitStrength);

                    if (armyLoss >= unitStrength) {
                        armyLoss -= unitStrength;
                        units.put(currentUnit, units.get(currentUnit) - 1);
                        unitsRemoved.put(currentUnit, unitsRemoved.get(currentUnit) + 1);
                    }
                }
            }

            if (armyLoss > 0 && armyLoss < smallestStrength) {
                // break if remaining loss is smaller than smallest remaining fightingPower
                break;
            }
        }
        return unitsRemoved;
    }

    /**
     * Updates the game state after a fight.
     *
     * This method adjusts the unit counts for a specific player in both the territory and player game states following a fight.
     * It iterates through the territories to find the relevant territory and updates the unit counts accordingly.
     * It then locates the player in the player game state and updates their unit counts as well.
     *
     * @param playerId The UUID of the player whose units need to be updated.
     * @param territoryId The ID of the territory where the combat occurred.
     * @param unitsRemoved A map detailing the number of units removed for each unit type during the combat.
     */
    private void updateGameStateAfterFight(UUID playerId, int territoryId, Map<UnitType, Integer> unitsRemoved) {
        // actualizes units in UnitGameState
        for (TerritoryGameState territoryGameState : gameState.territories) {
            if (territoryGameState.territoryID == territoryId) {

                for (UnitGameState unitState : territoryGameState.units) {
                    if (unitState.playerID.equals(playerId)) {
                        logger.debug("Units Lost {}", unitsRemoved.toString());
                        updateUnitGameState(unitState, unitsRemoved);
                        break;
                    }
                }
            }
        }

        // actualized units in PlayerGameState
        for (PlayerGameState player : gameState.players) {
            if (player.playerID.equals(playerId)) {
                updatePlayerUnits(player, unitsRemoved);
                break;
            }
        }
    }

    /**
     * Updates the unit game state after a fight by subtracting the removed units.
     *
     * @param unitState The unit game state to be updated.
     * @param unitsRemoved A map detailing the number of units removed for each unit type during the combat.
     */
    private void updateUnitGameState(UnitGameState unitState, Map<UnitType, Integer> unitsRemoved) {
        unitState.toasts -= unitsRemoved.getOrDefault(UnitType.TOASTS, 0);
        unitState.dumbas -= unitsRemoved.getOrDefault(UnitType.DUMBAS, 0);
        unitState.koobras -= unitsRemoved.getOrDefault(UnitType.KOOBRAS, 0);
    }

    /**
     * Updates the total unit counts for a player after a combat engagement by subtracting the removed units.
     *
     * @param player The player game state whose unit counts need to be updated.
     * @param unitsRemoved A map detailing the number of units removed for each unit type during the combat.
     */
    private void updatePlayerUnits(PlayerGameState player, Map<UnitType, Integer> unitsRemoved) {
        player.unitsAll.computeIfPresent(UnitType.TOASTS, (key, value) -> value - unitsRemoved.getOrDefault(UnitType.TOASTS, 0));
        player.unitsAll.computeIfPresent(UnitType.DUMBAS, (key, value) -> value - unitsRemoved.getOrDefault(UnitType.DUMBAS, 0));
        player.unitsAll.computeIfPresent(UnitType.KOOBRAS, (key, value) -> value - unitsRemoved.getOrDefault(UnitType.KOOBRAS, 0));
    }

    /**
     * Retrieves the remaining units for a unit game state.
     *
     * @param unitState The unit game state from which to retrieve the remaining units.
     * @return Map<UnitType, Integer> A map containing the remaining counts of each unit type in the unit game state.
     */
    private Map<UnitType, Integer> getRemainingUnits(UnitGameState unitState) {
        Map<UnitType, Integer> remainingUnits = new HashMap<>();
        remainingUnits.put(UnitType.TOASTS, unitState.toasts);
        remainingUnits.put(UnitType.DUMBAS, unitState.dumbas);
        remainingUnits.put(UnitType.KOOBRAS, unitState.koobras);
        return remainingUnits;
    }

    public void debugOnlyPutTotally(UUID id, Character character) {
        this.totallyConvenientWorkaroundForAttackCharacter.put(id,character);
    }

    public float debugOnlyGetUnitPower(UnitType unitType){
        return this.unitPower.get(unitType);
    }

    public void debugOnlyPutAttacker(int territoryId, UUID attackerId, UUID defenderId) {
        territoryAttackers.put(territoryId, new HashMap<>());
        territoryAttackers.get(territoryId).put(attackerId, defenderId);
    }

}
