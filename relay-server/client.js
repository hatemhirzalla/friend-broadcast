
const WebSocket = require("ws");
const readline = require("readline");

const socket = new WebSocket("ws://127.0.0.1:8080");

const terminal = readline.createInterface({
    input: process.stdin,
    output: process.stdout
});

socket.on("open", () => {
    console.log("Connected to the relay!");
    console.log("Type a message and press Enter to send it.");
});

terminal.on("line", (line) => {
    if (socket.readyState === WebSocket.OPEN && line.trim()) {
        socket.send(line);
    }
});

socket.on("message", (data) => {
    console.log("Received:", data.toString());
});

socket.on("error", (error) => {
    console.error("Connection error:", error.message);
});
