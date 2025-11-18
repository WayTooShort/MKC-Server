
/* -------- Variables -------- */

var messages = document.querySelector('#messages');
var messagesOpt = document.querySelector('#opt-messages');
var lastGameStatePlayers = document.querySelector('#last-gameState-players');
var lastGameStateTerritories = document.querySelector('#last-gameState-territories');
var templateHeader = document.querySelector('#template-header');
var input = document.querySelector('#input');
var playerIdDisplay = document.querySelector('#player-id');

var toggleMessagesButton = document.querySelector('#toggle-messages');
var sendButton = document.querySelector('#send-button');
var connectButton = document.querySelector('#connect-button');
var readyButton = document.querySelector('#ready-button');
var reConnectButton = document.querySelector('#reConnect-button');
var urlInput = document.querySelector('#connect');
var loginPlayerButton = document.querySelector('#connect-player');
var loginSpectatorButton = document.querySelector('#connect-spectator');
var loginAIButton = document.querySelector('#connect-ai');
var textMessageButton = document.querySelector('#text-message-button');
var pauseButton = document.querySelector('#pause-button');
var unpauseButton = document.querySelector('#unpause-button');


var ws = null;
var connected = new Variable(false, () => {});
var lastMessage = new Variable(null, () => {});
var onlyOptMessages = true;

var lobbyId = null;
var playerId = null;
var reConnectToken = null;
var availableCharacters = [];

toggleMessagesButton.addEventListener('click', toggleMessagesButtonAction, true);
connectButton.addEventListener('click', connectButtonAction, true);
readyButton.addEventListener('click', readyButtonAction, true);
reConnectButton.addEventListener('click', reConnectButtonAction, true);
sendButton.addEventListener('click', sendMessageAction, true);

loginPlayerButton.addEventListener('click', loginPlayerAction, true);
loginSpectatorButton.addEventListener('click', loginSpectatorAction, true);
loginAIButton.addEventListener('click', loginAiAction, true);
textMessageButton.addEventListener('click', quickTextMessageAction, true);
pauseButton.addEventListener('click', quickPauseAction, true);
unpauseButton.addEventListener('click', quickUnpauseAction, true);



/* -------- Websocket -------- */

function connect(event) {

    //ws://localhost:4444
    //{"messageType":"HELLO_SERVER"}
    let url = urlInput.value.trim();
    ws = new WebSocket(url);

    ws.onmessage = (data) => onMessageReceived(data);
    ws.onopen = () => onConnected();
    ws.onerror = () => onError();
    ws.onclose = () => onClose();

    event.preventDefault();
}

function onConnected() {
    addToMessages("CONNECTED", false);
    connected.SetValue(true)
    console.log("Connected to Server");
    setBackgroundColor(true)

    connectButton.textContent = "Disconnect";
    // reConnectButton.classList.add('hidden');
    reConnectButton.style.display = "none";
    loginPlayerButton.classList.add('hidden');
    loginSpectatorButton.classList.add('hidden');
    loginAIButton.classList.add('hidden');
    // readyButton.classList.remove('hidden');
}

function onError(error) {
    console.log(error.message);
}

function onClose() {
    connected = new Variable(false, () => {})
    addToMessages("DISCONNECTED", false);
    // while(messages.hasChildNodes()) {
    //     messages.removeChild(messages.firstChild);
    // }
    console.log("Closed Connection");
    setBackgroundColor(false)

    connectButton.textContent = "Connect";
    // reConnectButton.classList.remove('hidden');
    reConnectButton.style.display = "block";
    loginPlayerButton.classList.remove('hidden');
    loginSpectatorButton.classList.remove('hidden');
    loginAIButton.classList.remove('hidden');
    // readyButton.classList.add('hidden');
}

function sendConnectGameMessage(role) {
    let name = "Player" + new Date().getMinutes() + new Date().getSeconds();
    let helloClientMessage = JSON.parse(lastMessage.GetValue())
    let lobbyID = helloClientMessage.lobbies[0].lobbyID;
    lobbyId = lobbyID;
    let connectGameMessage = {
        messageType: "CONNECT_GAME",
        name: name,
        role: role,
        lobbyID: lobbyID
    }

    lastMessage = new Variable("", () => {});
    sendMessage(JSON.stringify(connectGameMessage));
}

function sendMessage(messageString) {
    if(!connected.GetValue()) return;
    if(messageString) {
        ws.send(messageString);
        addToMessages(JSON.parse(messageString), true);
    }
}

function onMessageReceived(payload) {
    console.log(payload.data);
    let messageString = payload.data;
    let message = JSON.parse(messageString)

    if(message.messageType === "CONNECTED") {
        // playerIdDisplay.innerHTML = message.playerID;
        playerIdDisplay.innerText = message.playerID;
        // let elem = document.createElement("div")
        // elem.classList.add("align-center")
        // elem.textContent = message.playerID;
        // playerIdDisplay.appendChild(elem);
        // playerIdDisplay.textContent = message.playerID;
        // playerIdDisplay.content = message.playerID;
        saveConnectedValues(message);
    }

    if(message.messageType === "LOBBY_INFO") {
        saveAvailableCharacters(message);
    }

    addToMessages(message, false);
    lastMessage.SetValue(messageString);
}



/* -------- Util -------- */

function addToMessages(message, trueForSend) {
    let messageElement = document.createElement("div");
    let timestamp = document.createElement("h6");
    let preElement = document.createElement("pre");
    let codeElement = document.createElement("code");
    codeElement.textContent = JSON.stringify(message, null, "\t");

    let date = new Date();
    let hours = `0${date.getHours()}`;
    let minutes = `0${date.getMinutes()}`;
    let seconds = `0${date.getSeconds()}`;
    let millis = `00${date.getMilliseconds()}`;
    timestamp.textContent = (trueForSend ? "Sent: " : "Received: ")
        + hours.substring(hours.length-2) + ":"
        + minutes.substring(minutes.length-2) + ":"
        + seconds.substring(seconds.length-2) + ":"
        + millis.substring(millis.length-3)

    preElement.appendChild(codeElement);
    messageElement.appendChild(timestamp);
    messageElement.appendChild(preElement);
    messages.prepend(messageElement);

    if(message.messageType
        && (
            message.messageType === "OPT_COMPLETION"
            || message.messageType === "OPT_MOVEMENT_EVENT"
            || message.messageType === "OPT_RECRUIT_EVENT"
            || message.messageType === "OPT_SUPPLY_EVENT"
            || message.messageType === "OPT_FIGHT_EVENT"
            || message.messageType === "ERROR"
            || message.messageType === "INVALID_MESSAGE"
            || message.messageType === "FIGHT_REQUEST"
            || message.messageType === "MOVEMENT_REQUEST"
            || message.messageType === "RECRUIT_REQUEST"
            || message.messageType === "END_REQUEST"
        )
    ){
        let messageElementOpt = document.createElement("div");
        let timestampOpt = document.createElement("h6");
        let preElementOpt = document.createElement("pre");
        let codeElementOpt = document.createElement("code");
        codeElementOpt.textContent = JSON.stringify(message, null, "\t");

        let date = new Date();
        let hours = `0${date.getHours()}`;
        let minutes = `0${date.getMinutes()}`;
        let seconds = `0${date.getSeconds()}`;
        let millis = `00${date.getMilliseconds()}`;
        timestampOpt.textContent = (trueForSend ? "Sent: " : "Received: ")
            + hours.substring(hours.length - 2) + ":"
            + minutes.substring(minutes.length - 2) + ":"
            + seconds.substring(seconds.length - 2) + ":"
            + millis.substring(millis.length - 3)

        preElementOpt.appendChild(codeElementOpt);
        messageElementOpt.appendChild(timestampOpt);
        messageElementOpt.appendChild(preElementOpt);
        messagesOpt.prepend(messageElementOpt);
    }

    if(message.messageType && message.messageType === "GAMESTATE") {
        //remove old gameState
        while (lastGameStatePlayers.hasChildNodes()) {
            lastGameStatePlayers.removeChild(lastGameStatePlayers.firstChild);
        }
        while (lastGameStateTerritories.hasChildNodes()) {
            lastGameStateTerritories.removeChild(lastGameStateTerritories.firstChild);
        }

        templateHeader.textContent = message.nextPhase;
        setRequestButtons(message.nextPhase);

        //add new gameState
        let gameStatePlayersPre = document.createElement("pre");
        let gameStatePlayersCode = document.createElement("code");
        gameStatePlayersCode.classList.add("gamestate");
        gameStatePlayersCode.textContent = JSON.stringify(message.players, null, 2);
        gameStatePlayersPre.appendChild(gameStatePlayersCode);
        lastGameStatePlayers.appendChild(gameStatePlayersPre)

        let gameStateTerritoriesPre = document.createElement("pre");
        let gameStateTerritoriesCode = document.createElement("code");
        gameStateTerritoriesCode.classList.add("gamestate");
        gameStateTerritoriesCode.textContent = JSON.stringify(message.territories, null, 2);
        gameStateTerritoriesPre.appendChild(gameStateTerritoriesCode);
        lastGameStateTerritories.appendChild(gameStateTerritoriesPre)
    }

    if(message.messageType && message.messageType === "ERROR") {
        alert(message.reason)
    }

    if(message.messageType && message.messageType === "INVALID_MESSAGE") {
        alert(message.invalidMessage)
    }
}

function saveAvailableCharacters(message) {
    availableCharacters = message.availableCharacters;
}

function saveConnectedValues(message) {
    // playerIdDisplay.innerHTML = message.playerID;
    playerId = message.playerID;
    reConnectToken = message.reconnectToken;
}

function Variable(initVal, onChange)
{
    this.val = initVal;          //Value to be stored in this object
    this.onChange = onChange;    //OnChange handler

    //This method returns stored value
    this.GetValue = function()
    {
        return this.val;
    }

    //This method changes the value and calls the given handler
    this.SetValue = function(value)
    {
        this.val = value;
        this.onChange();
    }
}

function setBackgroundColor(isConnected) {
    document.body.style.backgroundColor = isConnected ? "#073907" : "#1e252d";
}

function onKeyDown(e) {
    if (e.keyCode === 9) { // tab key
        e.preventDefault();  // this will prevent us from tabbing out of the editor

        // now insert four non-breaking spaces for the tab key
        var editor = document.getElementById("input");
        var doc = editor.ownerDocument.defaultView;
        var sel = doc.getSelection();
        var range = sel.getRangeAt(0);

        // var tabNode = document.createTextNode("\u00a0\u00a0\u00a0\u00a0");
        var tabNode = document.createTextNode("\t");
        range.insertNode(tabNode);

        range.setStartAfter(tabNode);
        range.setEndAfter(tabNode);
        sel.removeAllRanges();
        sel.addRange(range);
    }
}

$(document).on('keydown',(e) => onKeyDown(e));



/* -------- Send Message Functions -------- */

function sendHelloServer(role) {
    if(!connected.GetValue()) return;
    let helloServerMessage = {messageType:"HELLO_SERVER"};
    sendMessage(JSON.stringify(helloServerMessage));
    lastMessage = new Variable("",() => sendConnectGameMessage(role));
}

function sendReconnectMessage() {
    let reconnectMessage = {
        messageType: "RECONNECT",
        lobbyID: lobbyId,
        playerID: playerId,
        reconnectToken: reConnectToken
    }
    sendMessage(JSON.stringify(reconnectMessage))
}

function sendCharacterChosenMessage() {
    // if(playerId === null) return;
    let char = availableCharacters == null ? null : availableCharacters[0]
    let characterChosenMessage = {
        messageType: "CHARACTER_CHOSEN",
        character: char
    }
    sendMessage(JSON.stringify(characterChosenMessage));
}

function sendMessageAction(event) {
    let messageContent = input.textContent.trim();
    sendMessage(messageContent);
    event.preventDefault();
}

function sendTextMessage() {
    let message = {
        messageType: "TEXT_MESSAGE",
        message: "message"
    }
    sendMessage(JSON.stringify(message))
}

function sendPauseMessage() {
    let message = {
        messageType: "PAUSE_REQUEST",
        pause: true
    }
    sendMessage(JSON.stringify(message))
}

function sendUnpauseMessage() {
    let message = {
        messageType: "PAUSE_REQUEST",
        pause: false
    }
    sendMessage(JSON.stringify(message))
}

function setRequestButtons(phase) {
    switch (phase) {
        case "RECRUIT":
            recruitButton.style.display = "block";
            movementButton.style.display = "none";
            fightButton.style.display = "none";
            break;
        case "MOVEMENT":
            recruitButton.style.display = "none";
            movementButton.style.display = "block";
            fightButton.style.display = "none";
            break;
        case "FIGHT":
            recruitButton.style.display = "none";
            movementButton.style.display = "none";
            fightButton.style.display = "block";
            break;
    }
}



/* -------- Button Actions -------- */

function toggleMessagesButtonAction(event) {
    if(onlyOptMessages) {
        messagesOpt.style.display = "none";
        messages.style.display = "block";
        toggleMessagesButton.textContent = "All Messages";
        onlyOptMessages = false;
    } else {
        messagesOpt.style.display = "block";
        messages.style.display = "none";
        toggleMessagesButton.textContent = "Important Messages";
        onlyOptMessages = true;
    }

    event.preventDefault();
}

function connectButtonAction(event) {
    connected.GetValue() ? ws.close() : connect(event);
}

function reConnectButtonAction(event) {
    if(connected.GetValue()) return;
    lastMessage = new Variable("", () => {})
    if(connected.GetValue()) {
        ws.close();
    }
    connect(event);
    connected = new Variable(false, sendReconnectMessage)
    event.preventDefault()
}

function loginPlayerAction(event) {
    if(connected.GetValue()) {
        ws.close();
    }
    connect(event);
    connected = new Variable(false, () => sendHelloServer("PLAYER"))
    event.preventDefault();
}

function loginSpectatorAction(event) {
    if(connected.GetValue()) {
        ws.close();
    }
    connect(event);
    connected = new Variable(false, () => sendHelloServer("SPECTATOR"))
    event.preventDefault();
}

function loginAiAction(event) {
    if(connected.GetValue()) {
        ws.close();
    }
    connect(event);
    connected = new Variable(false, () => sendHelloServer("AI"))
    event.preventDefault();
}

function readyButtonAction(event) {
    sendCharacterChosenMessage();
    event.preventDefault();
}

function quickTextMessageAction(event) {
    sendTextMessage();
    event.preventDefault();
}

function quickPauseAction(event) {
    sendPauseMessage();
    event.preventDefault();
}

function quickUnpauseAction(event) {
    sendUnpauseMessage();
    event.preventDefault();
}
