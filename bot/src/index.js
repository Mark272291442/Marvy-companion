import express from 'express';
import mineflayer from 'mineflayer';
import { pathfinder } from 'mineflayer-pathfinder';
import { config } from './config.js';
import { OpenCodeBrain } from './brain.js';
import { installActions } from './actions.js';

const app = express();
app.use(express.json({ limit: '16kb' }));

let bot = null;
let actions = null;
let connected = false;
let lastError = null;
const brain = new OpenCodeBrain();

function authorized(req, res, next) {
  const supplied = req.get('authorization') || '';
  if (supplied !== `Bearer ${config.api.token}`) return res.status(401).json({ error: 'Unauthorized' });
  next();
}

app.get('/health', (req, res) => res.json({
  service: 'marvy-node-bot',
  connected,
  username: bot?.username ?? null,
  lastError
}));

app.get('/status', authorized, (req, res) => {
  res.json({ connected, game: actions?.status() ?? null, lastError });
});

app.post('/chat', authorized, async (req, res) => {
  if (!connected || !bot || !actions) return res.status(503).json({ error: 'Bot is not connected' });
  const message = typeof req.body?.message === 'string' ? req.body.message.trim() : '';
  if (!message || message.length > 300) return res.status(400).json({ error: 'message must be 1-300 characters' });
  try {
    const plan = await brain.requestPlan(actions.status(), message);
    if (plan.say) bot.chat(plan.say.replace(/[\r\n]/g, ' ').slice(0, 240));
    // The model can propose only these action IDs. Explicitly gate execution behind owner config
    // and autonomy setting; autonomous mode defaults OFF.
    if (config.autonomyEnabled && req.body?.allowActions === true) {
      for (const action of plan.actions) {
        if (action === 'follow_owner') actions.followOwner();
        if (action === 'stop') actions.stop();
        if (action === 'status') bot.chat(JSON.stringify(actions.status()));
      }
    }
    res.json({ reply: plan.say, proposedActions: plan.actions, executed: config.autonomyEnabled && req.body?.allowActions === true });
  } catch (error) {
    lastError = error.message;
    res.status(502).json({ error: 'Brain request failed', detail: error.message });
  }
});

const server = app.listen(config.api.port, config.api.host, () => {
  console.log(`Marvy control API listening on ${config.api.host}:${config.api.port}`);
});

function connect() {
  if (bot) return;
  console.log(`Connecting Marvy to ${config.minecraft.host}:${config.minecraft.port}`);
  bot = mineflayer.createBot({
    host: config.minecraft.host,
    port: config.minecraft.port,
    username: config.minecraft.username,
    auth: config.minecraft.auth,
    version: config.minecraft.version,
    hideErrors: false
  });
  bot.loadPlugin(pathfinder);
  bot.once('spawn', () => {
    const ownerPresent = Boolean(bot.players[config.owner]?.entity);
    if (!ownerPresent) {
      lastError = `Owner ${config.owner} is not online; disconnecting to avoid keeping an empty Aternos server active.`;
      console.warn(lastError);
      bot.quit('Owner is not online');
      return;
    }
    connected = true;
    lastError = null;
    actions = installActions(bot, config.owner);
    console.log('Marvy spawned while the owner is online.');
  });

  bot.on('playerLeft', player => {
    if (player.username === config.owner) {
      console.log('Owner left; disconnecting Marvy so it cannot keep an empty Aternos server active.');
      bot.quit('Owner left the server');
    }
  });
  bot.on('chat', (username, message) => {
    if (username === bot.username) return;
    console.log(`[CHAT] ${username}: ${message}`);
  });
  bot.on('kicked', reason => {
    connected = false;
    lastError = `Kicked: ${String(reason).slice(0, 300)}`;
    console.error(lastError);
  });
  bot.on('end', reason => {
    connected = false;
    actions = null;
    console.log(`Minecraft connection ended: ${reason || 'unknown'}`);
    bot = null;
    // No automatic reconnect loop: do not simulate activity or keep an Aternos server alive.
  });
  bot.on('error', error => {
    lastError = error.message;
    console.error('Minecraft error:', error.message);
  });
}

connect();

function shutdown() {
  console.log('Shutting down Marvy bot...');
  try { bot?.quit('Marvy service stopping'); } catch {}
  server.close(() => process.exit(0));
  setTimeout(() => process.exit(1), 5000).unref();
}
process.on('SIGINT', shutdown);
process.on('SIGTERM', shutdown);
