
/* -------- TEXT_MESSAGE -------- */

// var textMessageButton = document.querySelector('#text-message-template');
// var textMessageTemplate = {
//     messageType: "TEXT_MESSAGE",
//     message: "message"
// }
// textMessageButton.addEventListener('click', () => setInput(textMessageTemplate), true);


// /* -------- PAUSE_REQUEST -------- */
//
// var pauseButton = document.querySelector('#pause-template');
// var pauseTemplate = {
//     messageType: "PAUSE_REQUEST",
//     pause: true
// }
// pauseButton.addEventListener('click', () => setInput(pauseTemplate), true);



/* -------- MOVEMENT_REQUEST -------- */

var movementButton = document.querySelector('#movement-template');
var movementTemplate = {
    messageType: "MOVEMENT_REQUEST",
    fromID: 1,
    toID: 1,
    units: {
        "TOASTS": 1,
        "DUMBAS": 0,
        "KOOBRAS": 0,
    }
}
movementButton.addEventListener('click', () => setInput(movementTemplate), true);



/* -------- RECRUIT_REQUEST -------- */

var recruitButton = document.querySelector('#recruit-template');
var recruitTemplate = {
    messageType: "RECRUIT_REQUEST",
    territoryID: 1,
    units: {
        "TOASTS": 1,
        "DUMBAS": 1,
        "KOOBRAS": 1,
    }
}
recruitButton.addEventListener('click', () => setInput(recruitTemplate), true);



/* -------- FIGHT_REQUEST -------- */

var fightButton = document.querySelector('#fight-template');
var fightTemplate = {
    messageType: "FIGHT_REQUEST",
    territoryID: 1,
    defenderID: "uuid"
}
fightButton.addEventListener('click', () => setInput(fightTemplate), true);



/* -------- END_REQUEST -------- */


var endButton = document.querySelector('#end-template');

function setEndTemplate() {
    var currentPhase = document.querySelector('#template-header').textContent;
    var endTemplate = {
        messageType: "END_REQUEST",
        phase: currentPhase
    };
    setInput(endTemplate);
}
endButton.addEventListener('click', () => setEndTemplate(), true);



/* -------- Set Input -------- */

var input = document.querySelector('#input');
function setInput(value) {
    input.textContent = JSON.stringify(value, null, "\t");
}
