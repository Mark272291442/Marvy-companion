# Marvy Companion

A standalone Fabric mod for Minecraft Java Edition 1.21.11.

## Milestone 1 — project foundation

This milestone adds:
- Java 21 / Fabric Loom project configuration.
- Fabric mod metadata and common/client entrypoints.
- Persistent starter settings in `config/marvy.properties`.
- A basic configuration screen registered through the existing Mod Menu API.

This is a foundation only. It does **not** yet implement AI inference, live model discovery, companion entity behavior, combat, navigation, or autonomous task execution.

## Milestone 1.1 — Cl0udly pairing client (in progress)

The existing Mod Menu screen now includes a Cl0udly pairing code field, pair/check/disconnect controls, and a small HTTP client for the local bridge at `127.0.0.1:4097`. The bridge token is stored in Marvy's local config; provider API keys and Cl0udly's OpenCode password are never requested or stored by the mod.

The matching Cl0udly fork currently implements one-time pairing and authenticated status/revoke endpoints only. This does **not** yet send chat prompts, run model inference, stream replies, or perform Minecraft actions. Those remain separate milestones and must be validated before autonomy is enabled.

Pairing workflow once both builds are verified:
1. Open the Marvy-compatible Cl0udly fork and start its OpenCode server.
2. In Cl0udly Settings → Minecraft · Marvy, generate and copy the short-lived code.
3. In Minecraft Mod Menu → Marvy Companion, enter the code and select Pair with Cl0udly.
4. Use Check Cl0udly connection to verify the local bridge and selected model status.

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

Marvy is designed to ship as one Fabric mod jar. It must not require a separate Marvy Android APK, Flint, or a companion runtime app. Online model providers will be implemented behind provider adapters. A public model catalog does not guarantee anonymous inference access; provider authentication, quotas, and free-tier status must be verified and shown honestly. No paid fallback is allowed without explicit user approval.

## License

MIT. Third-party dependencies retain their own licenses.
