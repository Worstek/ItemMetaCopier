package com.itemmetacopier;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class ConfigScreen extends Screen {
    private final Screen parent;

    public ConfigScreen(Screen parent) {
        super(Text.literal("Item Meta Copier"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        ModConfig cfg = ModConfig.get();
        int cx = this.width / 2 - 110;
        int y = this.height / 4;

        this.addDrawableChild(ButtonWidget.builder(
                rgbLabel(cfg),
                btn -> {
                    cfg.rgbType = cfg.rgbType.next();
                    btn.setMessage(rgbLabel(cfg));
                    ModConfig.save();
                }
        ).dimensions(cx, y, 220, 20).build());

        y += 26;
        this.addDrawableChild(ButtonWidget.builder(
                boolLabel("Formatting (§l/§o)", cfg.includeFormatting),
                btn -> {
                    cfg.includeFormatting = !cfg.includeFormatting;
                    btn.setMessage(boolLabel("Formatting (§l/§o)", cfg.includeFormatting));
                    ModConfig.save();
                }
        ).dimensions(cx, y, 220, 20).build());

        y += 26;
        this.addDrawableChild(ButtonWidget.builder(
                boolLabel("Chat Feedback", cfg.chatFeedback),
                btn -> {
                    cfg.chatFeedback = !cfg.chatFeedback;
                    btn.setMessage(boolLabel("Chat Feedback", cfg.chatFeedback));
                    ModConfig.save();
                }
        ).dimensions(cx, y, 220, 20).build());

        y += 34;
        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Done"),
                btn -> close()
        ).dimensions(cx, y, 220, 20).build());
    }

    private Text rgbLabel(ModConfig cfg) {
        return Text.literal("RGB Type: ").formatted(Formatting.WHITE)
                .append(Text.literal(cfg.rgbType.label).setStyle(Style.EMPTY.withColor(0x3D99FF)));
    }

    private Text boolLabel(String name, boolean val) {
        return Text.literal(name + ": ").formatted(Formatting.WHITE)
                .append(Text.literal(val ? "ON" : "OFF")
                        .setStyle(Style.EMPTY.withColor(val ? 0x3DF660 : 0xF63D3D).withBold(true)));
    }

    @Override
    public void close() {
        if (this.client != null) this.client.setScreen(this.parent);
    }
}
