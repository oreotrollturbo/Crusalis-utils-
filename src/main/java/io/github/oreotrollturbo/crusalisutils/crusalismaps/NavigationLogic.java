package io.github.oreotrollturbo.crusalisutils.crusalismaps;

import io.github.oreotrollturbo.crusalisutils.CrusalisUtils;
import io.github.oreotrollturbo.crusalisutils.clothconfig.ModConfig;
import io.github.oreotrollturbo.crusalisutils.crusalismaps.data.ActiveRoute;
import io.github.oreotrollturbo.crusalisutils.crusalismaps.data.dynmap.PortData;
import io.github.oreotrollturbo.crusalisutils.crusalismaps.data.dynmap.TerritoryData;
import io.github.oreotrollturbo.crusalisutils.crusalismaps.data.dynmap.TownData;
import io.github.oreotrollturbo.crusalisutils.crusalismaps.data.graph.RouteResult;
import io.github.oreotrollturbo.crusalisutils.waypoints.waypointutils.WaypointUtils;
import me.shedaniel.autoconfig.AutoConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import xaero.common.minimap.waypoints.Waypoint;

import java.util.ArrayList;
import java.util.List;

import static io.github.oreotrollturbo.crusalisutils.crusalismaps.DynmapFetcher.*;

public class NavigationLogic {

    public static ActiveRoute activeRoute;

    public static int[] findTown(String townName) {

        ArrayList<TownData> towns = getTownData();

        if (towns.isEmpty()) {
            CrusalisUtils.LOGGER.warn("DynmapFetcher.getTownData() is empty");
            return null;
        }

        for (TownData town : towns) {
            if (town.getName().equalsIgnoreCase(townName)) {
                return new int[]{(int) town.getCoords()[0], (int) town.getCoords()[1]};
            }
        }
        return null; // Town not found
    }

    public static int[] findPort(String portName) {

        ArrayList<PortData> ports = getPortData();

        if (ports.isEmpty()) {
            CrusalisUtils.LOGGER.warn("DynmapFetcher.getPortData() is empty");
            return null;
        }

        for (PortData port : ports) {
            if (port.getName().equalsIgnoreCase(portName)) {
                return new int[]{(int) port.getX(), (int) port.getZ()};
            }
        }
        return null;
    }

    public static int[] findNode(String nodeIdString) {

        int nodeId;

        try {
            nodeId = Integer.parseInt(nodeIdString);
        } catch (NumberFormatException e) {
            return null;
        }

        ArrayList<TerritoryData> territories = (ArrayList<TerritoryData>) getTerritoryData().values();

        if (territories.isEmpty()) {
            CrusalisUtils.LOGGER.warn("DynmapFetcher.getTerritoryData() is empty");
            return null;
        }

        for (TerritoryData territory : territories) {
            if ( territory.id != nodeId ) continue;

            return new int[]{territory.coreCoords[0], territory.coreCoords[1]};
        }
        return null; // Town not found
    }

    public static boolean beginNavigation(String place) {

        int[] coords = findTown(place);

        String type = "town";

        if (coords == null) {
            coords = findPort(place);
            type = "port";
        }

        if (coords == null) {
            coords = findNode(place);
            type = "node";
        }

        boolean success = false;

        if (coords != null) {
            CrusalisUtils.LOGGER.info("Navigation started to {}: {}", type,place);
            calculateRoute(coords);
            success = true;
        }

        return success;
    }


    private static void calculateRoute(int[] destination) {

        if (activeRoute != null) {

            //Had not finished
            if (!activeRoute.getWaypoints().isEmpty()) {
                MinecraftClient.getInstance().player.sendMessage(Text.of("§l§bCleared previous route"),false);
            }

            activeRoute.deleteRoute();
        }

        CrusalisUtils.LOGGER.info("Calculating route...");
        MinecraftClient.getInstance().player.sendMessage(Text.of("§bCalculating route..."),false);

        ModConfig config = AutoConfig.getConfigHolder(ModConfig.class).getConfig();
        int DISTANCE_PER_PORT = config.blocksPerPort;

        Waypoint destinationWaypoint = WaypointUtils.createWaypoint(destination[0], 74, destination[1], "Destination", "[D]", 6);
        MinecraftClient.getInstance().player.sendMessage(Text.of("§bCreating destination waypoint..."),false);
        CrusalisUtils.LOGGER.info("Creating end location ping");

        int playerX = MinecraftClient.getInstance().player.getBlockX();
        int playerZ = MinecraftClient.getInstance().player.getBlockZ();

        double distance = NavigationUtils.calculateDistance(playerX, playerZ, destination[0], destination[1]);

        if (distance <= DISTANCE_PER_PORT) {
            MinecraftClient.getInstance().player.sendMessage(Text.of("§bWalk to your destination"),false);
            return;
        }

        List<PortData> eligiblePorts = filterEligiblePorts();

        CrusalisUtils.LOGGER.info("Eligible ports: {}", eligiblePorts.size());
        if (eligiblePorts.isEmpty()) {
            CrusalisUtils.LOGGER.warn("No eligible ports found, navigating directly.");
        } else {
            RouteResult bestPath = NavigationAlgorithm.findBestRoute(playerX, playerZ, eligiblePorts,
                    destination[0], destination[1]);
            handleRouteResult(bestPath,destinationWaypoint);
        }
    }


    private static void handleRouteResult(RouteResult bestRoute,Waypoint destinationWaypoint) {

        CrusalisUtils.LOGGER.info("Best Path: {}", bestRoute);
        MinecraftClient.getInstance().player.sendMessage(Text.of("§6Route calculated !"),false);
        MinecraftClient.getInstance().player.sendMessage(Text.of("§6" + bestRoute.toString()),false);

        activeRoute = new ActiveRoute(bestRoute.start,bestRoute.end,bestRoute.ports
                ,bestRoute.getCommands(),destinationWaypoint);

    }


    /**
     * Make sure the port is worth it and can be used by the player
     */
    private static List<PortData> filterEligiblePorts() {

        ArrayList<PortData> portData = DynmapFetcher.getPortData();

        List<PortData> eligiblePorts = new ArrayList<>();

        for (PortData portToCheck : portData) {
            if (portToCheck.canBeUsedByPlayer()) {
                eligiblePorts.add(portToCheck);
            }
        }

        return eligiblePorts;
    }


    /**
     * Checks weather the port is farther from the destination or the player than the player from the destination
     */
    private static boolean isFartherFromDestinationAndStart(int playerX, int playerZ, int[] destination ,double distance, PortData eligiblePort) {
        double distanceWithBuffer = distance + distance/4;
        return NavigationUtils.calculateDistance(playerX,playerZ,eligiblePort.getX(),eligiblePort.getZ()) > distanceWithBuffer
                && NavigationUtils.calculateDistance(destination[0],destination[1],eligiblePort.getX(),eligiblePort.getZ())
                > distanceWithBuffer;
    }
}
