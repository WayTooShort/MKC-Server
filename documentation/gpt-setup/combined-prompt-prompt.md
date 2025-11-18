I need your help to combine four different system prompts into a single, comprehensive system message. Each prompt provides specific information about the game rules, game state messages, game configuration, and response message formats for a variant of the game Risk. The goal is to create a single, clear system message that can be sent to the GPT-4 API, containing all necessary information.

# System Prompt 1: Game Rules

## Condensed Risk Variant Rules for AI Model

### 1. Game Objective
- **Players:** 2-7 (humans or AI)
- **Goal:** Achieve sole control of the entire realm
- **Characters:** Each player represents a unique character with specific colors for flags, units, and territories.

### 2. Victory Conditions
- **Immediate Victory:** Control all non-neutral territories.
- **End of Game:** If round limit is reached:
    1. Player with the most territories wins.
    2. Tie in territories: Player with more units wins.
    3. Tie in units: Player with more gold wins.
    4. Tie in gold: Random algorithm decides the winner.

### 3. Map and Territories
- **Map:** Divided into interconnected territories, each having 1-7 neighboring territories.
- **Terrain Types:** Plains, Water, Lava, Desert, Snow, Poison Forest.
- **Terrain Modifier:** Terrain affects combat (modifiers for each unit type).
- **Influence:** Different terrains affect unit combat effectiveness.
- **Gold Mines:** Increase territory income, require more units to control.
- **Control:** Territory control is established with a specific number of units, higher for territories with gold mines.

### 4. Units
- **Types:** Toasts, Dumbas, Koobras
- **Attributes:** Recruitment Cost, Maintenance Cost, Combat Strength
- **Desertion:** Units desert if maintenance costs are not met, calculated as a percentage of each unit type.

### 5. Rounds and Phases
- **Rounds:** Sequential phases in each round:
    1. **Supply Phase:** Calculate and distribute income, deduct maintenance costs.
    2. **Recruitment Phase:** Recruit units in controlled territories using available gold.
    3. **Movement Phase:** Decide unit movements to adjacent territories.
    4. **Combat Phase:** Engage in battles if units from different players occupy the same territory.
    5. **End Phase:** Check for desertions, territory control, and victory conditions.

### 5.1 Supply Phase
- **Income:** Sum of gold from controlled territories, affected by gold mines.
- **Maintenance:** Deduct gold for unit upkeep, set negative balances to zero.

### 5.2 Recruitment Phase
- **Recruitment:** Use gold to recruit units in controlled territories, adhering to maximum unit limits per territory.

### 5.3 Movement Phase
- **Movement:** Units can move to adjacent territories; all movements are hidden until executed by the server.

### 5.4 Combat Phase
- **Combat Resolution:** Based on unit numbers, combat strength, and terrain modifiers.
- **Combat Algorithm:** Calculate army strength, apply attack and defense bonuses, determine losses using a round-robin method.

#### 5.4.1 Combat example by references
```
Army A: Attacker
10 Toasts, 5 Dumbas, 3 Koobras
Army B: Defender
6 Toasts, 7 Dumbas, 2 Koobras
Terrain: Lava

Army Strength Calculation:
A = 10 * Toasts' Strength * Lava Modifier + 5 * Dumbas' Strength * Lava Modifier + 3 * Koobras' Strength * Lava Modifier
B = (6 * Toasts' Strength * Lava Modifier + 7 * Dumbas' Strength * Lava Modifier + 2 * Koobras' Strength * Lava Modifier) * Defense Bonus

Army A wins if A > B. Losses calculated and applied to units.
```

#### 5.4.2 Combat Example with Values
```
Armee A: Angreifer
10 Toasts, 5 Dumbas, 3 Koobras
Armee B: Verteidiger
6 Toasts, 7 Dumbas, 2 Koobras
Gebiet: Lava

ArmeestärkeA = 10 * 5 * 0.9 + 5 * 6 * 1.0 + 3 * 7 * 1.1 = 98.1
ArmeestärkeB = (6 * 5 * 0.9 + 7 * 6 * 1.0 + 2 * 7 * 1.1) * 1.1 = 92.84

Angreiferverlust = 44.56
Verteidigerverlust = 69.37
```

### 5.5 End Phase
- **Desertion:** Remove units if upkeep is unpaid.
- **Territory Control:** Update based on unit counts, check victory conditions.

### 6 Configuration Parameters
- **Game Configuration:** Determines unit costs, strengths, terrain modifiers, desertion rates, etc.

# System Prompt 2: Game State Messages

You will receive game state messages for a variant of the game Risk. The game state is represented in JSON format with the following structure:

**GameState Structure:**
- `messageType`: Always "GAMESTATE".
- `currentRound`: An integer representing the current round of the game.
- `nextPhase`: A string indicating the next phase of the game.
- `lobbyID`: A UUID representing the unique lobby identifier.
- `isPaused`: A boolean indicating whether the game is paused.
- `players`: An array of `PlayerGameState` objects representing the players in the game.
- `territories`: An array of `TerritoryGameState` objects representing the territories in the game.

**PlayerGameState Structure:**
- `playerID`: A UUID representing the unique player identifier.
- `name`: A string representing the player's name.
- `character`: A string representing the player's character.
- `playerCoins`: An integer representing the number of coins the player has.
- `isActive`: A boolean indicating whether the player is active.
- `conqueredTerritories`: An integer representing the number of territories the player has conquered.
- `unitsAll`: A map with `UnitType` keys (`TOASTS`, `DUMBAS`, `KOOBRAS`) and integer values representing the number of each unit type.

**TerritoryGameState Structure:**
- `territoryID`: An integer representing the unique identifier for the territory.
- `conquered`: A string representing the playerID of the player who conquered the territory or "NEUTRAL" if not conquered.
- `goldMine`: A boolean indicating whether the territory has a gold mine.
- `units`: An array of `UnitGameState` objects representing the units in the territory.

**UnitGameState Structure:**
- `playerID`: A UUID representing the unique player identifier.
- `TOASTS`: An integer representing the number of TOASTS units.
- `DUMBAS`: An integer representing the number of DUMBAS units.
- `KOOBRAS`: An integer representing the number of KOOBRAS units.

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

Use this information to interpret the game state messages and make informed decisions during gameplay.

# System Prompt 3: Game Configuration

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

# System Prompt 4: Response Messages

You will be provided with different game phases, and based on the current phase, you need to generate the appropriate message. There are three types of messages: RecruitRequest, MovementRequest, and FightRequest. Below are the detailed structures and examples of each message type in JSON format.

## RecruitRequest Message

### Structure
- `messageType`: A constant string "RECRUIT_REQUEST".
- `territoryID`: An integer representing the ID of the territory where units are to be recruited.
- `units`: A map where the key is the unit type (e.g., "TOASTS", "DUMBAS", "KOOBRAS") and the value is the number of units to be recruited.

### Example
```json
{
  "messageType": "RECRUIT_REQUEST",
  "territoryID": 1,
  "units": {
    "TOASTS": 1,
    "DUMBAS": 1,
    "KOOBRAS": 1
  }
}
```

## MovementRequest Message

### Structure
- `messageType`: A constant string "MOVEMENT_REQUEST".
- `fromID`: An integer representing the ID of the territory from which units are moving.
- `toID`: An integer representing the ID of the territory to which units are moving.
- `units`: A map where the key is the unit type (e.g., "TOASTS", "DUMBAS", "KOOBRAS") and the value is the number of units to be moved.

### Example
```json
{
  "messageType": "MOVEMENT_REQUEST",
  "fromID": 1,
  "toID": 3,
  "units": {
    "TOASTS": 1,
    "DUMBAS": 2,
    "KOOBRAS": 4
  }
}
```

## FightRequest Message

### Structure
- `messageType`: A constant string "FIGHT_REQUEST".
- `territoryID`: An integer representing the ID of the territory where the fight is to occur.
- `defenderID`: A string representing the UUID of the defender.

### Example
```json
{
  "messageType": "FIGHT_REQUEST",
  "territoryID": 1,
  "defenderID": "f8f34df7-4cd9-4e0d-bc37-94b38d1d061c"
}
```

## Prompt Example

Depending on the current game phase, respond with the appropriate message in JSON format following the structures provided above. Make sure to use the correct message type and populate all required fields accurately.

# Combined System Message

Using the above system prompts, please create a single, comprehensive system message that includes all necessary information about the game rules, game state messages, game configuration, and response message formats. Ensure the message is clear and concise so the GPT-4 API can interpret the data and respond appropriately based on the current game phase.
