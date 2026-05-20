package io.github.oreotrollturbo.crusalisutils.hitbox.util;

import com.google.common.collect.ImmutableList;
import io.github.oreotrollturbo.crusalisutils.CrusalisUtils;
import me.shedaniel.autoconfig.AutoConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.state.EntityHitbox;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.awt.*;


public interface PHHelpers {
    static float clampColor(int colorValue) {
        return Math.min(1.0F, Math.max(0.0F, colorValue / 255.0F));
    }


    static <T extends Entity> ImmutableList.Builder<EntityHitbox> createBuilder(T entity) {
        ImmutableList.Builder<EntityHitbox> builder = new ImmutableList.Builder<>();
        var box = getEntityHitbox(entity);
        if (box != null) builder.add(box);
        Entity entity2 = entity.getVehicle();
        if (entity2 != null) {
            float f = Math.min(entity2.getWidth(), entity.getWidth()) / 2.0F;
            float g = 0.0625F;
            Vec3d vec3d = entity2.getPassengerRidingPos(entity).subtract(entity.getPos());
            EntityHitbox entityHitbox2 = new EntityHitbox(vec3d.x - f, vec3d.y, vec3d.z - f, vec3d.x + f, vec3d.y + 0.0625, vec3d.z + f, 1.0F, 1.0F, 0.0F);
            builder.add(entityHitbox2);
        }

        return builder;
    }

    @SuppressWarnings("ConstantValue")
    static <T extends Entity> EntityHitbox getEntityHitbox(T entity) {
        if (entity instanceof EnderDragonEntity) return null;
        Box box = entity.getBoundingBox();

        Color color;
        if (entity instanceof ItemEntity) {
            color = new Color(CrusalisUtils.config.misc.item.color);

        } else {
            color = ColorUtil.getEntityColor(entity);
        }

        var hitBox = new EntityHitbox(box.minX - entity.getX(), box.minY - entity.getY(), box.minZ - entity.getZ(), box.maxX - entity.getX(), box.maxY - entity.getY(), box.maxZ - entity.getZ(), clampColor(color.getRed()), clampColor(color.getGreen()), clampColor(color.getBlue()));
        if ((Object) hitBox instanceof HitboxWithAlpha alphaBox) {
            alphaBox.prettier_hitboxes_setAlpha(1f);
        }
        return hitBox;
    }
}