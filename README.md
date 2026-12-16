# CommandLog

A client-side Fabric mod for Minecraft **1.16.5**. It records game/system chat messages that the server actually delivers to your client and extracts recognizable command-log lines.

## What it does
- Saves every incoming game-message packet's plain text to `config/commandlog/received/YYYY-MM-DD.txt`.
- Extracts recognized command-log lines to `config/commandlog/logs/YYYY-MM-DD.log`.
- Supports common formats such as `PlayerName: /command`, `[Plugin] PlayerName: /command`, `<PlayerName>: /command`, `PlayerName -> /command`, and `PlayerName executed command: /command`.
- Handles multiple log lines contained in one incoming chat message.
- Detects player names dynamically; no usernames are hardcoded.
- Includes timestamp and current server address in each entry.

## Important limitation
This is a **client-side recorder**, not a server exploit. It can only record messages delivered to the local client. If a server's CommandLogs plugin sends command logs only to operators, staff, console, or users with a permission, a normal player without that permission will not receive those messages. The mod cannot recover messages the server never sends to the client, bypass permissions, or inspect another player's client.

Whether OP command logs appear depends on the server plugin's audience and configuration, not on the command user's OP status. The mod does not show commands another player is typing before they send them; it only records command-log messages that the server sends to this client.

## Build
Requirements: JDK 17 for the configured GitHub Actions build.

```bash
gradle build
```

The mod JAR is generated under `build/libs/`.

## Install
1. Install Fabric Loader for Minecraft 1.16.5.
2. Put the built JAR into the instance's `mods` folder.
3. Join a server normally and inspect `config/commandlog/`.

## Testing status
A successful CI build has been confirmed. In-game multiplayer testing against different server CommandLog plugin formats is still required. If a server uses a different message format, its visible log line can be used to add a matching parser pattern without changing the client-side permission boundary.

## License
MIT. See [LICENSE](LICENSE).
