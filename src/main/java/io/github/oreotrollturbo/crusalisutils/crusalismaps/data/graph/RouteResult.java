package io.github.oreotrollturbo.crusalisutils.crusalismaps.data.graph;

import io.github.oreotrollturbo.crusalisutils.crusalismaps.data.dynmap.PortData;
import io.github.oreotrollturbo.crusalisutils.hitbox.util.Location;

import java.util.ArrayList;
import java.util.List;

public class RouteResult {
    public final Location start;
    public final List<PortData> ports;
    public final Location end;

    public RouteResult(Location start, List<PortData> ports, Location end) {
        this.start = start;
        this.ports = ports;
        this.end = end;
    }

    public List<String> getCommands() {
        List<String> commands = new ArrayList<>();

        Location currentLocation = start;
        for (int i = 0; i < ports.size(); i++) {
            PortData currentPort = ports.get(i);

            // Determine movement type
            if (i == 0) {
                commands.add("Walk to " + currentPort.getName());
            } else {
                PortData previousPort = ports.get(i - 1);
                if (sharesGroup(previousPort, currentPort)) {
                    commands.add("Warp from port " + previousPort.getName() + " to port " + currentPort.getName());
                } else {
                    commands.add("Walk to port " + currentPort.getName());
                }
            }

            currentLocation = new Location(currentPort.getX(), currentPort.getZ());
        }

        // Final walk to destination
        commands.add("Walk to your destination at " + end);

        return commands;
    }

    public List<PortData> getWalkingPorts() {
        List<PortData> walkingPorts = new ArrayList<>();

        // If there are no ports, nothing to walk to.
        if (ports.isEmpty()) {
            return walkingPorts;
        }

        // The first port is always reached by walking.
        walkingPorts.add(ports.get(0));

        // For every later port, if it does not share a warp group with the previous one, add it.
        for (int i = 1; i < ports.size(); i++) {
            PortData previousPort = ports.get(i - 1);
            PortData currentPort = ports.get(i);
            if (!sharesGroup(previousPort, currentPort)) {
                walkingPorts.add(currentPort);
            }
        }

        return walkingPorts;
    }

    @Override
    public String toString() {
        return String.join(" -> ", getCommands());
    }

    private static boolean sharesGroup(PortData a, PortData b) {
        for (String groupA : a.getGroups()) {
            for (String groupB : b.getGroups()) {
                if (groupA.equals(groupB)) return true;
            }
        }
        return false;
    }
}


