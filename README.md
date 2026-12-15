# CommandLog

A client-side Fabric mod for Minecraft **1.16.5**. It records game/system chat messages that the server actually delivers to your client and separately extracts lines matching this common command-log format:

```text
PlayerName: /somecommand
```

## What it does
- Saves every incoming game-message packet's plain text to `config/commandlog/received/YYYY-MM-DD.txt`.
- Extracts matching `PlayerName: /command` lines to `config/commandlog/logs/YYYY-MM-DD.log`.
- Accepts dynamic player names; no usernames are hardcoded.
- Includes timestamp and current server address in each entry.

## Important limitation
This is a **client-side recorder**, not a server exploit. It can only record messages delivered to the local client. If a server's CommandLogs plugin sends command logs only to operators, staff, console, or users with a permission, a normal player without that permission will not receive those messages. The mod cannot recover messages the server never sends to the client, bypass permissions, or inspect another player's client.

Whether OP command logs appear depends on the server plugin's audience and configuration, not on the command user's OP status.

## Build
Requirements: JDK 8 or newer and internet access for Gradle dependencies.

```bash
gradle build
```

The mod JAR is generated under `build/libs/`.

## Install
1. Install Fabric Loader for Minecraft 1.16.5.
2. Put the built JAR into the instance's `mods` folder.
3. Join a server normally and inspect `config/commandlog/`.

## Current status
Source release 1.0.0. A successful Gradle build and in-game multiplayer test have **not yet been confirmed**. Verify the build and test against the exact server chat format before treating the parser as complete.

## License
MIT. See [LICENSE](LICENSE).
