class HelloServerMessage {
    messageType="HELLO_SERVER"
}

class ConnectGameMessage {
    messageType="CONNECT_GAME"

    constructor(name, role, lobbyID) {
        this.name = name
        this.role = role
        this.lobbyID = lobbyID
    }
}

Role = {
    Player: "PLAYER",
    Ai: "AI",
    Spectator: "SPECTATOR"
}