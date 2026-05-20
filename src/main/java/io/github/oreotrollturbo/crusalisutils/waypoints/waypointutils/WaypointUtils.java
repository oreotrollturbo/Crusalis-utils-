package io.github.oreotrollturbo.crusalisutils.waypoints.waypointutils;

import com.mojang.authlib.GameProfile;
import io.github.oreotrollturbo.crusalisutils.clothconfig.ModConfig;
import io.github.oreotrollturbo.crusalisutils.hitbox.util.ConfEnums;
import io.github.oreotrollturbo.crusalisutils.initialisation.binds.Binds;
import me.shedaniel.autoconfig.AutoConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.ChunkSectionPos;
import xaero.common.minimap.waypoints.Waypoint;
import xaero.hud.minimap.BuiltInHudModules;
import xaero.hud.minimap.module.MinimapSession;
import xaero.hud.minimap.waypoint.set.WaypointSet;
import xaero.hud.minimap.world.MinimapWorld;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static java.lang.Math.abs;
import static java.lang.Math.hypot;

public class WaypointUtils {

    public static ModConfig config = AutoConfig.getConfigHolder(ModConfig.class).getConfig();

    public static List<Waypoint> toBeRemoved = new ArrayList<>();

    //        0: Black
//        1: Dark Blue
//        2: Dark Green
//        3: Dark Aqua
//        4: Dark Red
//        5: Dark Purple
//        6: Gold
//        7: Gray
//        8: Dark Gray
//        9: Blue
//        10: Green
//        11: Aqua
//        12: Red
//        13: Purple
//        14: Yellow
//        15: White
    public static Waypoint createWaypoint(int x , int y, int z, String name, String symbol,int colour){
        WaypointSet waypoints = getWaypointSet();
        assert waypoints != null;

        Waypoint waypointCreated = new Waypoint(x, y, z, // Add the waypoint //TODO de-deprecate me
                name, symbol, colour, 0, true);

        waypoints.add(waypointCreated);
        return waypointCreated;
    }

    public static boolean isInRange (int playerX,int playerZ, int waypointX, int waypointZ){

        int trueX = abs(playerX - waypointX); // Get the difference between the player X and waypoint X
        int trueZ = abs(playerZ - waypointZ); // Get the difference between the player Z and waypoint Z

        int distance = (int) hypot(trueX,trueZ); //Calculate the distance thanks to the pythagorian theorem
        // keeping it simple with just integers

        if (config.flagToWaypointAdvanced.limitRange == ConfEnums.FlagLimiter.WITHIN){ // If the setting is set to WITHIN
            return distance <= config.flagToWaypointAdvanced.pingDistanceLimit; // Return true if it is within the distance
        }else if (config.flagToWaypointAdvanced.limitRange == ConfEnums.FlagLimiter.OUT_OF){//This one is when you have the setting to OUT_OF
            return distance > config.flagToWaypointAdvanced.pingDistanceLimit; // Return true if it is out of the distance
        }

        return true;
    }

    public static WaypointSet getWaypointSet(){ // This simply makes the code more DRY

        // Get the current minimap session
        MinimapSession session = BuiltInHudModules.MINIMAP.getCurrentSession();
        if (session == null) {
            System.err.println("Minimap session is not initialized!");
            return null;
        }

        // Get the current minimap world
        MinimapWorld currentWorld = session.getWorldManager().getCurrentWorld();
        if (currentWorld == null) {
            System.err.println("Failed to access the current minimap world!");
            return null;
        }

        return currentWorld.getCurrentWaypointSet();
    }

    public static void makeTimerWaypoint(int x, int y, int yOffset, int z , int color, String town, String waypointSymbol,int time,boolean isTown){

        String waypointName;

        if (isTown) {
            waypointName = "Flag on " + town;
        } else {
            waypointName = town;
        }

        Waypoint waypointCreated = createWaypoint(x, y + yOffset, z, waypointName, waypointSymbol, color);

        if (config.flagToWaypointAdvanced.playFlagSounds) { //play a sound if the setting is on and the list has the town
            assert MinecraftClient.getInstance().player != null;
            MinecraftClient.getInstance().player.playSound(SoundEvents.BLOCK_BELL_USE, 1, config.flagToWaypointAdvanced.pitch);
        }

        if (time == 0){
            deleteWaypointInTime(waypointCreated ,config.removeCooldown);
        }else {
            deleteWaypointInTime(waypointCreated ,time);
        }
    }

    public static void deleteWaypointInTime(Waypoint waypoint, int time){

        toBeRemoved.add(waypoint);

        new Thread(() -> {

            try { // Count down and then delete the waypoint
                TimeUnit.SECONDS.sleep(time); // 4 minutes by default
            } catch (Exception e) {
                throw new RuntimeException(e);
            }

            if (!toBeRemoved.contains(waypoint)) return;

            deleteWaypoint(waypoint);// Delete the waypoint
        }).start();
    }

    public static void deleteWaypoint(Waypoint waypoint){
        if (waypoint == null || getWaypointSet() == null) return;

        Binds.pings.values().removeIf(value -> value.equals(waypoint));
        Binds.positionWaypoints.values().removeIf(value -> value.equals(waypoint));

        getWaypointSet().remove(waypoint);
    }

    public static boolean isValid(String message, GameProfile player){

        if (message == null || message.isEmpty()) return false;

        if (player == null){
            if (config.locationSharing.acceptCoordsFromFriends){
                for (String nick : config.friend.list) {

                    if (!message.contains(nick)){
                        continue;
                    }

                    return true;
                }
            }
        } else {
            if (config.locationSharing.acceptCoordsFromFriends &&
            config.friend.list.contains(player.getName())){
                return true;
            }
        }


        if (message.contains("[Local]") && config.acceptCoordsFromLocal){
            return true;
        }
        else if (message.contains("[Town]") && config.acceptCoordsFromTown){
            return true;
        }
        else if (message.contains("[Nation]") && config.acceptCoordsFromNation){
            return true;
        }
        else if (message.contains("[Ally]") && config.acceptCoordsFromAlly){
            return true;
        }

        return false;
    }

    public static void deleteWaypointAtChunk(int chunkX, int chunkZ) {
        WaypointSet waypointSet = getWaypointSet();
        if (waypointSet == null) return; // Safeguard against null

        waypointSet.getWaypoints().forEach(waypoint -> {
            if (ChunkSectionPos.getSectionCoord(waypoint.getX()) == chunkX && ChunkSectionPos.getSectionCoord(waypoint.getZ()) == chunkZ)
            {
                waypointSet.remove(waypoint);
            }
        });
    }
}