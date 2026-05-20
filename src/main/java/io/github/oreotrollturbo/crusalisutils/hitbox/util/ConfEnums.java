package io.github.oreotrollturbo.crusalisutils.hitbox.util;

public class ConfEnums {
    public enum PlayerListTypes {
        DISABLED,
        ENEMY,
        FRIEND,
        CYCLE,
    }

    public enum FlagLimiter {
        DISABLED,
        WITHIN,
        OUT_OF
    }

    public enum HitboxDetectionType {
        PREFIX_AND_NAME,
        PREFIX,
        NAME,
        MAP_DATA,
        ALL_OF_THEM
    }

    public enum ScoreBoardRotation {
        OFF,
        RIGID,
        SMOOTH
    }
}
