# OpenCode brain setup for Marvy

Marvy can use the OpenCode server managed by an existing OpenCode Runtime Manager. The Fabric mod does not start a second OpenCode process.

## 1. Configure the OpenCode Runtime Manager

1. Start the existing OpenCode runtime and wait until its server reports ready.
2. Use the exact server base URL shown by the Runtime Manager. For a foreground \`opencode serve\` process, the common default is \`http://127.0.0.1:4096\`; managed services may use another port.
3. Select the advanced model you want as the OpenCode default model. Marvy deliberately does not pin a model ID, so it inherits the server's default model.
4. If the server uses HTTP Basic authentication, note its password. The default username is \`opencode\`.

OpenCode's server API is documented at https://opencode.ai/docs/build/api and its server authentication at https://opencode.ai/docs/cli/web/.

## 2. Add the dedicated Marvy agent

Add this agent definition to the OpenCode configuration used by the Runtime Manager. Merge it into the existing configuration; do not overwrite unrelated providers, MCP servers, or model settings.

\`\`\`jsonc
{
  "$schema": "https://opencode.ai/config.json",
  "agents": {
    "marvy": {
      "description": "Minecraft companion reasoning agent. Returns safe structured plans only.",
      "mode": "primary",
      "steps": 6,
      "permissions": [
        { "action": "*", "resource": "*", "effect": "deny" }
      ],
      "system": "You are Marvy, an advanced Minecraft companion brain. Reason about the player's intent and the supplied Minecraft state. Return only a JSON object shaped as {\\\"say\\\":\\\"natural reply\\\",\\\"actions\\\":[]}. Only propose skill IDs explicitly listed in the user prompt and marked enabled. Never claim a proposed action has been executed. Do not run tools, shell commands, code, or file operations."
    }
  }
}
\`\`\`

This agent intentionally has no tool permissions. It cannot run OpenCode's shell, file-editing, browser, MCP, or other tools. The Minecraft mod remains the only authority for game actions.

## 3. Connect Marvy in Minecraft

1. Keep the OpenCode Runtime Manager running.
2. Open Minecraft and open Marvy's settings.
3. Set **Primary brain: OpenCode**.
4. Enter the Runtime Manager's exact server URL.
5. Enter the OpenCode server password if authentication is enabled. The password is held in memory only and is not saved in \`config/marvy.properties\`.
6. Tap **Check OpenCode connection**.
7. Send a message using \`@Marvy your message\` or the companion chat screen.

The OpenCode session is stored on the OpenCode server. Marvy stores only the session ID locally. Use **Clear memory** to request deletion of the OpenCode session and clear the existing BigMoe conversation.

## 4. BigMoeOnEdge remains available

- OpenCode is the advanced primary brain.
- If OpenCode is disabled or a request fails, Marvy routes that request to the existing BigMoeOnEdge endpoint.
- The BigMoe server remains at its existing configured loopback address.
- No cloud fallback is added to BigMoe, and no BigMoe model or configuration is replaced.

## 5. Current implementation boundary

This integration connects OpenCode reasoning and persistent sessions to Marvy chat. The model may return structured proposals for the currently enabled \`follow\` and \`stay\` skills. **Those proposals are not executed yet.** A server-authoritative Minecraft task dispatcher, client/server action packets, cancellation, and per-action validation must be implemented and tested before autonomous world changes are enabled.

## Troubleshooting

- **Connection refused:** check the exact port and confirm the Runtime Manager's server is running.
- **401 Unauthorized:** enter the server password; the default username is \`opencode\`.
- **404 or missing agent:** add the \`marvy\` agent to the configuration used by the running server, then restart/reload that runtime.
- **BigMoe fallback used:** check OpenCode status and connection settings. The fallback is expected behavior, not proof that OpenCode succeeded.
- **Phone loopback issue:** both apps must be able to reach the same device-local address. If the Runtime Manager uses a separate container/network namespace, expose a loopback-forwarded port through that manager rather than opening the server to the public internet.
