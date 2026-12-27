package com.playernine.justchat.utils;

import java.nio.file.Path;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;

public class Utils {
    public static boolean isConnectedToCreativePlus() {
        var connection = Minecraft.getInstance().getConnection();

        if (connection == null)
            return false;

        return connection.getConnection().getRemoteAddress().toString().startsWith(("creative.justmc"));
    }

    public static boolean isCreativePlusLobby() {
        return isConnectedToCreativePlus()
                && Minecraft.getInstance().level.dimension().identifier().getPath().equals("overworld");
    }

    public static Path getConfigFilePath() {
        return FabricLoader.getInstance().getConfigDir().resolve("justchat.json");
    }
}
