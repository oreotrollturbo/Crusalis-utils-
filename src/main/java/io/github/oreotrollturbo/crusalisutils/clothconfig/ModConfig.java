package io.github.oreotrollturbo.crusalisutils.clothconfig;

import io.github.oreotrollturbo.crusalisutils.CrusalisUtils;
import io.github.oreotrollturbo.crusalisutils.hitbox.util.ConfEnums;
import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;
import me.shedaniel.autoconfig.annotation.ConfigEntry;

import java.util.ArrayList;
import java.util.List;

@Config(name = CrusalisUtils.MOD_ID)
public class ModConfig implements ConfigData {
    @ConfigEntry.Category(value = "general")
    public boolean isModEnabled = true;

    @ConfigEntry.Category(value = "general")
    public boolean showUpdateScreen = true;

    @ConfigEntry.Category(value = "general")
    public boolean hideJoinLeaveMessages = false;

    @ConfigEntry.Category(value = "general")
    @ConfigEntry.Gui.PrefixText
    @ConfigEntry.ColorPicker()
    public int color = 0xFFFFFF;

    @ConfigEntry.Category(value = "general")
    @ConfigEntry.Gui.Tooltip
    @ConfigEntry.BoundedDiscrete(max = 10, min = 0)
    public int alpha = 10;

    @ConfigEntry.Category(value = "general")
    @ConfigEntry.Gui.Tooltip
    @ConfigEntry.Gui.PrefixText
    @ConfigEntry.Gui.EnumHandler(option = ConfigEntry.Gui.EnumHandler.EnumDisplayOption.BUTTON)
    public ConfEnums.PlayerListTypes middleClick = ConfEnums.PlayerListTypes.FRIEND; //Instead of looping middle click just adds friends

    @ConfigEntry.Gui.PrefixText
    @ConfigEntry.Category(value = "players")
    public boolean isPlayerConfigEnabled = true;

    @ConfigEntry.Category(value = "players")
    @ConfigEntry.Gui.CollapsibleObject
    public PlayerListConfig friend = new PlayerListConfig(0x20FF00);

    @ConfigEntry.Category(value = "players")
    @ConfigEntry.Gui.CollapsibleObject
    public PlayerListConfig enemy = new PlayerListConfig(0xD40000);

    @ConfigEntry.Category(value = "players")
    @ConfigEntry.Gui.CollapsibleObject
    public PlayerSingleConfig neutral = new PlayerSingleConfig();

    @ConfigEntry.Category(value = "players")
    @ConfigEntry.Gui.CollapsibleObject
    public PlayerSingleConfig self = new PlayerSingleConfig();

    @ConfigEntry.Category(value = "entity")
    @ConfigEntry.Gui.CollapsibleObject
    public Entity passive = new Entity();

    @ConfigEntry.Category(value = "entity")
    @ConfigEntry.Gui.CollapsibleObject
    public Entity hostile = new Entity();

    @ConfigEntry.Category(value = "entity")
    @ConfigEntry.Gui.CollapsibleObject
    public Entity decoration = new Entity();

    @ConfigEntry.Category(value = "entity")
    @ConfigEntry.Gui.CollapsibleObject
    public ProjectileEntity projectile = new ProjectileEntity();

    @ConfigEntry.Category(value = "entity")
    @ConfigEntry.Gui.CollapsibleObject
    public Entity vehicle = new Entity();

    @ConfigEntry.Category(value = "entity")
    @ConfigEntry.Gui.CollapsibleObject
    public EnderDragonEntity enderDragon = new EnderDragonEntity();

    @ConfigEntry.Category(value = "entity")
    @ConfigEntry.Gui.CollapsibleObject
    public MiscEntityDropdown misc = new MiscEntityDropdown();

    @ConfigEntry.Category(value = "waypointSharing")
    @ConfigEntry.Gui.CollapsibleObject
    public PlayerLocation locationSharing = new PlayerLocation();

    @ConfigEntry.Category(value = "waypointSharing")
    @ConfigEntry.Gui.CollapsibleObject
    public PingLocation pingSharing = new PingLocation();

    @ConfigEntry.Category(value = "waypointSharing")
    public boolean acceptCoordsFromAlly = false;
    @ConfigEntry.Category(value = "waypointSharing")
    public boolean acceptCoordsFromNation = true;
    @ConfigEntry.Category(value = "waypointSharing")
    public boolean acceptCoordsFromTown = true;
    @ConfigEntry.Category(value = "waypointSharing")
    public boolean acceptCoordsFromLocal = false;

    @ConfigEntry.Category(value = "waypointSharing")
    @ConfigEntry.Gui.Tooltip
    public String encryptionKey = "";

    @ConfigEntry.Category(value = "teamColor")
    public boolean autoHitboxColour = true;

    @ConfigEntry.Gui.EnumHandler(option = ConfigEntry.Gui.EnumHandler.EnumDisplayOption.BUTTON)
    @ConfigEntry.Category(value = "teamColor")
    public ConfEnums.HitboxDetectionType autoNameHitboxColour = ConfEnums.HitboxDetectionType.ALL_OF_THEM;

    @ConfigEntry.Category(value = "teamColor")
    @ConfigEntry.Gui.CollapsibleObject
    public TeamColourPicker teamColourPicker = new TeamColourPicker();

    @ConfigEntry.Category(value = "teamColor")
    @ConfigEntry.Gui.CollapsibleObject
    public ManualHitboxConfigList manualHitboxColour = new ManualHitboxConfigList();

    @ConfigEntry.Category(value = "teamColor")
    public boolean autoChunkBorders = true;

    @ConfigEntry.Category(value = "teamColor")
    public boolean autoTSpawn = true;

    @ConfigEntry.Category(value = "flagToWaypoint")
    @ConfigEntry.Gui.Tooltip
    public boolean isPingingEnabled = true;

    @ConfigEntry.Category(value = "flagToWaypoint")
    @ConfigEntry.Gui.CollapsibleObject //Automatic nation detection stuff
    public AutomaticNationDetection nationDetection = new AutomaticNationDetection();

    @ConfigEntry.Category(value = "flagToWaypoint")
    public int yOffset = 50;

    @ConfigEntry.Category(value = "flagToWaypoint")
    public int removeCooldown = 240;

    @ConfigEntry.Category(value = "flagToWaypoint")
    public List<String> flagToWayPointTownList = new ArrayList<>();

    @ConfigEntry.Category(value = "flagToWaypoint")
    @ConfigEntry.Gui.CollapsibleObject //Special towns section for sounds and notifications
    public FlagToWaypointAdvanced flagToWaypointAdvanced = new FlagToWaypointAdvanced();


    @ConfigEntry.Category(value = "Crusalis maps")
    @ConfigEntry.Gui.EnumHandler(option = ConfigEntry.Gui.EnumHandler.EnumDisplayOption.BUTTON)
    public ConfEnums.ScoreBoardRotation rotateMinimapStyle = ConfEnums.ScoreBoardRotation.OFF;

    @ConfigEntry.Category(value = "Crusalis maps")
    @ConfigEntry.Gui.CollapsibleObject
    public AdvancedScoreBoardRotation advancedScoreBoardRotation = new AdvancedScoreBoardRotation();


    @ConfigEntry.Category(value = "Crusalis maps")
    public String mapLink = "https://map.crusalis.net";

    @ConfigEntry.Category(value = "Crusalis maps")
    public boolean mapsMessageHotbar = true;

    @ConfigEntry.Category(value = "Crusalis maps")
    public int waypointDeletionRadius = 30;

    @ConfigEntry.Category(value = "Crusalis maps")
    public int blocksPerPort = 30;

    @ConfigEntry.Category(value = "Crusalis maps")
    @ConfigEntry.Gui.CollapsibleObject
    public PlayerList ignoredPorts = new PlayerList();

    public static class MiscEntityDropdown {
        public boolean isEnabled = false;

        @ConfigEntry.Gui.CollapsibleObject
        public MiscEntity areaEffectCloud = new MiscEntity();

        @ConfigEntry.Gui.CollapsibleObject
        public MiscEntity experienceOrb = new MiscEntity();

        @ConfigEntry.Gui.CollapsibleObject
        public MiscEntity eyeOfEnder = new MiscEntity();

        @ConfigEntry.Gui.CollapsibleObject
        public MiscEntity fallingBlock = new MiscEntity();

        @ConfigEntry.Gui.CollapsibleObject
        public MiscEntity item = new MiscEntity();

        @ConfigEntry.Gui.CollapsibleObject
        public MiscEntity tnt = new MiscEntity();

        @ConfigEntry.Gui.CollapsibleObject
        public MiscEntity endCrystalEntity = new MiscEntity();

        @ConfigEntry.Gui.CollapsibleObject
        public MiscEntity enderPearlEntity = new MiscEntity();

        @ConfigEntry.Gui.CollapsibleObject
        public MiscEntity tridentEntity = new MiscEntity();


    }

    public static class ProjectileEntity {

        public boolean isEnabled = false;

        @ConfigEntry.ColorPicker()
        public int color = 0xFFFFFF;

        @ConfigEntry.BoundedDiscrete(max = 10, min = 0)
        public int alpha = 10;

        public boolean renderStuck = false;
    }

    public static class Entity {
        public boolean isEnabled = false;

        @ConfigEntry.ColorPicker()
        public int color = 0xFFFFFF;

        @ConfigEntry.BoundedDiscrete(max = 10, min = 0)
        public int alpha = 10;
    }

    public static class MiscEntity {
        @ConfigEntry.ColorPicker()
        public int color = 0xFFFFFF;

        @ConfigEntry.BoundedDiscrete(max = 10, min = 0)
        public int alpha = 10;
    }

    public static class EnderDragonEntity {
        public boolean isEnabled = true;
        public boolean realHitbox = true;
        public boolean boxHitbox = false;

        @ConfigEntry.Gui.PrefixText
        @ConfigEntry.ColorPicker()
        public int color = 0xFFFFFF;

        @ConfigEntry.BoundedDiscrete(max = 10, min = 0)
        public int alpha = 10;

        @ConfigEntry.Gui.PrefixText
        @ConfigEntry.ColorPicker()
        public int partColor = 0xFFFFFF;

        @ConfigEntry.BoundedDiscrete(max = 10, min = 0)
        public int partAlpha = 10;
    }

    public static class PlayerSingleConfig {
        @ConfigEntry.ColorPicker()
        public int color = 0xFFFFFF;

        @ConfigEntry.BoundedDiscrete(max = 10, min = 0)
        public int alpha = 10;
    }

    public static class PlayerLocation{
        public boolean acceptCoordsFromFriends = true; //Add the setting to accept coordinates from teammates
        public int friendWaypointTimer = 70; //Add the setting to accept coordinates from teammates
        public boolean showPings = false;
    }

    public static class PingLocation{
        public boolean acceptPings = true;
        public int pingWaypointTimer = 6;
        public boolean deletePreviousPing = true;
        public boolean pingsInChat = false;
    }


    public static class PlayerListConfig {

        public PlayerListConfig(int color) {
            this.color = color; //The color picker doesn't work : (
        }
        public List<String> list = new ArrayList<>(); //Making the list

        @ConfigEntry.ColorPicker()
        public int color; //The integer of the color

        @ConfigEntry.BoundedDiscrete(max = 10, min = 0)
        public int alpha = 10; //The hitbbox alpha
    }

    public static class PlayerList {
        public List<String> list = new ArrayList<>(); //This is just for a list
    }

    public static class TeamColourPicker {

        @ConfigEntry.ColorPicker()
        public int town = 0x55FF55;

        @ConfigEntry.ColorPicker()
        public int nation = 0x00AA00;

        @ConfigEntry.ColorPicker()
        public int ally = 0x00AAAA;

        @ConfigEntry.ColorPicker()
        public int enemy = 0xFF5555;

        @ConfigEntry.ColorPicker()
        public int neutral = 0xFFAA00;
    }

    public static class ManualHitboxConfigList {
        @ConfigEntry.Gui.CollapsibleObject  //The sections with friendly teams
        public PlayerList friendteam = new PlayerList();

        @ConfigEntry.Category(value = "teamColor")
        @ConfigEntry.Gui.CollapsibleObject //The section with enemy teams
        public PlayerList enemyteam = new PlayerList();

        @ConfigEntry.Category(value = "teamColor")
        @ConfigEntry.Gui.CollapsibleObject //The prefix to team name list
        public PlayerList prefix = new PlayerList();
    }

    public static class AutomaticNationDetection {
        public String detectedNation = "";

        @ConfigEntry.Gui.RequiresRestart
        public boolean reDetectTowns = true;
    }

    public static class FlagToWaypointAdvanced { //This is for the special town stuff

        @ConfigEntry.Gui.EnumHandler(option = ConfigEntry.Gui.EnumHandler.EnumDisplayOption.BUTTON)
        @ConfigEntry.Gui.Tooltip
        public ConfEnums.FlagLimiter limitRange = ConfEnums.FlagLimiter.DISABLED;

        public int pingDistanceLimit = 600;

        public boolean playFlagSounds = false;

        @ConfigEntry.BoundedDiscrete(max = 5, min = 1)
        public int pitch = 1;

        @ConfigEntry.Gui.Tooltip
        public boolean showNotifications = false;
    }

    public static class AdvancedScoreBoardRotation { //This is for the special town stuff
        public int centerX = 75;

        public int centerY = 100;
    }
}