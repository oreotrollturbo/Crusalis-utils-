package io.github.oreotrollturbo.crusalisutils.mixins;

import io.github.oreotrollturbo.crusalisutils.hitbox.util.HitboxWithAlpha;
import net.minecraft.client.render.entity.state.EntityHitbox;
import org.spongepowered.asm.mixin.*;

import java.awt.*;

import static io.github.oreotrollturbo.crusalisutils.hitbox.util.PHHelpers.clampColor;


@Mixin(EntityHitbox.class)
public class EntityHitboxMixin implements HitboxWithAlpha {
    @Mutable @Shadow @Final private float red;
    @Mutable @Shadow @Final private float green;
    @Mutable @Shadow @Final private float blue;
    @Unique private float prettier_hitboxes_alpha = 1.0f;


    @Override
    public void prettier_hitboxes_setColor(Color value) {
        red = clampColor(value.getRed());
        green = clampColor(value.getGreen());
        blue = clampColor(value.getBlue());
        prettier_hitboxes_setAlpha(clampColor(value.getAlpha()));
    }

    @Override
    public float prettier_hitboxes_getAlpha() {
        return prettier_hitboxes_alpha;
    }

    @Override
    public void prettier_hitboxes_setAlpha(float value) {
        prettier_hitboxes_alpha = value;
    }
}