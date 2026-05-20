package io.github.oreotrollturbo.crusalisutils.initialisation.binds;

import io.github.oreotrollturbo.crusalisutils.PlayerGlow;
import io.github.oreotrollturbo.crusalisutils.clothconfig.ModConfig;
import io.github.oreotrollturbo.crusalisutils.hitbox.util.Encryption;
import io.github.oreotrollturbo.crusalisutils.waypoints.PlayerCoordSharing;
import io.github.oreotrollturbo.crusalisutils.waypoints.waypointutils.PingType;
import io.github.oreotrollturbo.crusalisutils.waypoints.waypointutils.WaypointUtils;
import me.shedaniel.autoconfig.AutoConfig;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import org.lwjgl.glfw.GLFW;
import xaero.common.minimap.waypoints.Waypoint;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static io.github.oreotrollturbo.crusalisutils.CrusalisUtils.LOGGER;

public class Binds {

    private static final long DOUBLE_PRESS_THRESHOLD = 190; // 250ms for double press
    public static HashMap<String, Waypoint> pings = new HashMap<>();
    public static HashMap<String, Waypoint> positionWaypoints = new HashMap<>();

    private static boolean pendingPing = false;
    private static long pendingPingTime = 0;

    public static boolean tabPressed = false;

    public static void initialiseKeyBinds(){

        //		KeyBinding scan = new KeyBinding("Enemy scan", InputUtil.GLFW_KEY_I, "Crusalis Utils");
//		KeyBindingHelper.registerKeyBinding(scan);

        KeyBinding openConfig = new KeyBinding("Open Config", InputUtil.GLFW_KEY_O, "Crusalis Utils");
        KeyBindingHelper.registerKeyBinding(openConfig); // Binding O to opening menu because its a rarely used key

        KeyBinding sendCoords = new KeyBinding("Send your coordinates in chat", InputUtil.GLFW_KEY_J, "Crusalis Utils");
        KeyBindingHelper.registerKeyBinding(sendCoords); // pressing J sends your coordinates and other clients can recieve it

        KeyBinding sendPing = new KeyBinding("Send a location ping", InputUtil.GLFW_KEY_K, "Crusalis Utils");
        KeyBindingHelper.registerKeyBinding(sendPing); // pressing K sends your coordinates and other clients can recieve it

        KeyBinding addTeamBind = new KeyBinding("Register Team", InputUtil.GLFW_KEY_N, "Crusalis Utils");
        KeyBindingHelper.registerKeyBinding(addTeamBind); // pressing N adds an entire nation to your "teams list"

        KeyBinding clearWaypoints = new KeyBinding("Clear waypoints", InputUtil.GLFW_KEY_C, "Crusalis Utils");
        KeyBindingHelper.registerKeyBinding(clearWaypoints); // pressing N adds an entire nation to your "teams list"

        KeyBinding highlightBind = new KeyBinding("Highlight bind", InputUtil.GLFW_KEY_COMMA, "Crusalis Utils");
        KeyBindingHelper.registerKeyBinding(highlightBind);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {

            long windowHandle = MinecraftClient.getInstance().getWindow().getHandle();

            boolean isTabDown = GLFW.glfwGetKey(windowHandle, GLFW.GLFW_KEY_TAB) == GLFW.GLFW_PRESS;

            if (isTabDown && !tabPressed) {
                tabPressed = true;
            }

            if (!isTabDown && tabPressed) {
                tabPressed = false;
            }

            if (openConfig.wasPressed()) { //When O is pressed
                Screen configScreen = AutoConfig.getConfigScreen(ModConfig.class, client.currentScreen).get();
                client.setScreen(configScreen); // Open the cloth config menu
            }

            if (sendCoords.wasPressed()){ // When the send coords button is pressed
                BindUtils.sendCoordsInChat();
                LOGGER.info("Waypoint created");
            }


            handlePingKey(sendPing);

//			if (scan.wasPressed()){
//				sendScanHotbarMessage(scan());
//			}

            if (clearWaypoints.wasPressed()) {
                // Use a local copy to avoid concurrent modification issues in pings.values()
                List<Waypoint> pingWaypointsToDelete = new ArrayList<>(pings.values());
                for (Waypoint waypoint : pingWaypointsToDelete) {
                    // Only pass the waypoint, avoid modifying the collections inside deleteWaypoint
                    pings.values().removeIf(value -> value.equals(waypoint));
                    WaypointUtils.deleteWaypoint(waypoint);
                }

                // Use a local copy of positionWaypoints keyset to avoid concurrent modification
                List<String> positionWaypointKeysToDelete = new ArrayList<>(positionWaypoints.keySet());
                for (String key : positionWaypointKeysToDelete) {
                    Waypoint waypoint = positionWaypoints.remove(key); // Safe removal from HashMap
                    if (waypoint != null) {
                        WaypointUtils.deleteWaypoint(waypoint);
                    }
                }

                // Clear remaining items in collections after iteration
                pings.clear();
                positionWaypoints.clear();

                // Inform the player
                MinecraftClient.getInstance()
                        .player
                        .sendMessage(Text.literal("Waypoints cleared").formatted(Formatting.AQUA), true);
            }


            if (addTeamBind.wasPressed()) { //Add an entire team to your list
                MinecraftClient clientPlayer = MinecraftClient.getInstance(); //Gets the player you clicked at
                try {
                    addTeam(clientPlayer); //Tries to add him to your teams list
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }

            if ( highlightBind.isPressed() ){
                PlayerGlow.sendGlowMessage(20);
            }
        });
    }

    private static void handlePingKey(KeyBinding sendPing) {
        long currentTime = System.currentTimeMillis();
        ClientPlayerEntity player = MinecraftClient.getInstance().player;
        if (player == null) return;

        // If the key was pressed this tick…
        if (sendPing.wasPressed()) {
            // Check if there is a pending first press and it's within the double press threshold.
            if (pendingPing && (currentTime - pendingPingTime <= DOUBLE_PRESS_THRESHOLD)) {
                // A double press has been detected.
                if (player.isSneaking()) {
                    LOGGER.info("Double Press + Sneaking: Vehicle Ping!");
                    sendPing(PingType.VEHICLE);
                } else {
                    LOGGER.info("Double Press: Enemy Ping!");
                    sendPing(PingType.ENEMY);
                }
                // Cancel the pending single press.
                pendingPing = false;
            } else {
                // This is the first press – start the timer and mark as pending.
                pendingPingTime = currentTime;
                pendingPing = true;
            }
        }

        // If a pending single press exists and the threshold has elapsed, send the regular ping.
        if (pendingPing && (currentTime - pendingPingTime > DOUBLE_PRESS_THRESHOLD)) {
            LOGGER.info("Single Press: Regular Ping!");
            sendPing(PingType.REGULAR);
            pendingPing = false;
        }
    }


    public static void sendScanHotbarMessage(List<Integer> list) {

        MinecraftClient client = MinecraftClient.getInstance();

        if (client.player == null)  return;

        Text enemies = Text.literal("§l" + list.get(0) + " enemies ").formatted(Formatting.RED);
        Text allies = Text.literal("§l" + list.get(1) + " allies ").formatted(Formatting.DARK_AQUA);
        Text nation = Text.literal("§l" + list.get(2) + " nation").formatted(Formatting.GOLD);

        client.player.sendMessage(enemies.copy().append(allies).copy().append(nation), true);
    }


    private static void sendPing(PingType pingType){

        BlockPos blockToPing = BindUtils.getBlockPosFromRaycast();

        if (blockToPing == null){
            MinecraftClient.getInstance().player.sendMessage(Text.literal("§cNo block found"), true );
            return;
        }

        int x = blockToPing.getX();
        int y = blockToPing.getY();
        int z = blockToPing.getZ();

        new Thread(() -> {

            String addon = "";

//            switch (pingType) {
//
//                case ENEMY -> addon = PlayerCoordSharing.ENEMY_PING_MODIFIER;
//
//                case VEHICLE -> addon = PlayerCoordSharing.VEHICLE_PING_MODIFIER;
//            }

            ModConfig config = AutoConfig.getConfigHolder(ModConfig.class).getConfig();

            if (!config.encryptionKey.isBlank()){

                String[] coordsEncrypted = Encryption.encryptCoords(new int[]{x, y, z});

                MinecraftClient.getInstance().getNetworkHandler().sendChatMessage(
                        "pinged location {" + coordsEncrypted[0] + "," + coordsEncrypted[1] + "," + coordsEncrypted[2] + "} " + addon);
            } else {
                MinecraftClient.getInstance().getNetworkHandler().sendChatMessage("pinged location {" + x + "," + y + "," + z + "} " + addon);
            }



            PlayerCoordSharing.makePlayerPing(x, y, z, "your", pingType); //Make the ping show up for yourself
        }).start();
    }

    private static void addTeam(MinecraftClient clientPlayer) throws InterruptedException { //The code to add a team to your list

        if (!clientPlayer.getEntityRenderDispatcher().shouldRenderHitboxes()) { //If hitboxes are off dont do anything
            return;
        }

        ModConfig config = AutoConfig.getConfigHolder(ModConfig.class).getConfig();
        if (!config.isPlayerConfigEnabled) {
            return; //If the player has the feature off do nothing
        }

        double maxReach = 10000; //The farthest target the player can detect (don't go higher might cause performance issues)

        PlayerEntity client = MinecraftClient.getInstance().player; //get your player

        HitResult hit = BindUtils.raycastEntity(client,maxReach); //Get who the raycast hit


        if (hit == null || hit.getType() != HitResult.Type.ENTITY) {
            return; //If it isnt an entity do nothing
        }
        EntityHitResult entityHit = (EntityHitResult) hit; //Convert to entityhit

        //MinecraftClient.getInstance().player.sendMessage(Text.literal(entityHit.getEntity().toString())); //This is a debug message

        if (!(entityHit.getEntity() instanceof OtherClientPlayerEntity)) return;

        //If you hit another player

        if (entityHit.getEntity().getScoreboardTeam() == null) { //If they have no team
            assert MinecraftClient.getInstance().player != null;
            MinecraftClient.getInstance().player.sendMessage(Text.literal("§c§ Player has no team"), true);
            return;
        }


        String team = entityHit.getEntity().getScoreboardTeam().getName();

        // Prefixes are a nested hell

        boolean wasEnemy = config.manualHitboxColour.enemyteam.list.remove(team); //This is to switch between enemy/friend
        boolean wasFriend = config.manualHitboxColour.friendteam.list.remove(team);


        String prefix = null;
        for (Text ogSibling : entityHit.getEntity().getDisplayName().getSiblings()){
            for (Text sibling : ogSibling.getSiblings()){ //Loops through the siblings

                // And finds an eligible prefix
                if ((BindUtils.prefixConvert(sibling.toString(), team)).isEmpty()) { //If the team has no prefix
                    continue;
                } else {
                    prefix = BindUtils.prefixConvert(sibling.toString(), team);
                    break;
                }
            }
        }


        if (prefix == null || prefix.isEmpty()){ //if no prefix was found
            MinecraftClient.getInstance().player.sendMessage(Text.literal("This team has no prefix :("),false);
        }

        if (wasFriend && wasEnemy) {
            assert true; // Do nothing
        } else if (!wasFriend && !wasEnemy) {
            config.manualHitboxColour.friendteam.list.add(team); //if the player wasnt enemy or friend add him to the friends list
            if (!config.manualHitboxColour.prefix.list.contains(prefix) && !(prefix == null || prefix.isEmpty())) {
                MinecraftClient.getInstance().player.sendMessage(Text.literal("Prefix added to friend list"),false);
                config.manualHitboxColour.prefix.list.add(prefix);
            }

        } else if (wasFriend) { //if he was a freind add him to the enemy list
            config.manualHitboxColour.enemyteam.list.add(team);
            if (!config.manualHitboxColour.prefix.list.contains(prefix) && !(prefix == null || prefix.isEmpty())) {

                config.manualHitboxColour.prefix.list.add(prefix); //Add his prefix to the "prefix to town" list
            }
        }

        AutoConfig.getConfigHolder(ModConfig.class).setConfig(config);
        AutoConfig.getConfigHolder(ModConfig.class).save();
    }

}
