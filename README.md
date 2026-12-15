# Marvy Companion

A Fabric companion mod for Minecraft Java Edition 1.21.11.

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

## Architecture — Cl0udly backend

The selected integration is **Cl0udly as the AI backend**:

- Cl0udly owns the OpenCode runtime, provider sign-in, free-model catalog, and model selection.
- Marvy remains a single Fabric mod JAR and owns Minecraft perception, companion logic, and validated in-world actions.
- A separate Marvy-compatible Cl0udly Android build will expose a loopback-only, token-paired bridge. The original Cl0udly installation must remain untouched and installable side-by-side.
- Marvy will use the exact model selected in Cl0udly; it will not ask for a second provider API key or silently switch to a paid model.

The bridge is not implemented yet. See [docs/CLOUDLY_BRIDGE.md](docs/CLOUDLY_BRIDGE.md) for the security contract, endpoints, and remaining work.

## Security

The bridge must never expose Cl0udly's OpenCode Basic-auth password, provider API keys, OAuth tokens, private preferences, or rootfs paths. Pairing is local, short-lived, single-use, and rate-limited. The listener must bind to `127.0.0.1` only. Model output is data, not executable code; all Minecraft actions must pass Marvy's strict action schema and local permission checks.

## License

MIT. Third-party dependencies retain their own licenses. Any Cl0udly-derived build must preserve the upstream MIT license and all third-party license notices.
