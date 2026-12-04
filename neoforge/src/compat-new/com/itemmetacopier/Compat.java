package com.itemmetacopier;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;

public final class Compat {
    public static final int KEY_C = org.lwjgl.glfw.GLFW.GLFW_KEY_C;
    public static final int KEY_K = org.lwjgl.glfw.GLFW.GLFW_KEY_K;
    public static final int KEY_ESCAPE = org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE;
    public static final int MOD_CONTROL = org.lwjgl.glfw.GLFW.GLFW_MOD_CONTROL;
    public static final InputConstants.Type KEYSYM_TYPE = InputConstants.Type.KEYSYM;

    private Compat() {}

    public static boolean isClientDist() {
        return FMLEnvironment.getDist() == Dist.CLIENT;
    }

    public static KeyMapping keyMapping(String name, InputConstants.Type type, int key, String category) {
        // category string is ignored on versions with KeyMapping.Category; use MISC
        return new KeyMapping(name, type, key, KeyMapping.Category.MISC);
    }

    public static void setScreen(Object mc, Screen screen) {
        ((Minecraft) mc).setScreen(screen);
    }

    public static Screen currentScreen(Object mc) {
        return ((Minecraft) mc).screen;
    }

    public static int keyCode(Object event) { return ((net.neoforged.neoforge.client.event.ScreenEvent.KeyPressed.Pre) event).getKeyCode(); }

    public static void sendChat(Object player, Component body, boolean overlay) {
        ((LocalPlayer) player).displayClientMessage(body, overlay);
    }

    public static void fill(Object g, int x, int y, int x2, int y2, int color) {
        ((GuiGraphics) g).fill(x, y, x2, y2, color);
    }

    public static void drawText(Object g, Font font, Component text, int x, int y, int color, boolean shadow) {
        ((GuiGraphics) g).drawString(font, text, x, y, color, shadow);
    }
}
