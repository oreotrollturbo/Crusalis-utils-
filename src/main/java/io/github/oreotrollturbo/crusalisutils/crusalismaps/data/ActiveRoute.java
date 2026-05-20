package io.github.oreotrollturbo.crusalisutils.crusalismaps.data;

import io.github.oreotrollturbo.crusalisutils.CrusalisUtils;
import io.github.oreotrollturbo.crusalisutils.clothconfig.ModConfig;
import io.github.oreotrollturbo.crusalisutils.crusalismaps.NavigationLogic;
import io.github.oreotrollturbo.crusalisutils.crusalismaps.data.dynmap.PortData;
import io.github.oreotrollturbo.crusalisutils.hitbox.util.Location;
import io.github.oreotrollturbo.crusalisutils.waypoints.waypointutils.WaypointUtils;
import me.shedaniel.autoconfig.AutoConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import xaero.common.minimap.waypoints.Waypoint;

import java.util.ArrayList;
import java.util.List;

public class ActiveRoute {

    private final Location startCoordinates;
    private final Location endCoordinates;

    private final List<PortData> ports;
    private final List<Waypoint> waypoints = new ArrayList<>();

    private List<String> commands;

    private final Waypoint endWaypoint;

    private final ModConfig config;

    public ActiveRoute(Location startCoordinates, Location endCoordinates, List<PortData> ports,
                       List<String> commands, Waypoint endWaypoint) {
        this.startCoordinates = startCoordinates;
        this.endCoordinates = endCoordinates;
        this.ports = ports;
        // Ensure commands is not null.
        this.commands = (commands != null) ? commands : new ArrayList<>();
        this.endWaypoint = endWaypoint;

        this.config = AutoConfig.getConfigHolder(ModConfig.class).getConfig();

        // Check that the commands list has at least one element before accessing it.
        if (!this.commands.isEmpty()) {
            Text message = Text.of("§6" + this.commands.get(0));
            if (config.mapsMessageHotbar){
                MinecraftClient.getInstance().player.sendMessage(message, true);
            }
            MinecraftClient.getInstance().player.sendMessage(message, false);
            this.commands.remove(0);
        }

        createWaypoints();
    }

    private void createWaypoints() {
        boolean isFirst = true;
        for (PortData port : ports) {
            CrusalisUtils.LOGGER.info("Creating portWaypoint at  X: {}, Z: {}", port.getX(), port.getZ());
            int colour = isFirst ? 14 : 1;
            isFirst = false;
            Waypoint waypoint = WaypointUtils.createWaypoint(
                    (int) port.getX(),
                    74,
                    (int) port.getZ(),
                    "Port: " + port.getName(),
                    "(P)",
                    colour
            );
            waypoints.add(waypoint);
        }
        waypoints.add(endWaypoint);
    }

    public void checkForNextWaypoint(int playerX, int playerZ) {
        // Guard against an empty waypoints list.
        if (waypoints.isEmpty()) {
            return;
        }

        Waypoint currentWaypoint = getCurrentWaypoint();
        if (!isWithinRadius(currentWaypoint.getX(), currentWaypoint.getZ(), playerX, playerZ)) {
            return;
        }

        selectNextWaypoint();
    }

    private static boolean isWithinRadius(int centerX, int centerZ, int x, int z) {
        ModConfig config = AutoConfig.getConfigHolder(ModConfig.class).getConfig();
        int radius = config.waypointDeletionRadius;
        double dx = x - centerX;
        double dz = z - centerZ;
        return (dx * dx + dz * dz) <= (radius * radius);
    }

    public void selectNextWaypoint() {
        if (!waypoints.isEmpty()){
            // Remove and delete the current waypoint.
            Waypoint currentWaypoint = getCurrentWaypoint();
            waypoints.remove(currentWaypoint);
            WaypointUtils.deleteWaypoint(currentWaypoint);

            // If there is a next waypoint and it is not the endWaypoint, update its color.
            if (!waypoints.isEmpty() && !getCurrentWaypoint().equals(endWaypoint)){
                getCurrentWaypoint().setColor(14);
            }
        }

        // Send the next command or a destination reached message.
        if (commands.isEmpty()){
            Text message = Text.of("§6" + "You have reached your destination");
            if (config.mapsMessageHotbar){
                MinecraftClient.getInstance().player.sendMessage(message, true);
            }
            MinecraftClient.getInstance().player.sendMessage(message, false);
        } else {
            Text message = Text.of("§6" + commands.get(0));
            if (config.mapsMessageHotbar){
                MinecraftClient.getInstance().player.sendMessage(message, true);
            }
            MinecraftClient.getInstance().player.sendMessage(message, false);
            commands.remove(0);
        }
    }

    public void deleteRoute(){
        for (Waypoint waypoint : waypoints) {
            WaypointUtils.deleteWaypoint(waypoint);
        }
        waypoints.clear();
        NavigationLogic.activeRoute = null;
    }

    public Location getStartCoordinates() {
        return startCoordinates;
    }

    public Location getEndCoordinates() {
        return endCoordinates;
    }

    public List<PortData> getPorts() {
        return ports;
    }

    public List<Waypoint> getWaypoints() {
        return waypoints;
    }

    // Returns the current waypoint if available; otherwise, returns null.
    public Waypoint getCurrentWaypoint() {
        return waypoints.isEmpty() ? null : waypoints.get(0);
    }
}
