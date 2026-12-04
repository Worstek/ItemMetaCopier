package com.itemmetacopier;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class ModConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("itemmetacopier.json");

    public enum RgbType {
        AMP_HEX("&#rrggbb"),
        SEC_X("§x (Section)"),
        AMP_X("&x&r&r&g&g&b&b"),
        MINIMESSAGE("MiniMessage");

        public final String label;

        RgbType(String label) {
            this.label = label;
        }

        public RgbType next() {
            RgbType[] v = values();
            return v[(this.ordinal() + 1) % v.length];
        }
    }

    public RgbType rgbType = RgbType.SEC_X;
    public boolean includeFormatting = true;
    public boolean chatFeedback = true;

    private static ModConfig instance;

    public static ModConfig get() {
        if (instance == null) load();
        return instance;
    }

    public static void load() {
        if (Files.exists(CONFIG_PATH)) {
            try {
                instance = GSON.fromJson(Files.readString(CONFIG_PATH), ModConfig.class);
                if (instance != null) return;
            } catch (IOException ignored) {}
        }
        instance = new ModConfig();
        save();
    }

    public static void save() {
        if (instance == null) return;
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            Files.writeString(CONFIG_PATH, GSON.toJson(instance));
        } catch (IOException ignored) {}
    }
}
