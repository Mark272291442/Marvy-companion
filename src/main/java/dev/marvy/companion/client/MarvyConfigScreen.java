package dev.marvy.companion.client;

import dev.marvy.companion.config.MarvyConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public final class MarvyConfigScreen extends Screen {
    private final Screen parent;
    private TextFieldWidget pairingCode;
    private TextFieldWidget chatInput;
    private String chatReply = "Pair Cl0udly to chat with your selected model.";
    private int replyScrollLine = 0;

    public MarvyConfigScreen(Screen parent) {
        super(Text.literal("Marvy Companion"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int center = this.width / 2;
        int top = 2;

        addDrawableChild(ButtonWidget.builder(autonomyLabel(), button -> {
            MarvyConfig.setAutonomyEnabled(!MarvyConfig.isAutonomyEnabled());
            button.setMessage(autonomyLabel());
        }).dimensions(center - 100, top, 200, 20).build());

        addDrawableChild(ButtonWidget.builder(personalityLabel(), button -> {
            String next = "adaptive".equals(MarvyConfig.getPersonality()) ? "friendly" : "adaptive";
            MarvyConfig.setPersonality(next);
            button.setMessage(personalityLabel());
        }).dimensions(center - 100, top + 25, 200, 20).build());

        pairingCode = new TextFieldWidget(this.textRenderer, center - 100, top + 52, 200, 20, Text.literal("Cl0udly pairing code"));
        pairingCode.setMaxLength(6);
        pairingCode.setPlaceholder(Text.literal("6-digit code from Cl0udly"));
        addDrawableChild(pairingCode);

        ButtonWidget pairButton = ButtonWidget.builder(Text.literal("Pair with Cl0udly"), button -> {
            button.setMessage(Text.literal("Pairing…"));
            MarvyBridgeClient.pair(pairingCode.getText(), result -> button.setMessage(Text.literal(result)));
        }).dimensions(center - 100, top + 77, 200, 20).build();
        addDrawableChild(pairButton);

        ButtonWidget statusButton = ButtonWidget.builder(Text.literal("Check Cl0udly connection"), button -> {
            button.setMessage(Text.literal("Checking…"));
            MarvyBridgeClient.check(result -> button.setMessage(Text.literal(result)));
        }).dimensions(center - 100, top + 102, 200, 20).build();
        addDrawableChild(statusButton);

        ButtonWidget disconnectButton = ButtonWidget.builder(Text.literal("Disconnect"), button -> {
            button.setMessage(Text.literal("Disconnecting…"));
            MarvyBridgeClient.disconnect(result -> {
                chatReply = result;
                replyScrollLine = maxReplyScroll();
                button.setMessage(Text.literal(result));
            });
        }).dimensions(center - 100, top + 127, 200, 20).build();
        addDrawableChild(disconnectButton);

        chatInput = new TextFieldWidget(this.textRenderer, center - 100, top + 154, 200, 20, Text.literal("Message Marvy"));
        chatInput.setMaxLength(500);
        chatInput.setPlaceholder(Text.literal("Talk to your companion…"));
        addDrawableChild(chatInput);

        ButtonWidget askButton = ButtonWidget.builder(Text.literal("Send to Marvy"), button -> {
            String message = chatInput.getText().trim();
            if (message.isEmpty()) return;
            button.setMessage(Text.literal("Thinking…"));
            chatReply = "Waiting for Marvy's response…";
            replyScrollLine = 0;
            MarvyBridgeClient.chat(message, result -> {
                chatReply = (result == null || result.isBlank())
                        ? "No reply text received. Check the Cl0udly bridge."
                        : result;
                replyScrollLine = maxReplyScroll();
                button.setMessage(Text.literal("Send to Marvy"));
            });
        }).dimensions(center - 100, top + 179, 200, 20).build();
        addDrawableChild(askButton);

        // Keep paging controls inside the response panel so they remain visible on phones.
        addDrawableChild(ButtonWidget.builder(Text.literal("▲"), button -> {
            replyScrollLine = Math.max(0, replyScrollLine - 2);
        }).dimensions(center + 8, top + 224, 38, 18).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("▼"), button -> {
            replyScrollLine = Math.min(maxReplyScroll(), replyScrollLine + 2);
        }).dimensions(center + 50, top + 224, 38, 18).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), button -> close())
                .dimensions(center - 100, top + 246, 200, 20).build());
    }

    private int maxReplyScroll() {
        return Math.max(0, this.textRenderer.wrapLines(Text.literal(chatReply), 190).size() - 3);
    }

    private Text autonomyLabel() {
        return Text.literal("Autonomy: " + (MarvyConfig.isAutonomyEnabled() ? "ON" : "OFF"));
    }

    private Text personalityLabel() {
        return Text.literal("Personality: " + MarvyConfig.getPersonality());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        int center = this.width / 2;
        int top = 2;
        int left = center - 100;
        int panelTop = top + 190;

        // Paint the response panel first. Screen widgets must be rendered afterwards,
        // otherwise the panel covers the paging buttons and intercepts their clicks.
        context.fill(left, panelTop, left + 200, panelTop + 56, 0xCC101010);
        context.fill(left, panelTop, left + 200, panelTop + 1, 0xFFB0B0B0);

        super.render(context, mouseX, mouseY, delta);

        context.drawTextWithShadow(this.textRenderer, Text.literal("MARVY RESPONSE"), left + 5, panelTop + 5, 0xFFB8B8B8);
        var lines = this.textRenderer.wrapLines(Text.literal(chatReply), 190);
        replyScrollLine = Math.min(replyScrollLine, maxReplyScroll());
        // Reserve the bottom row for paging controls so long replies remain navigable.
        for (int i = 0; i < 2 && replyScrollLine + i < lines.size(); i++) {
            context.drawTextWithShadow(this.textRenderer, lines.get(replyScrollLine + i), left + 5, panelTop + 19 + i * 11, 0xFFFFFFFF);
        }
    }

    @Override
    public void close() {
        if (this.client != null) this.client.setScreen(parent);
    }
}
