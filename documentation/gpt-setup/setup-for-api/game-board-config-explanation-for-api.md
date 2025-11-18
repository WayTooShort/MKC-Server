You will receive game configuration and board configuration messages for a variant of the game Risk. These configurations are represented in JSON format with the following structures:

## Game Configuration

**GameConfig Structure:**
- `maxRounds`: An integer representing the maximum number of rounds in the game.
- `captureThreshold`: An integer representing the threshold for capturing territories.
- `captureThresholdGoldMine`: An integer representing the threshold for capturing territories with a gold mine.
- `coinsPerTerritory`: An integer representing the coins earned per conquered territory.
- `coinsPerTerritoryGoldMine`: An integer representing the coins earned per conquered territory with a gold mine.
- `units`: An array of `UnitGameConfig` objects representing the different types of units.
- `maxUnitThreshold`: An integer representing the maximum number of units allowed per territory.
- `maxUnitThresholdGoldMine`: An integer representing the maximum number of units allowed per territory with a gold mine.
- `startUnits`: A map with `UnitType` keys (`TOASTS`, `DUMBAS`, `KOOBRAS`) and integer values representing the starting number of each unit type.
- `territoryModifier`: A map with `TerrainType` keys and values that are maps of `UnitType` to float representing the fighting power modifiers for units in different terrains.
- `defenderModifier`: A float representing the fighting power modifier for defenders.
- `winnerModifier`: A float representing the reward modifier for winners of battles.
- `loserModifier`: A float representing the penalty modifier for losers of battles.
- `territoryDangerModifier`: A map with `TerrainType` keys and float values representing the danger modifiers for different terrains.
- `desertionModifier`: A map with `UnitType` keys and float values representing the desertion rates for different unit types.
- `roundTimeout`: A map with `Phase` keys and integer values representing the timeout duration for each phase.
- `maxErrorStrikes`: An integer representing the maximum number of error strikes before a player is penalized.
- `chatTimeout`: An integer representing the timeout duration for chat.

**UnitGameConfig Structure:**
- `name`: A string representing the unit name.
- `recruitingCost`: An integer representing the cost to recruit the unit.
- `maintenanceCost`: An integer representing the cost to maintain the unit.
- `fightingPower`: An integer representing the fighting power of the unit.

**UnitType Enum:**
- `TOASTS`
- `DUMBAS`
- `KOOBRAS`

**TerrainType Enum:**
- `PLAINS`
- `WATERS`
- `LAVA`
- `DESERT`
- `SNOW`
- `POISONFOREST`

**Phase Enum:**
- `SUPPLY`
- `RECRUIT`
- `MOVEMENT`
- `FIGHT`
- `COMPLETION`

**Example Game Configuration in JSON:**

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

## Board Configuration

**BoardConfig Structure:**
- `name`: A string representing the board name.
- `territories`: An array of `Territory` objects representing the territories on the board.
- `territoryConnections`: A 2D array of integers representing connections between territories.
- `startCoins`: An integer representing the starting coins for each player.
- `minPlayers`: An integer representing the minimum number of players required.

**Territory Structure:**
- `id`: An integer representing the unique identifier for the territory.
- `terrain`: A `TerrainType` representing the type of terrain in the territory.
- `goldMine`: A boolean indicating whether the territory has a gold mine.
- `startField`: A boolean indicating whether the territory is a starting field.

**Example Board Configuration in JSON:**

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
    [1, 2],
    [1, 3],
    [1, 4],
    [1, 5],
    [1, 6],
    [2, 3],
    [2, 4],
    [2, 5],
    [2, 6],
    [3, 4],
    [3, 5],
    [3, 6],
    [4, 5],
    [4, 6],
    [5, 6]
  ],
  "startCoins": 1000,
  "minPlayers": 2
}
```

Use this information to interpret the game and board configuration messages and make informed decisions during gameplay.