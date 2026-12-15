# Marvy Companion

A standalone Fabric mod for Minecraft Java Edition 1.21.11.

## Milestone 1 — project foundation

This milestone adds:
- Java 21 / Fabric Loom project configuration.
- Fabric mod metadata and common/client entrypoints.
- Persistent starter settings in `config/marvy.properties`.
- A basic configuration screen registered through the existing Mod Menu API.

This is a foundation only. It does **not** yet implement AI inference, live model discovery, companion entity behavior, combat, navigation, or autonomous task execution.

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
