package com.itemmetacopier;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;

public class ConfigScreen extends Screen {
    private final Screen parent;

    public ConfigScreen(Screen parent) {
        super(Component.literal("Item Meta Copier"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        ModConfig cfg = ModConfig.get();
        int cx = this.width / 2 - 110;
        int y = this.height / 4;

        this.addRenderableWidget(Button.builder(
                rgbLabel(cfg),
                btn -> {
                    cfg.rgbType = cfg.rgbType.next();
                    btn.setMessage(rgbLabel(cfg));
                    ModConfig.save();
                }
        ).bounds(cx, y, 220, 20).build());

        y += 26;
        this.addRenderableWidget(Button.builder(
                boolLabel("Formatting (§l/§o)", cfg.includeFormatting),
                btn -> {
                    cfg.includeFormatting = !cfg.includeFormatting;
                    btn.setMessage(boolLabel("Formatting (§l/§o)", cfg.includeFormatting));
                    ModConfig.save();
                }
        ).bounds(cx, y, 220, 20).build());

        y += 26;
        this.addRenderableWidget(Button.builder(
                boolLabel("Chat Feedback", cfg.chatFeedback),
                btn -> {
                    cfg.chatFeedback = !cfg.chatFeedback;
                    btn.setMessage(boolLabel("Chat Feedback", cfg.chatFeedback));
                    ModConfig.save();
                }
        ).bounds(cx, y, 220, 20).build());

        y += 34;
        this.addRenderableWidget(Button.builder(
                Component.literal("Done"),
                btn -> onClose()
        ).bounds(cx, y, 220, 20).build());
    }

    private Component rgbLabel(ModConfig cfg) {
        return Component.literal("RGB Type: ").withStyle(ChatFormatting.WHITE)
                .append(Component.literal(cfg.rgbType.label).setStyle(Style.EMPTY.withColor(0x3D99FF)));
    }

    private Component boolLabel(String name, boolean val) {
        return Component.literal(name + ": ").withStyle(ChatFormatting.WHITE)
                .append(Component.literal(val ? "ON" : "OFF")
                        .setStyle(Style.EMPTY.withColor(val ? 0x3DF660 : 0xF63D3D).withBold(true)));
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) Compat.setScreen(this.minecraft, this.parent);
    }
}

