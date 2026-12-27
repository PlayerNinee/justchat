package com.playernine.justchat.config;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Consumer;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.playernine.justchat.JustChat;

public final class ConfigManager {
    private volatile Config config;
    private final Path path;
    private final Gson gson;

    public ConfigManager(Path path) {
        this.config = new Config();
        this.path = path;
        this.gson = new GsonBuilder()
                .setPrettyPrinting()
                .create();
    }

    public Config get() {
        return config;
    }

    public boolean update(Consumer<Config> consumer) {
        consumer.accept(config);
        return save();
    }

    public void load() {
        if (!Files.exists(path)) {
            save();
            return;
        }

        try {
            var json = Files.readString(path, StandardCharsets.UTF_8);
            var loaded = gson.fromJson(json, Config.class);

            if (loaded == null) {
                JustChat.LOGGER.warn("JustChat config is empty, using defaults");
                return;
            }

            config = loaded;
        } catch (Exception e) {
            JustChat.LOGGER.error("Failed to load JustChat configuration, using defaults", e);
        }
    }

    private boolean save() {
        var file = path.toFile();

        try (var fw = new FileWriter(file, StandardCharsets.UTF_8)) {
            gson.toJson(config, fw);
            return true;
        } catch (IOException e) {
            JustChat.LOGGER.error("Failed to save JustChat configuration", e);
            return false;
        }
    }
}
