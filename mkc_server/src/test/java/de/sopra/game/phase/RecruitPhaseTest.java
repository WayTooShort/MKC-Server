package de.sopra.game.phase;

import de.sopra.entity.config.*;
import de.sopra.entity.gamestate.GameState;
import de.sopra.entity.gamestate.PlayerGameState;
import de.sopra.entity.gamestate.TerritoryGameState;
import de.sopra.entity.gamestate.UnitGameState;
import de.sopra.game.observer.Broadcaster;
import de.sopra.game.repository.GameRepository;
import de.sopra.game.service.StatService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

public class RecruitPhaseTest {

//checkCoins
    @Test
    public void testCheckCoins() {
        UUID playerID = UUID.randomUUID();

        // Mock the game state and the necessary components
        GameRepository gameRepository = Mockito.mock(GameRepository.class);
        Broadcaster broadcaster = Mockito.mock(Broadcaster.class);
        StatService statService = Mockito.mock(StatService.class);
        GameState gameState = new GameState();

        // Setup the player with an initial amount of coins
        PlayerGameState player = new PlayerGameState();
        player.playerID = playerID;
        player.setPlayerCoins(100);  // Player has 100 coins

        // Set up game state
        ArrayList<PlayerGameState> players = new ArrayList<>();
        players.add(player);
        gameState.setPlayers(players);

        // Set game state in the repository
        when(gameRepository.getGameState()).thenReturn(gameState);

        // Setup the gameConfig with default values
        GameConfig gameConfig = new GameConfig();
        gameConfig.units = new UnitGameConfig[] {
                new UnitGameConfig(UnitType.TOASTS.toString(), 50, 10, 100),
                new UnitGameConfig(UnitType.DUMBAS.toString(), 40, 15, 90),
                new UnitGameConfig(UnitType.KOOBRAS.toString(), 60, 20, 110)
        };

        // Setup boardConfig with necessary defaults (if needed by RecruitPhase)
        BoardConfig boardConfig = new BoardConfig();
        // Assume some setup here if needed

        // Mocking the repository methods to return the mock configs
        when(gameRepository.getGameConfig()).thenReturn(gameConfig);
        when(gameRepository.getBoardConfig()).thenReturn(boardConfig);

        // Initialize the RecruitPhase with the mocked repository
        RecruitPhase recruitPhase = new RecruitPhase(gameRepository, broadcaster, statService);

        // Total cost of the units the player wants to recruit
        int totalCost = 95;

        // Act
        boolean hasEnoughCoins = recruitPhase.checkCoins(playerID, totalCost);

        // Assert
        assertTrue(hasEnoughCoins, "Player should have enough coins to recruit the units");

        // Test for a case where the player does not have enough coins
        totalCost = 105;  // Cost is greater than the player's coin amount
        hasEnoughCoins = recruitPhase.checkCoins(playerID, totalCost);

        // Assert
        assertFalse(hasEnoughCoins, "Player should not have enough coins to recruit the units");
    }

    //checkCapacity()
    @Test
    public void testCheckCapacity() {
        UUID playerID = UUID.randomUUID();

        // Mock the game state and the necessary components
        GameRepository gameRepository = Mockito.mock(GameRepository.class);
        Broadcaster broadcaster = Mockito.mock(Broadcaster.class);
        StatService statService = Mockito.mock(StatService.class);
        GameState gameState = new GameState();

        // Setup boardConfig with necessary defaults (if needed by RecruitPhase)
        BoardConfig boardConfig = new BoardConfig();
        boardConfig.territories = new Territory[1]; // Assumption that the array must be initialised in this way
        boardConfig.territories[0] = new Territory(); // Create a territory
        boardConfig.territories[0].id = 1; // Set the ID of the territory
        boardConfig.territories[0].goldMine = false; // Indication of whether it has a gold mine


        // Setup the territories in the game state
        TerritoryGameState territory = new TerritoryGameState();
        territory.territoryID = 1;
        territory.conquered = playerID.toString(); // Assuming the territory is conquered by the player
        territory.units = new ArrayList<>(); // Assume this territory starts with no units for simplicity

        ArrayList<TerritoryGameState> territories = new ArrayList<>();
        territories.add(territory);
        gameState.setTerritories(territories);

        // Setup the player with an initial amount of coins
        PlayerGameState player = new PlayerGameState();
        player.playerID = playerID;
        player.setPlayerCoins(100);  // Player has 100 coins

        // Set up game state
        ArrayList<PlayerGameState> players = new ArrayList<>();
        players.add(player);
        gameState.setPlayers(players);

        // Set game state in the repository
        when(gameRepository.getGameState()).thenReturn(gameState);

        // Setup the gameConfig with default values
        GameConfig gameConfig = new GameConfig();
        gameConfig.units = new UnitGameConfig[]{
                new UnitGameConfig(UnitType.TOASTS.toString(), 50, 10, 100),
                new UnitGameConfig(UnitType.DUMBAS.toString(), 40, 15, 90),
                new UnitGameConfig(UnitType.KOOBRAS.toString(), 60, 20, 110)
        };
        gameConfig.maxUnitThreshold = 10; // maximum capacity for non-gold mine territories
        gameConfig.maxUnitThresholdGoldMine = 20; // maximum capacity for gold mine territories

        // Mocking the repository methods to return the mock configs
        when(gameRepository.getGameConfig()).thenReturn(gameConfig);

        // Assume some setup for boardConfig if necessary
        when(gameRepository.getBoardConfig()).thenReturn(boardConfig);

        // Initialize the RecruitPhase with the mocked repository
        RecruitPhase recruitPhase = new RecruitPhase(gameRepository, broadcaster, statService);

        // Act: Attempt to add 5 units to the territory
        boolean hasCapacity = recruitPhase.checkCapacity(playerID, territory.territoryID, 5);

        // Assert: Check if the territory can handle 5 more units
        assertTrue(hasCapacity, "Territory should have the capacity to recruit 5 units");

        // Act: Attempt to add 11 units to the territory
        hasCapacity = recruitPhase.checkCapacity(playerID, territory.territoryID, 11);

        // Assert: Check if the territory can handle 11 more units
        assertFalse(hasCapacity, "Territory should not have the capacity to recruit 11 units due to capacity constraints");
    }

    //calculateTotalCost
    @Test
    public void test_calculateTotalCost() {
        UUID playerID = UUID.randomUUID();
        PlayerGameState player = new PlayerGameState();
        player.playerID = UUID.randomUUID();
        player.setPlayerCoins(10);

        TerritoryGameState territoryGameState = new TerritoryGameState();
        UnitGameState unitGameState = new UnitGameState(playerID, 1, 2, 3);

        ArrayList<UnitGameState> unitsList = new ArrayList<>();
        unitsList.add(unitGameState);
        territoryGameState.setUnits(unitsList);
        ArrayList<PlayerGameState> players = new ArrayList<>();
        players.add(player);
        ArrayList<TerritoryGameState> territories = new ArrayList<>();

        Broadcaster broadcaster = Mockito.mock(Broadcaster.class);
        StatService statService = Mockito.mock(StatService.class);
        GameRepository gameRepository = Mockito.mock(GameRepository.class);

        GameState gameState = new GameState(0, Phase.MOVEMENT, UUID.randomUUID(), false, players, territories);
        gameState.setPlayers(players);
        gameState.setTerritories(territories);
        // Setup gameConfig
        GameConfig gameConfig = new GameConfig();
        gameConfig.units = new UnitGameConfig[]{
                new UnitGameConfig(UnitType.TOASTS.toString(), 50, 10, 100),
                new UnitGameConfig(UnitType.DUMBAS.toString(), 40, 15, 90),
                new UnitGameConfig(UnitType.KOOBRAS.toString(), 60, 20, 110)
        };
        when(gameRepository.getGameState()).thenReturn(gameState);
        when(gameRepository.getGameConfig()).thenReturn(gameConfig);
        // Arrange
        RecruitPhase recruitPhase = new RecruitPhase(gameRepository, broadcaster, statService);
        Map<UnitType, Integer> unitsToRecruit = new HashMap<>();
        unitsToRecruit.put(UnitType.TOASTS, 2);
        unitsToRecruit.put(UnitType.DUMBAS, 3);
        unitsToRecruit.put(UnitType.KOOBRAS, 1);

        // Act
        int totalCost = recruitPhase.calculateTotalCost(unitsToRecruit);

        // Assert
        assertEquals(280, totalCost);
    }

    //countUnitsPerPlayerInTerritory
    @Test
    public void test_correct_number_of_units() {
        UUID playerID = UUID.randomUUID();  // This is the ID to be used for creating unitGameState and querying.

        // Setting up player and player state
        PlayerGameState player = new PlayerGameState();
        player.playerID = playerID;  // Use the same playerID for the player and unitGameState
        player.setPlayerCoins(10);

        // Setup TerritoryGameState
        int territoryId = 1;  // Define a territory ID
        TerritoryGameState territory = new TerritoryGameState();
        territory.territoryID = territoryId;  // Ensure territoryID is set
        territory.conquered = playerID.toString();  // The territory is conquered by the player
        UnitGameState unitGameState = new UnitGameState(playerID, 1, 2, 3);
        ArrayList<UnitGameState> unitsList = new ArrayList<>();
        unitsList.add(unitGameState);
        territory.setUnits(unitsList);  // Set units to the territory

        // Setup GameState
        ArrayList<TerritoryGameState> territories = new ArrayList<>();
        territories.add(territory);  // Add the configured territory to the list
        GameState gameState = new GameState(0, Phase.MOVEMENT, UUID.randomUUID(), false, new ArrayList<>(), territories);
        gameState.setTerritories(territories);  // Set territories in the game state

        // Mock dependencies
        Broadcaster broadcaster = Mockito.mock(Broadcaster.class);
        StatService statService = Mockito.mock(StatService.class);
        GameRepository gameRepository = Mockito.mock(GameRepository.class);

        // Setup gameConfig
        GameConfig gameConfig = new GameConfig();
        gameConfig.units = new UnitGameConfig[]{
                new UnitGameConfig(UnitType.TOASTS.toString(), 50, 10, 100),
                new UnitGameConfig(UnitType.DUMBAS.toString(), 40, 15, 90),
                new UnitGameConfig(UnitType.KOOBRAS.toString(), 60, 20, 110)
        };
        when(gameRepository.getGameState()).thenReturn(gameState);
        when(gameRepository.getGameConfig()).thenReturn(gameConfig);

        RecruitPhase recruitPhase = new RecruitPhase(gameRepository, broadcaster, statService);

        // Execute and assert
        int result = recruitPhase.countUnitsPerPlayerInTerritory(playerID, territoryId);
        assertEquals(6, result);
    }

    //getTerritoryGameState
    @Test
    public void test_valid_territoryId_and_gameState() {
        UUID playerID = UUID.randomUUID();  // This is the ID to be used for creating unitGameState and querying.

        // Setting up player and player state
        PlayerGameState player = new PlayerGameState();
        player.playerID = playerID;  // Use the same playerID for the player and unitGameState
        player.setPlayerCoins(10);

        // Setup TerritoryGameState
        int territoryId = 1;  // Define a territory ID
        TerritoryGameState territory = new TerritoryGameState(1, "player1", false, new ArrayList<>());
        territory.territoryID = territoryId;  // Ensure territoryID is set
        territory.conquered = playerID.toString();  // The territory is conquered by the player
        UnitGameState unitGameState = new UnitGameState(playerID, 1, 2, 3);
        ArrayList<UnitGameState> unitsList = new ArrayList<>();
        unitsList.add(unitGameState);
        territory.setUnits(unitsList);  // Set units to the territory

        // Setup GameState
        ArrayList<TerritoryGameState> territories = new ArrayList<>();
        territories.add(territory);  // Add the configured territory to the list
        GameState gameState = new GameState(0, Phase.MOVEMENT, UUID.randomUUID(), false, new ArrayList<>(), territories);
        gameState.setTerritories(territories);  // Set territories in the game state

        Broadcaster broadcaster = Mockito.mock(Broadcaster.class);
        StatService statService = Mockito.mock(StatService.class);
        GameRepository gameRepository = Mockito.mock(GameRepository.class);
        // Arrange

        GameConfig gameConfig = new GameConfig();
        gameConfig.units = new UnitGameConfig[]{
                new UnitGameConfig(UnitType.TOASTS.toString(), 50, 10, 100),
                new UnitGameConfig(UnitType.DUMBAS.toString(), 40, 15, 90),
                new UnitGameConfig(UnitType.KOOBRAS.toString(), 60, 20, 110)
        };
        when(gameRepository.getGameState()).thenReturn(gameState);
        when(gameRepository.getGameConfig()).thenReturn(gameConfig);

        // Act
        RecruitPhase recruitPhase = new RecruitPhase(gameRepository, broadcaster, statService);

        TerritoryGameState result = recruitPhase.getTerritoryGameState(1, gameState);

        // Assert
        assertEquals(territory, result);
    }

    // getUnitsPerPlayerInTerritory
    // should return the correct UnitGameState when the playerID matches one of the UnitGameState's playerID in the TerritoryGameState's units list
    @Test
    public void test_return_correct_UnitGameState_when_playerID_matches() {
        UUID playerID = UUID.randomUUID();
        PlayerGameState player = new PlayerGameState();
        player.playerID = UUID.randomUUID();
        player.setPlayerCoins(10);

        TerritoryGameState territoryGameState = new TerritoryGameState();
        UnitGameState unitGameState = new UnitGameState(playerID, 1, 2, 3);

        ArrayList<UnitGameState> unitsList = new ArrayList<>();
        unitsList.add(unitGameState);
        territoryGameState.setUnits(unitsList);
        ArrayList<PlayerGameState> players = new ArrayList<>();
        players.add(player);
        ArrayList<TerritoryGameState> territories = new ArrayList<>();

        Broadcaster broadcaster = Mockito.mock(Broadcaster.class);
        StatService statService = Mockito.mock(StatService.class);
        GameRepository gameRepository = Mockito.mock(GameRepository.class);

        GameState gameState = new GameState(0, Phase.MOVEMENT, UUID.randomUUID(), false, players, territories);
        gameState.setPlayers(players);
        gameState.setTerritories(territories);
        // Setup gameConfig
        GameConfig gameConfig = new GameConfig();
        gameConfig.units = new UnitGameConfig[]{
                new UnitGameConfig(UnitType.TOASTS.toString(), 50, 10, 100),
                new UnitGameConfig(UnitType.DUMBAS.toString(), 40, 15, 90),
                new UnitGameConfig(UnitType.KOOBRAS.toString(), 60, 20, 110)
        };
        when(gameRepository.getGameState()).thenReturn(gameState);
        when(gameRepository.getGameConfig()).thenReturn(gameConfig);

        RecruitPhase recruitPhase = new RecruitPhase(gameRepository, broadcaster, statService);
        UnitGameState result = recruitPhase.getUnitsPerPlayerInTerritory(playerID, territoryGameState);

        assertEquals(unitGameState, result);
    }

    @Test
    public void testHasGoldMine() {

        // Mock the game state and the necessary components
        GameRepository gameRepository = Mockito.mock(GameRepository.class);
        Broadcaster broadcaster = Mockito.mock(Broadcaster.class);
        StatService statService = Mockito.mock(StatService.class);

        // Setup the gameConfig with default values
        GameConfig gameConfig = new GameConfig();
        gameConfig.units = new UnitGameConfig[]{
                new UnitGameConfig(UnitType.TOASTS.toString(), 50, 10, 100),
                new UnitGameConfig(UnitType.DUMBAS.toString(), 40, 15, 90),
                new UnitGameConfig(UnitType.KOOBRAS.toString(), 60, 20, 110)
        };
        gameConfig.maxUnitThreshold = 10; // maximum capacity for non-gold mine territories
        gameConfig.maxUnitThresholdGoldMine = 20; // maximum capacity for gold mine territories

        // Setup boardConfig with necessary defaults
        BoardConfig boardConfig = new BoardConfig();
        boardConfig.territories = new Territory[2];
        boardConfig.territories[0] = new Territory();
        boardConfig.territories[0].id = 1;
        boardConfig.territories[0].goldMine = false; // First territory does not have a gold mine
        boardConfig.territories[1] = new Territory();
        boardConfig.territories[1].id = 2;
        boardConfig.territories[1].goldMine = true; // Second territory has a gold mine

        // Mocking the repository methods to return the mock configs
        when(gameRepository.getGameConfig()).thenReturn(gameConfig);
        when(gameRepository.getBoardConfig()).thenReturn(boardConfig);

        // Initialize the RecruitPhase with the mocked repository
        RecruitPhase recruitPhase = new RecruitPhase(gameRepository, broadcaster, statService);

        // Act and Assert: Check if the territories are correctly identified as having or not having a gold mine
        assertFalse(recruitPhase.hasGoldMine(1), "Territory 1 should not have a gold mine");
        assertTrue(recruitPhase.hasGoldMine(2), "Territory 2 should have a gold mine");

        // Additional test for a non-existent territory
        assertFalse(recruitPhase.hasGoldMine(3), "Non-existent territory should not have a gold mine");
    }

}