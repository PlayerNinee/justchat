package com.playernine.justchat.utils;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

public final class ChatUtils {
    public static void info(String langKey) {
        send(format("🔔", 0xABC4D6, langKey));
    }

    public static void success(String langKey) {
        send(format("✔", 0xA6FF6E, langKey));
        playSound("entity.experience_orb.pickup");
    }

    public static void fail(String langKey) {
        send(format("⌀", 0xFF6E6E, langKey));
        playSound("block.fungus.break");
    }

    private static void send(Component component) {
        Minecraft.getInstance().player.sendSystemMessage(component);
    }

    private static Component format(String icon, int color, String langKey) {
        return Component.literal(icon).withColor(color)
                .append(Component.literal(" » ").withColor(0x7A8085))
                .append(Component.translatable(langKey).withColor(TextColor.WHITE));
    }

    private static void playSound(String name) {
        Minecraft.getInstance().player.playSound(
                SoundEvent.createVariableRangeEvent(
                        Identifier.fromNamespaceAndPath("minecraft", name)));
    }
}
