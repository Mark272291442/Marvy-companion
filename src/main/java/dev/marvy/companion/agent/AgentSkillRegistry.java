package dev.marvy.companion.agent;

import java.util.List;
import java.util.Map;

/**
 * Native-Fabric skill contract inspired by Mindcraft's high-level action library.
 * This is an allowlist: never expose arbitrary Java, JavaScript, shell commands,
 * reflection, or raw Minecraft command strings to the model.
 */
public final class AgentSkillRegistry {
    public record Skill(String id, String description, boolean enabled) {}

    private static final Map<String, Skill> SKILLS = Map.of(
            "follow", new Skill("follow", "Follow the player who owns this companion.", true),
            "stay", new Skill("stay", "Stop following and remain near the current position.", true),
            "stop", new Skill("stop", "Cancel the current companion task.", false),
            "navigate", new Skill("navigate", "Navigate to a safe nearby destination.", false),
            "gather", new Skill("gather", "Collect a bounded quantity of a requested resource.", false),
            "craft", new Skill("craft", "Craft an item when ingredients and a valid recipe are available.", false),
            "build", new Skill("build", "Construct a player-approved structure from a bounded block plan.", false),
            "attack", new Skill("attack", "Defend the owner from a nearby hostile threat.", false),
            "equip", new Skill("equip", "Equip an available item from the companion inventory.", false),
            "consume", new Skill("consume", "Consume an allowed food item when needed.", false)
    );

    private AgentSkillRegistry() {}

    public static Skill find(String id) {
        return id == null ? null : SKILLS.get(id);
    }

    public static List<Skill> all() {
        return List.copyOf(SKILLS.values());
    }

    public static String promptDocumentation() {
        StringBuilder out = new StringBuilder();
        for (Skill skill : SKILLS.values()) {
            out.append("- ").append(skill.id()).append(": ")
                    .append(skill.description())
                    .append(skill.enabled() ? " [enabled]" : " [not yet implemented]")
                    .append('\n');
        }
        return out.toString();
    }
}
