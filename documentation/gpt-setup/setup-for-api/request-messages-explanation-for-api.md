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