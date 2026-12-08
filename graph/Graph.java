package graph;

import java.util.*;

public class Graph {
    private final Map<String, List<Edge>> adjacencyList;

    public Graph() {
        this.adjacencyList = new HashMap<>();
    }

    public void addVertex(String vertex) {
        if (vertex == null || vertex.isBlank())
            return;

        if (adjacencyList.containsKey(vertex))
            return;

        adjacencyList.put(vertex, new ArrayList<>());
    }

    public void addEdge(String from, String to, int weight) {
        if (from == null || to == null || weight < 0)
            return;

        if (from.equals(to))
            return;

        if (!containsVertex(from) || !containsVertex(to))
            return;

        List<Edge> f = adjacencyList.get(from);
        List<Edge> t = adjacencyList.get(to);

        for (Edge edge : f) {
            if (edge.getDestination().equals(to))
                return;
        }

        f.add(new Edge(to, weight));
        t.add(new Edge(from, weight));
    }

    public boolean containsVertex(String vertex) {
        return adjacencyList.containsKey(vertex);
    }

    public List<Edge> getNeighbors(String vertex) {
        if (vertex == null || !adjacencyList.containsKey(vertex))
            return List.of();

        return new ArrayList<>(adjacencyList.get(vertex));
    }

    public Set<String> getVertices() {
        return new HashSet<>(adjacencyList.keySet());
    }
}