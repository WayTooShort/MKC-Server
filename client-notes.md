
# release
- [x] ai documentation
- [x] ai test coverage
- [x] push docker container ai to gitlab
- [] merge ai dev-main to main

- [x] push docker container server to gitlab

- [] push editor binary to gitlab
- [] merge editor dev-main to main

- [] find a way to host server, idea 1: leave pc at home on, idea 2: host lan on phone
- [] test everything working


# client
## fixes
- [x] opt event popups have wrong order
- [x] can't attack in prod
- [x] end phase button working only in lower half
- [x] movement ui showing how many units to move breaks the line after 10 (10) because of too many text characters
- [x] can attack in territory where you do not have units
- [x] spectator joining running game
- [x] multi-threading reconnect to fix lag
- [x] negative gold in recruit phase (?), maybe fixed
- [x] attack don the king too long
- [x] max units on movement wrong
- [x] scroll in end scene
- [x] beenden button in start scene
- [x] can't attack sometimes (?), maybe fixed
- [x] completion phase in ui too long
- [x] sometimes you can move units twice (?), maybe fixed
- [x] disconnect popup shown on end scene, maybe fixed
- [x] clear all popups in end scene

!!!!!!!!!!!!!!!!!
- can not attack: territory owned by tulplena, tulplena cant attack, tulpena: 7 units, jonni: 11


## feats
- [x] image in end scene
- [x] character names in end scene
- [x] reset database on main menu load
- [x] pause
- [x] reconnect
- [x] spectator
- [x] show which territories belong to who
- [x] colors for characters
- [x] show units in territories
- [x] camera max bounds
- [x] back to main menu from game
- [x] return to main menu button in lobby
- [x] spectator count and spectator names in lobby
- [x] no character selection for spectator in lobby
- [x] buttons in end scene
- [x] movement animation not shown for territory with units
- [x] stop after 3 reconnects
- [x] no actions allowed while isActive for player is false
- [x] tests movement
- [x] tests fight
- [x] tests territory info ui
- [x] tests player info ui
- [x] tests start scene
- [x] tests recruit
- [x] documentation (scripted)

- [] tests input (?) NO

- [] Icon for EXE 
- [] company information


## QOL
- [x] fix map
- [x] movement toasts größer
- [x] event panel schwarz
- [x] liste in conquers ausgeben
- [x] opt event to string
- [x] bigger gold mine
- [x] multiple popups get created on repeated esc press
- [x] terrain colors (poisonforest green)
- [x] Popup Text
- [x] blue color for bowser is bad to see
- [x] select button in lobby scene bigger, main menu button smaller
- [x] start scene connect check for invalid url string and send error
- [x] lobby scene UI (?)

- [] multi-threaded connect in start scene
- [] set buttons on active false if they can't be used. enabled doesn't show properly
- [] show terrain in UI
- [] recruit UI coins und unit space
- [] you lost and are now spectator popup
- [] end scene UI
- [] Lerp Camera
- [] scroll chat to most recent message
- [] UI showing what Units Cost and which Unit is best in which territory

- [] Pfanne auf Amazon bestellen


# server
- [x] multi-threading
- [x] game end message only shows active players
- [x] test bad words server lul
- [x] fix bad words server (connection timed out)

- [] no connected message on joining running game as spectator (?)
- [] check if client is set as inactive after losing


# KI
- [x] fight phase
- [x] movement phase

- [] docker container
- [] tests
- [] start with command line with url parameter



# UI
- max Rounds (phaseUI)

- capture threshold 2x (gameInfo general)
- coinsPerTerritory 2x (gameInfo general)
- maxUnits 2x (gameInfo general)

- unit costs 2x (gameInfo recruit)

- fighting power (gameInfo fight)
- defender modifier (gameInfo fight)
- winner/loser (gameInfo fight)

- best unit per territory 1x (gameInfo all UIs)

- territory danger ??

- maybe show all on Press "I" in big UI
















