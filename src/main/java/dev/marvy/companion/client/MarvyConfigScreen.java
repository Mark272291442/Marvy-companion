package dev.marvy.companion.client;

import dev.marvy.companion.config.MarvyConfig;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public final class MarvyConfigScreen extends Screen {
    private final Screen parent;
    private TextFieldWidget pairingCode;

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

        pairingCode = new TextFieldWidget(this.textRenderer, center - 100, top + 56, 200, 20, Text.literal("Cl0udly pairing code"));
        pairingCode.setMaxLength(6);
        pairingCode.setPlaceholder(Text.literal("6-digit code from Cl0udly"));
        addDrawableChild(pairingCode);

        ButtonWidget pairButton = ButtonWidget.builder(Text.literal("Pair with Cl0udly"), button -> {
            button.setMessage(Text.literal("Pairing…"));
            MarvyBridgeClient.pair(pairingCode.getText(), result -> button.setMessage(Text.literal(result)));
        }).dimensions(center - 100, top + 82, 200, 20).build();
        addDrawableChild(pairButton);

        ButtonWidget statusButton = ButtonWidget.builder(Text.literal("Check Cl0udly connection"), button -> {
            button.setMessage(Text.literal("Checking…"));
            MarvyBridgeClient.check(result -> button.setMessage(Text.literal(result)));
        }).dimensions(center - 100, top + 108, 200, 20).build();
        addDrawableChild(statusButton);

        ButtonWidget disconnectButton = ButtonWidget.builder(Text.literal("Disconnect"), button -> {
            button.setMessage(Text.literal("Disconnecting…"));
            MarvyBridgeClient.disconnect(result -> button.setMessage(Text.literal(result)));
        }).dimensions(center - 100, top + 134, 200, 20).build();
        addDrawableChild(disconnectButton);

        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), button -> close())
                .dimensions(center - 100, top + 164, 200, 20).build());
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
