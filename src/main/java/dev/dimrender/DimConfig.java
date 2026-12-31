package dev.dimrender;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class DimConfig {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("dimrender.json");
    private static DimConfig instance;

    public int overworld = 12;
    public int nether = 8;
    public int end = 10;

    public static DimConfig get() {
        if (instance == null) {
            try {
                instance = new Gson().fromJson(Files.readString(FILE), DimConfig.class);
            } catch (IOException | RuntimeException e) {
                // no file yet or broken file: use defaults
            }
            if (instance == null) instance = new DimConfig();
        }
        return instance;
    }

    public void save() {
        try {
            Files.writeString(FILE, new Gson().toJson(this));
        } catch (IOException e) {
            System.err.println("[dimrender] Cannot save config: " + e);
        }
    }
}
