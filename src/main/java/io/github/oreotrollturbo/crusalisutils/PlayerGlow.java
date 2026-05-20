package io.github.oreotrollturbo.crusalisutils;

import io.github.oreotrollturbo.crusalisutils.clothconfig.ModConfig;
import net.minecraft.client.MinecraftClient;

import java.util.ArrayList;
import java.util.List;

public class PlayerGlow {

    public static String glowMessageIdentifier = "Im highlighted!{";

    private static final List<String> glowingPlayers = new ArrayList<>();

    private static void makePlayerGlow(String player, int time) {
        glowingPlayers.add(player);

        new Thread(() -> {
            try {
                Thread.sleep(time * 1000L);
                glowingPlayers.remove(player);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }

        }).start();
    }

    public static boolean isPlayerGlowing(String player) {
        return glowingPlayers.contains(player);
    }

    public static void sendGlowMessage(int time) {
        String glowMessage = glowMessageIdentifier + time + "}";

        MinecraftClient.getInstance().getNetworkHandler().sendChatMessage(glowMessage);
    }

    public static void checkGlowMessage(String message, String senderName) {

        if (!message.contains(glowMessageIdentifier)) return;

        ModConfig config = CrusalisUtils.config;

        if (senderName != null && !config.friend.list.contains(senderName)) {
            return;
        }

        if (senderName == null) {
            senderName = cleanNick(message);
        }

        String cleanedMsg = message.replace(glowMessageIdentifier, "").replace("}", "").trim();

        int colonIndex = cleanedMsg.lastIndexOf(':');
        if (colonIndex == -1) {
            CrusalisUtils.LOGGER.error("Failed to find ':' in glow message");
            return;
        }

        String numberPart = cleanedMsg.substring(colonIndex + 1).trim();

        try {
            int time = Integer.parseInt(numberPart);
            makePlayerGlow(senderName, time);
        } catch (NumberFormatException e) {
            CrusalisUtils.LOGGER.error("Failed to parse glow message number: " + numberPart);
        }
    }

    public static String cleanNick(String input) {
        int colonIndex = input.indexOf(':');
        if (colonIndex != -1) {
            input = input.substring(0, colonIndex);
        }

        String cleaned = input.replaceAll("^[^A-Za-z0-9_]*", "");
        return cleaned.replaceAll("[^A-Za-z0-9_]", "");
    }
}
