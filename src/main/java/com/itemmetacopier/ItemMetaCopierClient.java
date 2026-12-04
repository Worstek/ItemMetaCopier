package com.itemmetacopier;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.Registries;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;
import net.minecraft.util.Formatting;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ItemMetaCopierClient implements ClientModInitializer {
    private static KeyBinding settingsKey;

    private static boolean popupOpen = false;
    private static boolean loreMode = false;
    private static int popupX = 0;
    private static int popupY = 0;
    private static ItemStack targetStack = ItemStack.EMPTY;
    private static List<Text> loreLines = new ArrayList<>();

    private static final int BOX_WIDTH = 128;
    private static final int ROW_HEIGHT = 18;
    private static final int PADDING = 5;

    @Override
    public void onInitializeClient() {
        ModConfig.load();

        settingsKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.itemmetacopier.settings",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_K,
                "Item Meta Copier"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (settingsKey.wasPressed()) {
                client.setScreen(new ConfigScreen(client.currentScreen));
            }
        });

        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (!(screen instanceof HandledScreen<?> handled)) {
                popupOpen = false;
                return;
            }

            ScreenKeyboardEvents.allowKeyPress(screen).register((s, key, scancode, modifiers) -> {
                if (key == GLFW.GLFW_KEY_C && (modifiers & GLFW.GLFW_MOD_CONTROL) != 0) {
                    Slot hovered = getHoveredSlot(handled, client);
                    if (hovered != null && hovered.hasStack()) {
                        targetStack = hovered.getStack().copy();
                        loreLines = new ArrayList<>();
                        NbtCompound display = targetStack.getSubNbt("display");
                        if (display != null && display.contains("Lore", NbtElement.LIST_TYPE)) {
                            NbtList list = display.getList("Lore", NbtElement.STRING_TYPE);
                            for (int i = 0; i < list.size(); i++) {
                                Text t = Text.Serializer.fromJson(list.getString(i));
                                if (t != null) loreLines.add(t);
                            }
                        }
                        loreMode = false;
                        popupOpen = true;

                        int mouseX = (int) (client.mouse.getX() * client.getWindow().getScaledWidth() / client.getWindow().getWidth());
                        int mouseY = (int) (client.mouse.getY() * client.getWindow().getScaledHeight() / client.getWindow().getHeight());
                        popupX = Math.min(mouseX + 12, scaledWidth - BOX_WIDTH - 4);
                        popupY = Math.min(mouseY - 10, scaledHeight - 70);
                        return false;
                    }
                }
                if (popupOpen && key == GLFW.GLFW_KEY_ESCAPE) {
                    popupOpen = false;
                    return false;
                }
                return true;
            });

            ScreenMouseEvents.allowMouseClick(screen).register((s, mouseX, mouseY, button) -> {
                if (!popupOpen) return true;
                int rows = loreMode ? (loreLines.size() + 1) : 4;
                int boxH = PADDING * 2 + rows * ROW_HEIGHT;
                int boxW = loreMode ? 200 : BOX_WIDTH;

                if (mouseX >= popupX && mouseX <= popupX + boxW && mouseY >= popupY && mouseY <= popupY + boxH) {
                    int idx = (int) ((mouseY - popupY - PADDING) / ROW_HEIGHT);
                    if (idx >= 0 && idx < rows) {
                        handleRowClick(client, idx);
                    }
                    return false;
                } else {
                    popupOpen = false;
                    return true;
                }
            });

            ScreenEvents.afterRender(screen).register((s, drawContext, mouseX, mouseY, tickDelta) -> {
                if (!popupOpen) return;
                renderPopup(drawContext, client, mouseX, mouseY);
            });
        });
    }

    private static Slot getHoveredSlot(HandledScreen<?> screen, MinecraftClient client) {
        double mx = client.mouse.getX() * client.getWindow().getScaledWidth() / client.getWindow().getWidth();
        double my = client.mouse.getY() * client.getWindow().getScaledHeight() / client.getWindow().getHeight();
        int bgH = 166;
        if (screen.getScreenHandler() instanceof GenericContainerScreenHandler chest) {
            bgH = 114 + chest.getRows() * 18;
        }
        int guiLeft = (screen.width - 176) / 2;
        int guiTop = (screen.height - bgH) / 2;
        for (Slot slot : screen.getScreenHandler().slots) {
            int sx = guiLeft + slot.x;
            int sy = guiTop + slot.y;
            if (mx >= sx - 1 && mx < sx + 17 && my >= sy - 1 && my < sy + 17) {
                return slot;
            }
        }
        return null;
    }

    private static void handleRowClick(MinecraftClient client, int idx) {
        if (!loreMode) {
            if (idx == 0) {
                client.keyboard.setClipboard(serializeText(targetStack.getName()));
                sendChat(client, Text.literal("Item name copied: ").formatted(Formatting.WHITE).append(targetStack.getName()));
                popupOpen = false;
            } else if (idx == 1) {
                if (loreLines.isEmpty()) {
                    client.keyboard.setClipboard("");
                    sendChat(client, Text.literal("Item has no lore.").formatted(Formatting.GRAY));
                    popupOpen = false;
                } else {
                    loreMode = true;
                }
            } else if (idx == 2) {
                String id = Registries.ITEM.getId(targetStack.getItem()).toString();
                client.keyboard.setClipboard(id);
                sendChat(client, Text.literal("Item ID copied: ").formatted(Formatting.WHITE)
                        .append(Text.literal(id).setStyle(Style.EMPTY.withColor(0x4E9FFA))));
                popupOpen = false;
            } else if (idx == 3) {
                copyEverythingToFile(client);
                popupOpen = false;
            }
        } else {
            if (idx == 0) {
                StringBuilder all = new StringBuilder();
                for (int i = 0; i < loreLines.size(); i++) {
                    if (i > 0) all.append("\n");
                    all.append(serializeText(loreLines.get(i)));
                }
                client.keyboard.setClipboard(all.toString());
                sendChat(client, Text.literal("Item lore copied: ").formatted(Formatting.WHITE).append(loreLines.get(0)));
                popupOpen = false;
            } else if (idx - 1 < loreLines.size()) {
                Text line = loreLines.get(idx - 1);
                client.keyboard.setClipboard(serializeText(line));
                sendChat(client, Text.literal("Item lore copied: ").formatted(Formatting.WHITE).append(line));
                popupOpen = false;
            }
        }
    }

    private static void renderPopup(DrawContext ctx, MinecraftClient client, int mouseX, int mouseY) {
        int rows = loreMode ? (loreLines.size() + 1) : 4;
        int boxW = loreMode ? 200 : BOX_WIDTH;
        int boxH = PADDING * 2 + rows * ROW_HEIGHT;

        drawRoundedRect(ctx, popupX, popupY, boxW, boxH, 0xFF06070A);

        for (int i = 0; i < rows; i++) {
            int ry = popupY + PADDING + i * ROW_HEIGHT;
            boolean hovered = mouseX >= popupX + 2 && mouseX <= popupX + boxW - 2 && mouseY >= ry && mouseY < ry + ROW_HEIGHT;
            if (hovered) {
                ctx.fill(popupX + 3, ry, popupX + boxW - 3, ry + ROW_HEIGHT - 1, 0x443D99FF);
            }
            Text label;
            if (!loreMode) {
                label = switch (i) {
                    case 0 -> Text.literal("Copy Name").formatted(Formatting.WHITE);
                    case 1 -> Text.literal(loreLines.isEmpty() ? "Copy Lore (Empty)" : "Copy Lore ▶").formatted(loreLines.isEmpty() ? Formatting.DARK_GRAY : Formatting.WHITE);
                    case 2 -> Text.literal("Copy ID").formatted(Formatting.WHITE);
                    default -> Text.literal("Copy Everything").setStyle(Style.EMPTY.withColor(0x3D99FF));
                };
            } else {
                label = i == 0
                        ? Text.literal("★ Copy All Lore").setStyle(Style.EMPTY.withColor(0x3D99FF))
                        : Text.literal((i) + ". ").formatted(Formatting.DARK_GRAY).append(loreLines.get(i - 1));
            }
            ctx.drawText(client.textRenderer, label, popupX + 8, ry + 5, 0xFFFFFFFF, false);
        }
    }

    private static void copyEverythingToFile(MinecraftClient client) {
        try {
            String server = "singleplayer";
            if (client.getCurrentServerEntry() != null && client.getCurrentServerEntry().address != null) {
                server = client.getCurrentServerEntry().address.replaceAll("[^a-zA-Z0-9._-]", "_");
            }
            java.time.LocalDateTime now = java.time.LocalDateTime.now();
            String date = now.format(java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy"));
            String time = now.format(java.time.format.DateTimeFormatter.ofPattern("HH-mm-ss"));
            java.nio.file.Path dir = client.runDirectory.toPath().resolve("ItemMetaCopier");
            java.nio.file.Files.createDirectories(dir);
            java.nio.file.Path file = dir.resolve(server + "-" + date + "-" + time + ".txt");

            StringBuilder sb = new StringBuilder();
            sb.append(serializeText(targetStack.getName())).append("\n\n");
            for (Text line : loreLines) {
                sb.append(serializeText(line)).append("\n");
            }
            if (!loreLines.isEmpty()) sb.append("\n");
            sb.append(Registries.ITEM.getId(targetStack.getItem()).toString());

            java.nio.file.Files.writeString(file, sb.toString());
            String fullPath = file.toAbsolutePath().toString();
            sendChat(client, Text.literal("Copy item information into ").formatted(Formatting.WHITE)
                    .append(Text.literal(fullPath).setStyle(Style.EMPTY.withColor(0x4E9FFA)
                            .withUnderline(true)
                            .withClickEvent(new ClickEvent(ClickEvent.Action.OPEN_FILE, fullPath)))));
        } catch (Exception e) {
            sendChat(client, Text.literal("Failed to save file: " + e.getMessage()).formatted(Formatting.RED));
        }
    }

    private static void drawRoundedRect(DrawContext ctx, int x, int y, int w, int h, int color) {
        ctx.fill(x + 2, y, x + w - 2, y + h, color);
        ctx.fill(x + 1, y + 1, x + 2, y + h - 1, color);
        ctx.fill(x + w - 2, y + 1, x + w - 1, y + h - 1, color);
        ctx.fill(x, y + 2, x + 1, y + h - 2, color);
        ctx.fill(x + w - 1, y + 2, x + w, y + h - 2, color);
    }

    private static void sendChat(MinecraftClient client, Text body) {
        if (!ModConfig.get().chatFeedback || client.player == null) return;
        client.player.sendMessage(prefix().append(body), false);
    }

    private static MutableText prefix() {
        String text = "[Item Meta Copier]";
        int start = 0x3D99FF, end = 0x4E9FFA;
        int r1 = (start >> 16) & 0xFF, g1 = (start >> 8) & 0xFF, b1 = start & 0xFF;
        int r2 = (end >> 16) & 0xFF, g2 = (end >> 8) & 0xFF, b2 = end & 0xFF;
        MutableText out = Text.empty();
        for (int i = 0; i < text.length(); i++) {
            float t = (float) i / (text.length() - 1);
            int r = Math.round(r1 + (r2 - r1) * t);
            int g = Math.round(g1 + (g2 - g1) * t);
            int b = Math.round(b1 + (b2 - b1) * t);
            out.append(Text.literal(String.valueOf(text.charAt(i)))
                    .setStyle(Style.EMPTY.withColor(TextColor.fromRgb((r << 16) | (g << 8) | b))));
        }
        out.append(Text.literal(" ").formatted(Formatting.WHITE));
        return out;
    }

    private static String serializeText(Text text) {
        ModConfig cfg = ModConfig.get();
        StringBuilder sb = new StringBuilder();
        text.visit((Style style, String str) -> {
            if (str.isEmpty()) return Optional.empty();
            TextColor color = style.getColor();
            if (color != null) {
                String hex = String.format("%06X", color.getRgb());
                switch (cfg.rgbType) {
                    case AMP_HEX -> sb.append("&#").append(hex);
                    case SEC_X -> {
                        sb.append("§x");
                        for (int i = 0; i < 6; i++) sb.append('§').append(hex.charAt(i));
                    }
                    case AMP_X -> {
                        sb.append("&x");
                        for (int i = 0; i < 6; i++) sb.append('&').append(hex.charAt(i));
                    }
                    case MINIMESSAGE -> sb.append("<#").append(hex).append(">");
                }
            }
            if (cfg.includeFormatting) {
                if (cfg.rgbType == ModConfig.RgbType.MINIMESSAGE) {
                    if (style.isBold()) sb.append("<b>");
                    if (style.isItalic()) sb.append("<i>");
                    if (style.isUnderlined()) sb.append("<u>");
                    if (style.isStrikethrough()) sb.append("<st>");
                    if (style.isObfuscated()) sb.append("<obf>");
                } else {
                    String p = (cfg.rgbType == ModConfig.RgbType.SEC_X) ? "§" : "&";
                    if (style.isBold()) sb.append(p).append("l");
                    if (style.isItalic()) sb.append(p).append("o");
                    if (style.isUnderlined()) sb.append(p).append("n");
                    if (style.isStrikethrough()) sb.append(p).append("m");
                    if (style.isObfuscated()) sb.append(p).append("k");
                }
            }
            sb.append(str);
            return Optional.empty();
        }, Style.EMPTY);
        return sb.toString();
    }
}
