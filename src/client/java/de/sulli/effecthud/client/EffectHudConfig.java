package de.sulli.effecthud.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Persistent client settings. x/y are percentages so the layout survives resolution changes. */
public final class EffectHudConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("effecthud.json");
    private static EffectHudConfig instance = new EffectHudConfig();

    public int configVersion = 4;
    public double x = 0.03;
    public double y = 0.18;
    public double effectScale = 1.0;
    public boolean showHeartHud = true;
    public double heartX = 0.42;
    public double heartY = 0.80;
    public double heartScale = 1.0;
    public boolean showChestplateHud = true;
    public double chestplateX = 0.54;
    public double chestplateY = 0.80;
    public double chestplateScale = 1.0;
    public boolean showName = true;
    public boolean showLevel = true;
    public boolean showTimer = true;
    public boolean showIcons = true;
    /** Kept only for backwards-compatible config files; the HUD never draws a panel. */
    public boolean showBackground = false;
    public boolean rightAligned = false;
    public boolean useEffectColors = false;
    /** Individual ARGB colours, configurable as #RRGGBB in Mod Menu. */
    public int nameColor = 0xFFFFFFFF;
    public int levelColor = 0xFFFFFFFF;
    public int timerColor = 0xFFFFFFFF;
    public boolean timerBold = false;
    // Legacy value retained so existing JSON files load without data loss.
    public int textColor = 0xFFFFFFFF;
    public int backgroundColor = 0x00000000;
    public int accentColor = 0xFF6C5CE7;

    public static EffectHudConfig get() {
        return instance;
    }

    public static void load() {
        if (!Files.exists(FILE)) {
            save();
            return;
        }
        try {
            EffectHudConfig loaded = GSON.fromJson(Files.readString(FILE, StandardCharsets.UTF_8), EffectHudConfig.class);
            if (loaded != null) {
                // Migrate configurations made before transparent was the default.
                if (loaded.configVersion < 2) {
                    loaded.showBackground = false;
                    loaded.backgroundColor = 0x00000000;
                }
                if (loaded.configVersion < 3) { loaded.showBackground = false; loaded.backgroundColor = 0x00000000; }
                loaded.configVersion = 4;
                instance = loaded;
            }
        } catch (IOException | RuntimeException ignored) {
            // Keep safe defaults if a manually edited config is malformed.
        }
    }

    public static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(instance), StandardCharsets.UTF_8);
        } catch (IOException ignored) {
            // The HUD remains usable when the config folder cannot be written.
        }
    }
}
