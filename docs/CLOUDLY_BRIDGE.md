# Cl0udly ↔ Marvy Bridge

Status: integration design / implementation contract. This document does not claim that the Cl0udly app has already been modified or that a bridge endpoint exists yet.

## Goal

Use the exact model currently selected in Cl0udly for Marvy's Minecraft companion. Cl0udly remains responsible for installing and running OpenCode, provider sign-in, model discovery, and model selection. Marvy remains responsible for Minecraft context, companion behavior, and safe in-world actions.

The original Cl0udly installation must remain untouched. The compatible build must use a distinct Android application ID so it can be installed side-by-side and tested before replacing anything.

## Findings from upstream source

- Cl0udly starts OpenCode with `--hostname 127.0.0.1` and its configured server port (normally 4096).
- OpenCode HTTP requests use HTTP Basic authentication with username `opencode` and a password generated and stored in Cl0udly's private preferences.
- Cl0udly's selected default model is stored in private preferences as provider ID and model ID; per-chat model selection can differ.
- Therefore, another Android app or a Minecraft launcher process cannot safely assume it can read Cl0udly's preferences or OpenCode password. The integration must not scrape private files, hardcode credentials, or disable OpenCode authentication.

## Proposed local bridge contract

The modified Cl0udly build should add a small bridge listener bound only to `127.0.0.1` (never `0.0.0.0`) on a dedicated port, default `4097`.

### Pairing

1. User opens the compatible Cl0udly build and taps **Pair Minecraft / Marvy**.
2. Cl0udly displays a short-lived, one-time pairing code.
3. User enters that code once in Marvy's Mod Menu.
4. The bridge exchanges the code for a high-entropy bearer token, expires the pairing code, and stores the token securely.
5. Marvy stores its token in its local Minecraft config. The OpenCode server password and provider credentials are never returned to Marvy.

Pairing codes must expire quickly, be single-use, be rate-limited, and be bound to loopback. Do not use a static shared token in source code.

### Endpoints

All endpoints require `Authorization: Bearer <pairing-token>` after pairing.

- `GET /marvy/v1/status`
  - Returns bridge version, server readiness, and the currently selected default model: `providerId`, `modelId`, optional `variant`.
  - Also returns a model-selection revision or timestamp so Marvy can detect changes.
  - Must not return API keys, OAuth tokens, OpenCode's Basic-auth password, or private file paths.

- `POST /marvy/v1/sessions`
  - Creates or resumes a dedicated Marvy OpenCode session.
  - The bridge chooses the current Cl0udly default model when the session is created or when the model selection changes.

- `POST /marvy/v1/sessions/{id}/prompt`
  - Accepts a user prompt plus bounded Minecraft context (dimension, position, health, inventory summary, nearby entities, and current objective).
  - The bridge sends the prompt through Cl0udly's existing authenticated OpenCode API client and uses the same provider/model selected in Cl0udly.
  - Response should stream progress/text without exposing OpenCode credentials.

- `POST /marvy/v1/sessions/{id}/cancel`
  - Cancels a running companion request.

The bridge should use a versioned JSON contract and return clear errors for server-not-running, model-not-selected, provider-auth-required, rate-limited, unsupported-model, and incompatible-OpenCode-version states.

## Minecraft safety boundary

OpenCode/model output is not executable Minecraft code. Marvy must parse only a strict, versioned action schema and validate every action against local game state and configured permissions. Start with read-only context and chat. Add movement, combat, mining, crafting, and building only behind explicit capability toggles, bounded action limits, and cancellation. Never expose arbitrary shell, filesystem, or phone tools to the Minecraft model.

## Compatibility and delivery

- Keep the upstream Cl0udly source/license notices and all third-party license notices intact.
- Build the modified client under a new application ID, e.g. `app.ocmobile.marvybridge`, so the user's existing Cl0udly installation and data remain untouched.
- Keep the upstream OpenCode version pin and test the bridge against that exact version.
- Test on the target Android 16 / Infinix GT 20 Pro device. A successful CI build alone does not prove PRoot execution or loopback connectivity on the phone.
- Do not publish or commit secrets, generated pairing tokens, provider credentials, or user data.

## Current implementation status

- [x] Read upstream README, runtime startup, API client, and preferences.
- [x] Confirm local server host/port, Basic-auth behavior, and selected-model preference fields.
- [x] Create this integration contract in the Marvy repository.
- [ ] Create a separate Cl0udly fork/copy with a distinct application ID.
- [ ] Implement the pairing UI and loopback bridge server in that copy.
- [ ] Implement the Marvy-side HTTP/SSE client.
- [ ] Build both projects and test pairing, model synchronization, streaming, cancellation, and Android 16 behavior on-device.
