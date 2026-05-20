package io.github.oreotrollturbo.crusalisutils.mixins;

import io.github.oreotrollturbo.crusalisutils.clothconfig.ModConfig;
import io.github.oreotrollturbo.crusalisutils.crusalismaps.DynampUtils;
import io.github.oreotrollturbo.crusalisutils.crusalismaps.NODES_RELATION;
import io.github.oreotrollturbo.crusalisutils.crusalismaps.data.dynmap.TerritoryData;
import io.github.oreotrollturbo.crusalisutils.hitbox.util.ColorUtil;
import me.shedaniel.autoconfig.AutoConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.debug.ChunkBorderDebugRenderer;
import net.minecraft.util.math.ChunkPos;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ChunkBorderDebugRenderer.class)
public class RenderChunkBorderMixin {

    @Unique
    ModConfig config = AutoConfig.getConfigHolder(ModConfig.class).getConfig();

    @Unique
    private TerritoryData lastTerritory;
    @Unique
    private ChunkPos lastChunk;

    @Unique
    private int computeColor(int defaultColor) {

        // Return default color if the feature is disabled
        if (!config.autoChunkBorders) {
            return defaultColor;
        }

        // Recompute only if the player moves into a new chunk
        if (MinecraftClient.getInstance().player != null) {
            ChunkPos currentChunk = MinecraftClient.getInstance().player.getChunkPos();
            if (lastChunk == null || !lastChunk.equals(currentChunk)) {
                lastChunk = currentChunk;
                lastTerritory = DynampUtils.getTerritoryAtPlayer();
            }
        }

        // Fallback to the default color if territory isn't found
        if (lastTerritory == null) {
            return defaultColor;
        }

        // If cached, compute the relationship and corresponding color
        NODES_RELATION relation = DynampUtils.getClientToTerritoryRelation(lastTerritory);

        int hexColour = ColorUtil.getHexFromRelation(relation, defaultColor);

        return (0xFF << 24) | hexColour & 0xFFFFFF;
    }

    // Redirect every time DARK_CYAN is fetched:
    @Redirect(
        method = "render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;DDD)V",
        at = @At(
            value = "FIELD",
            opcode = Opcodes.GETSTATIC,
            target = "Lnet/minecraft/client/render/debug/ChunkBorderDebugRenderer;DARK_CYAN:I"
        )
    )
    private int overrideDarkCyan() {
        // You can optionally add a condition specific to DARK_CYAN here if needed
        return computeColor(0xFF006666); // Default DARK_CYAN color
    }

    // Redirect every time YELLOW is fetched:
    @Redirect(
        method = "render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;DDD)V",
        at = @At(
            value = "FIELD",
            opcode = Opcodes.GETSTATIC,
            target = "Lnet/minecraft/client/render/debug/ChunkBorderDebugRenderer;YELLOW:I"
        )
    )
    private int overrideYellow() {
        return computeColor(0xFFFFFF00); // Default YELLOW color
    }
}