package de.sopra.game.phase;

import de.sopra.entity.config.GameConfig;
import de.sopra.entity.config.Phase;
import de.sopra.entity.config.UnitType;
import de.sopra.entity.connection.GameConnection;
import de.sopra.entity.gamestate.GameState;
import de.sopra.entity.gamestate.PlayerGameState;
import de.sopra.entity.gamestate.TerritoryGameState;
import de.sopra.entity.messages.server.game.OptSupplyEventMessage;
import de.sopra.entity.messages.server.game.PlayerSupply;
import de.sopra.entity.messages.server.general.ErrorMessage;
import de.sopra.entity.messages.server.general.InvalidMessage;
import de.sopra.entity.messages.server.stats.PlayerStat;
import de.sopra.game.repository.GameRepository;
import de.sopra.entity.messages.server.general.MessageType;
import de.sopra.entity.messages.server.general.ServerMessage;
import de.sopra.game.observer.Broadcaster;
import de.sopra.game.service.StatService;
import de.sopra.util.Errors;

import java.util.ArrayList;

/**
 * Represents the supply phase of the game, where players get their coins.
 *
 */

public class SupplyPhase implements GamePhase {

    //final MessageType allowedMessageType = null;
    GameConfig gameConfig;
    private final GameRepository gameRepository;
    private final Broadcaster broadcaster;
    private final StatService statService;
    private GameState updatedGameState;
    private OptSupplyEventMessage updatedOptMessage;

    /**
     * Constructs a new instance of the SupplyPhase.
     *
     * @param gameRepository the GameRepository object managing game data.
     * @param broadcaster the Broadcaster object for broadcasting messages.
     * @param statService the StatService object for managing player statistics.
     */
    public SupplyPhase(GameRepository gameRepository, Broadcaster broadcaster, StatService statService) {
        this.gameRepository = gameRepository;
        this.broadcaster = broadcaster;
        this.gameConfig = gameRepository.getGameConfig();
        this.statService = statService;
    }

    /**
     * Moves the game to the next phase.
     *
     * @return a new instance of the next game phase.
     */
    @Override
    public GamePhase nextPhase() {
        return new RecruitPhase(gameRepository, broadcaster, statService);
    }

    /**
     * Retrieves the current game phase.
     *
     * @return the current game phase.
     */
    @Override
    public Phase getPhase() {
        return Phase.SUPPLY;
    }

    /**
     * Retrieves the next game phase.
     *
     * @return the next game phase.
     */
    @Override
    public Phase getNextPhase() {
        return Phase.RECRUIT;
    }

    /**
     * Determines whether a certain message type is allowed.
     *
     * @param messageType the type of the message.
     * @return true if the message type is allowed, false otherwise.
     */
    @Override
    public boolean allowedMessage(MessageType messageType) {
        return false;
    }

    /**
     * Retrieves the timeout duration for handling messages.
     *
     * @return the timeout duration in milliseconds.
     */
    @Override
    public long getTimeout() {
        return 1L;
    }

    /**
     * Handles incoming messages from clients.
     *
     * @param jsonMessage the JSON message received from the client.
     * @param messageType the type of the message received.
     * @param gameConnection the GameConnection object representing the connection with the client.
     * @return a ServerMessage response, or null if no response is generated.
     */
    @Override
    public ServerMessage onMessage(String jsonMessage, MessageType messageType, GameConnection gameConnection) {
        if(messageType == MessageType.FIGHT_REQUEST) {
            return new ErrorMessage(Errors.PHASE_ENDED.MESSAGE);
        }
        return new InvalidMessage(jsonMessage);
    }


    /**
     * Resolves the game turn by calculating game state changes, broadcasting optional supply event messages, and saving the updated game state.
     */
    @Override
    public void resolve() {
        calculate();

        GameState updatedGameState = getUpdatedGameState();
        OptSupplyEventMessage optSupplyEventMessage = getOptMessage();

        gameRepository.saveGameState(updatedGameState);
        gameRepository.saveOptSupplyEventMessage(optSupplyEventMessage);
        broadcaster.broadcast(optSupplyEventMessage);
//        broadcaster.broadcast(updatedGameState);
    }

    /**
     * Calculates various aspects of the game state including player income, maintenance costs, and updates the game state accordingly.
     */
    public void calculate() {
        GameState gameState = gameRepository.getGameState();
        gameState.nextPhase = getNextPhase();
        OptSupplyEventMessage optSupplyEventMessage = new OptSupplyEventMessage();

        ArrayList<TerritoryGameState> territories = gameState.territories;
        ArrayList<PlayerGameState> players = gameState.players;
        for (PlayerGameState player : players) {
            int coinsAtStart = player.playerCoins;
            PlayerSupply playerSupply = new PlayerSupply();
            int income = calculateIncomeForPlayer(player, territories);
            playerSupply.coinsGained = income;
            player.playerCoins += income;
            statService.notify(player.playerID, PlayerStat.GOLD_TOTAL, playerSupply.coinsGained);
            int totalMaintenance = deductMaintenanceCosts(player);
            playerSupply.coinsGained -= totalMaintenance;
            player.playerCoins -= totalMaintenance;
            if (player.playerCoins < 0) {
                player.playerCoins = 0;
                playerSupply.desertation = true;
            }
            if(playerSupply.coinsGained + coinsAtStart < 0) {
                playerSupply.coinsGained = -coinsAtStart;
            }
            optSupplyEventMessage.playerSupply.put(player.playerID, playerSupply);
        }
        updatedGameState = gameState;
        updatedOptMessage = optSupplyEventMessage;
    }

    /**
     * Retrieves the updated game state.
     *
     * @return the updated game state.
     */
    public GameState getUpdatedGameState() {
        return updatedGameState;
    }

    /**
     * Retrieves the optional supply event message.
     *
     * @return the optional supply event message.
     */
    public OptSupplyEventMessage getOptMessage() {
        return updatedOptMessage;
    }

    /**
     * Calculates the income for a player based on the territories they own.
     *
     * @param player the PlayerGameState object representing the player.
     * @param territories an array of TerritoryGameState objects representing the game territories.
     * @return the total income for the player.
     */
    public int calculateIncomeForPlayer(PlayerGameState player, ArrayList<TerritoryGameState> territories) {
        int totalIncome = 0;
        int territoryIncome = 0;
        for (TerritoryGameState territory : territories) {
            if (territory.conquered.equals(player.playerID.toString())) {
                if (territory.goldMine) { // Checks if the territory contains a gold mine
                    territoryIncome = gameConfig.coinsPerTerritoryGoldMine;
                } else {
                    territoryIncome = gameConfig.coinsPerTerritory; // Standard coin income from configuration
                }
                totalIncome += territoryIncome;
            }
        }
        return totalIncome;
    }

    /**
     * Deducts maintenance costs for the player's units.
     *
     * @param player the PlayerGameState object representing the player.
     * @return the total maintenance costs deducted from the player's resources.
     */
    public int deductMaintenanceCosts(PlayerGameState player) {
        int costTOASTS = 0, costDUMBAS = 0, costKOOBRAS = 0;
        for (int n = 0; n < gameConfig.units.length; n++)  {
            if (gameConfig.units[n].name.equals(UnitType.TOASTS.toString())) {
                costTOASTS = gameConfig.units[n].maintenanceCost;
            }
            if (gameConfig.units[n].name.equals(UnitType.DUMBAS.toString())) {
                costDUMBAS = gameConfig.units[n].maintenanceCost;
            }
            if (gameConfig.units[n].name.equals(UnitType.KOOBRAS.toString())) {
                costKOOBRAS = gameConfig.units[n].maintenanceCost;
            }
        }
        int totalMaintenance = (player.unitsAll.getOrDefault(UnitType.TOASTS, 0) * costTOASTS)
                + (player.unitsAll.getOrDefault(UnitType.DUMBAS, 0) * costDUMBAS)
                + (player.unitsAll.getOrDefault(UnitType.KOOBRAS, 0) * costKOOBRAS);

        return totalMaintenance;
    }

}
