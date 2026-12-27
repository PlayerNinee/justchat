package com.playernine.justchat;

import java.util.function.Consumer;

import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.playernine.justchat.arguments.SwitchArgumentType;
import com.playernine.justchat.config.Config;
import com.playernine.justchat.config.ConfigManager;
import com.playernine.justchat.utils.ChatUtils;
import com.playernine.justchat.utils.Utils;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.minecraft.client.Minecraft;

public class JustChat implements ModInitializer {
    public static final String MOD_ID = "justchat";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    private static ConfigManager configManager;

    @Override
    public void onInitialize() {
        configManager = new ConfigManager(Utils.getConfigFilePath());
        configManager.load();

        registerCommands();
        registerEvents();
        LOGGER.info("JustChat initialized");
    }

    private void registerCommands() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, commandBuildContext) -> {
            dispatcher.register(
                    ClientCommands.literal("justchat")
                            .then(ClientCommands.literal("global")
                                    .then(ClientCommands.literal("on-lobby")
                                            .then(ClientCommands.argument("switch", SwitchArgumentType.sswitch())
                                                    .executes(c -> setCreativeLobbyChatEnabled(
                                                            SwitchArgumentType.getSwitch(c, "switch"))))))
                            .then(ClientCommands.literal("donaters")
                                    .then(ClientCommands.literal("shortcut")
                                            .executes((_) -> setDonatersChatShortCut(null))
                                            .then(ClientCommands.argument("shortcut", StringArgumentType.greedyString())
                                                    .executes((context) -> setDonatersChatShortCut(
                                                            StringArgumentType.getString(context, "shortcut")))))));
        });
    }

    private void registerEvents() {
        ClientSendMessageEvents.ALLOW_CHAT.register(message -> {
            // Donaters chat shortcut
            var connection = Minecraft.getInstance().getConnection();
            var donatersChatShortCut = configManager.get().getDonatersChatShortCut();
            if (donatersChatShortCut != null && message.startsWith(donatersChatShortCut) && connection != null) {
                message = message.substring(donatersChatShortCut.length());
                connection.sendCommand("/dc " + message);
                return false;
            }

            // Creative chat on lobby
            return !(!message.startsWith("!") &&
                    Utils.isCreativePlusLobby() &&
                    !configManager.get().isCreativeLobbyChatEnabled());
        });
    }

    private static int setCreativeLobbyChatEnabled(boolean enabled) {
        tryUpdate(c -> c.setCreativeLobbyChatEnabled(enabled));

        ChatUtils.success(enabled ? "message.justchat.chat.creative.on_lobby.enabled"
                : "message.justchat.chat.creative.on_lobby.disabled");

        return 1;
    }

    private static int setDonatersChatShortCut(@Nullable String shortCut) {
        tryUpdate(c -> c.setDonatersChatShortCut(shortCut));

        ChatUtils.success(shortCut == null ? "message.justchat.chat.donaters.shortcut.removed"
                : "message.justchat.chat.donaters.shortcut.changed");

        return 1;
    }

    private static void tryUpdate(Consumer<Config> consumer) {
        if (!configManager.update(consumer)) {
            ChatUtils.fail("message.justchat.fail.config_update");
        }
    }
}
