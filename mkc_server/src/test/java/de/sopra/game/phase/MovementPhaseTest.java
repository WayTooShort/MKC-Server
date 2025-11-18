package de.sopra.game.phase;


import de.sopra.entity.config.*;
import de.sopra.entity.connection.GameConnection;
import de.sopra.entity.gamestate.GameState;
import de.sopra.entity.gamestate.TerritoryGameState;
import de.sopra.entity.gamestate.UnitGameState;
import de.sopra.entity.messages.client.game.MovementRequestMessage;
import de.sopra.entity.messages.server.general.ErrorMessage;
import de.sopra.entity.messages.server.general.InvalidMessage;
import de.sopra.entity.messages.server.general.MessageType;
import de.sopra.entity.messages.server.general.ServerMessage;
import de.sopra.game.observer.Broadcaster;
import de.sopra.game.phase.MovementPhase;
import de.sopra.game.repository.GameRepository;
import de.sopra.game.service.StatService;
import org.java_websocket.WebSocket;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;


import java.util.ArrayList;
import java.util.HashMap;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;


public class MovementPhaseTest {
    // should remove the correct player's units from the territory
    @Test
    public void test_remove_correct_player_units() {
        // Arrange required info for GameState
        UUID playerId = UUID.randomUUID();
        GameState gameState = new GameState(0, Phase.MOVEMENT,UUID.randomUUID(), false,new ArrayList<>(), new ArrayList<>());
        TerritoryGameState territoryGameState = new TerritoryGameState(1,"NEUTRAL",false, new ArrayList<>());
        gameState.territories.add(territoryGameState);
        UnitGameState unitGameState = new UnitGameState(playerId,0,0,0);
        gameState.territories.get(0).units.add(unitGameState);
        // Arrange Boardconfig
        BoardConfig boardConfig = new BoardConfig();
        boardConfig.territoryConnections = new int[][]{ {1,2},{1,3}};
        Lobby lobby = new Lobby(UUID.randomUUID(), 8, 10, true, boardConfig, new GameConfig());
        GameRepository gameRepository = new GameRepository(lobby);
        gameRepository.saveGameState(gameState);
        // Initialize phase to use boardconfig
        MovementPhase movementPhase = new MovementPhase(gameRepository, mock(Broadcaster.class), mock(StatService.class));
        // Remove Player (method to test)
        movementPhase.removePlayerFromTerritory(playerId, 1, gameState);
        // Assert
        assertEquals(0, territoryGameState.units.size());
    }

    @Test
    public void test_returns_correct_territory_game_state() {
        // Arrange required info for GameState
        UUID playerId = UUID.randomUUID();
        GameState gameState = new GameState(0, Phase.MOVEMENT,UUID.randomUUID(), false,new ArrayList<>(), new ArrayList<>());
        TerritoryGameState territoryGameState = new TerritoryGameState(1,"NEUTRAL",false, new ArrayList<>());
        gameState.territories.add(territoryGameState);
        System.out.println(gameState.territories.get(0).toString());
        // Arrange Boardconfig
        BoardConfig boardConfig = new BoardConfig();
        boardConfig.territoryConnections = new int[][]{ {1,2},{1,3}};
        Lobby lobby = new Lobby(UUID.randomUUID(), 8, 10, true, boardConfig, new GameConfig());
        GameRepository gameRepository = new GameRepository(lobby);
        gameRepository.saveGameState(gameState);
        // Initialize phase to use boardconfig
        MovementPhase movementPhase = new MovementPhase(gameRepository, mock(Broadcaster.class), mock(StatService.class));
        // gets specific Territory (method to test)
        TerritoryGameState result = movementPhase.getTerritoryGameState(1,gameState);
        // Assert
        assertEquals(territoryGameState, result);
    }

    @Test
    public void testCountUnitsOfPlayer(){
        // Arrange required info for GameState
        UUID playerId = UUID.randomUUID();
        GameState gameState = new GameState(0, Phase.MOVEMENT,UUID.randomUUID(), false,new ArrayList<>(), new ArrayList<>());
        TerritoryGameState territoryGameState = new TerritoryGameState(1,"NEUTRAL",false, new ArrayList<>());
        gameState.territories.add(territoryGameState);
        UnitGameState unitGameState = new UnitGameState(playerId,7,1,0);
        gameState.territories.get(0).units.add(unitGameState);
        // Arrange Boardconfig
        BoardConfig boardConfig = new BoardConfig();
        boardConfig.territoryConnections = new int[][]{ {1,2},{1,3}};
        Lobby lobby = new Lobby(UUID.randomUUID(), 8, 10, true, boardConfig, new GameConfig());
        GameRepository gameRepository = new GameRepository(lobby);
        gameRepository.saveGameState(gameState);
        // Initialize phase to use boardconfig
        MovementPhase movementPhase = new MovementPhase(gameRepository, mock(Broadcaster.class), mock(StatService.class));
        // method to test
        int result = movementPhase.countUnitsOfPlayerInTerritory(playerId, 1, gameState);

        // Assert
        assertEquals(8, result);


    }

    @Test
    public void testCountUnitsOfPlayerWithNoPlayerInTerritory(){
        // Arrange required info for GameState
        UUID playerId = UUID.randomUUID();
        GameState gameState = new GameState(0, Phase.MOVEMENT,UUID.randomUUID(), false,new ArrayList<>(), new ArrayList<>());
        TerritoryGameState territoryGameState = new TerritoryGameState(1,"NEUTRAL",false, new ArrayList<>());
        gameState.territories.add(territoryGameState);
        UnitGameState unitGameState = new UnitGameState(UUID.randomUUID(),7,1,0);
        gameState.territories.get(0).units.add(unitGameState);
        // Arrange Boardconfig
        BoardConfig boardConfig = new BoardConfig();
        boardConfig.territoryConnections = new int[][]{ {1,2},{1,3}};
        Lobby lobby = new Lobby(UUID.randomUUID(), 8, 10, true, boardConfig, new GameConfig());
        GameRepository gameRepository = new GameRepository(lobby);
        gameRepository.saveGameState(gameState);
        // Initialize phase to use boardconfig
        MovementPhase movementPhase = new MovementPhase(gameRepository, mock(Broadcaster.class), mock(StatService.class));
        // method to test
        int result = movementPhase.countUnitsOfPlayerInTerritory(playerId, 1, gameState);
        // Assert
        assertEquals(0, result);


    }

    // Returns 0 when the player has the maximum number of units in the territory and the territory is not a gold mine.
    @Test
    public void test_max_units_in_territory() {
        //Arange infos for GameState
        UUID playerId = UUID.randomUUID();
        GameState gameState = new GameState(0, Phase.MOVEMENT,UUID.randomUUID(), false,new ArrayList<>(), new ArrayList<>());
        TerritoryGameState territoryGameState = new TerritoryGameState(1,"NEUTRAL",false, new ArrayList<>());
        gameState.territories.add(territoryGameState);
        UnitGameState unitGameState = new UnitGameState(playerId,7,1,2);
        gameState.territories.get(0).units.add(unitGameState);
        // Arrange Boardconfig
        BoardConfig boardConfig = new BoardConfig();
        boardConfig.territoryConnections = new int[][]{ {1,2},{1,3}};
        //Arrange to use gameConfig
        GameConfig gameConfig = new GameConfig();
        gameConfig.maxUnitThreshold = 10;
        Lobby lobby = new Lobby(UUID.randomUUID(), 8, 10, true, boardConfig, gameConfig);
        GameRepository gameRepository = new GameRepository(lobby);
        gameRepository.saveGameState(gameState);
        // initialise phase
        MovementPhase movementPhase = new MovementPhase(gameRepository, mock(Broadcaster.class), mock(StatService.class));
        // test method
        int result = movementPhase.getAvailableUnitsToMove(playerId, 1, gameState);
        // Assert
        assertEquals(0, result);
    }

    @Test
    public void test_max_units_in_territory_player_not_there_with_goldmine() {
        //Arange
        UUID playerId = UUID.randomUUID();
        GameState gameState = new GameState(0, Phase.MOVEMENT,UUID.randomUUID(), false,new ArrayList<>(), new ArrayList<>());
        TerritoryGameState territoryGameState = new TerritoryGameState(1,"NEUTRAL",true, new ArrayList<>());
        gameState.territories.add(territoryGameState);
        // Arrange Boardconfig
        BoardConfig boardConfig = new BoardConfig();
        boardConfig.territoryConnections = new int[][]{ {1,2},{1,3}};
        //Arrange to use gameConfig
        GameConfig gameConfig = new GameConfig();
        gameConfig.maxUnitThresholdGoldMine = 10;
        Lobby lobby = new Lobby(UUID.randomUUID(), 8, 10, true, boardConfig, gameConfig);
        GameRepository gameRepository = new GameRepository(lobby);
        gameRepository.saveGameState(gameState);
        // initialize phase
        MovementPhase movementPhase = new MovementPhase(gameRepository, mock(Broadcaster.class), mock(StatService.class));
        movementPhase.initialise();
        // Act
        int result = movementPhase.getAvailableUnitsToMove(playerId, 1, gameState);
        // Assert
        assertEquals(gameConfig.maxUnitThresholdGoldMine, result);

    }

    @Test
    public void test_addPlayerToTerritory_newPlayerAdded() {
        // Arrange
        UUID playerId = UUID.randomUUID();
        GameState gameState = new GameState(0, Phase.MOVEMENT,UUID.randomUUID(), false,new ArrayList<>(), new ArrayList<>());
        TerritoryGameState territoryGameState = new TerritoryGameState(1,"NEUTRAL",false, new ArrayList<>());
        gameState.territories.add(territoryGameState);
        UnitGameState unitGameState = new UnitGameState(UUID.randomUUID(),7,1,0);
        gameState.territories.get(0).units.add(unitGameState);
        // Arrange Boardconfig
        BoardConfig boardConfig = new BoardConfig();
        boardConfig.territoryConnections = new int[][]{ {1,2},{1,3}};
        Lobby lobby = new Lobby(UUID.randomUUID(), 8, 10, true, boardConfig, new GameConfig());
        GameRepository gameRepository = new GameRepository(lobby);
        gameRepository.saveGameState(gameState);
        // Initialize phase to use boardconfig
        MovementPhase movementPhase = new MovementPhase(gameRepository, mock(Broadcaster.class), mock(StatService.class));
        // Act
        UnitGameState result = movementPhase.addPlayerToTerritory(playerId, 1, gameState);
        // Assert
        assertNotNull(result);
        assertEquals(playerId, result.playerID);
        assertEquals(0, result.toasts);
        assertEquals(0, result.dumbas);
        assertEquals(0, result.koobras);
        assertEquals(2,territoryGameState.units.size());
        assertEquals(result, movementPhase.getUnitsOfPlayerInTerritory(playerId,1,gameState));
    }

    @Test
    public void testAddToOptMessage(){
        //Arrange to use GameState
        UUID playerId = UUID.randomUUID();
        GameState gameState = new GameState(0, Phase.MOVEMENT,UUID.randomUUID(), false,new ArrayList<>(), new ArrayList<>());
        TerritoryGameState territoryGameState = new TerritoryGameState(1,"NEUTRAL",true, new ArrayList<>());
        gameState.territories.add(territoryGameState);
        // Arrange Boardconfig
        BoardConfig boardConfig = new BoardConfig();
        boardConfig.territoryConnections = new int[][]{ {1,2},{1,3}};
        //Arrange to use gameConfig
        GameConfig gameConfig = new GameConfig();
        gameConfig.maxUnitThresholdGoldMine = 10;
        Lobby lobby = new Lobby(UUID.randomUUID(), 8, 10, true, new BoardConfig(), gameConfig);
        GameRepository gameRepository = new GameRepository(lobby);
        gameRepository.saveGameState(gameState);
        // initialize phase to use gameConfig
        MovementPhase movementPhase = new MovementPhase(gameRepository, mock(Broadcaster.class), mock(StatService.class));
        MovementPhase movementPhaseSpy = Mockito.spy(movementPhase);
        //Arrange MovementRequestMessages to use
        HashMap<UnitType, Integer> movement = new HashMap<>();
        movement.put(UnitType.DUMBAS, 3);
        movement.put(UnitType.KOOBRAS, 4);
        movement.put(UnitType.TOASTS, 0);
        MovementRequestMessage movementRequestMessage = new MovementRequestMessage(1,2, movement );
        HashMap<UnitType, Integer> movement2 = new HashMap<>();
        movement2.put(UnitType.DUMBAS, 3);
        movement2.put(UnitType.KOOBRAS, 4);
        movement2.put(UnitType.TOASTS, 0);
        MovementRequestMessage movementRequestMessage2 = new MovementRequestMessage(1,4, movement2 );
        //Act
        movementPhase.addToOptMessage(playerId, movementRequestMessage );
        movementPhase.addToOptMessage(playerId, movementRequestMessage2 );
        //Assert
        assertEquals(2, movementPhase.optMovementEventMessage.playerMovement.get(playerId).size());

    }

    @Test
    public void testAddUnits(){
        //Arange to use GameState
        UUID playerId = UUID.randomUUID();
        GameState gameState = new GameState(0, Phase.MOVEMENT,UUID.randomUUID(), false,new ArrayList<>(), new ArrayList<>());
        TerritoryGameState territoryGameState = new TerritoryGameState(1,"NEUTRAL",false, new ArrayList<>());
        gameState.territories.add(territoryGameState);
        UnitGameState unitGameState = new UnitGameState(playerId,7,1,0);
        gameState.territories.get(0).units.add(unitGameState);
        // Arrange Boardconfig
        BoardConfig boardConfig = new BoardConfig();
        boardConfig.territoryConnections = new int[][]{ {1,2},{1,3}};
        Lobby lobby = new Lobby(UUID.randomUUID(), 8, 10, true, boardConfig, new GameConfig());
        GameRepository gameRepository = new GameRepository(lobby);
        gameRepository.saveGameState(gameState);
        // Initialize phase to use boardconfig
        MovementPhase movementPhase = new MovementPhase(gameRepository, mock(Broadcaster.class), mock(StatService.class));
        // Arrange MovementRequestMessage to use
        HashMap<UnitType, Integer> movement = new HashMap<>();
        movement.put(UnitType.DUMBAS, 3);
        movement.put(UnitType.KOOBRAS, 5);
        movement.put(UnitType.TOASTS, 0);
        MovementRequestMessage movementRequestMessage = new MovementRequestMessage(0,1, movement );
        // Act
        movementPhase.addUnits(playerId,movementRequestMessage,gameState);
        // Assert
        assertEquals(4,movementPhase.getUnitsOfPlayerInTerritory(playerId,1,gameState).dumbas);
        assertEquals(7,movementPhase.getUnitsOfPlayerInTerritory(playerId,1,gameState).toasts);
        assertEquals(5,movementPhase.getUnitsOfPlayerInTerritory(playerId,1,gameState).koobras);
    }


    @Test
    public void testSubtractUnits(){
        //Arrange to use GameState
        UUID playerId = UUID.randomUUID();
        GameState gameState = new GameState(0, Phase.MOVEMENT,UUID.randomUUID(), false,new ArrayList<>(), new ArrayList<>());
        TerritoryGameState territoryGameState = new TerritoryGameState(1,"NEUTRAL",false, new ArrayList<>());
        gameState.territories.add(territoryGameState);
        UnitGameState unitGameState = new UnitGameState(playerId,7,3,2);
        gameState.territories.get(0).units.add(unitGameState);
        // Arrange Boardconfig
        BoardConfig boardConfig = new BoardConfig();
        boardConfig.territoryConnections = new int[][]{ {1,2},{1,3}};
        Lobby lobby = new Lobby(UUID.randomUUID(), 8, 10, true, boardConfig, new GameConfig());
        GameRepository gameRepository = new GameRepository(lobby);
        gameRepository.saveGameState(gameState);
        // Initialize phase to use boardconfig
        MovementPhase movementPhase = new MovementPhase(gameRepository, mock(Broadcaster.class), mock(StatService.class));
        // Arrange MovementRequestMessage to use
        HashMap<UnitType, Integer> movement = new HashMap<>();
        movement.put(UnitType.DUMBAS, 3);
        movement.put(UnitType.KOOBRAS, 2);
        movement.put(UnitType.TOASTS, 5);
        MovementRequestMessage movementRequestMessage = new MovementRequestMessage(1,0, movement );
        // Act
        movementPhase.subtractUnits(playerId,movementRequestMessage,gameState);
        // Assert
        assertEquals(0,movementPhase.getUnitsOfPlayerInTerritory(playerId,1,gameState).dumbas);
        assertEquals(2,movementPhase.getUnitsOfPlayerInTerritory(playerId,1,gameState).toasts);
        assertEquals(0,movementPhase.getUnitsOfPlayerInTerritory(playerId,1,gameState).koobras);
    }

    @Test
    public void testGetMissingUnitList(){
        //Arrange GameState to use
        UUID playerId = UUID.randomUUID();
        UUID playerId2 = UUID.randomUUID();
        GameState gameState = new GameState(0, Phase.MOVEMENT,UUID.randomUUID(), false,new ArrayList<>(), new ArrayList<>());
        TerritoryGameState territoryGameState = new TerritoryGameState(1,"NEUTRAL",false, new ArrayList<>());
        gameState.territories.add(territoryGameState);
        UnitGameState unitGameState = new UnitGameState(playerId,7,3,2);
        gameState.territories.get(0).units.add(unitGameState);
        UnitGameState unitGameState2 = new UnitGameState(playerId2, 8,8,2);
        gameState.territories.get(0).units.add(unitGameState2);
        // Arrange MovementRequestMessage
        HashMap<UnitType, Integer> movement = new HashMap<>();
        movement.put(UnitType.DUMBAS, 8);
        movement.put(UnitType.KOOBRAS, 2);
        movement.put(UnitType.TOASTS, 8);
        MovementRequestMessage movementRequestMessage = new MovementRequestMessage(1,0, movement );
        // Arrange Boardconfig
        BoardConfig boardConfig = new BoardConfig();
        boardConfig.territoryConnections = new int[][]{ {1,2},{1,3}};
        Lobby lobby = new Lobby(UUID.randomUUID(), 8, 10, true, boardConfig, new GameConfig());
        GameRepository gameRepository = new GameRepository(lobby);
        gameRepository.saveGameState(gameState);
        // Initialize phase to use boardconfig
        MovementPhase movementPhase = new MovementPhase(gameRepository, mock(Broadcaster.class), mock(StatService.class));
        // Act
        ArrayList<String> result = movementPhase.getMissingUnitList(playerId, movementRequestMessage, gameState);
        ArrayList<String> resultNoPlayer = movementPhase.getMissingUnitList(UUID.randomUUID(), movementRequestMessage, gameState);
        ArrayList<String> resultNoMissing = movementPhase.getMissingUnitList(playerId2, movementRequestMessage, gameState);
        // Assert
        // test with missing units
        assertEquals(2, result.size());
        // test if player isnt in that territory
        assertNull(resultNoPlayer);
        //test when no missing units
        assertEquals(0,resultNoMissing.size());

    }

    @Test
    public void testCountUnitsOfPlayerInTerritory(){
        //Arrange GameState to use
        UUID playerId = UUID.randomUUID();
        UUID playerId2 = UUID.randomUUID();
        GameState gameState = new GameState(0, Phase.MOVEMENT,UUID.randomUUID(), false,new ArrayList<>(), new ArrayList<>());
        TerritoryGameState territoryGameState = new TerritoryGameState(1,"NEUTRAL",false, new ArrayList<>());
        gameState.territories.add(territoryGameState);
        UnitGameState unitGameState = new UnitGameState(playerId,7,3,2);
        gameState.territories.get(0).units.add(unitGameState);
        UnitGameState unitGameState2 = new UnitGameState(playerId2, 8,8,2);
        gameState.territories.get(0).units.add(unitGameState2);
        // Arrange Boardconfig
        BoardConfig boardConfig = new BoardConfig();
        boardConfig.territoryConnections = new int[][]{ {1,2},{1,3}};
        Lobby lobby = new Lobby(UUID.randomUUID(), 8, 10, true, boardConfig, new GameConfig());
        GameRepository gameRepository = new GameRepository(lobby);
        gameRepository.saveGameState(gameState);
        // Initialize phase to use boardconfig
        MovementPhase movementPhase = new MovementPhase(gameRepository, mock(Broadcaster.class), mock(StatService.class));
        // Act
        int result = movementPhase.countUnitsOfPlayerInTerritory(playerId,1, gameState);
        int resultNoPlayer = movementPhase.countUnitsOfPlayerInTerritory(UUID.randomUUID(), 1, gameState);
        int resultNoTerritory = movementPhase.countUnitsOfPlayerInTerritory(playerId, 2, gameState);
        // Assert
        assertEquals(12, result);
        assertEquals(0,resultNoTerritory);
        assertEquals(0, resultNoPlayer);

    }

    @Test
    public void testOnMessageFailBcNoNeighbor(){
        // Arrange Message in String format
        String jsonMessage = "{\"messageType\":\"MOVEMENT_REQUEST\",\"fromID\":2,\"toID\":3,\"units\":{\"TOASTS\":0,\"DUMBAS\":2,\"KOOBRAS\":1}}";
        // Arrange GameState
        UUID playerId = UUID.randomUUID();
        UUID playerId2 = UUID.randomUUID();
        GameState gameState = new GameState(0, Phase.MOVEMENT,UUID.randomUUID(), false,new ArrayList<>(), new ArrayList<>());
        TerritoryGameState territoryGameState = new TerritoryGameState(1,"NEUTRAL",false, new ArrayList<>());
        TerritoryGameState territoryGameState2 = new TerritoryGameState(2,"NEUTRAL",false, new ArrayList<>());
        TerritoryGameState territoryGameState3 = new TerritoryGameState(3, "NEUTRAL", false, new ArrayList<>());
        gameState.territories.add(territoryGameState);
        gameState.territories.add(territoryGameState2);
        gameState.territories.add(territoryGameState3);
        UnitGameState unitGameState = new UnitGameState(playerId,7,3,2);
        gameState.territories.get(0).units.add(unitGameState);
        UnitGameState unitGameState2 = new UnitGameState(playerId2, 8,8,2);
        gameState.territories.get(0).units.add(unitGameState2);
        // Arrange Boardconfig
        GameConnection gameConnection = new GameConnection(playerId, UUID.randomUUID(), "hello", Role.PLAYER, mock(WebSocket.class));
        BoardConfig boardConfig = new BoardConfig();
        boardConfig.territoryConnections = new int[][]{ {1,2},{1,3}};
        Lobby lobby = new Lobby(UUID.randomUUID(), 8, 10, true, boardConfig, new GameConfig());
        GameRepository gameRepository = new GameRepository(lobby);
        gameRepository.saveGameState(gameState);
        // Initialize phase to use boardconfig
        MovementPhase movementPhase = new MovementPhase(gameRepository, mock(Broadcaster.class), mock(StatService.class));
        //movementPhase.initalize();
        // Act
        GameState gameStateBefore = movementPhase.getGameState();
        ServerMessage serverMessage = movementPhase.onMessage(jsonMessage, MessageType.MOVEMENT_REQUEST, gameConnection);
        GameState gameStateAfter = movementPhase.getGameState();
        // Assert
        assertEquals(ErrorMessage.class, serverMessage.getClass());
        assertEquals(gameStateBefore, gameStateAfter);

    }

    @Test
    public void testOnMessageFailBcNotEnoughUnits(){
        // Arrange Message in String format
        String jsonMessage = "{\"messageType\":\"MOVEMENT_REQUEST\",\"fromID\":1,\"toID\":2,\"units\":{\"TOASTS\":0,\"DUMBAS\":2,\"KOOBRAS\":5}}";
        // Arrange GameState
        UUID playerId = UUID.randomUUID();
        UUID playerId2 = UUID.randomUUID();
        GameState gameState = new GameState(0, Phase.MOVEMENT,UUID.randomUUID(), false,new ArrayList<>(), new ArrayList<>());
        TerritoryGameState territoryGameState = new TerritoryGameState(1,"NEUTRAL",false, new ArrayList<>());
        TerritoryGameState territoryGameState2 = new TerritoryGameState(2,"NEUTRAL",false, new ArrayList<>());
        TerritoryGameState territoryGameState3 = new TerritoryGameState(3, "NEUTRAL", false, new ArrayList<>());
        gameState.territories.add(territoryGameState);
        gameState.territories.add(territoryGameState2);
        gameState.territories.add(territoryGameState3);
        UnitGameState unitGameState = new UnitGameState(playerId,7,3,2);
        gameState.territories.get(0).units.add(unitGameState);
        UnitGameState unitGameState2 = new UnitGameState(playerId2, 8,8,2);
        gameState.territories.get(0).units.add(unitGameState2);
        //Arrange BoardConfig
        GameConnection gameConnection = new GameConnection(playerId, UUID.randomUUID(), "hello", Role.PLAYER, mock(WebSocket.class));
        BoardConfig boardConfig = new BoardConfig();
        boardConfig.territoryConnections = new int[][]{ {1,2},{1,3}};
        Lobby lobby = new Lobby(UUID.randomUUID(), 8, 10, true, boardConfig, new GameConfig());
        GameRepository gameRepository = new GameRepository(lobby);
        gameRepository.saveGameState(gameState);
        // Initialize phase to use BoardConfig
        MovementPhase movementPhase = new MovementPhase(gameRepository, mock(Broadcaster.class), mock(StatService.class));
        //movementPhase.initalize();
        // Act
        GameState gameStateBefore = movementPhase.getGameState();
        ServerMessage serverMessage = movementPhase.onMessage(jsonMessage, MessageType.MOVEMENT_REQUEST, gameConnection);
        GameState gameStateAfter = movementPhase.getGameState();
        // Assert
        assertEquals(ErrorMessage.class, serverMessage.getClass());
        assertEquals(gameStateBefore, gameStateAfter);

    }

    @Test
    public void testOnMessageFailBcToManyUnits(){
        // Arrange Message in String format
        String jsonMessage = "{\"messageType\":\"MOVEMENT_REQUEST\",\"fromID\":2,\"toID\":1,\"units\":{\"TOASTS\":0,\"DUMBAS\":2,\"KOOBRAS\":1}}";
        // Arrange GameState
        UUID playerId = UUID.randomUUID();
        UUID playerId2 = UUID.randomUUID();
        GameState gameState = new GameState(0, Phase.MOVEMENT,UUID.randomUUID(), false,new ArrayList<>(), new ArrayList<>());
        TerritoryGameState territoryGameState = new TerritoryGameState(1,"NEUTRAL",false, new ArrayList<>());
        TerritoryGameState territoryGameState2 = new TerritoryGameState(2,"NEUTRAL",false, new ArrayList<>());
        TerritoryGameState territoryGameState3 = new TerritoryGameState(3, "NEUTRAL", false, new ArrayList<>());
        gameState.territories.add(territoryGameState);
        gameState.territories.add(territoryGameState2);
        gameState.territories.add(territoryGameState3);
        UnitGameState unitGameState = new UnitGameState(playerId,7,3,2);
        gameState.territories.get(0).units.add(unitGameState);
        UnitGameState unitGameState2 = new UnitGameState(playerId2, 8,8,2);
        gameState.territories.get(0).units.add(unitGameState2);
        UnitGameState unitGameState3 = new UnitGameState(playerId, 8,8,8);
        gameState.territories.get(1).units.add(unitGameState3);
        // Arrange BoardConfig
        GameConnection gameConnection = new GameConnection(playerId, UUID.randomUUID(), "hello", Role.PLAYER, mock(WebSocket.class));
        BoardConfig boardConfig = new BoardConfig();
        boardConfig.territoryConnections = new int[][]{ {1,2},{1,3}};
        // Arrange GameConfig
        GameConfig gameConfig = new GameConfig();
        gameConfig.maxUnitThreshold = 12;
        Lobby lobby = new Lobby(UUID.randomUUID(), 8, 10, true, boardConfig, gameConfig);
        GameRepository gameRepository = new GameRepository(lobby);
        gameRepository.saveGameState(gameState);
        //Initialize phase to use Board- and GameConfig
        MovementPhase movementPhase = new MovementPhase(gameRepository, mock(Broadcaster.class), mock(StatService.class));
        //movementPhase.initalize();
        //Act
        GameState gameStateBefore = movementPhase.getGameState();
        ServerMessage serverMessage = movementPhase.onMessage(jsonMessage, MessageType.MOVEMENT_REQUEST, gameConnection);
        GameState gameStateAfter = movementPhase.getGameState();
        //Assert
        assertEquals(ErrorMessage.class, serverMessage.getClass());
        assertEquals(gameStateBefore, gameStateAfter);

    }

    @Test
    public void testOnMessageFailTerritoryDoesntExist(){
        // Arrange Message
        String jsonMessage = "{\"messageType\":\"MOVEMENT_REQUEST\",\"fromID\":2,\"toID\":4,\"units\":{\"TOASTS\":0,\"DUMBAS\":2,\"KOOBRAS\":1}}";
        // Arrange GameState
        UUID playerId = UUID.randomUUID();
        UUID playerId2 = UUID.randomUUID();
        GameState gameState = new GameState(0, Phase.MOVEMENT,UUID.randomUUID(), false,new ArrayList<>(), new ArrayList<>());
        TerritoryGameState territoryGameState = new TerritoryGameState(1,"NEUTRAL",false, new ArrayList<>());
        TerritoryGameState territoryGameState2 = new TerritoryGameState(2,"NEUTRAL",false, new ArrayList<>());
        TerritoryGameState territoryGameState3 = new TerritoryGameState(3, "NEUTRAL", false, new ArrayList<>());
        gameState.territories.add(territoryGameState);
        gameState.territories.add(territoryGameState2);
        gameState.territories.add(territoryGameState3);
        UnitGameState unitGameState = new UnitGameState(playerId,7,3,2);
        gameState.territories.get(0).units.add(unitGameState);
        UnitGameState unitGameState2 = new UnitGameState(playerId2, 8,8,2);
        gameState.territories.get(0).units.add(unitGameState2);
        UnitGameState unitGameState3 = new UnitGameState(playerId, 8,8,8);
        gameState.territories.get(1).units.add(unitGameState3);
        //Arrange BoardConfig
        GameConnection gameConnection = new GameConnection(playerId, UUID.randomUUID(), "hello", Role.PLAYER, mock(WebSocket.class));
        BoardConfig boardConfig = new BoardConfig();
        boardConfig.territoryConnections = new int[][]{ {1,2},{1,3}};
        //Arrange GameConfig
        GameConfig gameConfig = new GameConfig();
        gameConfig.maxUnitThreshold = 12;
        Lobby lobby = new Lobby(UUID.randomUUID(), 8, 10, true, boardConfig, gameConfig);
        GameRepository gameRepository = new GameRepository(lobby);
        gameRepository.saveGameState(gameState);
        //Initialize phase to use Board and GameConfig
        MovementPhase movementPhase = new MovementPhase(gameRepository, mock(Broadcaster.class), mock(StatService.class));
        //Act
        GameState gameStateBefore = movementPhase.getGameState();
        ServerMessage serverMessage = movementPhase.onMessage(jsonMessage, MessageType.MOVEMENT_REQUEST, gameConnection);
        GameState gameStateAfter = movementPhase.getGameState();
        //Assert
        assertEquals(InvalidMessage.class, serverMessage.getClass());
        assertEquals(gameStateBefore, gameStateAfter);

    }

    @Test
    public void testOnMessageFailBcWrongMessageType(){
        //Arrange Message
        String jsonMessage = "{\"messageType\":\"FIGHT_REQUEST\",\"fromID\":2,\"toID\":1,\"units\":{\"TOASTS\":0,\"DUMBAS\":2,\"KOOBRAS\":1}}";
        //Arrange GameState
        UUID playerId = UUID.randomUUID();
        UUID playerId2 = UUID.randomUUID();
        GameState gameState = new GameState(0, Phase.MOVEMENT,UUID.randomUUID(), false,new ArrayList<>(), new ArrayList<>());
        TerritoryGameState territoryGameState = new TerritoryGameState(1,"NEUTRAL",false, new ArrayList<>());
        TerritoryGameState territoryGameState2 = new TerritoryGameState(2,"NEUTRAL",false, new ArrayList<>());
        TerritoryGameState territoryGameState3 = new TerritoryGameState(3, "NEUTRAL", false, new ArrayList<>());
        gameState.territories.add(territoryGameState);
        gameState.territories.add(territoryGameState2);
        gameState.territories.add(territoryGameState3);
        UnitGameState unitGameState = new UnitGameState(playerId,7,3,2);
        gameState.territories.get(0).units.add(unitGameState);
        UnitGameState unitGameState2 = new UnitGameState(playerId2, 8,8,2);
        gameState.territories.get(0).units.add(unitGameState2);
        UnitGameState unitGameState3 = new UnitGameState(playerId, 8,8,8);
        gameState.territories.get(1).units.add(unitGameState3);
        //Arrange BoardConfig
        GameConnection gameConnection = new GameConnection(playerId, UUID.randomUUID(), "hello", Role.PLAYER, mock(WebSocket.class));
        BoardConfig boardConfig = new BoardConfig();
        boardConfig.territoryConnections = new int[][]{ {1,2},{1,3}};
        //Arrange GameConfig
        GameConfig gameConfig = new GameConfig();
        gameConfig.maxUnitThreshold = 12;
        Lobby lobby = new Lobby(UUID.randomUUID(), 8, 10, true, boardConfig, gameConfig);
        GameRepository gameRepository = new GameRepository(lobby);
        gameRepository.saveGameState(gameState);
        //initialize phase to use Game and BoardConfig
        MovementPhase movementPhase = new MovementPhase(gameRepository, mock(Broadcaster.class), mock(StatService.class));
        //Act
        GameState gameStateBefore = movementPhase.getGameState();
        ServerMessage serverMessage = movementPhase.onMessage(jsonMessage, MessageType.FIGHT_REQUEST, gameConnection);
        GameState gameStateAfter = movementPhase.getGameState();
        //Assert
        assertEquals(InvalidMessage.class, serverMessage.getClass());
        assertEquals(gameStateBefore, gameStateAfter);

    }


    @Test
    public void testOnMessageFailBcWrongFormat(){
        //Arrange Message
        String jsonMessage = "{\"messageType\":\"MOVEMENT_REQUEST\",\"toID\":4}";
        //Arrange Gamestate
        GameState gameState = new GameState();
        //Arrange GameConnection
        UUID playerId = UUID.randomUUID();
        GameConnection gameConnection = new GameConnection(playerId, UUID.randomUUID(), "hello", Role.PLAYER, mock(WebSocket.class));
        // Arrange Boardconfig
        BoardConfig boardConfig = new BoardConfig();
        boardConfig.territoryConnections = new int[][]{ {1,2},{1,3}};
        Lobby lobby = new Lobby(UUID.randomUUID(), 8, 10, true, boardConfig, new GameConfig());
        GameRepository gameRepository = new GameRepository(lobby);
        gameRepository.saveGameState(gameState);
        // Initialize phase to use boardconfig
        MovementPhase movementPhase = new MovementPhase(gameRepository, mock(Broadcaster.class), mock(StatService.class));
        //Act
        ServerMessage serverMessage = movementPhase.onMessage(jsonMessage, MessageType.MOVEMENT_REQUEST, gameConnection);
        //Assert
        assertEquals(InvalidMessage.class, serverMessage.getClass());
    }

    @Test
    public void testOnMessageRight(){
        //Arrange Message
        String jsonMessage = "{\"messageType\":\"MOVEMENT_REQUEST\",\"fromID\":1,\"toID\":2,\"units\":{\"TOASTS\":0,\"DUMBAS\":2,\"KOOBRAS\":1}}";
        //Arrange GameState
        UUID playerId = UUID.randomUUID();
        UUID playerId2 = UUID.randomUUID();
        GameState gameState = new GameState(0, Phase.MOVEMENT,UUID.randomUUID(), false,new ArrayList<>(), new ArrayList<>());
        TerritoryGameState territoryGameState = new TerritoryGameState(1,"NEUTRAL",false, new ArrayList<>());
        TerritoryGameState territoryGameState2 = new TerritoryGameState(2,"NEUTRAL",false, new ArrayList<>());
        TerritoryGameState territoryGameState3 = new TerritoryGameState(3, "NEUTRAL", false, new ArrayList<>());
        gameState.territories.add(territoryGameState);
        gameState.territories.add(territoryGameState2);
        gameState.territories.add(territoryGameState3);
        UnitGameState unitGameState = new UnitGameState(playerId,7,3,2);
        gameState.territories.get(0).units.add(unitGameState);
        UnitGameState unitGameState2 = new UnitGameState(playerId2, 8,8,2);
        gameState.territories.get(0).units.add(unitGameState2);
        //Arrange GameConnection
        GameConnection gameConnection = new GameConnection(playerId, UUID.randomUUID(), "hello", Role.PLAYER, mock(WebSocket.class));
        //Arrange BoardConfig
        BoardConfig boardConfig = new BoardConfig();
        boardConfig.territoryConnections = new int[][]{ {1,2},{1,3}};
        //Arrange GameConfig
        GameConfig gameConfig = new GameConfig();
        gameConfig.maxUnitThreshold = 24;
        Lobby lobby = new Lobby(UUID.randomUUID(), 8, 10, true, boardConfig, gameConfig);
        GameRepository gameRepository = new GameRepository(lobby);
        gameRepository.saveGameState(gameState);
        //initialize phase to use Game and BoardConfig
        MovementPhase movementPhase = new MovementPhase(gameRepository, mock(Broadcaster.class), mock(StatService.class));
        //Act
        GameState gameStateBefore = movementPhase.getGameState();
        ServerMessage serverMessage = movementPhase.onMessage(jsonMessage, MessageType.MOVEMENT_REQUEST, gameConnection);
        GameState gameStateAfter = movementPhase.getGameState();
        //Assert
        assertNull(serverMessage);
        assertEquals(0, movementPhase.getUnitsOfPlayerInTerritory(playerId, 2, gameStateAfter).toasts);
        assertEquals(2, movementPhase.getUnitsOfPlayerInTerritory(playerId, 2, gameStateAfter).dumbas);
        assertEquals(1, movementPhase.getUnitsOfPlayerInTerritory(playerId, 2, gameStateAfter).koobras);

    }


}