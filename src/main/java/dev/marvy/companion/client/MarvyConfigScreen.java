package dev.marvy.companion.client;

import dev.marvy.companion.config.MarvyConfig;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class MarvyConfigScreen extends Screen {
    private final Screen parent;

    public MarvyConfigScreen(Screen parent) {
        super(Text.literal("Marvy Companion"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int center = this.width / 2;
        int top = this.height / 4;

        addDrawableChild(ButtonWidget.builder(autonomyLabel(), button -> {
            MarvyConfig.setAutonomyEnabled(!MarvyConfig.isAutonomyEnabled());
            button.setMessage(autonomyLabel());
        }).dimensions(center - 100, top, 200, 20).build());

        addDrawableChild(ButtonWidget.builder(personalityLabel(), button -> {
            String next = "adaptive".equals(MarvyConfig.getPersonality()) ? "friendly" : "adaptive";
            MarvyConfig.setPersonality(next);
            button.setMessage(personalityLabel());
        }).dimensions(center - 100, top + 28, 200, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), button -> close())
                .dimensions(center - 100, top + 64, 200, 20).build());
    }

    private Text autonomyLabel() {
        return Text.literal("Autonomy: " + (MarvyConfig.isAutonomyEnabled() ? "ON" : "OFF"));
    }

    private Text personalityLabel() {
        return Text.literal("Personality: " + MarvyConfig.getPersonality());
    }

    @Override
    public void close() {
        if (this.client != null) this.client.setScreen(parent);
    }
}
