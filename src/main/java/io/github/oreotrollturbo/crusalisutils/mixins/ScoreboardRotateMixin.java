package io.github.oreotrollturbo.crusalisutils.mixins;

import io.github.oreotrollturbo.crusalisutils.clothconfig.ModConfig;
import io.github.oreotrollturbo.crusalisutils.hitbox.util.ConfEnums;
import io.github.oreotrollturbo.crusalisutils.initialisation.binds.Binds;
import me.shedaniel.autoconfig.AutoConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public class ScoreboardRotateMixin {

    @Unique
    ModConfig config = AutoConfig.getConfigHolder(ModConfig.class).getConfig();

    @Inject(method = "renderScoreboardSidebar(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/scoreboard/ScoreboardObjective;)V",
            at = @At("HEAD"))
    private void onScoreboardRender(DrawContext context, ScoreboardObjective objective, CallbackInfo ci) {
        MatrixStack matrices = new MatrixStack(); // Create a new MatrixStack

        int centerX = context.getScaledWindowWidth() - config.advancedScoreBoardRotation.centerX;
        int centerY = config.advancedScoreBoardRotation.centerY;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;

        float playerYaw = getPlayerYaw(client);

        matrices.push();
        matrices.translate(centerX, centerY, 0);
        matrices.multiply(RotationAxis.POSITIVE_Z.rotation((float)Math.toRadians(playerYaw)));
        matrices.translate(-centerX, -centerY, 0);

        // Apply the transformation to the context TODO fix me too
        //context.getMatrices().multiplyPositionMatrix(matrices.peek().getPositionMatrix());
    }

    @Unique
    private float getPlayerYaw(MinecraftClient client) {
        if(Binds.tabPressed || config.rotateMinimapStyle.equals(ConfEnums.ScoreBoardRotation.OFF)) return 0;

        float playerYaw = client.player.getYaw();

        if (config.rotateMinimapStyle.equals(ConfEnums.ScoreBoardRotation.RIGID)){
            playerYaw = getAbsoluteYaw(playerYaw);
        }

        return playerYaw;
    }

    @Inject(method = "renderScoreboardSidebar(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/scoreboard/ScoreboardObjective;)V",
            at = @At("RETURN"))
    private void onScoreboardRenderEnd(DrawContext context, ScoreboardObjective objective, CallbackInfo ci) {
        // No need to pop as we're not modifying the context's matrices directly anymore
    }

    @Unique
    private float getAbsoluteYaw(float yaw) {
        yaw = yaw % 360;
        if (yaw < 0) yaw += 360;

        float absoluteYaw = (yaw + 180) % 360;

        if (absoluteYaw >= 315 || absoluteYaw < 45) {
            return 0;
        } else if (absoluteYaw >= 45 && absoluteYaw < 135) {
            return 90;
        } else if (absoluteYaw >= 135 && absoluteYaw < 225) {
            return 180;
        } else {
            return 270;
        }
    }
}
