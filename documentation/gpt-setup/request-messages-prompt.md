I need your help to format a comprehensive prompt that will be sent to the GPT-4 API. This prompt should 
explain the structure and format of the messages the API can use to send back game decisions based on the 
current game phase. There are three types of messages: RecruitRequest, MovementRequest, and 
FightRequest. The goal is to help the GPT-4 API understand these message formats so it can properly 
respond during each phase of the game.

### RecruitRequest Message

Here is the RecruitRequestMessage representation in Java class:

```java
public class RecruitRequestMessage {
    final public MessageType messageType = MessageType.RECRUIT_REQUEST;
    public int territoryID;
    public Map<UnitType, Integer> units;
}
```

Here is an example of a RecruitRequestMessage in JSON format:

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

### MovementRequest Message

Here is the MovementRequestMessage representation in Java class:

```java
public class MovementRequestMessage {
    final public MessageType messageType = MessageType.MOVEMENT_REQUEST;
    public int fromID;
    public int toID;
    public Map<UnitType, Integer> units;
}
```

Here is an example of an MovementRequestMessage in JSON format:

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

### FightRequest Message

Here is the FightRequestMessage representation in Java class:

```java
public class FightRequestMessage {
    final public MessageType messageType = MessageType.FIGHT_REQUEST;
    public int territoryID;
    public UUID defenderID;
}
```

Here is an example of a FightRequestMessage in JSON format:

```json
{
  "messageType": "FIGHT_REQUEST",
  "territoryID": 1,
  "defenderID": "f8f34df7-4cd9-4e0d-bc37-94b38d1d061c"
}
```

### Combined Prompt

Using this information, please create a concise and clear prompt that can be sent to the GPT-4 API. 
The prompt should include the structure definitions and the example JSON for each type of message. 
The objective is to ensure that GPT-4 understands how to format its responses correctly based on the 
current game phase.