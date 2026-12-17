# Marvy Node.js Minecraft Bot

Persistent Java Edition companion service for the Marvy project.

## Target server

- Host: `bristlemouth.aternos.host`
- Port: `20942`
- Version: `1.21.11`
- Edition: Java / Fabric

The bot is a separate Java player account. It does not install on the Android client.

## Requirements

- Node.js 20+
- A separate legitimate Minecraft Java account for the bot when the server uses online-mode authentication
- A Linux host that can reach the Minecraft server and the OpenCode API

Mineflayer currently lists support for Minecraft 1.21.11. See the upstream project: https://github.com/PrismarineJS/mineflayer

## Setup

1. Copy `.env.example` to `.env`.
2. Set `BOT_USERNAME` and `MC_AUTH=microsoft`.
3. Set a strong random `API_TOKEN`.
4. Set `OWNER_MC_USERNAME` to the exact in-game owner name.
5. Install and start:

```sh
npm install
npm run check
npm start
```

Microsoft device-code authentication may be requested on first launch. Complete it in the terminal. Never share Microsoft credentials or cached tokens.

## Control API

The health endpoint is intentionally unauthenticated and should only be exposed on a private network:
- `GET /health`

Authenticated endpoints require `Authorization: Bearer <API_TOKEN>`:
- `GET /status`
- `POST /chat` with JSON `{"message":"hello"}`

Bind to loopback by default. Do not expose this API directly to the public internet. Use a private tunnel or authenticated reverse proxy.

## Brain integration status

The current adapter targets a separately running OpenCode server and is intentionally isolated from Cloudly's agent-task containers. Cloudly is not assumed to provide a stable, low-latency, always-on inference endpoint. Verify the exact Cloudly endpoint/API before wiring it in as the live brain.

The adapter's OpenCode request/response shape must be integration-tested against the selected OpenCode server version before production use. Model output never receives shell, filesystem, or arbitrary tool permissions.

## Aternos rules

This bot must not be used to keep an otherwise inactive Aternos server online, fake player activity, automatically restart the server, or repeatedly reconnect after Aternos disconnects it. This implementation deliberately has automatic reconnect disabled. Start the server normally and use the bot only during legitimate active play. See Aternos 24/7 hosting policy: https://support.aternos.org/hc/en-us/articles/31771896948253-24-7-Hosting

## Current limitations

- First milestone only: connect, chat, status, and safe follow/stop/status actions.
- Autonomy is disabled by default.
- No automatic reconnect.
- No resource gathering, crafting, building, or combat dispatcher yet.
- No live test against the supplied server has been performed.
