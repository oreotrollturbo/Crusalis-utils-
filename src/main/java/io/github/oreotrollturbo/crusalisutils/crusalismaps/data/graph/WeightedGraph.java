package io.github.oreotrollturbo.crusalisutils.crusalismaps.data.graph;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class WeightedGraph {
    private final Map<String, List<Edge>> nodes = new HashMap<>();

    public void addNode(String node) {
        nodes.putIfAbsent(node, new ArrayList<>());
    }

    public void addEdge(String node1, String node2, int weight) {
        nodes.get(node1).add(new Edge(node2, weight));
        nodes.get(node2).add(new Edge(node1, weight)); // Undirected graph
    }

    public Map<String, List<Edge>> getNodes() {
        return nodes;
    }
}

