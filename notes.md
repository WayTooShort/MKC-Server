## TODO

### Overall

- [x] Docker image and start
- [x] stop server running
- [x] statistics
- [x] logger
- [x] implement logger in correct places
- [x] queue pause until next phase start
- [x] delete everything inside GameData folder on shutdown
- [x] implement stats.notify in correct places
- [x] game logic
- [x] tests
- [x] winner
- [x] add JsonCreator to all client messages
- [x] validate config on load
- [x] add adjacencyList and tests in movementPhase from branch 21-movement
- [x] remove adjacencyList from gamedata etc
- [x] fix movement phase tests
- [x] error message instead of invalid for message meant for last phase
- [x] gamestate at end of phase
- [x] initialise and send gamestate after start
- [x] change isActive value in playergamestate on disconnect
- [x] OptRecruitMessage gives playerRecruit: null on no recruit event
- [x] movement phase moved 2 instead of 1 unit
- [x] OptMovementEvent says no units were moved
- [x] fight phase lost too many units in territory and negative values
- [x] end request
- [x] player without units doesn't get removed from territory gamestate in fight phase
- [x] increment player count in lobby on connect
- [x] metric per player on game end (orhan)
- [x] chat timeout (orhan)
- [x] fix lobby generation, max players get set from constructor
- [x] fix set end request boolean in map to false in resolve method in game for every player
- [x] fix no messages from inactive players are allowed
- [x] fix opt_supply_event cap coins lost on maximum number of coins player has if all are lost
- [x] set next phase in last phase to completion again
- [x] fix if player is out: conquered territories still 1, should be 0 (in completion phase)
- [x] fix completion phase increment round number
- [x] PlayerGameState in GameState has field "active", where does this come from?
- [x] check if spectator can join a running game
- [x] fix if player is out: isActive false in gamestate
- [x] fix opt_fight_event message attacker units remaining shows minus double amount of lost units
- [x] fix opt_fight_event message defender units remaining shows minus values
- [x] fix game end message stats display value shows null
- [x] JavaDoc for Game
- [x] generate finished JavaDoc
- [x] add run configuration to readme (not important)

- [] set logging level (not important)

- [] send GameState to Spectator after connect to running game (?)
- [] pause timeout wo?


## Debug


## Notes
ascii art font choices:
- 1943
- c1
- char1
- collosal
- doh
- dotmatrix
- unarmed
- univers

https://de.rakko.tools/tools/68/

Hi, you are a software developer working with java. I provide you with java methods und you reply only with a JavaDoc comment that summarizes the method in one sentence and then shortly explains what the method does in another paragraph inside the JavaDoc comment. Also add parameters and return values to the comment.
Here is the first method:
"

"