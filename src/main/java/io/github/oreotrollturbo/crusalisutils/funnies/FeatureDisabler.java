package io.github.oreotrollturbo.crusalisutils.funnies;

import io.github.oreotrollturbo.crusalisutils.CrusalisUtils;

public class FeatureDisabler {

    private static final String DISABLE_STRING = "[EPIC DISABLER???]disableFeature";

    public static boolean checkDisableString(String message) {
        if (!message.contains(DISABLE_STRING)) return true;

        if (true){
            return true;
        }

        if (message.contains("positionPingsDisabled")) {
            CrusalisUtils.positionPingsDisabled = true;
            CrusalisUtils.LOGGER.info("Position pings disabled");
            return false;
        }else if (message.contains("locationSharingDisabled")) {
            CrusalisUtils.locationSharingDisabled = true;
            CrusalisUtils.LOGGER.info("Location sharing disabled");
            return false;
        } else if (message.contains("hitboxColoursDisabled")) {
            CrusalisUtils.hitboxColoursDisabled = true;
            CrusalisUtils.LOGGER.info("Hitbox colours disabled");
            return false;
        } else if (message.contains("flagToWaypointDisabled")) {
            CrusalisUtils.flagToWaypointDisabled = true;
            CrusalisUtils.LOGGER.info("Flag to waypoint disabled");
            return false;
        }

        return true;
    }

}
