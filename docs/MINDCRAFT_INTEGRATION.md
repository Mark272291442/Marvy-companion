# Mindcraft-inspired native agent integration

## Preserve the existing runtime

Marvy remains one Fabric mod JAR for Minecraft 1.21.11 / Java 21. BigMoeOnEdge remains the local model server at http://127.0.0.1:8765/v1. Do not add a Mineflayer process, Node.js runtime, separate Android companion APK, cloud inference fallback, or paid provider fallback.

## Architecture mapping

| Mindcraft concept | Marvy implementation |
| --- | --- |
| Agent loop | Native Java planner called from the existing chat/agent controller |
| High-level commands | Explicit Java skill registry with stable IDs and typed arguments |
| Skills library | Server-authoritative Fabric skill implementations |
| History and memory | Existing local conversation store, later extended with compact task memory |
| Action interruption | Server-side task controller with cancellation tokens and bounded timeouts |
| Multi-agent server | Multiple owned Marvy entities with per-agent identity and task state |
| Generated code | Intentionally excluded; no model-generated code execution |

## Safety contract

1. Model output is untrusted data, never executable code.
2. Only registered skill IDs may be considered.
3. Unknown or not-yet-implemented skills are rejected.
4. Bound plan size, reply length, argument size, action count, and action duration.
5. Revalidate owner, dimension, distance, line of sight, inventory, permissions, and world state on the logical server immediately before execution.
6. Keep destructive actions (large builds, block replacement, dropping items, attacking players) disabled unless explicitly approved by the owner.
7. Run game mutations on the server thread. Do not mutate world state from the HTTP worker.
8. Keep autonomy OFF by default and provide a reliable stop/cancel control.

## Current foundation

- Adds an explicit skill catalog.
- Adds a bounded JSON plan model and strict parser.
- The parser is validation only; it does not execute actions.
- Follow and stay are catalogued as existing behaviors. Other skills remain disabled until their native implementations and server-side dispatch are complete.

## Next implementation steps

1. Connect planner output to the existing BigMoe chat loop without breaking ordinary text chat.
2. Add a client-to-server request path and server-authoritative task dispatcher.
3. Implement task state, cancellation, owner checks, per-tick budgets, and structured result feedback.
4. Add and test navigation, gathering, crafting, building, and combat as separate skills.
5. Add always-listening relevance filtering, then multi-agent coordination and compact long-term memory.
