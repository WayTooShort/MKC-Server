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