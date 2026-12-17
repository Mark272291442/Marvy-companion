import { config } from './config.js';

export class OpenCodeBrain {
  constructor() {
    this.sessionId = config.brain.sessionId;
  }

  async requestPlan(gameState, message) {
    if (!config.brain.baseUrl) throw new Error('OpenCode URL is not configured');
    const base = config.brain.baseUrl.replace(/\/$/, '');
    const headers = { 'content-type': 'application/json' };
    if (config.brain.password) {
      headers.authorization = 'Basic ' + Buffer.from(
        `${config.brain.username}:${config.brain.password}`
      ).toString('base64');
    }

    if (!this.sessionId) {
      const created = await fetch(`${base}/session`, {
        method: 'POST',
        headers,
        body: JSON.stringify({ title: 'Marvy Minecraft companion', agent: config.brain.agent })
      });
      if (!created.ok) throw new Error(`OpenCode session creation failed: HTTP ${created.status}`);
      const session = await created.json();
      this.sessionId = session.id;
    }

    const prompt = [
      'You are Marvy, a Minecraft companion. Return ONLY JSON: {"say":"short reply","actions":[]}.',
      'Allowed actions: follow_owner, stop, status. Never claim an action happened before confirmation.',
      'Do not request commands, shell access, arbitrary code, file access, or unrestricted tools.',
      `Game state: ${JSON.stringify(gameState)}`,
      `Player message: ${message}`
    ].join('\n');

    const sent = await fetch(`${base}/session/${this.sessionId}/prompt`, {
      method: 'POST',
      headers,
      body: JSON.stringify({ agent: config.brain.agent, parts: [{ type: 'text', text: prompt }] })
    });
    if (!sent.ok) throw new Error(`OpenCode prompt failed: HTTP ${sent.status}`);

    // OpenCode prompt responses may vary by server version. This adapter deliberately
    // does not execute model-proposed actions; action execution remains local and allowlisted.
    const payload = await sent.json().catch(() => ({}));
    const text = extractText(payload);
    if (!text) return { say: 'I received your message, but my brain returned no readable reply.', actions: [] };
    return parsePlan(text);
  }
}

function extractText(payload) {
  if (typeof payload === 'string') return payload;
  const parts = payload?.parts ?? payload?.message?.parts ?? [];
  return parts.filter(p => p?.type === 'text').map(p => p.text || '').join('\n').trim()
    || payload?.text || '';
}

function parsePlan(raw) {
  const match = raw.match(/\{[\s\S]*\}/);
  if (!match) return { say: raw.slice(0, 240), actions: [] };
  try {
    const value = JSON.parse(match[0]);
    const allowed = new Set(['follow_owner', 'stop', 'status']);
    return {
      say: typeof value.say === 'string' ? value.say.slice(0, 240) : '',
      actions: Array.isArray(value.actions)
        ? value.actions.filter(a => allowed.has(a)).slice(0, 2)
        : []
    };
  } catch {
    return { say: 'I could not understand my action plan. Please try again.', actions: [] };
  }
}
