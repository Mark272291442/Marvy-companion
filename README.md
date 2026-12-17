# Marvy Companion

A standalone Fabric mod for Minecraft Java Edition 1.21.11, with optional OpenCode agent orchestration and direct BigMoeOnEdge local inference.

## OpenCode advanced brain (optional)

Marvy can use the OpenCode HTTP server managed by an existing OpenCode Runtime Manager as its primary reasoning engine. It inherits the server's selected default model and stores a persistent OpenCode session ID locally. A dedicated `marvy` primary agent with all tool permissions denied is required; the mod never exposes OpenCode shell, file-editing, browser, or MCP tools to Minecraft.

- Configure the server URL and password in the in-game Marvy settings.
- Default URL is `http://127.0.0.1:4096`; use the exact URL and port shown by your Runtime Manager if different.
- OpenCode server authentication uses HTTP Basic auth; the password is held in memory only by the mod.
- Setup instructions and the safe agent configuration are in [docs/OPENCODE_BRAIN_SETUP.md](docs/OPENCODE_BRAIN_SETUP.md).
- OpenCode is the advanced primary brain; if disabled or unavailable, Marvy falls back to BigMoeOnEdge.

## Direct BigMoeOnEdge local AI

Marvy connects directly to the BigMoeOnEdge Android app's loopback HTTP server. It does not require Cl0udly, OpenCode, a separate Marvy APK, a cloud account, or a provider API key.

- Base URL: `http://127.0.0.1:8765/v1`
- Model ID: `local`
- Status check: `GET /v1/models`
- Chat: `POST /v1/chat/completions`
- Requests are non-streaming with a bounded 512-token reply and a 180-second read timeout for phone inference.
- Minecraft context (dimension, coordinates, health, food and held item) is included in the system message.
- The current NPC supports owner-only follow/stay commands and a basic owner-defense behavior against hostile mobs actively targeting the summoner. Advanced game control is not implemented.

The BigMoeOnEdge Android app starts its server on loopback when its model is loaded. Keep BigMoeOnEdge running in the background while Minecraft uses Marvy. The app's **Serve on the network** setting is not needed for same-phone loopback access; leave it OFF.

## Companion behavior

- `/marvy summon` creates Marvy in front of the player.
- `/marvy follow` and `/marvy stay` control following.
- Marvy only defends her owner, and only against nearby hostile mobs that are currently targeting that owner.
- Right-clicking your own Marvy opens the local companion chat/config screen.
- Conversation history is saved locally in the Minecraft config folder and can be cleared in the UI.

## Visual model

The current branch includes a custom blocky humanoid model with long dark hair, violet accents, a dark adventurer outfit, boots and a cape. The first model pass has basic head tracking and walk/idle movement. It still needs in-game visual testing and refinement.

The BigMoeOnEdge Android app starts its server on loopback when its model is loaded. Keep BigMoeOnEdge running in the background while Minecraft uses Marvy.

## Setup

1. Install and open BigMoeOnEdge.
2. Load a local model and wait until it is ready.
3. Keep BigMoeOnEdge running.
4. Install the Marvy Fabric JAR for Minecraft 1.21.11.
5. Open Minecraft Mod Menu → Marvy Companion.
6. Select **Primary brain: OpenCode**, enter the Runtime Manager URL/password, and use **Check OpenCode connection**. BigMoe remains the automatic local fallback.
7. If you want BigMoe only, switch **Primary brain** to BigMoe.

Both apps run on the same Android device. Physical testing is still required to confirm the launcher and Android network policy allow Minecraft's process to reach the BigMoe loopback server.

## Compatibility target

- Minecraft: 1.21.11
- Java: 21
- Fabric Loader: 0.18.1
- Fabric API: 0.141.7+1.21.11
- Fabric Loom: 1.14.x remap plugin
- Yarn: 1.21.11+build.6
- Mod Menu API: 17.0.1

## Build

Requires JDK 21 and Gradle 9.2 or newer.

```sh
gradle build
```

The remapped mod jar is produced under `build/libs/`.

## Architecture constraints

Marvy ships as one Fabric mod JAR. It does not require a separate Marvy Android APK or Cl0udly. OpenCode is an optional external agent runtime; BigMoeOnEdge remains the same-device local fallback. No cloud fallback is configured in the BigMoe path.

## License

MIT. Third-party dependencies retain their own licenses.
