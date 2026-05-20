package io.github.oreotrollturbo.crusalisutils.hitbox.util;

import io.github.oreotrollturbo.crusalisutils.CrusalisUtils;
import io.github.oreotrollturbo.crusalisutils.clothconfig.ModConfig;
import io.github.oreotrollturbo.crusalisutils.crusalismaps.DynampUtils;
import io.github.oreotrollturbo.crusalisutils.crusalismaps.NODES_RELATION;
import me.shedaniel.autoconfig.AutoConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.entity.*;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.decoration.AbstractDecorationEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.mob.AmbientEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.passive.AllayEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.entity.projectile.TridentEntity;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.entity.vehicle.AbstractMinecartEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;

import java.awt.*;
import java.util.*;
import java.util.List;


public class ColorUtil {

    public static final ClientPlayerEntity player = MinecraftClient.getInstance().player;


    public static Color getEntityColor(Entity entity) {
        ModConfig config = AutoConfig.getConfigHolder(ModConfig.class).getConfig();

        //Player config
        if (entity instanceof PlayerEntity && config.isPlayerConfigEnabled) {
            if (entity instanceof ClientPlayerEntity) {
                return ColorUtil.decode(config.self.color, config.self.alpha);
            }

            else if (entity instanceof OtherClientPlayerEntity) {
                assert player != null;


                String username = entity.getName().getString();

                // Default friend logic
                if (config.friend.list.contains((username))) {
                    return ColorUtil.decode(config.friend.color, config.friend.alpha);
                }
                else if (config.enemy.list.contains((username))) {
                    return ColorUtil.decode(config.enemy.color, config.enemy.alpha);
                }


                //Custom Team logic
                if (config.autoHitboxColour && !CrusalisUtils.hitboxColoursDisabled){

                    return ColorUtil.decode(getPlayerPrefixColorHex((OtherClientPlayerEntity) entity),config.friend.alpha);

                } else {
                    if (player.isTeammate(entity)){
                        return ColorUtil.decode(config.friend.color, config.friend.alpha);
                    }
                    else if (entity.getScoreboardTeam() != null){
                        String teamName = entity.getScoreboardTeam().getName();

                        if (config.manualHitboxColour.friendteam.list.contains(teamName)){ //these check for the players team
                            return ColorUtil.decode(config.friend.color, config.friend.alpha);
                        }
                        else if (config.manualHitboxColour.enemyteam.list.contains(teamName)){
                            return ColorUtil.decode(config.enemy.color, config.enemy.alpha);
                        }
                    }
                }


                return ColorUtil.decode(config.neutral.color, config.neutral.alpha);

            }
        }

        // Entity config
        else if (entity instanceof EnderDragonEntity && config.enderDragon.isEnabled && config.enderDragon.boxHitbox) {
            return ColorUtil.decode(config.enderDragon.color, config.enderDragon.alpha);
        } else if (entity instanceof HostileEntity && config.hostile.isEnabled) {
            return ColorUtil.decode(config.hostile.color, config.hostile.alpha);
        } else if ((entity instanceof PassiveEntity || entity instanceof AllayEntity || entity instanceof AmbientEntity) && config.passive.isEnabled) {
            return ColorUtil.decode(config.passive.color, config.passive.alpha);
        } else if ((entity instanceof ProjectileEntity) && config.projectile.isEnabled) {
            if (entity instanceof PersistentProjectileEntity persistentProjectile
                    && !config.projectile.renderStuck
                    && persistentProjectile.pickupType == PersistentProjectileEntity.PickupPermission.DISALLOWED) {
                return ColorUtil.transparent();
            } else if (entity instanceof EnderPearlEntity) {
                return ColorUtil.decode(config.misc.enderPearlEntity.color, config.misc.enderPearlEntity.alpha);
            } else if (entity instanceof TridentEntity) {
                return ColorUtil.decode(config.misc.tridentEntity.color, config.misc.tridentEntity.alpha);
            }
            return ColorUtil.decode(config.projectile.color, config.projectile.alpha);
        } else if ((entity instanceof AbstractDecorationEntity || entity instanceof ArmorStandEntity) && config.decoration.isEnabled) {
            return ColorUtil.decode(config.decoration.color, config.decoration.alpha);
        } else if ((entity instanceof AbstractMinecartEntity || entity instanceof BoatEntity) && config.vehicle.isEnabled) {
            return ColorUtil.decode(config.vehicle.color, config.vehicle.alpha);
        } else if (isMiscEntity(entity) && config.misc.isEnabled) {
            if (entity instanceof AreaEffectCloudEntity) {
                return ColorUtil.decode(config.misc.areaEffectCloud.color, config.misc.areaEffectCloud.alpha);
            } else if (entity instanceof ExperienceOrbEntity) {
                return ColorUtil.decode(config.misc.experienceOrb.color, config.misc.experienceOrb.alpha);
            } else if (entity instanceof EyeOfEnderEntity) {
                return ColorUtil.decode(config.misc.eyeOfEnder.color, config.misc.eyeOfEnder.alpha);
            } else if (entity instanceof FallingBlockEntity) {
                return ColorUtil.decode(config.misc.fallingBlock.color, config.misc.fallingBlock.alpha);
            } else if (entity instanceof ItemEntity) {
                return ColorUtil.decode(config.misc.item.color, config.misc.item.alpha);
            } else if (entity instanceof TntEntity) {
                return ColorUtil.decode(config.misc.tnt.color, config.misc.tnt.alpha);
            } else if (entity instanceof EndCrystalEntity) {
                return ColorUtil.decode(config.misc.endCrystalEntity.color, config.misc.endCrystalEntity.alpha);
            }
        }

        return ColorUtil.decode(config.color, config.alpha);
    }

    public static Color getDragonPartColor() {
        ModConfig config = AutoConfig.getConfigHolder(ModConfig.class).getConfig();
        if (!config.enderDragon.isEnabled) {
            return ColorUtil.decode(config.color, config.alpha);
        } else if (!config.enderDragon.realHitbox) {
            return ColorUtil.decode(config.enderDragon.partColor, 0);
        }
        return ColorUtil.decode(config.enderDragon.partColor, config.enderDragon.partAlpha);
    }

    private static Color decode(int hex, int transparency) {
        int alpha = ((100 - (transparency * 10)) * 25) / 10;

        if (alpha == 0) {
            alpha = 1;
        }

        Color rgb = Color.decode(String.valueOf(hex));
        return new Color(rgb.getRed(), rgb.getGreen(), rgb.getBlue(), alpha);
    }

    private static Color transparent() {
        return new Color(0, 0, 0, 0);
    }

    private static boolean isMiscEntity(Entity entity) {
        return entity instanceof AreaEffectCloudEntity || entity instanceof ExperienceOrbEntity || entity instanceof EyeOfEnderEntity || entity instanceof FallingBlockEntity || entity instanceof ItemEntity || entity instanceof TntEntity || entity instanceof EndCrystalEntity;
    }



    public static int getPlayerPrefixColorHex(PlayerEntity player) {

        Text displayName = player.getDisplayName();
        String realName = player.getGameProfile().getName();
        ModConfig config = AutoConfig.getConfigHolder(ModConfig.class).getConfig();

        if (config.autoNameHitboxColour.equals(ConfEnums.HitboxDetectionType.MAP_DATA)){
            return checkPlayerFromMapData(realName);
        }

        assert displayName != null;
        if (config.autoNameHitboxColour.equals(ConfEnums.HitboxDetectionType.PREFIX) ||
                config.autoNameHitboxColour.equals(ConfEnums.HitboxDetectionType.PREFIX_AND_NAME))
        {
            // Search through each sibling to find the prefix color
            for (Text sibling : displayName.getSiblings()) {

                Integer colour = mcColorCodesToHex(sibling);

                if (colour != null){
                    return colour;
                }
            }
        }

        Integer colour = mcColorCodesToHex(displayName);



        if (colour != null){
            return colour;
        } else if (config.autoNameHitboxColour.equals(ConfEnums.HitboxDetectionType.ALL_OF_THEM)){
            return checkPlayerFromMapData(realName);
        }

        // Default to white if no color is found
        return 0xFFFFFF;
    }


    private static int checkPlayerFromMapData(String targetName){

        NODES_RELATION relation = DynampUtils.getPlayerToClientRelation(targetName);

        return getHexFromRelation(relation,0xFFFFFF);
    }

    public static int getHexFromRelation(NODES_RELATION relation, int defaultTo){

        ModConfig currentConfig = AutoConfig.getConfigHolder(ModConfig.class).getConfig();

        int colour = defaultTo;

        switch (relation){
            case NEUTRAL -> {
                colour = currentConfig.teamColourPicker.neutral;
            }

            case TOWN -> {
                colour = currentConfig.teamColourPicker.town;
            }

            case NATION -> {
                colour = currentConfig.teamColourPicker.nation;
            }

            case ALLIED -> {
                colour = currentConfig.teamColourPicker.ally;
            }

            case ENEMIES -> {
                colour = currentConfig.teamColourPicker.enemy;
            }
        }

        return colour;
    }



    private static final Map<Character, Integer> DEFAULT_COLOR_CODES = new HashMap<>();

    static {
        DEFAULT_COLOR_CODES.put('0', 0x000000); // Black
        DEFAULT_COLOR_CODES.put('1', 0x0000AA); // Dark Blue
        DEFAULT_COLOR_CODES.put('4', 0xAA0000); // Dark Red
        DEFAULT_COLOR_CODES.put('5', 0xAA00AA); // Dark Purple
        DEFAULT_COLOR_CODES.put('7', 0xAAAAAA); // Gray
        DEFAULT_COLOR_CODES.put('8', 0x555555); // Dark Gray
        DEFAULT_COLOR_CODES.put('9', 0x5555FF); // Blue
        DEFAULT_COLOR_CODES.put('b', 0x55FFFF); // Aqua
        DEFAULT_COLOR_CODES.put('d', 0xFF55FF); // Light Purple
        DEFAULT_COLOR_CODES.put('e', 0xFFFF55); // Yellow
        DEFAULT_COLOR_CODES.put('f', 0xFFFFFF); // White
    }

    public static Integer mcColorCodesToHex(Text text) {
        int color = -1;
        boolean colorCode = false;

        Style style = text.getStyle();
        if (style != null) {
            TextColor textColor = style.getColor();
            if (textColor != null) {
                String hexCode = textColor.getHexCode();
                if (hexCode != null) {
                    int hexColour = Integer.decode(hexCode);
                    if (hexColour != 0xFFFFFF) { // Ignore white (default)
                        return hexColour;
                    }
                }
            }
        }

        String textAsString = text.getString();

        List<String> splitByColorCode = splitByColorCode(textAsString);

        for (String s : splitByColorCode) {

            for (char c : s.toCharArray()) {
                if (colorCode) {
                    ModConfig currentConfig = AutoConfig.getConfigHolder(ModConfig.class).getConfig();
                    Integer dynamicColor = null;
                    switch (c) {
                        case '2':
                            dynamicColor = currentConfig.teamColourPicker.nation;
                            break;
                        case '3':
                            dynamicColor = currentConfig.teamColourPicker.ally;
                            break;
                        case '6':
                            dynamicColor = currentConfig.teamColourPicker.neutral;
                            break;
                        case 'a':
                            dynamicColor = currentConfig.teamColourPicker.town;
                            break;
                        case 'c':
                            dynamicColor = currentConfig.teamColourPicker.enemy;
                            break;
                        default:
                            dynamicColor = DEFAULT_COLOR_CODES.get(c);
                    }
                    if (dynamicColor != null) {
                        color = dynamicColor;
                        break;
                    }
                    colorCode = false;
                } else if (c == '§') {
                    colorCode = true;
                }
            }

        }

        return color == -1 ? null : color;
    }


    public static List<String> splitByColorCode(String text) {
        String realName = player.getGameProfile().getName(); // Get the player's real name
        List<String> result = new ArrayList<>();
        StringBuilder currentSection = new StringBuilder();
        String lastColorCode = null; // Keeps track of the last color code

        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            // Check for a color code indicator (§)
            if (c == '§' && i + 1 < text.length()) {
                // Append the current section to the result if it exists
                if (currentSection.length() > 0 && lastColorCode != null) {
                    result.add(lastColorCode + currentSection.toString());
                }
                // Update the last color code
                lastColorCode = "§" + text.charAt(i + 1);
                currentSection = new StringBuilder(); // Reset current section
                i++; // Skip the color code character
            } else {
                // Add the character to the current section
                currentSection.append(c);
            }
        }
        // Add the last section if it exists
        if (currentSection.length() > 0 && lastColorCode != null) {
            result.add(lastColorCode + currentSection.toString());
        }

        // Separate the result into two lists: one containing the player's name and one without
        List<String> reversedResult = new ArrayList<>();
        String playerSection = null;

        Collections.reverse(result); // Reverse the full list first
        for (String section : result) {
            if (section.contains(realName)) {
                playerSection = section; // Separate the player's section
            } else {
                reversedResult.add(section); // Add other sections normally
            }
        }

        // Add the player's section last if it exists
        if (playerSection != null) {
            reversedResult.add(playerSection);
        }

        return reversedResult;
    }

}