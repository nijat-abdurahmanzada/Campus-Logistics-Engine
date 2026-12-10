package graph;

import java.util.*;
import models.Edge;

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
        if (from == null || from.isBlank() || to == null || to.isBlank())
            throw new IllegalArgumentException("Invalid vertex name.");

        if (weight < 0)
            throw new IllegalArgumentException("Weight cannot be negative.");

        if (from.equals(to))
            throw new IllegalArgumentException("Self-loops are not allowed.");

        if (!containsVertex(from) || !containsVertex(to))
            throw new IllegalArgumentException("Vertex does not exist.");

        List<Edge> fromNeighbors = adjacencyList.get(from);
        List<Edge> toNeighbors = adjacencyList.get(to);

        Edge forward = null;
        Edge backward = null;

        for (Edge edge : fromNeighbors) {
            if (edge.getDestination().equals(to)) {
                forward = edge;
                break;
            }
        }

        for (Edge edge : toNeighbors) {
            if (edge.getDestination().equals(from)) {
                backward = edge;
                break;
            }
        }

        if (forward != null && backward != null) {
            forward.setWeight(weight);
            backward.setWeight(weight);
        } else if (forward != null) {
            forward.setWeight(weight);
            toNeighbors.add(new Edge(from, weight));
        } else if (backward != null) {
            backward.setWeight(weight);
            fromNeighbors.add(new Edge(to, weight));
        } else {
            fromNeighbors.add(new Edge(to, weight));
            toNeighbors.add(new Edge(from, weight));
        }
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