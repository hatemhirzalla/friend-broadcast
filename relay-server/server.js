
const WebSocket = require("ws");

const server = new WebSocket.Server({
    host: "127.0.0.1",
    port: 8080
});

server.on("connection", (socket) => {
    console.log("Client connected.");

    socket.on("message", (data) => {
        let message;

        try {
            message = JSON.parse(data.toString());
        } catch {
            console.log("Ignoring invalid JSON.");
            return;
        }

        // Only relay valuable-drop notifications.
        if (
            message.type !== "valuable_drop" ||
            typeof message.sender !== "string" ||
            typeof message.source !== "string" ||
            typeof message.item !== "string" ||
            !Number.isInteger(message.quantity) ||
            !Number.isFinite(message.value)
        ) {
            console.log("Ignoring invalid drop message.");
            return;
        }

        console.log(`${message.sender}: ${message.item} (${message.value} GP)`);

        const payload = JSON.stringify(message);

        for (const client of server.clients) {
            if (client.readyState === WebSocket.OPEN) {
                client.send(payload);
            }
        }
    });

    socket.on("close", () => {
        console.log("Client disconnected.");
    });
});

server.on("listening", () => {
    console.log("Relay listening at ws://127.0.0.1:8080");
});

server.on("error", (error) => {
    console.error("Server error:", error.message);
});
