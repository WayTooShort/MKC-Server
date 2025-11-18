package de.sopra.game.phase;

import de.sopra.entity.config.*;
import de.sopra.entity.gamestate.GameState;
import de.sopra.entity.gamestate.PlayerGameState;
import de.sopra.entity.gamestate.TerritoryGameState;
import de.sopra.game.observer.Broadcaster;
import de.sopra.game.phase.SupplyPhase;

import de.sopra.game.repository.GameRepository;
import de.sopra.game.service.StatService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

public class SupplyPhaseTest {

    @Test
    void testCalculateIncomeForPlayer() {
        GameRepository gameRepository = Mockito.mock(GameRepository.class);
        Broadcaster broadcaster = Mockito.mock(Broadcaster.class);
        StatService statService = Mockito.mock(StatService.class);
        GameConfig gameConfig = new GameConfig ();
        PlayerGameState player = new PlayerGameState();
        player.playerID = UUID.randomUUID();

        TerritoryGameState territory1 = new TerritoryGameState();
        territory1.conquered = player.playerID.toString();
        territory1.goldMine = true;

        TerritoryGameState territory2 = new TerritoryGameState();
        territory2.conquered = player.playerID.toString();
        territory2.goldMine = false;

        ArrayList<TerritoryGameState> territories = new ArrayList<>();
        territories.add(territory1);
        territories.add(territory2);

        GameConfig config = new GameConfig();
        config.coinsPerTerritory = 1;
        config.coinsPerTerritoryGoldMine = 2;

        when(gameRepository.getGameConfig()).thenReturn(config);
        SupplyPhase supplyPhase = new SupplyPhase(gameRepository, broadcaster, statService);

        int income = supplyPhase.calculateIncomeForPlayer(player, territories);
        assertEquals(3, income); // 2 + 1 = 3
    }
    @Test
    void testDeductMaintenanceCosts() {
        GameRepository gameRepository = Mockito.mock(GameRepository.class);
        Broadcaster broadcaster = Mockito.mock(Broadcaster.class);
        StatService statService = Mockito.mock(StatService.class);
        PlayerGameState player = new PlayerGameState();
        HashMap<UnitType, Integer> units = new HashMap<>();
        units.put(UnitType.TOASTS, 1);
        units.put(UnitType.DUMBAS, 2);
        units.put(UnitType.KOOBRAS, 3);
        player.unitsAll = units;

        GameConfig config = new GameConfig();
        config.units = new UnitGameConfig[] {
                new UnitGameConfig("TOASTS", 50, 10, 100),
                new UnitGameConfig("DUMBAS", 40, 15, 90),
                new UnitGameConfig("KOOBRAS", 60, 20, 110)
        };
        when(gameRepository.getGameConfig()).thenReturn(config);
        SupplyPhase supplyPhase = new SupplyPhase(gameRepository, broadcaster, statService);

        int costs = supplyPhase.deductMaintenanceCosts(player);
        assertEquals(10 * 1 + 15 * 2 + 20 * 3, costs); // 10 for TOASTS, 30 for DUMBAS, 60 for KOOBRAS = 100 total
    }
    @Test
    public void test_calculate_income_and_update_coins() {
        // Arrange
        GameRepository gameRepository = Mockito.mock(GameRepository.class);
        Broadcaster broadcaster = Mockito.mock(Broadcaster.class);
        StatService statService = Mockito.mock(StatService.class);

        PlayerGameState player1 = new PlayerGameState();
        player1.playerID = UUID.randomUUID();
        player1.setPlayerCoins(10);

        HashMap<UnitType, Integer> units = new HashMap<>();
        units.put(UnitType.TOASTS, 1);
        units.put(UnitType.DUMBAS, 2);
        units.put(UnitType.KOOBRAS, 3);
        player1.unitsAll = units;

        // Setting up GameConfig with units
        GameConfig gameConfig = new GameConfig();
        gameConfig.units = new UnitGameConfig[]{
                new UnitGameConfig(UnitType.TOASTS.toString(), 50, 10, 100),
                new UnitGameConfig(UnitType.DUMBAS.toString(), 40, 15, 90),
                new UnitGameConfig(UnitType.KOOBRAS.toString(), 60, 20, 110)
        };
        ArrayList<PlayerGameState> players = new ArrayList<>();
        players.add(player1);  // Add player1 to the list

        ArrayList<TerritoryGameState> territories = new ArrayList<>();
        GameState gameState = new GameState(0, Phase.RECRUIT, UUID.randomUUID(), false, players, territories);

        gameState.setPlayers(players);
        gameState.setTerritories(territories);

        when(gameRepository.getGameState()).thenReturn(gameState);
        when(gameRepository.getGameConfig()).thenReturn(gameConfig);

        SupplyPhase supplyPhase = Mockito.spy(new SupplyPhase(gameRepository, broadcaster, statService));

        // Mocking the deductMaintenanceCosts to return a specific value
        Mockito.doReturn(5).when(supplyPhase).deductMaintenanceCosts(player1);

        // Act
        supplyPhase.calculate();

        // Assert
        assertEquals(5, player1.getPlayerCoins()); // Starting coins 10 minus 5 maintenance
        // Verify that deductMaintenanceCosts was called
        Mockito.verify(supplyPhase).deductMaintenanceCosts(player1);
    }
}