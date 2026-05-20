package io.github.oreotrollturbo.crusalisutils.crusalismaps;

import io.github.oreotrollturbo.crusalisutils.CrusalisUtils;
import io.github.oreotrollturbo.crusalisutils.clothconfig.ModConfig;
import io.github.oreotrollturbo.crusalisutils.crusalismaps.data.dynmap.PortData;
import io.github.oreotrollturbo.crusalisutils.crusalismaps.data.graph.Edge;
import io.github.oreotrollturbo.crusalisutils.crusalismaps.data.graph.RouteResult;
import io.github.oreotrollturbo.crusalisutils.crusalismaps.data.graph.WeightedGraph;
import io.github.oreotrollturbo.crusalisutils.hitbox.util.Location;
import me.shedaniel.autoconfig.AutoConfig;

import java.util.*;
import java.util.stream.Collectors;

public class NavigationAlgorithm {

    // Static cached graph and ports for reuse
    private static WeightedGraph cachedGraph = null;
    private static List<PortData> cachedPorts = null;

    public static RouteResult findBestRoute(double playerX, double playerZ, List<PortData> ports, double goalX, double goalZ) {
        WeightedGraph graph;

        // Check if cached graph can be reused
        if (cachedGraph != null && cachedPorts != null && cachedPorts.equals(ports)) {
            graph = cachedGraph;
            CrusalisUtils.LOGGER.info("Using cached graph.");
        } else {
            graph = new WeightedGraph();
            CrusalisUtils.LOGGER.info("Eligible ports: {}", ports);

            String playerNode = "Player";
            String goalNode = "Goal";

            // Add player & goal as nodes
            graph.addNode(playerNode);
            graph.addNode(goalNode);

            // Convert PortData into a map of port name -> port object
            Map<String, PortData> portMap = new HashMap<>();
            for (PortData port : ports) {
                portMap.put(port.getName(), port);
                graph.addNode(port.getName());
            }

            // Add Walking Paths (All nodes are connected)
            List<String> allNodes = new ArrayList<>(portMap.keySet());
            allNodes.add(playerNode);
            allNodes.add(goalNode);

            for (int i = 0; i < allNodes.size(); i++) {
                for (int j = i + 1; j < allNodes.size(); j++) {
                    String node1 = allNodes.get(i);
                    String node2 = allNodes.get(j);

                    double x1 = node1.equals(playerNode) ? playerX : (node1.equals(goalNode) ? goalX : portMap.get(node1).getX());
                    double z1 = node1.equals(playerNode) ? playerZ : (node1.equals(goalNode) ? goalZ : portMap.get(node1).getZ());

                    double x2 = node2.equals(playerNode) ? playerX : (node2.equals(goalNode) ? goalX : portMap.get(node2).getX());
                    double z2 = node2.equals(playerNode) ? playerZ : (node2.equals(goalNode) ? goalZ : portMap.get(node2).getZ());

                    int distance = (int) Math.sqrt(Math.pow(x2 - x1, 2) + Math.pow(z2 - z1, 2));
                    graph.addEdge(node1, node2, distance);
                }
            }

            ModConfig config = AutoConfig.getConfigHolder(ModConfig.class).getConfig();

            // Add Teleportation Paths (200 block weight for the warp delay)
            for (PortData portA : ports) {
                for (PortData portB : ports) {
                    if (!portA.equals(portB) && sharesGroup(portA, portB)) {
                        graph.addEdge(portA.getName(), portB.getName(), config.blocksPerPort);
                    }
                }
            }

            // Cache the graph and the list of ports
            cachedGraph = graph;
            cachedPorts = new ArrayList<>(ports);
            CrusalisUtils.LOGGER.info("Graph has been cached for later use.");
        }

        // Run Dijkstra's Algorithm to get the shortest path
        String playerNode = "Player";
        String goalNode = "Goal";
        List<String> path = dijkstra(graph, playerNode, goalNode);

        CrusalisUtils.LOGGER.info("Path: {}", path);
        Map<String, PortData> portMap = ports.stream()
                .collect(Collectors.toMap(PortData::getName, port -> port));

        List<PortData> portsUsed = path.stream()
                .filter(portMap::containsKey)
                .map(portMap::get)
                .collect(Collectors.toList());

        return new RouteResult(new Location(playerX, playerZ), portsUsed, new Location(goalX, goalZ));
    }

    private static boolean sharesGroup(PortData a, PortData b) {
        for (String groupA : a.getGroups()) {
            for (String groupB : b.getGroups()) {
                if (groupA.equals(groupB)) return true;
            }
        }
        return false;
    }

    /**
     * Using dijkstra's algorithm to find the best possible path
     */
    public static List<String> dijkstra(WeightedGraph graph, String start, String end) {
        PriorityQueue<Node> pq = new PriorityQueue<>(Comparator.comparingInt(n -> n.cost));
        Map<String, Integer> distances = new HashMap<>();
        Map<String, String> previous = new HashMap<>();
        Set<String> visited = new HashSet<>();

        // Initialize distances
        for (String node : graph.getNodes().keySet()) {
            distances.put(node, Integer.MAX_VALUE);
        }
        distances.put(start, 0);
        pq.add(new Node(start, 0));

        while (!pq.isEmpty()) {
            Node current = pq.poll();
            if (visited.contains(current.name)) continue;
            visited.add(current.name);

            if (current.name.equals(end)) break;

            for (Edge edge : graph.getNodes().get(current.name)) {
                if (visited.contains(edge.target)) continue;

                int newDistance = distances.get(current.name) + edge.weight;
                if (newDistance < distances.get(edge.target)) {
                    distances.put(edge.target, newDistance);
                    previous.put(edge.target, current.name);
                    pq.add(new Node(edge.target, newDistance));
                }
            }
        }

        // Reconstruct the shortest path
        List<String> path = new ArrayList<>();
        String step = end;
        while (step != null) {
            path.add(step);
            step = previous.get(step);
        }
        Collections.reverse(path);
        return path;
    }

    // Helper class for priority queue
    static class Node {
        String name;
        int cost;

        public Node(String name, int cost) {
            this.name = name;
            this.cost = cost;
        }
    }
}