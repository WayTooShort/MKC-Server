package de.sopra.game.phase;


import de.sopra.entity.config.*;
import de.sopra.entity.config.Character;
import de.sopra.entity.gamestate.GameState;
import de.sopra.entity.gamestate.TerritoryGameState;
import de.sopra.entity.gamestate.UnitGameState;
import de.sopra.game.observer.Broadcaster;
import de.sopra.game.repository.GameRepository;
import de.sopra.game.service.StatService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


public class FightPhaseTest {
    @Test
    public void testCheckAttacker() {
        UUID player1 = UUID.randomUUID();
        UUID player2 = UUID.randomUUID();
        int territoryId = 1;
        TerritoryGameState territory = new TerritoryGameState();
        territory.territoryID = territoryId;

        UnitGameState unitGameStateAttacker = new UnitGameState();
        unitGameStateAttacker.playerID =player1;

        UnitGameState unitGameStateDefender = new UnitGameState();
        unitGameStateDefender.playerID = player2;

        GameState gameState = new GameState();

        // Arrange Boardconfig
        BoardConfig boardConfig = new BoardConfig();
        Territory territory1 = new Territory(1,TerrainType.DESERT, false, false);
        boardConfig.territories = new Territory[]{territory1};
        // Arrange GameConfig
        GameConfig gameConfig = new GameConfig();
        gameConfig.territoryModifier = new HashMap<>();
        gameConfig.defenderModifier = 0.05f;
        gameConfig.winnerModifier = 0.05f;
        gameConfig.loserModifier = 0.05f;
        gameConfig.territoryDangerModifier = new HashMap<>();
        UnitGameConfig unitGameConfig = new UnitGameConfig("koobras", 4,6,3);
        gameConfig.units = new UnitGameConfig[]{unitGameConfig};
        Lobby lobby = new Lobby(UUID.randomUUID(), 8, 10, true, boardConfig, gameConfig);
        GameRepository gameRepository = new GameRepository(lobby);
        gameRepository.saveGameState(gameState);
        // Map
        Map<UUID, UUID> attacker = new HashMap<>();
        attacker.put(player1, player2);
        attacker.put(player2, player1);
        // Initialize phase to use boardconfig
        FightPhase fightPhase = new FightPhase(gameRepository, mock(Broadcaster.class), mock(StatService.class));
        fightPhase.debugOnlyPutAttacker(territoryId, player1, player2);
        FightPhase fightPhaseSpy = Mockito.spy(fightPhase);

        when(fightPhaseSpy.checkAttacker(territoryId, player1)).thenCallRealMethod();
        // Act
        boolean result = fightPhase.checkAttacker(territoryId, player1);

        assertTrue(result);
    }


    // Returns False when attacker and defender have no units in the territory
    @Test
    public void test_units_in_territory() {
        UUID attackerID = UUID.randomUUID();
        UUID defenderID = UUID.randomUUID();
        int territoryId = 1;

        TerritoryGameState territory = new TerritoryGameState();
        territory.territoryID = territoryId;
        territory.units = new ArrayList<>();

        UnitGameState unitGameStateAttacker = new UnitGameState();
        unitGameStateAttacker.playerID =attackerID;
        unitGameStateAttacker.dumbas = 1;
        unitGameStateAttacker.koobras = 0;
        unitGameStateAttacker.toasts = 0;

        UnitGameState unitGameStateDefender = new UnitGameState();
        unitGameStateDefender.playerID = defenderID;
        unitGameStateDefender.dumbas = 0;
        unitGameStateDefender.koobras = 0;
        unitGameStateDefender.toasts = 0;

        territory.units.add(unitGameStateAttacker);
        territory.units.add(unitGameStateDefender);
        GameState gameState = new GameState();
        gameState.territories = new ArrayList<>();
        gameState.territories.add(territory);
        // Arrange Boardconfig
        BoardConfig boardConfig = new BoardConfig();
        Territory territory1 = new Territory(1,TerrainType.DESERT, false, false);
        boardConfig.territories = new Territory[]{territory1};
        // Arrange GameConfig
        GameConfig gameConfig = new GameConfig();
        gameConfig.territoryModifier = new HashMap<>();
        gameConfig.defenderModifier = 0.05f;
        gameConfig.winnerModifier = 0.05f;
        gameConfig.loserModifier = 0.05f;
        gameConfig.territoryDangerModifier = new HashMap<>();
        UnitGameConfig unitGameConfig = new UnitGameConfig("koobras", 4,6,3);
        gameConfig.units = new UnitGameConfig[]{unitGameConfig};
        Lobby lobby = new Lobby(UUID.randomUUID(), 8, 10, true, boardConfig, gameConfig);
        GameRepository gameRepository = new GameRepository(lobby);
        gameRepository.saveGameState(gameState);
        // Initialize phase to use boardconfig
        FightPhase fightPhase = new FightPhase(gameRepository, mock(Broadcaster.class), mock(StatService.class));
        fightPhase.gameState = gameState;

        boolean result = fightPhase.attackInvalid(attackerID, defenderID, territoryId);

        assertTrue(result);
    }

    @Test
    public void testIdentifyWeakestAttacker() {
        UUID player1 = UUID.randomUUID();
        UUID player2 = UUID.randomUUID();
        int territoryId = 1;
        TerritoryGameState territory = new TerritoryGameState();
        territory.territoryID = territoryId;

        UnitGameState unitGameStateAttacker = new UnitGameState();
        unitGameStateAttacker.playerID =player1;

        UnitGameState unitGameStateDefender = new UnitGameState();
        unitGameStateDefender.playerID = player2;

        GameState gameState = new GameState();

        // Arrange Boardconfig
        BoardConfig boardConfig = new BoardConfig();
        Territory territory1 = new Territory(1,TerrainType.DESERT, false, false);
        boardConfig.territories = new Territory[]{territory1};
        // Arrange GameConfig
        GameConfig gameConfig = new GameConfig();
        gameConfig.territoryModifier = new HashMap<>();
        gameConfig.defenderModifier = 0.05f;
        gameConfig.winnerModifier = 0.05f;
        gameConfig.loserModifier = 0.05f;
        gameConfig.territoryDangerModifier = new HashMap<>();
        UnitGameConfig unitGameConfig = new UnitGameConfig("koobras", 4,6,3);
        gameConfig.units = new UnitGameConfig[]{unitGameConfig};
        Lobby lobby = new Lobby(UUID.randomUUID(), 8, 10, true, boardConfig, gameConfig);
        GameRepository gameRepository = new GameRepository(lobby);
        gameRepository.saveGameState(gameState);
        // Map
        Map<UUID, UUID> attacker = new HashMap<>();
        attacker.put(player1, player2);
        attacker.put(player2, player1);
        // Initialize phase to use boardconfig
        FightPhase fightPhase = new FightPhase(gameRepository, mock(Broadcaster.class), mock(StatService.class));
        fightPhase.debugOnlyPutTotally(player1, Character.BROWSER);
        fightPhase.debugOnlyPutTotally(player2, Character.MARIUS);
        FightPhase fightPhaseSpy = Mockito.spy(fightPhase);

        doReturn(1.0f).when(fightPhaseSpy).calculateArmyStrength(player1, territory, TerrainType.DESERT);
        doReturn(2.0f).when(fightPhaseSpy).calculateArmyStrength(player2, territory, TerrainType.DESERT);
        when(fightPhaseSpy.identifyWeakestAttacker(attacker, territory, TerrainType.DESERT)).thenCallRealMethod();
        // Act
        UUID result = fightPhaseSpy.identifyWeakestAttacker(attacker, territory, TerrainType.DESERT);


        assertEquals(player1, result);
    }

    @Test
    public void testIdentifyWeakestAttackerSameAttackAmount() {
        UUID player1 = UUID.randomUUID();
        UUID player2 = UUID.randomUUID();
        int territoryId = 1;
        TerritoryGameState territory = new TerritoryGameState();
        territory.territoryID = territoryId;

        UnitGameState unitGameStateAttacker = new UnitGameState();
        unitGameStateAttacker.playerID =player1;

        UnitGameState unitGameStateDefender = new UnitGameState();
        unitGameStateDefender.playerID = player2;

        GameState gameState = new GameState();

        // Arrange Boardconfig
        BoardConfig boardConfig = new BoardConfig();
        Territory territory1 = new Territory(1,TerrainType.DESERT, false, false);
        boardConfig.territories = new Territory[]{territory1};
        // Arrange GameConfig
        GameConfig gameConfig = new GameConfig();
        gameConfig.territoryModifier = new HashMap<>();
        gameConfig.defenderModifier = 0.05f;
        gameConfig.winnerModifier = 0.05f;
        gameConfig.loserModifier = 0.05f;
        gameConfig.territoryDangerModifier = new HashMap<>();
        UnitGameConfig unitGameConfig = new UnitGameConfig("koobras", 4,6,3);
        gameConfig.units = new UnitGameConfig[]{unitGameConfig};
        Lobby lobby = new Lobby(UUID.randomUUID(), 8, 10, true, boardConfig, gameConfig);
        GameRepository gameRepository = new GameRepository(lobby);
        gameRepository.saveGameState(gameState);
        // Map
        Map<UUID, UUID> attacker = new HashMap<>();
        attacker.put(player1, player2);
        attacker.put(player2, player1);
        // Initialize phase to use boardconfig
        FightPhase fightPhase = new FightPhase(gameRepository, mock(Broadcaster.class), mock(StatService.class));
        fightPhase.debugOnlyPutTotally(player1, Character.BROWSER);
        fightPhase.debugOnlyPutTotally(player2, Character.MARIUS);
        FightPhase fightPhaseSpy = Mockito.spy(fightPhase);

        doReturn(1.0f).when(fightPhaseSpy).calculateArmyStrength(player1, territory, TerrainType.DESERT);
        doReturn(1.0f).when(fightPhaseSpy).calculateArmyStrength(player2, territory, TerrainType.DESERT);
        when(fightPhaseSpy.identifyWeakestAttacker(attacker, territory, TerrainType.DESERT)).thenCallRealMethod();
        // Act
        UUID result = fightPhaseSpy.identifyWeakestAttacker(attacker, territory, TerrainType.DESERT);


        assertEquals(player2, result);
    }

    @Test
    public void testCalculateArmyStrength() {
        UUID player1 = UUID.randomUUID();

        int territoryId = 1;
        TerritoryGameState territory = new TerritoryGameState();
        territory.territoryID = territoryId;

        UnitGameState unitGameStatePlayer1 = new UnitGameState();
        unitGameStatePlayer1.playerID =player1;
        unitGameStatePlayer1.dumbas = 4;
        unitGameStatePlayer1.koobras = 3;
        unitGameStatePlayer1.toasts = 3;

        GameState gameState = new GameState();

        // Arrange Boardconfig
        BoardConfig boardConfig = new BoardConfig();
        Territory territory1 = new Territory(1,TerrainType.DESERT, false, false);
        boardConfig.territories = new Territory[]{territory1};
        // Arrange GameConfig
        GameConfig gameConfig = new GameConfig();
        Map<TerrainType, Map<UnitType, Float>> territoryModifier = new HashMap<>();
        territoryModifier.put(TerrainType.DESERT, new HashMap<>());
        territoryModifier.get(TerrainType.DESERT).put(UnitType.KOOBRAS, 3.0f);
        territoryModifier.get(TerrainType.DESERT).put(UnitType.DUMBAS, 2.0f);
        territoryModifier.get(TerrainType.DESERT).put(UnitType.TOASTS, 1.0f);
        gameConfig.territoryModifier = territoryModifier;
        gameConfig.defenderModifier = 0.05f;
        gameConfig.winnerModifier = 0.05f;
        gameConfig.loserModifier = 0.05f;
        gameConfig.territoryDangerModifier = new HashMap<>();
        UnitGameConfig unitGameConfig = new UnitGameConfig("koobras", 4,6,1);
        UnitGameConfig unitGameConfig2 = new UnitGameConfig("dumbas", 4,6,1);
        UnitGameConfig unitGameConfig3 = new UnitGameConfig("toasts", 4,6,1);
        gameConfig.units = new UnitGameConfig[]{unitGameConfig, unitGameConfig2,unitGameConfig3};
        Lobby lobby = new Lobby(UUID.randomUUID(), 8, 10, true, boardConfig, gameConfig);
        GameRepository gameRepository = new GameRepository(lobby);
        gameRepository.saveGameState(gameState);

        // Initialize phase to use boardconfig
        FightPhase fightPhase = new FightPhase(gameRepository, mock(Broadcaster.class), mock(StatService.class));
        FightPhase fightPhaseSpy = Mockito.spy(fightPhase);

        doReturn(unitGameStatePlayer1).when(fightPhaseSpy).getUnitGameStateForPlayerInTerritory(player1, territory);
        when(fightPhaseSpy.calculateArmyStrength(player1, territory, TerrainType.DESERT)).thenCallRealMethod();
        // Act
        float result = fightPhaseSpy.calculateArmyStrength(player1, territory, TerrainType.DESERT);

        //Assert
        assertEquals(20.0f, result);
    }


    @Test
    public void testReduceUnits() {
        UUID player1 = UUID.randomUUID();

        int territoryId = 1;
        TerritoryGameState territory = new TerritoryGameState();
        territory.territoryID = territoryId;

        UnitGameState unitGameStatePlayer1 = new UnitGameState();
        unitGameStatePlayer1.playerID =player1;
        unitGameStatePlayer1.dumbas = 7;
        unitGameStatePlayer1.koobras = 2;
        unitGameStatePlayer1.toasts = 6;

        GameState gameState = new GameState();

        // Arrange Boardconfig
        BoardConfig boardConfig = new BoardConfig();
        Territory territory1 = new Territory(1,TerrainType.DESERT, false, false);
        boardConfig.territories = new Territory[]{territory1};
        // Arrange GameConfig
        GameConfig gameConfig = new GameConfig();
        Map<TerrainType, Map<UnitType, Float>> territoryModifier = new HashMap<>();
        territoryModifier.put(TerrainType.DESERT, new HashMap<>());
        territoryModifier.get(TerrainType.DESERT).put(UnitType.KOOBRAS, 1.1f);
        territoryModifier.get(TerrainType.DESERT).put(UnitType.DUMBAS, 1.0f);
        territoryModifier.get(TerrainType.DESERT).put(UnitType.TOASTS, 0.9f);
        gameConfig.territoryModifier = territoryModifier;
        gameConfig.defenderModifier = 0.05f;
        gameConfig.winnerModifier = 0.05f;
        gameConfig.loserModifier = 0.05f;
        gameConfig.territoryDangerModifier = new HashMap<>();
        UnitGameConfig unitGameConfig = new UnitGameConfig("koobras", 4,6,7);
        UnitGameConfig unitGameConfig2 = new UnitGameConfig("dumbas", 4,6,6);
        UnitGameConfig unitGameConfig3 = new UnitGameConfig("toasts", 4,6,5);
        gameConfig.units = new UnitGameConfig[]{unitGameConfig, unitGameConfig2,unitGameConfig3};
        Lobby lobby = new Lobby(UUID.randomUUID(), 8, 10, true, boardConfig, gameConfig);
        GameRepository gameRepository = new GameRepository(lobby);
        gameRepository.saveGameState(gameState);

        // Initialize phase to use boardconfig
        FightPhase fightPhase = new FightPhase(gameRepository, mock(Broadcaster.class), mock(StatService.class));
        FightPhase fightPhaseSpy = Mockito.spy(fightPhase);

        when(fightPhaseSpy.reduceUnits(65.8f , unitGameStatePlayer1)).thenCallRealMethod();
        // Act
        Map<UnitType, Integer> result = fightPhaseSpy.reduceUnits(65.8f , unitGameStatePlayer1);
        System.out.println(fightPhaseSpy.debugOnlyGetUnitPower(UnitType.KOOBRAS)+"koobras");
        System.out.println(fightPhaseSpy.debugOnlyGetUnitPower(UnitType.TOASTS)+"toast");
        System.out.println(fightPhaseSpy.debugOnlyGetUnitPower(UnitType.DUMBAS)+"dumba");
        //Assert
        assertEquals(2, result.get(UnitType.KOOBRAS));
        assertEquals(4, result.get(UnitType.TOASTS));
        assertEquals(5, result.get(UnitType.DUMBAS));
    }


}