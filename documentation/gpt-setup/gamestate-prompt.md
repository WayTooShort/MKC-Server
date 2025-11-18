I need your help to format a prompt that will be sent to the GPT-4 API. 
This prompt should explain the structure and format of the game state for a variant of the game Risk.
The goal is to help the GPT-4 API understand the game state messages it will receive in JSON format 
so it can make the best decisions during gameplay.

Here is the game state representation in Java class:

```java
public class GameState {
    final public MessageType messageType = MessageType.GAMESTATE;
    public int currentRound;
    public Phase nextPhase;
    public UUID lobbyID;
    public boolean isPaused;
    public ArrayList<PlayerGameState> players;
    public ArrayList<TerritoryGameState> territories;
}

public class PlayerGameState {
    public UUID playerID;
    public String name;
    public Character character;
    public int playerCoins;
    @JsonProperty("isActive")
    public boolean isActive;
    public int conqueredTerritories;
    public Map<UnitType, Integer> unitsAll;
}

public class TerritoryGameState {
    public int territoryID;
    public String conquered;
    public boolean goldMine;
    public ArrayList<UnitGameState> units;
}

public class UnitGameState {
    public UUID playerID;
    @JsonProperty("TOASTS")
    public int toasts;
    @JsonProperty("DUMBAS")
    public int dumbas;
    @JsonProperty("KOOBRAS")
    public int koobras;
}
```

Here is an example of a valid game state in JSON format:

```json
{
  "messageType": "GAMESTATE",
  "currentRound": 1,
  "nextPhase": "MOVEMENT",
  "lobbyID": "832c59e7-d663-4c94-ae3c-6279e29b31bc",
  "isPaused": false,
  "players": [
    {
      "playerID": "85503056-6d16-489f-9298-ea7dcf3d2605",
      "name": "Player1856",
      "character": "MARIUS",
      "playerCoins": 965,
      "conqueredTerritories": 1,
      "unitsAll": {
        "TOASTS": 2,
        "DUMBAS": 2,
        "KOOBRAS": 2
      },
      "isActive": true
    },
    {
      "playerID": "c2b02355-0dbe-42dd-b3ac-b6e8f5eeb4dc",
      "name": "Player1854",
      "character": "LUIS",
      "playerCoins": 990,
      "conqueredTerritories": 1,
      "unitsAll": {
        "TOASTS": 2,
        "DUMBAS": 2,
        "KOOBRAS": 2
      },
      "isActive": true
    }
  ],
  "territories": [
    {
      "territoryID": 1,
      "conquered": "85503056-6d16-489f-9298-ea7dcf3d2605",
      "goldMine": false,
      "units": [
        {
          "playerID": "85503056-6d16-489f-9298-ea7dcf3d2605",
          "TOASTS": 2,
          "DUMBAS": 2,
          "KOOBRAS": 2
        }
      ]
    },
    {
      "territoryID": 2,
      "conquered": "c2b02355-0dbe-42dd-b3ac-b6e8f5eeb4dc",
      "goldMine": true,
      "units": [
        {
          "playerID": "c2b02355-0dbe-42dd-b3ac-b6e8f5eeb4dc",
          "TOASTS": 2,
          "DUMBAS": 2,
          "KOOBRAS": 2
        }
      ]
    },
    {
      "territoryID": 3,
      "conquered": "NEUTRAL",
      "goldMine": false,
      "units": []
    },
    {
      "territoryID": 4,
      "conquered": "NEUTRAL",
      "goldMine": false,
      "units": []
    },
    {
      "territoryID": 5,
      "conquered": "NEUTRAL",
      "goldMine": true,
      "units": []
    },
    {
      "territoryID": 6,
      "conquered": "NEUTRAL",
      "goldMine": false,
      "units": []
    }
  ],
  "paused": false
}
```

Using this information, please create a concise and clear prompt that can be sent to the GPT-4 API. 
The prompt should include the structure definitions and the example JSON, 
ensuring that GPT-4 understands how to interpret the game state messages and make informed 
decisions based on them.
