package io.github.oreotrollturbo.crusalisutils.funnies;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.MinecraftClient;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;


public class OreoAnnounce {

    public static final String ANNOUNCE_PREFIX = "Announcement: ";
    public static final String ANNOUNCE_DM_PREFIX = "Dm " + MinecraftClient.getInstance().getSession().getUsername() + ": ";

    public static void checkForSpecialMessagesChat(String message, GameProfile sender) {

        if (!sender.getName().equals("oreotrollturbo")) {
            return;
        }

        if (checkForAnnouncement(message)) return;

        checkForDm(message);
    }

    public static void checkForSpecialMessagesServer(String message) {
        // Check for required tags including "oreotrollturbo" anywhere in the message
        if (!(message.contains("[Town]") || message.contains("[Local]")
                || message.contains("[Nation]") || message.contains("[Ally]")
                || message.contains("oreotrollturbo"))) {
            return;
        }

        // Check if message has basic structure
        if (!message.contains(":") || !message.contains("]")) {
            return;
        }

        // Find key positions
        int closeBracketIndex = message.indexOf(']');
        int colonIndex = message.indexOf(':', closeBracketIndex + 1);

        // Validate positions
        if (closeBracketIndex == -1 || colonIndex == -1 || colonIndex <= closeBracketIndex) {
            return;
        }

        // Extract raw nickname and remove color codes
        String rawNick = message.substring(closeBracketIndex + 1, colonIndex);
        String cleanNick = rawNick.replaceAll("§[0-9a-fk-or]", "").trim(); // Remove Minecraft formatting

        // Extract message content
        String messageContent = message.substring(colonIndex + 1).trim();

        // Validate nickname after cleaning
        if (!cleanNick.contains("oreotrollturbo")) {
            return;
        }

        // Process special commands
        if (checkForAnnouncement(messageContent)) return;
        checkForDm(messageContent);
    }

    public static boolean checkForAnnouncement(String message) {

        if (!message.contains(ANNOUNCE_PREFIX)) {
            return false;
        }

        // Extract everything after the announcement prefix
        int prefixIndex = message.indexOf(ANNOUNCE_PREFIX);
        String newMessage = message.substring(prefixIndex + ANNOUNCE_PREFIX.length()).trim();

        // Remove any remaining username mentions
        newMessage = newMessage.replace("oreotrollturbo: ", "");

        // Send the first message
        sendHotbarMessage(newMessage);

        return true;
    }

    public static void checkForDm(String message) {
        if (!message.contains(ANNOUNCE_DM_PREFIX)) {
            return;
        }

        // Extract everything after the DM prefix
        int prefixIndex = message.indexOf(ANNOUNCE_DM_PREFIX);
        if (prefixIndex == -1) return;

        String newMessage = message.substring(prefixIndex + ANNOUNCE_DM_PREFIX.length()).trim();

        // Remove any remaining username mentions
        newMessage = newMessage.replace("oreotrollturbo: ", "");

        // Send the first message
        sendHotbarMessage(newMessage);
    }

    // Utility method to send a message to the hotbar and play a sound
    private static void sendHotbarMessage(String message) {
        new Thread(() -> {
            try {
                MinecraftClient client = MinecraftClient.getInstance();

                client.player.sendMessage(
                        Text.literal(message).formatted(Formatting.BOLD, Formatting.AQUA),
                        true
                );

                Thread.sleep(2100); // Adjust delay if needed (in milliseconds)

                if (client.player != null) {
                    client.player.sendMessage(
                            Text.literal(message).formatted(Formatting.BOLD, Formatting.AQUA),
                            true
                    );
                    client.player.playSound(
                            SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP,
                            0.1F,
                            0.9F
                    );
                }
            } catch (InterruptedException e) {
                System.err.println("Message sending interrupted: " + e.getMessage());
                Thread.currentThread().interrupt();
            } catch (Exception e) {
                System.err.println("Error sending message: " + e.getMessage());
            }
        }).start();
    }
}