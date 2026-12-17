package dev.marvy.companion.client;

import dev.marvy.companion.config.MarvyConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;

public final class MarvyConfigScreen extends Screen {
    private final Screen parent;
    private TextFieldWidget chatInput;
    private TextFieldWidget openCodeUrlInput;
    private TextFieldWidget openCodePasswordInput;
    private TextFieldWidget apiKeyInput;
    private String chatReply = "Connect OpenCode for advanced reasoning. BigMoe remains the local fallback.";
    private int replyScrollLine = 0;

    public MarvyConfigScreen(Screen parent) {
        super(Text.literal("Marvy · OpenCode Brain"));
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

        addDrawableChild(ButtonWidget.builder(brainLabel(), button -> {
            MarvyConfig.setOpenCodeEnabled(!MarvyConfig.isOpenCodeEnabled());
            button.setMessage(brainLabel());
        }).dimensions(center - 100, top + 50, 200, 20).build());

        ButtonWidget statusButton = ButtonWidget.builder(Text.literal("Check OpenCode connection"), button -> {
            button.setMessage(Text.literal("Checking OpenCode…"));
            OpenCodeBrainClient.check(result -> {
                chatReply = result;
                replyScrollLine = 0;
                button.setMessage(Text.literal("Check OpenCode connection"));
            });
        }).dimensions(center - 100, top + 75, 200, 20).build();
        addDrawableChild(statusButton);

        openCodeUrlInput = new TextFieldWidget(this.textRenderer, center - 100, top + 100, 200, 20,
                Text.literal("OpenCode server URL"));
        openCodeUrlInput.setMaxLength(300);
        openCodeUrlInput.setPlaceholder(Text.literal("http://127.0.0.1:4096"));
        openCodeUrlInput.setText(MarvyConfig.getOpenCodeBaseUrl());
        openCodeUrlInput.setChangedListener(MarvyConfig::setOpenCodeBaseUrl);
        addDrawableChild(openCodeUrlInput);

        openCodePasswordInput = new TextFieldWidget(this.textRenderer, center - 100, top + 125, 200, 20,
                Text.literal("OpenCode password"));
        openCodePasswordInput.setMaxLength(256);
        openCodePasswordInput.setPlaceholder(Text.literal("OpenCode server password (not saved)"));
        openCodePasswordInput.setText(MarvyConfig.getOpenCodePassword());
        openCodePasswordInput.setRenderTextProvider((value, firstCharacterIndex) ->
                OrderedText.styledForwardsVisitedString("•".repeat(value.length()), Style.EMPTY));
        openCodePasswordInput.setChangedListener(MarvyConfig::setOpenCodePassword);
        addDrawableChild(openCodePasswordInput);

        apiKeyInput = new TextFieldWidget(this.textRenderer, center - 100, top + 150, 200, 20,
                Text.literal("BigMoe API key"));
        apiKeyInput.setMaxLength(256);
        apiKeyInput.setPlaceholder(Text.literal("Optional BigMoe bearer key"));
        apiKeyInput.setText(MarvyConfig.getApiKey());
        apiKeyInput.setChangedListener(MarvyConfig::setApiKey);
        addDrawableChild(apiKeyInput);

        chatInput = new TextFieldWidget(this.textRenderer, center - 100, top + 175, 200, 20,
                Text.literal("Message Marvy"));
        chatInput.setMaxLength(500);
        chatInput.setPlaceholder(Text.literal("Talk to your companion…"));
        addDrawableChild(chatInput);

        ButtonWidget askButton = ButtonWidget.builder(Text.literal("Send to Marvy"), button -> {
            String message = chatInput.getText().trim();
            if (message.isEmpty()) return;
            button.setMessage(Text.literal("Thinking…"));
            chatReply = "Waiting for the selected brain…";
            replyScrollLine = 0;
            MarvyBrainRouter.chat(message, result -> {
                chatReply = (result == null || result.isBlank()) ? "No reply text received." : result;
                replyScrollLine = maxReplyScroll();
                button.setMessage(Text.literal("Send to Marvy"));
            });
        }).dimensions(center - 100, top + 200, 200, 20).build();
        addDrawableChild(askButton);

        addDrawableChild(ButtonWidget.builder(Text.literal("Clear memory"), button -> {
            MarvyBridgeClient.clearConversation();
            OpenCodeBrainClient.clearSession();
            chatReply = "BigMoe conversation and OpenCode session memory cleared.";
            replyScrollLine = 0;
        }).dimensions(center - 100, top + 333, 104, 18).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("▲"), button -> {
            replyScrollLine = Math.max(0, replyScrollLine - 3);
        }).dimensions(center + 8, top + 333, 38, 18).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("▼"), button -> {
            replyScrollLine = Math.min(maxReplyScroll(), replyScrollLine + 3);
        }).dimensions(center + 50, top + 333, 38, 18).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), button -> close())
                .dimensions(center - 100, top + 356, 200, 20).build());
    }

    private int maxReplyScroll() {
        return Math.max(0, this.textRenderer.wrapLines(Text.literal(chatReply), 190).size() - 5);
    }

    private Text autonomyLabel() {
        return Text.literal("Autonomy: " + (MarvyConfig.isAutonomyEnabled() ? "ON" : "OFF"));
    }

    private Text personalityLabel() {
        return Text.literal("Personality: " + MarvyConfig.getPersonality());
    }

    private Text brainLabel() {
        return Text.literal("Primary brain: " + (MarvyConfig.isOpenCodeEnabled() ? "OpenCode" : "BigMoe"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        int center = this.width / 2;
        int left = center - 100;
        int panelTop = 230;

        context.fill(left, panelTop, left + 200, panelTop + 99, 0xCC101010);
        context.fill(left, panelTop, left + 200, panelTop + 1, 0xFFB0B0B0);
        super.render(context, mouseX, mouseY, delta);

        context.drawTextWithShadow(this.textRenderer, Text.literal("MARVY · BRAIN RESPONSE"),
                left + 5, panelTop + 5, 0xFFB8B8B8);
        var lines = this.textRenderer.wrapLines(Text.literal(chatReply), 190);
        replyScrollLine = Math.min(replyScrollLine, maxReplyScroll());
        for (int i = 0; i < 5 && replyScrollLine + i < lines.size(); i++) {
            context.drawTextWithShadow(this.textRenderer, lines.get(replyScrollLine + i),
                    left + 5, panelTop + 18 + i * 13, 0xFFFFFFFF);
        }
    }

    @Override
    public void close() {
        if (this.client != null) this.client.setScreen(parent);
    }
}
