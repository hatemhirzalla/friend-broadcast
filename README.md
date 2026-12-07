# RuneLite Valuable Drop Broadcast

A personal RuneLite plugin for Old School RuneScape that broadcasts valuable item drops to friends who also use the plugin.

## Current Progress

- Detects valuable item drops and calculates their value.
- Supports a configurable minimum drop value.
- Uses a Node.js WebSocket relay server to communicate between RuneLite clients.
- Filters incoming notifications using the recipient's in-game friends list.
- Successfully tested locally with multiple RuneLite clients.

## Current Status

The project is a work in progress. The plugin and relay server currently work in a local development environment. Remote hosting, automatic reconnection, and further testing are potential future improvements.

## Technologies

Java, RuneLite API, Node.js, WebSockets, Gson, and Gradle.
