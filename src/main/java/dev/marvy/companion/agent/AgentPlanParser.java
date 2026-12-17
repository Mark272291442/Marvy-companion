package dev.marvy.companion.agent;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.util.ArrayList;
import java.util.List;

/**
 * Strict parser for model-generated plans. Parsing is not execution: a later
 * server-side dispatcher must re-check ownership, world state, permissions,
 * distance, inventory, and action limits immediately before every action.
 */
public final class AgentPlanParser {
    private static final int MAX_INPUT_CHARS = 8_192;
    private static final int MAX_SAY_CHARS = 1_000;
    private static final int MAX_ACTIONS = 4;
    private static final int MAX_ARGS_CHARS = 2_048;

    private AgentPlanParser() {}

    public static AgentPlan parse(String raw) {
        if (raw == null || raw.isBlank() || raw.length() > MAX_INPUT_CHARS) {
            throw new IllegalArgumentException("Plan is empty or exceeds the size limit.");
        }

        final JsonObject root;
        try {
            JsonElement parsed = JsonParser.parseString(raw);
            if (!parsed.isJsonObject()) {
                throw new IllegalArgumentException("Plan must be a JSON object.");
            }
            root = parsed.getAsJsonObject();
        } catch (RuntimeException exception) {
            if (exception instanceof IllegalArgumentException illegal) throw illegal;
            throw new IllegalArgumentException("Plan contains invalid JSON.", exception);
        }

        String say = "";
        JsonElement sayElement = root.get("say");
        if (sayElement != null && !sayElement.isJsonNull()) {
            if (!sayElement.isJsonPrimitive() || !sayElement.getAsJsonPrimitive().isString()) {
                throw new IllegalArgumentException("'say' must be a string.");
            }
            say = sayElement.getAsString().trim();
            if (say.length() > MAX_SAY_CHARS) {
                throw new IllegalArgumentException("Reply exceeds the character limit.");
            }
        }

        JsonElement actionsElement = root.get("actions");
        if (actionsElement == null || actionsElement.isJsonNull()) {
            return new AgentPlan(say, List.of());
        }
        if (!actionsElement.isJsonArray()) {
            throw new IllegalArgumentException("'actions' must be an array.");
        }

        JsonArray actionsJson = actionsElement.getAsJsonArray();
        if (actionsJson.size() > MAX_ACTIONS) {
            throw new IllegalArgumentException("Too many actions in one plan.");
        }

        List<AgentPlan.Action> actions = new ArrayList<>();
        for (JsonElement element : actionsJson) {
            if (!element.isJsonObject()) {
                throw new IllegalArgumentException("Each action must be an object.");
            }
            JsonObject action = element.getAsJsonObject();
            JsonElement skillElement = action.get("skill");
            if (skillElement == null || !skillElement.isJsonPrimitive()
                    || !skillElement.getAsJsonPrimitive().isString()) {
                throw new IllegalArgumentException("Every action needs a string skill ID.");
            }

            String skillId = skillElement.getAsString();
            AgentSkillRegistry.Skill skill = AgentSkillRegistry.find(skillId);
            if (skill == null) {
                throw new IllegalArgumentException("Unknown skill: " + skillId);
            }
            if (!skill.enabled()) {
                throw new IllegalArgumentException("Skill is not implemented yet: " + skillId);
            }

            JsonObject args = new JsonObject();
            JsonElement argsElement = action.get("args");
            if (argsElement != null && !argsElement.isJsonNull()) {
                if (!argsElement.isJsonObject()) {
                    throw new IllegalArgumentException("Action args must be an object.");
                }
                args = argsElement.getAsJsonObject().deepCopy();
                if (args.toString().length() > MAX_ARGS_CHARS) {
                    throw new IllegalArgumentException("Action arguments exceed the size limit.");
                }
            }
            if (!args.isEmpty()) {
                throw new IllegalArgumentException("This skill currently accepts no arguments: " + skillId);
            }
            actions.add(new AgentPlan.Action(skillId, args));
        }

        return new AgentPlan(say, actions);
    }
}
