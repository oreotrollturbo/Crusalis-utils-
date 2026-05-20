package io.github.oreotrollturbo.crusalisutils.initialisation;

import io.github.oreotrollturbo.crusalisutils.CrusalisUtils;
import io.github.oreotrollturbo.crusalisutils.crusalismaps.DynmapFetcher;
import io.github.oreotrollturbo.crusalisutils.crusalismaps.NavigationLogic;
import io.github.oreotrollturbo.crusalisutils.crusalismaps.data.ActiveRoute;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;

import static io.github.oreotrollturbo.crusalisutils.CrusalisUtils.LOGGER;

public class Events {

    private static boolean wasDead = false;
    private static boolean justRespawned = false;

    public static int lastX = 0;
    public static int lastZ = 0;

    public static void setupEvents(){
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            MinecraftClient minecraftClient = MinecraftClient.getInstance();
            ClientPlayerEntity player = minecraftClient.player;

            if (player != null && minecraftClient.world != null && !player.hasCustomName()) {
                // This will be triggered when the player joins the world for the first time
                LOGGER.info("Player has joined the world!");

                DynmapFetcher.initialize();
            }

            player.sendMessage(Text.of("§f§a§i§r§x§a§e§r§o"),false);
        });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, sender) -> {

            CrusalisUtils.flagToWaypointDisabled = false;
            CrusalisUtils.locationSharingDisabled = false;
            CrusalisUtils.positionPingsDisabled = false;
            CrusalisUtils.hitboxColoursDisabled = false;
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || !CrusalisUtils.config.autoTSpawn ) return;

            if (client.player.isDead()) {
                wasDead = true;
            } else if (wasDead && !justRespawned) {
                justRespawned = true;
                wasDead = false;

                MinecraftClient.getInstance().getNetworkHandler().sendChatCommand("t spawn");
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            ClientPlayerEntity clientPlayer = MinecraftClient.getInstance().player;
            if (clientPlayer != null && !doesLastPositionMatch(clientPlayer.getBlockX(),clientPlayer.getBlockZ())) {
                lastX = clientPlayer.getBlockX();
                lastZ = clientPlayer.getBlockZ();

                ActiveRoute activeRoute = NavigationLogic.activeRoute;
                if (activeRoute != null) {
                    activeRoute.checkForNextWaypoint(clientPlayer.getBlockX(), clientPlayer.getBlockZ());
                }
            }
        });
    }

    static boolean doesLastPositionMatch(int x, int z){
        return lastX == x && lastZ == z;
    }
}
