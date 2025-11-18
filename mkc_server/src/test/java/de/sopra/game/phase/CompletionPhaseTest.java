package de.sopra.game.phase;

import de.sopra.entity.config.*;
import de.sopra.entity.connection.GameConnection;
import de.sopra.entity.gamestate.*;
import de.sopra.game.observer.Broadcaster;
import de.sopra.game.phase.CompletionPhase;
import de.sopra.game.repository.GameRepository;
import de.sopra.game.service.StatService;
import org.java_websocket.WebSocket;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;


public class CompletionPhaseTest {


    // returns true if the player has at least one territory
    @Test
    public void test_has_territories_true() {
    //Arrange GameState
    UUID playerId = UUID.randomUUID();
    GameState gameState = new GameState(0, Phase.MOVEMENT,UUID.randomUUID(), false, new ArrayList<>(), new ArrayList<>());
    TerritoryGameState territoryGameState = new TerritoryGameState(1,playerId.toString(),false, new ArrayList<>());
    gameState.territories.add(territoryGameState);
    UnitGameState unitGameState = new UnitGameState(playerId,7,3,2);
    gameState.territories.get(0).units.add(unitGameState);
    //Arrange BoardConfig
    BoardConfig boardConfig = new BoardConfig();
    //Arrange GameConfig
    GameConfig gameConfig = new GameConfig();
    Lobby lobby = new Lobby(UUID.randomUUID(), 8, 10, true, boardConfig, gameConfig);
    GameRepository gameRepository = new GameRepository(lobby);
    gameRepository.saveGameState(gameState);
    //initialize phase to use Game and BoardConfig
    CompletionPhase completionPhase = new CompletionPhase(gameRepository, mock(Broadcaster.class), mock(StatService.class));
    //Act
    boolean result = completionPhase.hasConqueredTerritories(playerId);
    //Assert
    assertTrue(result);
    }


    @Test
    public void testSetPlayerInactive(){
        //Arrange GameState
        UUID playerId = UUID.randomUUID();
        UUID playerId2 = UUID.randomUUID();
        GameState gameState = new GameState(0, Phase.MOVEMENT,UUID.randomUUID(), false,new ArrayList<>(), new ArrayList<>());
        TerritoryGameState territoryGameState = new TerritoryGameState(1,playerId.toString(),false, new ArrayList<>());
        gameState.territories.add(territoryGameState);
        UnitGameState unitGameState = new UnitGameState(playerId,7,3,2);
        gameState.territories.get(0).units.add(unitGameState);
        PlayerGameState playerGameState = new PlayerGameState();
        playerGameState.playerID = playerId2;
        playerGameState.isActive = true;
        // UnitsAll for player
        HashMap<UnitType, Integer> unitsAll = new HashMap<>();
        unitsAll.put(UnitType.TOASTS, 0);
        unitsAll.put(UnitType.DUMBAS, 0);
        unitsAll.put(UnitType.KOOBRAS, 0);
        playerGameState.unitsAll = unitsAll;
        gameState.players.add(playerGameState);
        //Arrange BoardConfig
        BoardConfig boardConfig = new BoardConfig();
        //Arrange GameConfig
        GameConfig gameConfig = new GameConfig();
        Lobby lobby = new Lobby(UUID.randomUUID(), 8, 10, true, boardConfig, gameConfig);
        GameRepository gameRepository = new GameRepository(lobby);
        gameRepository.saveGameState(gameState);
        //initialize phase to use Game and BoardConfig
        CompletionPhase completionPhase = new CompletionPhase(gameRepository, mock(Broadcaster.class), mock(StatService.class));
        //Act
        completionPhase.setPlayersInactive();
        //Assert
        assertFalse(gameState.players.get(0).isActive);

    }

    @Test
    public void testgetConquerer(){
        //Arrange GameState
        UUID playerId = UUID.randomUUID();
        UUID playerId2 = UUID.randomUUID();
        GameState gameState = new GameState(0, Phase.MOVEMENT,UUID.randomUUID(), false,new ArrayList<>(), new ArrayList<>());
        TerritoryGameState territoryGameState = new TerritoryGameState(1,"NEUTRAL",false, new ArrayList<>());
        gameState.territories.add(territoryGameState);
        UnitGameState unitGameState = new UnitGameState(playerId,7,3,2);
        gameState.territories.get(0).units.add(unitGameState);
        UnitGameState unitGameState2 = new UnitGameState(playerId2, 8,8,2);
        gameState.territories.get(0).units.add(unitGameState2);
        //Arrange GameConnection
        GameConnection gameConnection = new GameConnection(playerId, UUID.randomUUID(), "hello", Role.PLAYER, mock(WebSocket.class));
        //Arrange BoardConfig
        BoardConfig boardConfig = new BoardConfig();
        //Arrange GameConfig
        GameConfig gameConfig = new GameConfig();
        gameConfig.captureThreshold = 15;
        Lobby lobby = new Lobby(UUID.randomUUID(), 8, 10, true, boardConfig, gameConfig);
        GameRepository gameRepository = new GameRepository(lobby);
        gameRepository.saveGameState(gameState);
        //initialize phase
        CompletionPhase completionPhase = new CompletionPhase(gameRepository, mock(Broadcaster.class), mock(StatService.class));
        //Act
        UUID result = completionPhase.getConqueror(1);
        //Assert
        assertEquals(playerId2, result);

    }

    @Test
    public void testgetConquererNoConquerer(){
        //Arrange GameState
        UUID playerId = UUID.randomUUID();
        UUID playerId2 = UUID.randomUUID();
        GameState gameState = new GameState(0, Phase.MOVEMENT,UUID.randomUUID(), false,new ArrayList<>(), new ArrayList<>());
        TerritoryGameState territoryGameState = new TerritoryGameState(1,"NEUTRAL",false, new ArrayList<>());
        gameState.territories.add(territoryGameState);
        UnitGameState unitGameState = new UnitGameState(playerId,7,3,2);
        gameState.territories.get(0).units.add(unitGameState);
        UnitGameState unitGameState2 = new UnitGameState(playerId2, 8,0,2);
        gameState.territories.get(0).units.add(unitGameState2);
        //Arrange GameConnection
        GameConnection gameConnection = new GameConnection(playerId, UUID.randomUUID(), "hello", Role.PLAYER, mock(WebSocket.class));
        //Arrange BoardConfig
        BoardConfig boardConfig = new BoardConfig();
        //Arrange GameConfig
        GameConfig gameConfig = new GameConfig();
        gameConfig.captureThreshold = 15;
        Lobby lobby = new Lobby(UUID.randomUUID(), 8, 10, true, boardConfig, gameConfig);
        GameRepository gameRepository = new GameRepository(lobby);
        gameRepository.saveGameState(gameState);
        //initialize phase
        CompletionPhase completionPhase = new CompletionPhase(gameRepository, mock(Broadcaster.class), mock(StatService.class));
        //Act
        UUID result = completionPhase.getConqueror(1);
        //Assert
        assertNull(result);

    }

    @Test
    public void testUpdateConqueredTerritories() {
        //Player 1 conquers territory 1 ands stays conquerer of territory 2
        //Arrange GameState
        UUID playerId = UUID.randomUUID();
        UUID playerId2 = UUID.randomUUID();
        GameState gameState = new GameState(0, Phase.MOVEMENT, UUID.randomUUID(), false, new ArrayList<>(), new ArrayList<>());
        TerritoryGameState territoryGameState = new TerritoryGameState(1, "NEUTRAL", false, new ArrayList<>());
        gameState.territories.add(territoryGameState);
        TerritoryGameState territoryGameState2 = new TerritoryGameState(2, playerId.toString(), false, new ArrayList<>());
        gameState.territories.add(territoryGameState2);
        UnitGameState unitGameState = new UnitGameState(playerId, 10, 3, 8);
        gameState.territories.get(0).units.add(unitGameState);
        UnitGameState unitGameState2 = new UnitGameState(playerId2, 8, 8, 2);
        gameState.territories.get(0).units.add(unitGameState2);
        UnitGameState unitGameState3 = new UnitGameState(playerId2, 7, 3, 0);
        gameState.territories.get(1).units.add(unitGameState3);
        //ad Players
        PlayerGameState playerGameState = new PlayerGameState();
        playerGameState.conqueredTerritories = 1;
        playerGameState.playerID = playerId;
        gameState.players.add(playerGameState);
        PlayerGameState playerGameState2 = new PlayerGameState();
        playerGameState2.playerID = playerId2;
        playerGameState2.conqueredTerritories = 0;
        gameState.players.add(playerGameState2);
        //Arrange GameConnection
        GameConnection gameConnection = new GameConnection(playerId, UUID.randomUUID(), "hello", Role.PLAYER, mock(WebSocket.class));
        //Arrange BoardConfig
        BoardConfig boardConfig = new BoardConfig();
        //Arrange GameConfig
        GameConfig gameConfig = new GameConfig();
        gameConfig.captureThreshold = 15;
        Lobby lobby = new Lobby(UUID.randomUUID(), 8, 10, true, boardConfig, gameConfig);
        GameRepository gameRepository = new GameRepository(lobby);
        gameRepository.saveGameState(gameState);
        //initialize phase
        CompletionPhase completionPhase = new CompletionPhase(gameRepository, mock(Broadcaster.class), mock(StatService.class));
        //Act
        completionPhase.updateConqueredTerritories();
        UUID result = completionPhase.getConqueror(2);
        UUID result2 = completionPhase.getConqueror(1);
        //Assert
        assertNull(result);
        assertEquals(playerId,result2);
        //Assert
        assertEquals(2, gameState.players.get(0).conqueredTerritories);
        assertEquals(0, gameState.players.get(1).conqueredTerritories);
        assertEquals(playerId.toString(), gameState.territories.get(0).conquered);
        System.out.println(completionPhase.getOptCompletionMessage().toString());

    }


    @Test
    public void testRemoveDesertingKoobra() {
        //Arrange GameState
        UUID playerId = UUID.randomUUID();
        UUID playerId2 = UUID.randomUUID();
        GameState gameState = new GameState(0, Phase.MOVEMENT, UUID.randomUUID(), false, new ArrayList<>(), new ArrayList<>());
        TerritoryGameState territoryGameState = new TerritoryGameState(1, playerId.toString(), false, new ArrayList<>());
        gameState.territories.add(territoryGameState);
        TerritoryGameState territoryGameState2 = new TerritoryGameState(2, playerId.toString(), false, new ArrayList<>());
        gameState.territories.add(territoryGameState2);
        UnitGameState unitGameState = new UnitGameState(playerId, 10, 3, 8);
        gameState.territories.get(0).units.add(unitGameState);
        UnitGameState unitGameState2 = new UnitGameState(playerId2, 8, 8, 2);
        gameState.territories.get(0).units.add(unitGameState2);
        UnitGameState unitGameState3 = new UnitGameState(playerId2, 6, 3, 5);
        gameState.territories.get(1).units.add(unitGameState3);
        //ad Player1
        PlayerGameState playerGameState = new PlayerGameState();
        playerGameState.conqueredTerritories = 1;
        playerGameState.playerID = playerId;
        HashMap<UnitType, Integer> unitsAllplayer1 = new HashMap<>();
        unitsAllplayer1.put(UnitType.TOASTS, 10);
        unitsAllplayer1.put(UnitType.DUMBAS, 3);
        unitsAllplayer1.put(UnitType.KOOBRAS, 8);
        playerGameState.unitsAll = unitsAllplayer1;
        gameState.players.add(playerGameState);
        //player2
        PlayerGameState playerGameState2 = new PlayerGameState();
        playerGameState2.playerID = playerId2;
        playerGameState2.conqueredTerritories = 0;
        HashMap<UnitType, Integer> unitsAllPlayer2 = new HashMap<>();
        unitsAllPlayer2.put(UnitType.TOASTS, 14);
        unitsAllPlayer2.put(UnitType.DUMBAS, 11);
        unitsAllPlayer2.put(UnitType.KOOBRAS, 7);
        playerGameState2.unitsAll = unitsAllPlayer2;
        gameState.players.add(playerGameState2);
        //Arrange GameConnection
        GameConnection gameConnection = new GameConnection(playerId, UUID.randomUUID(), "hello", Role.PLAYER, mock(WebSocket.class));
        //Arrange BoardConfig
        BoardConfig boardConfig = new BoardConfig();
        //Arrange GameConfig
        GameConfig gameConfig = new GameConfig();
        gameConfig.captureThreshold = 15;
        Lobby lobby = new Lobby(UUID.randomUUID(), 8, 10, true, boardConfig, gameConfig);
        GameRepository gameRepository = new GameRepository(lobby);
        gameRepository.saveGameState(gameState);
        //initialize phase
        CompletionPhase completionPhase = new CompletionPhase(gameRepository, mock(Broadcaster.class), mock(StatService.class));
        //Act
        completionPhase.removeDesertingUnits(playerId2, 3, UnitType.KOOBRAS);
        //Assert
        assertEquals(4, gameState.players.get(1).unitsAll.get(UnitType.KOOBRAS));
        assertEquals(4, gameState.territories.get(0).units.get(1).koobras + gameState.territories.get(1).units.get(0).koobras);


    }

    @Test
    public void testCalculateDesertingUnits() {
        //Arrange GameState
        UUID playerId = UUID.randomUUID();
        GameState gameState = new GameState(0, Phase.MOVEMENT, UUID.randomUUID(), false, new ArrayList<>(), new ArrayList<>());
        //ad Player1
        PlayerGameState playerGameState = new PlayerGameState();
        playerGameState.conqueredTerritories = 1;
        playerGameState.playerID = playerId;
        HashMap<UnitType, Integer> unitsAllplayer1 = new HashMap<>();
        unitsAllplayer1.put(UnitType.TOASTS, 10);
        unitsAllplayer1.put(UnitType.DUMBAS, 3);
        unitsAllplayer1.put(UnitType.KOOBRAS, 30);
        playerGameState.unitsAll = unitsAllplayer1;
        gameState.players.add(playerGameState);
        //Arrange GameConnection
        GameConnection gameConnection = new GameConnection(playerId, UUID.randomUUID(), "hello", Role.PLAYER, mock(WebSocket.class));
        //Arrange BoardConfig
        BoardConfig boardConfig = new BoardConfig();
        //Arrange GameConfig
        GameConfig gameConfig = new GameConfig();
        HashMap<UnitType, Float> desertion = new HashMap<>();
        desertion.put(UnitType.KOOBRAS, 0.25f);
        gameConfig.desertionModifier = desertion;
        Lobby lobby = new Lobby(UUID.randomUUID(), 8, 10, true, boardConfig, gameConfig);
        GameRepository gameRepository = new GameRepository(lobby);
        gameRepository.saveGameState(gameState);
        //initialize phase
        CompletionPhase completionPhase = new CompletionPhase(gameRepository, mock(Broadcaster.class), mock(StatService.class));
        //Act
        int result = completionPhase.calculateDesertingUnits(UnitType.KOOBRAS, playerId);
        //Assert
        assertEquals(7, result);

    }

    @Test
    public void testCheckFirstWinningConnditionTrue() {
        //Arrange GameState
        UUID playerId = UUID.randomUUID();
        GameState gameState = new GameState(0, Phase.MOVEMENT, UUID.randomUUID(), false, new ArrayList<>(), new ArrayList<>());
        TerritoryGameState territoryGameState = new TerritoryGameState(1, playerId.toString(), false, new ArrayList<>());
        gameState.territories.add(territoryGameState);
        TerritoryGameState territoryGameState2 = new TerritoryGameState(2, "NEUTRAL", false, new ArrayList<>());
        gameState.territories.add(territoryGameState2);
        TerritoryGameState territoryGameState3 = new TerritoryGameState(3, playerId.toString(), false, new ArrayList<>());
        gameState.territories.add(territoryGameState3);
        TerritoryGameState territoryGameState4 = new TerritoryGameState(4, playerId.toString(), false, new ArrayList<>());
        gameState.territories.add(territoryGameState4);
        //ad Player1
        PlayerGameState playerGameState = new PlayerGameState();
        playerGameState.conqueredTerritories = 3;
        playerGameState.playerID = playerId;
        gameState.players.add(playerGameState);
        //Arrange GameConnection
        GameConnection gameConnection = new GameConnection(playerId, UUID.randomUUID(), "hello", Role.PLAYER, mock(WebSocket.class));
        //Arrange BoardConfig
        BoardConfig boardConfig = new BoardConfig();
        //Arrange GameConfig
        GameConfig gameConfig = new GameConfig();
        Lobby lobby = new Lobby(UUID.randomUUID(), 8, 10, true, boardConfig, gameConfig);
        GameRepository gameRepository = new GameRepository(lobby);
        gameRepository.saveGameState(gameState);
        //initialize phase
        CompletionPhase completionPhase = new CompletionPhase(gameRepository, mock(Broadcaster.class), mock(StatService.class));
        //Act
        PlayerGameState result = completionPhase.checkFirstWinningCondition();
        // Assert
        assertEquals(playerGameState, result);

    }


    @Test
    public void testCheckFirstWinningConnditionNone() {
        //Arrange GameState
        UUID playerId = UUID.randomUUID();
        GameState gameState = new GameState(0, Phase.MOVEMENT, UUID.randomUUID(), false, new ArrayList<>(), new ArrayList<>());
        TerritoryGameState territoryGameState = new TerritoryGameState(1, playerId.toString(), false, new ArrayList<>());
        gameState.territories.add(territoryGameState);
        TerritoryGameState territoryGameState2 = new TerritoryGameState(2, "NEUTRAL", false, new ArrayList<>());
        gameState.territories.add(territoryGameState2);
        TerritoryGameState territoryGameState3 = new TerritoryGameState(3, UUID.randomUUID().toString(), false, new ArrayList<>());
        gameState.territories.add(territoryGameState3);
        TerritoryGameState territoryGameState4 = new TerritoryGameState(4, playerId.toString(), false, new ArrayList<>());
        gameState.territories.add(territoryGameState4);
        //ad Player1
        PlayerGameState playerGameState = new PlayerGameState();
        playerGameState.conqueredTerritories = 2;
        playerGameState.playerID = playerId;
        gameState.players.add(playerGameState);
        //Arrange GameConnection
        GameConnection gameConnection = new GameConnection(playerId, UUID.randomUUID(), "hello", Role.PLAYER, mock(WebSocket.class));
        //Arrange BoardConfig
        BoardConfig boardConfig = new BoardConfig();
        //Arrange GameConfig
        GameConfig gameConfig = new GameConfig();
        Lobby lobby = new Lobby(UUID.randomUUID(), 8, 10, true, boardConfig, gameConfig);
        GameRepository gameRepository = new GameRepository(lobby);
        gameRepository.saveGameState(gameState);
        //initialize phase
        CompletionPhase completionPhase = new CompletionPhase(gameRepository, mock(Broadcaster.class), mock(StatService.class));
        //Act
        PlayerGameState result = completionPhase.checkFirstWinningCondition();
        // Assert
        assertNull(result);

    }

    //should get a player back even if all winning conditions fail bc they have all the same, when maxRound is reached
    @Test
    public void testgetWinnerWhenAllHaveTheSameOfEverything() {
        //Arrange GameState
        UUID playerId = UUID.randomUUID();
        UUID playerId2 = UUID.randomUUID();
        GameState gameState = new GameState(0, Phase.MOVEMENT, UUID.randomUUID(), false, new ArrayList<>(), new ArrayList<>());
        TerritoryGameState territoryGameState = new TerritoryGameState(1, playerId.toString(), false, new ArrayList<>());
        gameState.territories.add(territoryGameState);
        TerritoryGameState territoryGameState2 = new TerritoryGameState(2, playerId2.toString(), false, new ArrayList<>());
        gameState.territories.add(territoryGameState2);
        UnitGameState unitGameState = new UnitGameState(playerId, 1, 2, 3);
        gameState.territories.get(0).units.add(unitGameState);
        UnitGameState unitGameState3 = new UnitGameState(playerId2, 1, 2, 3);
        gameState.territories.get(1).units.add(unitGameState3);
        //ad Player1
        PlayerGameState playerGameState = new PlayerGameState();
        playerGameState.conqueredTerritories = 1;
        playerGameState.playerID = playerId;
        playerGameState.playerCoins = 1;
        HashMap<UnitType, Integer> unitsAllplayer1 = new HashMap<>();
        unitsAllplayer1.put(UnitType.TOASTS, 1);
        unitsAllplayer1.put(UnitType.DUMBAS, 2);
        unitsAllplayer1.put(UnitType.KOOBRAS, 3);
        playerGameState.unitsAll = unitsAllplayer1;
        gameState.players.add(playerGameState);
        //player2
        PlayerGameState playerGameState2 = new PlayerGameState();
        playerGameState2.playerID = playerId2;
        playerGameState2.conqueredTerritories = 0;
        playerGameState2.playerCoins = 1;
        HashMap<UnitType, Integer> unitsAllPlayer2 = new HashMap<>();
        unitsAllPlayer2.put(UnitType.TOASTS, 1);
        unitsAllPlayer2.put(UnitType.DUMBAS, 2);
        unitsAllPlayer2.put(UnitType.KOOBRAS, 3);
        playerGameState2.unitsAll = unitsAllPlayer2;
        gameState.players.add(playerGameState2);
        //Arrange GameConnection
        GameConnection gameConnection = new GameConnection(playerId, UUID.randomUUID(), "hello", Role.PLAYER, mock(WebSocket.class));
        //Arrange BoardConfig
        BoardConfig boardConfig = new BoardConfig();
        //Arrange GameConfig
        GameConfig gameConfig = new GameConfig();
        gameConfig.maxRounds =1;
        Lobby lobby = new Lobby(UUID.randomUUID(), 8, 10, true, boardConfig, gameConfig);
        GameRepository gameRepository = new GameRepository(lobby);
        gameRepository.saveGameState(gameState);
        //initialize phase
        CompletionPhase completionPhase = new CompletionPhase(gameRepository, mock(Broadcaster.class), mock(StatService.class));
        //Act
        Winner result = completionPhase.getWinner();
        //Assert before maxRound reached
        assertNull(result);
        gameState.currentRound = 1;
        Winner result2 = completionPhase.getWinner();
        //Assert after maxRound reached not noll
        assertNotNull(result2);
    }

    @Test
    public void testgetWinnerWithDifferentCoinsMaxRound() {
        //Arrange GameState
        UUID playerId = UUID.randomUUID();
        UUID playerId2 = UUID.randomUUID();
        GameState gameState = new GameState(1, Phase.MOVEMENT, UUID.randomUUID(), false, new ArrayList<>(), new ArrayList<>());
        TerritoryGameState territoryGameState = new TerritoryGameState(1, playerId.toString(), false, new ArrayList<>());
        gameState.territories.add(territoryGameState);
        TerritoryGameState territoryGameState2 = new TerritoryGameState(2, playerId2.toString(), false, new ArrayList<>());
        gameState.territories.add(territoryGameState2);
        UnitGameState unitGameState = new UnitGameState(playerId, 1, 2, 3);
        gameState.territories.get(0).units.add(unitGameState);
        UnitGameState unitGameState3 = new UnitGameState(playerId2, 1, 2, 3);
        gameState.territories.get(1).units.add(unitGameState3);
        //ad Player1
        PlayerGameState playerGameState = new PlayerGameState();
        playerGameState.conqueredTerritories = 1;
        playerGameState.playerID = playerId;
        playerGameState.playerCoins = 4;
        HashMap<UnitType, Integer> unitsAllplayer1 = new HashMap<>();
        unitsAllplayer1.put(UnitType.TOASTS, 1);
        unitsAllplayer1.put(UnitType.DUMBAS, 2);
        unitsAllplayer1.put(UnitType.KOOBRAS, 3);
        playerGameState.unitsAll = unitsAllplayer1;
        gameState.players.add(playerGameState);
        //player2
        PlayerGameState playerGameState2 = new PlayerGameState();
        playerGameState2.playerID = playerId2;
        playerGameState2.conqueredTerritories = 0;
        playerGameState2.playerCoins = 1;
        HashMap<UnitType, Integer> unitsAllPlayer2 = new HashMap<>();
        unitsAllPlayer2.put(UnitType.TOASTS, 1);
        unitsAllPlayer2.put(UnitType.DUMBAS, 2);
        unitsAllPlayer2.put(UnitType.KOOBRAS, 3);
        playerGameState2.unitsAll = unitsAllPlayer2;
        gameState.players.add(playerGameState2);
        //Arrange GameConnection
        GameConnection gameConnection = new GameConnection(playerId, UUID.randomUUID(), "hello", Role.PLAYER, mock(WebSocket.class));
        //Arrange BoardConfig
        BoardConfig boardConfig = new BoardConfig();
        //Arrange GameConfig
        GameConfig gameConfig = new GameConfig();
        gameConfig.maxRounds =1;
        Lobby lobby = new Lobby(UUID.randomUUID(), 8, 10, true, boardConfig, gameConfig);
        GameRepository gameRepository = new GameRepository(lobby);
        gameRepository.saveGameState(gameState);
        //initialize phase
        CompletionPhase completionPhase = new CompletionPhase(gameRepository, mock(Broadcaster.class), mock(StatService.class));
        //Act
        Winner result = completionPhase.getWinner();
        //Assert
        assertEquals(playerGameState.playerID, result.getPlayerID());
    }


    @Test
    public void testAddOptCompletionMessage() {
        //Arrange GameState
        UUID playerId = UUID.randomUUID();
        UUID playerId2 = UUID.randomUUID();
        GameState gameState = new GameState(1, Phase.MOVEMENT, UUID.randomUUID(), false, new ArrayList<>(), new ArrayList<>());
        BoardConfig boardConfig = new BoardConfig();
        //Arrange GameConfig
        GameConfig gameConfig = new GameConfig();
        gameConfig.maxRounds =1;
        Lobby lobby = new Lobby(UUID.randomUUID(), 8, 10, true, boardConfig, gameConfig);
        GameRepository gameRepository = new GameRepository(lobby);
        gameRepository.saveGameState(gameState);
        //initialize phase
        CompletionPhase completionPhase = new CompletionPhase(gameRepository, mock(Broadcaster.class), mock(StatService.class));
        //Act
        completionPhase.addUnitToOptMessage(playerId, 1, UnitType.KOOBRAS );
        completionPhase.addUnitToOptMessage(playerId, 1, UnitType.KOOBRAS );
        completionPhase.addUnitToOptMessage(playerId, 1, UnitType.KOOBRAS );
        completionPhase.addUnitToOptMessage(playerId, 1, UnitType.TOASTS );
        completionPhase.addUnitToOptMessage(playerId, 1, UnitType.TOASTS );
        completionPhase.addUnitToOptMessage(playerId2, 1, UnitType.KOOBRAS );
        completionPhase.addUnitToOptMessage(playerId2, 1, UnitType.TOASTS );
        //Assert
        //should have 2 entries in territory 1
        assertEquals(2,completionPhase.getOptCompletionMessage().playerDesertion.get(1).values().stream().count());
        //should habe 3 Koobras and 1 Toast for playerid
        assertEquals(3, completionPhase.getOptCompletionMessage().playerDesertion.get(1).get(playerId).playerDesertion.get(UnitType.KOOBRAS));
        assertEquals(2, completionPhase.getOptCompletionMessage().playerDesertion.get(1).get(playerId).playerDesertion.get(UnitType.TOASTS));
        // shlould have 1 Koobra and 1 Toast for playerid2
        assertEquals(1, completionPhase.getOptCompletionMessage().playerDesertion.get(1).get(playerId2).playerDesertion.get(UnitType.KOOBRAS));
        assertEquals(1, completionPhase.getOptCompletionMessage().playerDesertion.get(1).get(playerId2).playerDesertion.get(UnitType.TOASTS));
        System.out.println(completionPhase.getOptCompletionMessage().toString());
    }

}