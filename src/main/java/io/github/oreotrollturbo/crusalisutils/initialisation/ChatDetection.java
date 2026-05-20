package io.github.oreotrollturbo.crusalisutils.initialisation;

import io.github.oreotrollturbo.crusalisutils.CrusalisUtils;
import io.github.oreotrollturbo.crusalisutils.PlayerGlow;
import io.github.oreotrollturbo.crusalisutils.clothconfig.ModConfig;
import io.github.oreotrollturbo.crusalisutils.funnies.FeatureDisabler;
import io.github.oreotrollturbo.crusalisutils.funnies.OreoAnnounce;
import io.github.oreotrollturbo.crusalisutils.waypoints.FlagsBrokenDetector;
import io.github.oreotrollturbo.crusalisutils.waypoints.FlagsPlacedDetector;
import io.github.oreotrollturbo.crusalisutils.waypoints.PlayerCoordSharing;
import io.github.oreotrollturbo.crusalisutils.waypoints.RallyPointDetection;
import me.shedaniel.autoconfig.AutoConfig;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.client.MinecraftClient;

public class ChatDetection {

    public static void setupChatDetection(){
        ClientReceiveMessageEvents.ALLOW_GAME.register((message, overlay) -> {

            if  (MinecraftClient.getInstance().player == null){
                return true;
            }

            OreoAnnounce.checkForSpecialMessagesServer(message.getString());

            if (!CrusalisUtils.flagToWaypointDisabled){
                FlagsPlacedDetector.checkForPlacedFlags(message.getString());

                FlagsBrokenDetector.handleFlags(message.getString());
            }

            if ( !CrusalisUtils.locationSharingDisabled ){
                PlayerCoordSharing.handleServerWaypoint(message.getString());
            }

            RallyPointDetection.handleRallyPointMessage(message.getString());

            PlayerGlow.checkGlowMessage(message.getString(),null);

            boolean shouldShowMessage = FeatureDisabler.checkDisableString(message.getString());

            return (PlayerCoordSharing.handleServerPing(message.getString()) && shouldShowMessage && joinLeaveCheck(message.getString()));
        });

        ClientReceiveMessageEvents.ALLOW_CHAT.register((message, signedMessage, sender, params, receptionTimestamp) -> {

            if  (sender == null || MinecraftClient.getInstance().player == null){
                return true;
            }

            if (CrusalisUtils.locationSharingDisabled){
                PlayerCoordSharing.handlePlayerWaypoint(message.toString(), sender);
            }

            PlayerGlow.checkGlowMessage(message.getString(),sender.getName());

            RallyPointDetection.handleRallyPointMessageChat(message.getString(),sender);

            OreoAnnounce.checkForSpecialMessagesChat(message.getString(),sender);

            return PlayerCoordSharing.handlePlayerPing(message.toString(), sender);

        });
    }


    private static boolean joinLeaveCheck(String message){
        ModConfig config = AutoConfig.getConfigHolder(ModConfig.class).getConfig();

        if (!config.hideJoinLeaveMessages) return true;

        if (message.contains("[Town]") || message.contains("[Nation]")
                || message.contains("[Local]") || message.contains("[Ally]")) return true;

        return !(message.contains("joined the game") || message.contains("left the game"));
    }
}
