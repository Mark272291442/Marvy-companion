# Marvy Companion

A standalone Fabric mod for Minecraft Java Edition 1.21.11.

## Direct BigMoeOnEdge local AI

Marvy connects directly to the BigMoeOnEdge Android app's loopback HTTP server. It does not require Cl0udly, OpenCode, a separate Marvy APK, a cloud account, or a provider API key.

- Base URL: `http://127.0.0.1:8765/v1`
- Model ID: `local`
- Status check: `GET /v1/models`
- Chat: `POST /v1/chat/completions`
- Requests are non-streaming with a bounded 512-token reply and a 180-second read timeout for phone inference.
- Minecraft context (dimension, coordinates, health, food and held item) is included in the system message.
- Autonomy remains OFF by default. Marvy is chat-only; it cannot move, fight, mine, craft or build.

The BigMoeOnEdge Android app starts its server on loopback when its model is loaded. Keep BigMoeOnEdge running in the background while Minecraft uses Marvy. The app's **Serve on the network** setting is not needed for same-phone loopback access; leave it OFF.

## Setup

1. Install and open BigMoeOnEdge.
2. Load a local model and wait until it is ready.
3. Keep BigMoeOnEdge running.
4. Install the Marvy Fabric JAR for Minecraft 1.21.11.
5. Open Minecraft Mod Menu → Marvy Companion.
6. Select **Check BigMoe connection**, then send a message.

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

Marvy ships as one Fabric mod JAR. It does not require a separate Marvy Android APK, Flint, Cl0udly or OpenCode. The local BigMoeOnEdge Android app is the inference engine. No cloud fallback is configured or used.

## License

MIT. Third-party dependencies retain their own licenses.
