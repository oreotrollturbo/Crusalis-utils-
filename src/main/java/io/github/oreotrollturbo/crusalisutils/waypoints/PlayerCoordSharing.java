package io.github.oreotrollturbo.crusalisutils.waypoints;

import com.mojang.authlib.GameProfile;
import io.github.oreotrollturbo.crusalisutils.CrusalisUtils;
import io.github.oreotrollturbo.crusalisutils.hitbox.util.Encryption;
import io.github.oreotrollturbo.crusalisutils.initialisation.binds.Binds;
import io.github.oreotrollturbo.crusalisutils.waypoints.waypointutils.PingType;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import xaero.common.minimap.waypoints.Waypoint;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static io.github.oreotrollturbo.crusalisutils.waypoints.waypointutils.WaypointUtils.*;

public class PlayerCoordSharing {
    public static final String ENCRYPTED_MODIFIER = "[E]";
    public static final String ENEMY_PING_MODIFIER = "(E)";
    public static final String VEHICLE_PING_MODIFIER = "(V)";
    
    private static final String COORDS_PATTERN = "my coords \\s*\\(([^,]+),\\s*([^,]+),\\s*([^\\)]+)\\)";
    private static final String PING_PATTERN = "pinged location \\s*\\{([^,]+),\\s*([^,]+),\\s*([^}]+)}";
    public static final String CHAT_TYPE_PATTERN = "\\[(Local|Town|Nation|Ally)\\]\\s*([^:]+)";

    private enum ChatType {
        LOCAL("[Local]", "local", "acceptCoordsFromLocal"),
        TOWN("[Town]", "town", "acceptCoordsFromTown"),
        NATION("[Nation]", "nation", "acceptCoordsFromNation"),
        ALLY("[Ally]", "ally", "acceptCoordsFromAlly");

        private final String prefix;
        private final String defaultNick;
        private final String configField;

        ChatType(String prefix, String defaultNick, String configField) {
            this.prefix = prefix;
            this.defaultNick = defaultNick;
            this.configField = configField;
        }
    }

    private record Coordinates(int x, int y, int z) {
        static Coordinates parse(Matcher matcher) throws NumberFormatException {
            return new Coordinates(
                Integer.parseInt(matcher.group(1)),
                Integer.parseInt(matcher.group(2)),
                Integer.parseInt(matcher.group(3))
            );
        }

        static Coordinates decrypt(Matcher matcher) {

            String[] encryptedCoords = new String[]{matcher.group(1), matcher.group(2), matcher.group(3)};

            int[] decryptedCoords = Encryption.decryptCoords(encryptedCoords);

            if (decryptedCoords == null) {
                return null;
            }

            int x = decryptedCoords[0];
            int y = decryptedCoords[1];
            int z = decryptedCoords[2];
            return new Coordinates(x, y, z);
        }
    }

    public static void handlePlayerWaypoint(String message, GameProfile sender) {
        if (!isValidCoordinateMessage(message) || !isValidSender(sender)) {
            return;
        }
        handleWaypointCreation(message, sender.getName());
    }

    public static void handleServerWaypoint(String message) {
        if (!isValidCoordinateMessage(message)) {
            return;
        }

        // Check friends first
        String friendNick = findFriendInMessage(message);
        if (friendNick != null) {
            handleWaypointCreation(message, friendNick);
            return;
        }

        // Process chat types
        processChatTypeMessage(message);
    }

    public static Boolean handlePlayerPing(String message, GameProfile sender) {
        if (!isValidPingMessage(message) || !isValidSender(sender) || CrusalisUtils.positionPingsDisabled) {
            return true;
        }
        handlePingCreation(message, sender.getName());
        return false;
    }

    public static Boolean handleServerPing(String message) {
        if (!isValidPingMessage(message) || CrusalisUtils.positionPingsDisabled) {
            return true;
        }

        boolean showMessage = config.pingSharing.pingsInChat;

        // Process friends first
        String friendNick = findFriendInMessage(message);
        if (friendNick != null) {
            handlePingCreation(message, friendNick);
            return showMessage;
        }

        // Process chat types
        return processChatTypePing(message, showMessage);
    }

    private static void handleWaypointCreation(String message, String playerName) {
        Coordinates coords = extractCoordinates(message, COORDS_PATTERN);
        if (coords != null) {
            makePlayerWaypoint(coords.x(), coords.y(), coords.z(), playerName);
        }
    }

    private static void handlePingCreation(String message, String playerName) {
        Coordinates coords = extractCoordinates(message, PING_PATTERN);
        if (coords != null) {
            PingType pingType = determinePingType(message);
            makePlayerPing(coords.x(), coords.y(), coords.z(), playerName, pingType);
        }
    }

    public static void makePlayerWaypoint(int x, int y, int z, String nick) {
        if (!ensureWaypointListExists()) return;

        Waypoint waypoint = createWaypoint(x, y, z, nick + "'s location", "[T]", 65535);
        Binds.positionWaypoints.put(nick,waypoint);
        deleteWaypointInTime(waypoint, config.locationSharing.friendWaypointTimer);
    }

    public static void makePlayerPing(int x, int y, int z, String nick, PingType pingType) {
        if (!ensureWaypointListExists()) return;

        PingStyle style = getPingStyle(pingType);
        Waypoint waypoint = createWaypoint(x, y, z, nick + "'s ping", style.initials, style.color);
        
        handlePreviousPing(nick, waypoint);
        deleteWaypointInTime(waypoint, config.pingSharing.pingWaypointTimer);
    }

    private static Coordinates extractCoordinates(String message, String pattern) {
        Matcher matcher = Pattern.compile(pattern).matcher(message);
        if (!matcher.find()) {
            return null;
        }

        try {
            return Coordinates.parse(matcher);
        } catch (NumberFormatException e) {
            if (message.contains(ENCRYPTED_MODIFIER) && !config.encryptionKey.isBlank()) {
                return Coordinates.decrypt(matcher);
            }
            return null;
        }
    }

    private static boolean ensureWaypointListExists() {
        if (getWaypointSet() == null) {
            MinecraftClient.getInstance().player.sendMessage(Text.literal("Waypoints are null"),false);
            return false;
        }
        return true;
    }

    private static Waypoint createWaypoint(int x, int y, int z, String name, String symbol, int color) {
        Waypoint waypoint = new Waypoint(x, y, z, name, symbol, color, 0, true);
        waypoint.setOneoffDestination(true);
        getWaypointSet().add(waypoint);
        return waypoint;
    }

    private static record PingStyle(String initials, int color) {}

    private static PingStyle getPingStyle(PingType pingType) {
        return switch (pingType) {
            case REGULAR -> new PingStyle("o", 0);
            case ENEMY -> new PingStyle("e", 12);
            case VEHICLE -> new PingStyle("v", 6);
        };
    }

    private static void handlePreviousPing(String nick, Waypoint newWaypoint) {
        if (config.pingSharing.deletePreviousPing) {
            Waypoint previousPing = Binds.pings.get(nick);
            if (previousPing != null) {
                deleteWaypoint(previousPing);
            }
            Binds.pings.put(nick, newWaypoint);
        }
    }

    private static boolean isValidCoordinateMessage(String message) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.player == null) return false;
        
        return message != null && 
               config.locationSharing.acceptCoordsFromFriends && 
               message.contains("my coords (") &&
               !message.contains(client.player.getName().getString()); // Ignore own messages
    }

    private static boolean isValidPingMessage(String message) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.player == null) return false;
        
        return message != null && 
               config.pingSharing.acceptPings && 
               message.contains("pinged location {") &&
               !message.contains(client.player.getName().getString()); // Ignore own messages
    }

    private static boolean isValidSender(GameProfile sender) {
        return config.friend.list.contains(sender.getName());
    }

    private static String findFriendInMessage(String message) {
        return config.friend.list.stream()
                .filter(message::contains)
                .findFirst()
                .orElse(null);
    }

    private static PingType determinePingType(String message) {
        if (message.contains(ENEMY_PING_MODIFIER)) return PingType.ENEMY;
        if (message.contains(VEHICLE_PING_MODIFIER)) return PingType.VEHICLE;
        return PingType.REGULAR;
    }

    private static void processChatTypeMessage(String message) {
        String extractedNick = extractNickFromChatType(message);
        for (ChatType type : ChatType.values()) {
            if (message.contains(type.prefix) && isConfigEnabled(type.configField)) {
                String finalNick = extractedNick != null ? extractedNick : type.defaultNick;
                handleWaypointCreation(message, finalNick);
                break;
            }
        }
    }

    private static Boolean processChatTypePing(String message, boolean showMessage) {
        String extractedNick = extractNickFromChatType(message);
        for (ChatType type : ChatType.values()) {
            if (message.contains(type.prefix) && isConfigEnabled(type.configField)) {
                String finalNick = extractedNick != null ? extractedNick : type.defaultNick;
            handlePingCreation(message, finalNick);
                return showMessage;
            }
        }
        return true;
    }

    private static String extractNickFromChatType(String message) {
        Matcher matcher = Pattern.compile(CHAT_TYPE_PATTERN).matcher(message);
        return matcher.find() ? matcher.group(2).trim() : null;
    }

    private static boolean isConfigEnabled(String configField) {
        try {
            return (boolean) config.getClass().getDeclaredField(configField).get(config);
        } catch (Exception e) {
            return false;
        }
    }
}