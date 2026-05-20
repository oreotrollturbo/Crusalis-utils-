package io.github.oreotrollturbo.crusalisutils.initialisation.binds;

import io.github.oreotrollturbo.crusalisutils.clothconfig.ModConfig;
import io.github.oreotrollturbo.crusalisutils.hitbox.util.ColorUtil;
import io.github.oreotrollturbo.crusalisutils.hitbox.util.Encryption;
import io.github.oreotrollturbo.crusalisutils.waypoints.PlayerCoordSharing;
import me.shedaniel.autoconfig.AutoConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.text.Text;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

import java.util.List;
import java.util.concurrent.TimeUnit;

public class BindUtils {

    private static boolean sendCoordCooldown = true;

    public static List<Integer> scan(){

        int enemyAmmount = 0;
        int allyAmount = 0;
        int nationAmount = 0;

        for (AbstractClientPlayerEntity player : getPlayersInRenderDistance()){

            if (player.equals(MinecraftClient.getInstance().player)) continue;

            int playerColor = ColorUtil.getPlayerPrefixColorHex(player);

            //Checks for green dark green and dark aqua
            if (playerColor == 0x55FF55 || playerColor == 0x00AA00) {
                nationAmount++;
            } else if (playerColor == 0x00AAAA) {
                allyAmount++;
            } else{
                enemyAmmount++;
            }
        }

        return List.of(enemyAmmount, allyAmount, nationAmount);
    }

    public static List<AbstractClientPlayerEntity> getPlayersInRenderDistance() {
        MinecraftClient client = MinecraftClient.getInstance();
        ClientWorld world = client.world;

        if (world == null) {
            return List.of();
        }

        // Directly retrieve all players in the world, as they're already within render distance
        return world.getPlayers();
    }

    public static void sendCoordsInChat(){

        ModConfig config = AutoConfig.getConfigHolder(ModConfig.class).getConfig();

        assert MinecraftClient.getInstance().player != null;
        int x = (int) MinecraftClient.getInstance().player.getX();
        int y = (int) MinecraftClient.getInstance().player.getY(); // Get the players coordinates
        int z = (int) MinecraftClient.getInstance().player.getZ();


        new Thread(() -> {
            // Make a thread with a timer to auto delete the waypoint

            if(sendCoordCooldown){

                if (config.locationSharing.showPings){
                    PlayerCoordSharing.makePlayerWaypoint(x, y, z, "your");
                }

                if (!config.encryptionKey.isBlank()){

                    int[] coords = new int[]{x, y, z};

                    String[] encryptedCoords = Encryption.encryptCoords(coords);

                    MinecraftClient.getInstance().getNetworkHandler().
                            sendChatMessage("my coords (" + encryptedCoords[0] + "," +
                                    encryptedCoords[1] + "," + encryptedCoords[2] + ") " + PlayerCoordSharing.ENCRYPTED_MODIFIER);
                } else {
                    MinecraftClient.getInstance().getNetworkHandler().sendChatMessage("my coords (" + x + "," + y + "," + z + ")");
                }

                sendCoordCooldown = false;// make sure the cooldown is off

                try {
                    TimeUnit.SECONDS.sleep(5); //Cooldown is set to a minute
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }

                sendCoordCooldown = true;
                //Parses the player coordinates into a string
            }else {
                MinecraftClient.getInstance().player.sendMessage(Text.literal("§c Please wait 5 seconds after sharing coords again"), false); // Send a message for feedback
            }

        }).start();

    }

    public static HitResult raycastEntity(PlayerEntity player, double maxDistance) { // The code that does raycasting
        Entity cameraEntity = MinecraftClient.getInstance().cameraEntity;
        if (cameraEntity != null) {
            Vec3d cameraPos = player.getCameraPosVec(1.0f); //All you need to know about this code is that you need the input the player and the max distance
            Vec3d rot = player.getRotationVec(1.0f);
            Vec3d rayCastContext = cameraPos.add(rot.x * maxDistance, rot.y * maxDistance, rot.z * maxDistance);
            Box box = cameraEntity.getBoundingBox().stretch(rot.multiply(maxDistance)).expand(1d, 1d, 1d);
            return ProjectileUtil.raycast(cameraEntity, cameraPos, rayCastContext, box, (entity -> !entity.isSpectator() && entity.canHit()), maxDistance);
        }
        return null; //Just in case : )
    }

    public static BlockPos getBlockPosFromRaycast() {
        double maxDistance = 400;

        MinecraftClient client = MinecraftClient.getInstance();
        Entity cameraEntity = client.cameraEntity;
        if (cameraEntity != null) {
            // Get the player view position and rotation
            Vec3d cameraPos = cameraEntity.getCameraPosVec(1.0f);
            Vec3d rot = cameraEntity.getRotationVec(1.0f);
            Vec3d rayEnd = cameraPos.add(rot.x * maxDistance, rot.y * maxDistance, rot.z * maxDistance);

            // Perform the raycast
            RaycastContext context = new RaycastContext(
                    cameraPos, rayEnd,
                    RaycastContext.ShapeType.OUTLINE,
                    RaycastContext.FluidHandling.NONE,
                    cameraEntity
            );

            BlockHitResult hitResult = cameraEntity.getWorld().raycast(context);

            // Check if a block was hit and return its position
            if (hitResult.getType() == HitResult.Type.BLOCK) {
                return hitResult.getBlockPos();
            }
        }

        return null; // Return null if no block is hit
    }

    public static boolean isPlayerOnServer(String targetServer) {

        MinecraftClient client = MinecraftClient.getInstance();

        // Ensure the player is connected to a server
        if (client.getCurrentServerEntry() != null) {
            String currentServerAddress = client.getCurrentServerEntry().address;

            // Check if the current server matches the target server
            return currentServerAddress.equalsIgnoreCase(targetServer);
        }

        // Return false if not connected to any server
        return false;
    }

    static String prefixConvert(String prefix, String team){ //Takes the prefix of the team object
        int startIndex = prefix.indexOf("[");
        int endIndex = prefix.lastIndexOf("] "); //This code wont work if the prefix isnt contained within brackets

        if (startIndex != -1 && endIndex != -1 && endIndex > startIndex) {
            String desiredSubstring = prefix.substring(startIndex, startIndex + 1);
            return desiredSubstring + " = " + team; // Output: town = [prefix]
        }
        return ""; //Return nothing
    }
}
