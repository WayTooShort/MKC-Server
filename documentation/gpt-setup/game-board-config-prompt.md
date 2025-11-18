I need your help to format a comprehensive prompt that will be sent to the GPT-4 API. 
This prompt should explain the structure and format of both the game configuration and the 
board configuration for a variant of the game Risk. The goal is to help the GPT-4 API understand 
these configurations so it can make the best decisions during gameplay.

### Game Configuration

Here is the game configuration representation in Java class:

```java
public class GameConfig {
    public int maxRounds;
    public int captureThreshold;
    public int captureThresholdGoldMine;
    public int coinsPerTerritory;
    public int coinsPerTerritoryGoldMine;
    public UnitGameConfig[] units;
    public int maxUnitThreshold;
    public int maxUnitThresholdGoldMine;
    public Map<UnitType, Integer> startUnits;
    public Map<TerrainType, Map<UnitType, Float>> territoryModifier;
    public float defenderModifier;
    public float winnerModifier;
    public float loserModifier;
    public Map<TerrainType, Float> territoryDangerModifier;
    public Map<UnitType, Float> desertionModifier;
    public Map<Phase, Integer> roundTimeout;
    public int maxErrorStrikes;
    public int chatTimeout;
}

public class UnitGameConfig {
    public String name;
    public int recruitingCost;
    public int maintenanceCost;
    public int fightingPower;
}

public enum UnitType {
    TOASTS,
    DUMBAS,
    KOOBRAS
}
public enum TerrainType {
    PLAINS,
    WATERS,
    LAVA,
    DESERT,
    SNOW,
    POISONFOREST
}

public enum Phase {
    SUPPLY,
    RECRUIT,
    MOVEMENT,
    FIGHT,
    COMPLETION
}
```

Here is an example of a game configuration in JSON format:

```json
{
  "maxRounds": 3,
  "captureThreshold": 1,
  "captureThresholdGoldMine": 3,
  "coinsPerTerritory": 25,
  "coinsPerTerritoryGoldMine": 50,
  "units": [
    {
      "name": "TOASTS",
      "recruitingCost": 18,
      "maintenanceCost": 9,
      "fightingPower": 18
    },
    {
      "name": "DUMBAS",
      "recruitingCost": 20,
      "maintenanceCost": 10,
      "fightingPower": 20
    },
    {
      "name": "KOOBRAS",
      "recruitingCost": 22,
      "maintenanceCost": 11,
      "fightingPower": 22
    }
  ],
  "maxUnitThreshold": 50,
  "maxUnitThresholdGoldMine": 100,
  "startUnits": {
    "TOASTS": 2,
    "DUMBAS": 2,
    "KOOBRAS": 2
  },
  "territoryModifier": {
    "PLAINS": {
      "TOASTS": 1.2,
      "DUMBAS": 1.1,
      "KOOBRAS": 1.3
    },
    "WATERS": {
      "TOASTS": 1.3,
      "DUMBAS": 1.1,
      "KOOBRAS": 1.2
    },
    "LAVA": {
      "TOASTS": 1.1,
      "DUMBAS": 1.2,
      "KOOBRAS": 1.3
    },
    "DESERT": {
      "TOASTS": 1.1,
      "DUMBAS": 1.3,
      "KOOBRAS": 1.2
    },
    "SNOW": {
      "TOASTS": 1.2,
      "DUMBAS": 1.3,
      "KOOBRAS": 1.1
    }
  },
  "defenderModifier": 1.5,
  "winnerModifier": 0.4,
  "loserModifier": 0.6,
  "territoryDangerModifier": {
    "PLAINS": 1.1,
    "WATERS": 1.5,
    "LAVA": 2.0,
    "DESERT": 1.4,
    "SNOW": 1.3
  },
  "desertionModifier": {
    "TOASTS": 0.05,
    "DUMBAS": 0.1,
    "KOOBRAS": 0.15
  },
  "roundTimeout": {
    "RECRUIT": 120000,
    "MOVEMENT": 120000,
    "FIGHT": 120000
  },
  "maxErrorStrikes": 100,
  "chatTimeout": 30000
}
```

### Board Configuration

Here is the board configuration representation in Java class:

```java
public class BoardConfig {
    public String name;
    public Territory[] territories;
    public int[][] territoryConnections;
    public int startCoins;
    public int minPlayers;
}

public class Territory {
    public int id;
    public TerrainType terrain;
    public boolean goldMine;
    public boolean startField;
}

public enum TerrainType {
    PLAINS,
    WATERS,
    LAVA,
    DESERT,
    SNOW,
    POISONFOREST
}
```

Here is an example of a board configuration in JSON format:

```json
{
  "name": "MARIUS SOPRALAND",
  "territories": [
    {
      "id": 1,
      "terrain": "PLAINS",
      "goldMine": false,
      "startField": true
    },
    {
      "id": 2,
      "terrain": "WATERS",
      "goldMine": true,
      "startField": true
    },
    {
      "id": 3,
      "terrain": "LAVA",
      "goldMine": false,
      "startField": true
    },
    {
      "id": 4,
      "terrain": "DESERT",
      "goldMine": false,
      "startField": true
    },
    {
      "id": 5,
      "terrain": "SNOW",
      "goldMine": true,
      "startField": true
    },
    {
      "id": 6,
      "terrain": "PLAINS",
      "goldMine": false,
      "startField": true
    }
  ],
  "territoryConnections": [
    [1,2],
    [1,3],
    [1,4],
    [1,5],
    [1,6],
    [2,3],
    [2,4],
    [2,5],
    [2,6],
    [3,4],
    [3,5],
    [3,6],
    [4,5],
    [4,6],
    [5,6]
  ],
  "startCoins": 1000,
  "minPlayers": 2
}
```

### Combined Prompt

Using this information, please create a concise and clear prompt that can be sent to the GPT-4 API. 
The prompt should include the structure definitions and the example JSON for both the 
game configuration and the board configuration. The objective is to ensure that GPT-4 understands 
how to interpret these configurations and use them to make informed decisions during gameplay.