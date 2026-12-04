package com.itemmetacopier;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModContainer;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.lwjgl.glfw.GLFW;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Mod("itemmetacopier")
public class ItemMetaCopierForge {
    private static KeyMapping settingsKey;

    private static boolean popupOpen = false;
    private static boolean loreMode = false;
    private static int popupX = 0;
    private static int popupY = 0;
    private static ItemStack targetStack = ItemStack.EMPTY;
    private static List<Component> loreLines = new ArrayList<>();

    private static final int BOX_WIDTH = 128;
    private static final int ROW_HEIGHT = 18;
    private static final int PADDING = 5;

    public ItemMetaCopierForge(IEventBus modEventBus, ModContainer container) {
        if (FMLEnvironment.dist != Dist.CLIENT) return;
        ModConfig.load();
        modEventBus.addListener(this::registerKeyMappings);
        MinecraftForge.EVENT_BUS.register(this);
    }

    private void registerKeyMappings(RegisterKeyMappingsEvent event) {
        settingsKey = new KeyMapping(
                "key.itemmetacopier.settings",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_K,
                "Item Meta Copier"
        );
        event.register(settingsKey);
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (settingsKey == null || event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        while (settingsKey.consumeClick()) {
            mc.setScreen(new ConfigScreen(mc.screen));
        }
    }

    @SubscribeEvent
    public void onKeyPressed(ScreenEvent.KeyPressed.Pre event) {
        if (!(event.getScreen() instanceof AbstractContainerScreen<?> cs)) return;
        int key = event.getKeyCode();
        int modifiers = event.getModifiers();
        Minecraft mc = Minecraft.getInstance();
        if (key == GLFW.GLFW_KEY_C && (modifiers & GLFW.GLFW_MOD_CONTROL) != 0) {
            Slot hovered = getHoveredSlot(cs, mc);
            if (hovered != null && hovered.hasItem()) {
                targetStack = hovered.getItem().copy();
                loreLines = readLore(targetStack);
                loreMode = false;
                popupOpen = true;

                int scaledWidth = cs.width;
                int scaledHeight = cs.height;
                int mx = (int) (mc.mouseHandler.xpos() * mc.getWindow().getGuiScaledWidth() / mc.getWindow().getScreenWidth());
                int my = (int) (mc.mouseHandler.ypos() * mc.getWindow().getGuiScaledHeight() / mc.getWindow().getScreenHeight());
                popupX = Math.min(mx + 12, scaledWidth - BOX_WIDTH - 4);
                popupY = Math.min(my - 10, scaledHeight - 70);
                event.setCanceled(true);
            }
        } else if (popupOpen && key == GLFW.GLFW_KEY_ESCAPE) {
            popupOpen = false;
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onMousePressed(ScreenEvent.MouseButtonPressed.Pre event) {
        if (!popupOpen || !(event.getScreen() instanceof AbstractContainerScreen<?>)) return;
        int rows = loreMode ? (loreLines.size() + 1) : 4;
        int boxH = PADDING * 2 + rows * ROW_HEIGHT;
        int boxW = loreMode ? 200 : BOX_WIDTH;
        double mx = event.getMouseX();
        double my = event.getMouseY();
        if (mx >= popupX && mx <= popupX + boxW && my >= popupY && my <= popupY + boxH) {
            int idx = (int) ((my - popupY - PADDING) / ROW_HEIGHT);
            if (idx >= 0 && idx < rows) handleRowClick(Minecraft.getInstance(), idx);
            event.setCanceled(true);
        } else {
            popupOpen = false;
        }
    }

    @SubscribeEvent
    public void onRender(ScreenEvent.Render.Post event) {
        if (!popupOpen || !(event.getScreen() instanceof AbstractContainerScreen<?>)) return;
        renderPopup(event.getGuiGraphics(), Minecraft.getInstance(), event.getMouseX(), event.getMouseY());
    }

    private static List<Component> readLore(ItemStack stack) {
        List<Component> out = new ArrayList<>();
        CompoundTag tag = stack.getTagElement("display");
        if (tag != null && tag.contains("Lore", Tag.TAG_LIST)) {
            ListTag list = tag.getList("Lore", Tag.TAG_STRING);
            for (int i = 0; i < list.size(); i++) {
                Component c = Component.Serializer.fromJson(list.getString(i));
                if (c != null) out.add(c);
            }
        }
        return out;
    }

    private static Slot getHoveredSlot(AbstractContainerScreen<?> screen, Minecraft mc) {
        double mx = mc.mouseHandler.xpos() * mc.getWindow().getGuiScaledWidth() / mc.getWindow().getScreenWidth();
        double my = mc.mouseHandler.ypos() * mc.getWindow().getGuiScaledHeight() / mc.getWindow().getScreenHeight();
        int bgH = 166;
        if (screen.getMenu() instanceof ChestMenu chest) {
            bgH = 114 + chest.getRowCount() * 18;
        }
        int guiLeft = (screen.width - 176) / 2;
        int guiTop = (screen.height - bgH) / 2;
        for (Slot slot : screen.getMenu().slots) {
            int sx = guiLeft + slot.x;
            int sy = guiTop + slot.y;
            if (mx >= sx - 1 && mx < sx + 17 && my >= sy - 1 && my < sy + 17) {
                return slot;
            }
        }
        return null;
    }

    private static void handleRowClick(Minecraft mc, int idx) {
        if (!loreMode) {
            if (idx == 0) {
                mc.keyboardHandler.setClipboard(serializeText(targetStack.getHoverName()));
                sendChat(mc, Component.literal("Item name copied: ").withStyle(ChatFormatting.WHITE).append(targetStack.getHoverName()));
                popupOpen = false;
            } else if (idx == 1) {
                if (loreLines.isEmpty()) {
                    mc.keyboardHandler.setClipboard("");
                    sendChat(mc, Component.literal("Item has no lore.").withStyle(ChatFormatting.GRAY));
                    popupOpen = false;
                } else {
                    loreMode = true;
                }
            } else if (idx == 2) {
                String id = BuiltInRegistries.ITEM.getKey(targetStack.getItem()).toString();
                mc.keyboardHandler.setClipboard(id);
                sendChat(mc, Component.literal("Item ID copied: ").withStyle(ChatFormatting.WHITE)
                        .append(Component.literal(id).setStyle(Style.EMPTY.withColor(0x4E9FFA))));
                popupOpen = false;
            } else if (idx == 3) {
                copyEverythingToFile(mc);
                popupOpen = false;
            }
        } else {
            if (idx == 0) {
                StringBuilder all = new StringBuilder();
                for (int i = 0; i < loreLines.size(); i++) {
                    if (i > 0) all.append("\n");
                    all.append(serializeText(loreLines.get(i)));
                }
                mc.keyboardHandler.setClipboard(all.toString());
                sendChat(mc, Component.literal("Item lore copied: ").withStyle(ChatFormatting.WHITE).append(loreLines.get(0)));
                popupOpen = false;
            } else if (idx - 1 < loreLines.size()) {
                Component line = loreLines.get(idx - 1);
                mc.keyboardHandler.setClipboard(serializeText(line));
                sendChat(mc, Component.literal("Item lore copied: ").withStyle(ChatFormatting.WHITE).append(line));
                popupOpen = false;
            }
        }
    }

    private static void renderPopup(GuiGraphics g, Minecraft mc, int mouseX, int mouseY) {
        int rows = loreMode ? (loreLines.size() + 1) : 4;
        int boxW = loreMode ? 200 : BOX_WIDTH;
        int boxH = PADDING * 2 + rows * ROW_HEIGHT;

        drawRoundedRect(g, popupX, popupY, boxW, boxH, 0xFF06070A);

        for (int i = 0; i < rows; i++) {
            int ry = popupY + PADDING + i * ROW_HEIGHT;
            boolean hovered = mouseX >= popupX + 2 && mouseX <= popupX + boxW - 2 && mouseY >= ry && mouseY < ry + ROW_HEIGHT;
            if (hovered) {
                g.fill(popupX + 3, ry, popupX + boxW - 3, ry + ROW_HEIGHT - 1, 0x443D99FF);
            }
            Component label;
            if (!loreMode) {
                label = switch (i) {
                    case 0 -> Component.literal("Copy Name").withStyle(ChatFormatting.WHITE);
                    case 1 -> Component.literal(loreLines.isEmpty() ? "Copy Lore (Empty)" : "Copy Lore \u25B6").withStyle(loreLines.isEmpty() ? ChatFormatting.DARK_GRAY : ChatFormatting.WHITE);
                    case 2 -> Component.literal("Copy ID").withStyle(ChatFormatting.WHITE);
                    default -> Component.literal("Copy Everything").setStyle(Style.EMPTY.withColor(0x3D99FF));
                };
            } else {
                label = i == 0
                        ? Component.literal("\u2605 Copy All Lore").setStyle(Style.EMPTY.withColor(0x3D99FF))
                        : Component.literal(i + ". ").withStyle(ChatFormatting.DARK_GRAY).append(loreLines.get(i - 1));
            }
            g.drawString(mc.font, label, popupX + 8, ry + 5, 0xFFFFFFFF, false);
        }
    }

    private static void copyEverythingToFile(Minecraft mc) {
        try {
            String server = "singleplayer";
            if (mc.getCurrentServer() != null && mc.getCurrentServer().ip != null) {
                server = mc.getCurrentServer().ip.replaceAll("[^a-zA-Z0-9._-]", "_");
            }
            LocalDateTime now = LocalDateTime.now();
            String date = now.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
            String time = now.format(DateTimeFormatter.ofPattern("HH-mm-ss"));
            Path dir = mc.gameDirectory.toPath().resolve("ItemMetaCopier");
            Files.createDirectories(dir);
            Path file = dir.resolve(server + "-" + date + "-" + time + ".txt");

            StringBuilder sb = new StringBuilder();
            sb.append(serializeText(targetStack.getHoverName())).append("\n\n");
            for (Component line : loreLines) {
                sb.append(serializeText(line)).append("\n");
            }
            if (!loreLines.isEmpty()) sb.append("\n");
            sb.append(BuiltInRegistries.ITEM.getKey(targetStack.getItem()).toString());

            Files.writeString(file, sb.toString());
            String fullPath = file.toAbsolutePath().toString();
            sendChat(mc, Component.literal("Copy item information into ").withStyle(ChatFormatting.WHITE)
                    .append(Component.literal(fullPath).setStyle(Style.EMPTY.withColor(0x4E9FFA).withUnderlined(true))));
        } catch (Exception e) {
            sendChat(mc, Component.literal("Failed to save file: " + e.getMessage()).withStyle(ChatFormatting.RED));
        }
    }

    private static void drawRoundedRect(GuiGraphics g, int x, int y, int w, int h, int color) {
        g.fill(x + 2, y, x + w - 2, y + h, color);
        g.fill(x + 1, y + 1, x + 2, y + h - 1, color);
        g.fill(x + w - 2, y + 1, x + w - 1, y + h - 1, color);
        g.fill(x, y + 2, x + 1, y + h - 2, color);
        g.fill(x + w - 1, y + 2, x + w, y + h - 2, color);
    }

    private static void sendChat(Minecraft mc, Component body) {
        if (!ModConfig.get().chatFeedback || mc.player == null) return;
        mc.player.displayClientMessage(prefix().append(body), false);
    }

    private static MutableComponent prefix() {
        String text = "[Item Meta Copier]";
        int start = 0x3D99FF, end = 0x4E9FFA;
        int r1 = (start >> 16) & 0xFF, g1 = (start >> 8) & 0xFF, b1 = start & 0xFF;
        int r2 = (end >> 16) & 0xFF, g2 = (end >> 8) & 0xFF, b2 = end & 0xFF;
        MutableComponent out = Component.empty();
        for (int i = 0; i < text.length(); i++) {
            float t = (float) i / (text.length() - 1);
            int r = Math.round(r1 + (r2 - r1) * t);
            int g = Math.round(g1 + (g2 - g1) * t);
            int b = Math.round(b1 + (b2 - b1) * t);
            out.append(Component.literal(String.valueOf(text.charAt(i)))
                    .setStyle(Style.EMPTY.withColor(TextColor.fromRgb((r << 16) | (g << 8) | b))));
        }
        out.append(Component.literal(" ").withStyle(ChatFormatting.WHITE));
        return out;
    }

    private static String serializeText(Component text) {
        ModConfig cfg = ModConfig.get();
        StringBuilder sb = new StringBuilder();
        text.visit((Style style, String str) -> {
            if (str.isEmpty()) return Optional.empty();
            TextColor color = style.getColor();
            if (color != null) {
                String hex = String.format("%06X", color.getValue());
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
