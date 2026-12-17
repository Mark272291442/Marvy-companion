package dev.marvy.companion.agent;

import com.google.gson.JsonObject;

import java.util.List;

/** A model-proposed response and a bounded list of validated skill requests. */
public record AgentPlan(String say, List<Action> actions) {
    public AgentPlan {
        say = say == null ? "" : say;
        actions = List.copyOf(actions == null ? List.of() : actions);
    }

    public record Action(String skill, JsonObject args) {
        public Action {
            args = args == null ? new JsonObject() : args.deepCopy();
        }
    }
}
