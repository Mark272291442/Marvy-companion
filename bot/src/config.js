import 'dotenv/config';

function required(name, fallback) {
  const value = process.env[name] ?? fallback;
  if (!value) throw new Error(`Missing required configuration: ${name}`);
  return value;
}

const port = Number(process.env.MC_PORT ?? 25565);
const apiPort = Number(process.env.API_PORT ?? 8787);
if (!Number.isInteger(port) || port < 1 || port > 65535) throw new Error('MC_PORT must be 1-65535');
if (!Number.isInteger(apiPort) || apiPort < 1 || apiPort > 65535) throw new Error('API_PORT must be 1-65535');

export const config = Object.freeze({
  minecraft: {
    host: required('MC_HOST', 'bristlemouth.aternos.host'),
    port,
    version: process.env.MC_VERSION || '1.21.11',
    username: required('BOT_USERNAME', 'MarvyBot'),
    auth: process.env.MC_AUTH || 'microsoft'
  },
  api: {
    host: process.env.API_HOST || '127.0.0.1',
    port: apiPort,
    token: required('API_TOKEN')
  },
  brain: {
    mode: process.env.BRAIN_MODE || 'opencode',
    baseUrl: process.env.OPENCODE_BASE_URL || 'http://127.0.0.1:4096',
    username: process.env.OPENCODE_USERNAME || 'opencode',
    password: process.env.OPENCODE_PASSWORD || '',
    agent: process.env.OPENCODE_AGENT || 'marvy',
    sessionId: process.env.OPENCODE_SESSION_ID || ''
  },
  owner: process.env.OWNER_MC_USERNAME || '',
  autonomyEnabled: process.env.AUTONOMY_ENABLED === 'true',
  reconnectEnabled: process.env.RECONNECT_ENABLED === 'true'
});
