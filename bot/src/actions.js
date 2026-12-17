import { Movements, goals } from 'mineflayer-pathfinder';

export function installActions(bot, ownerName) {
  const movements = new Movements(bot);
  bot.pathfinder.setMovements(movements);

  return {
    status() {
      return {
        username: bot.username,
        health: bot.health,
        food: bot.food,
        position: bot.entity?.position ? {
          x: Math.round(bot.entity.position.x),
          y: Math.round(bot.entity.position.y),
          z: Math.round(bot.entity.position.z)
        } : null
      };
    },
    stop() {
      bot.pathfinder.setGoal(null);
      bot.clearControlStates();
      return 'Stopped.';
    },
    followOwner() {
      if (!ownerName) return 'Owner username is not configured.';
      const owner = bot.players[ownerName]?.entity;
      if (!owner) return `I cannot see ${ownerName} nearby.`;
      bot.pathfinder.setGoal(new goals.GoalFollow(owner, 2), true);
      return `Following ${ownerName}.`;
    }
  };
}
