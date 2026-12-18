package com.fivefold;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

/** Stored in config/fivefold.json. Edit the file or use /fivefold in game. */
public class FivefoldConfig {
    public boolean keysAndLocks = true;
    public boolean logPeeler = true;
    public boolean chestCarrying = true;
    public boolean stackSizeEnabled = true;
    public boolean ropeLadder = true;
    /** Maximum stack size for items that normally stack to 64 (any value from 1 to 1,000,000). */
    public int stackSize = 1000;
    public int ropeMaxLength = 64;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static FivefoldConfig instance = new FivefoldConfig();

    public static FivefoldConfig get() {
        return instance;
    }

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("fivefold.json");
    }

    public static void load() {
        try {
            Path p = path();
            if (Files.exists(p)) {
                try (Reader r = Files.newBufferedReader(p)) {
                    FivefoldConfig c = GSON.fromJson(r, FivefoldConfig.class);
                    if (c != null) instance = c;
                }
            }
        } catch (Exception e) {
            FivefoldMod.LOGGER.error("Could not read config, using defaults", e);
        }
        instance.clamp();
        save();
    }

    public static void save() {
        instance.clamp();
        try (Writer w = Files.newBufferedWriter(path())) {
            GSON.toJson(instance, w);
        } catch (Exception e) {
            FivefoldMod.LOGGER.error("Could not save config", e);
        }
    }

    private void clamp() {
        stackSize = Math.max(1, Math.min(1_000_000, stackSize));
        ropeMaxLength = Math.max(1, Math.min(256, ropeMaxLength));
    }
}
