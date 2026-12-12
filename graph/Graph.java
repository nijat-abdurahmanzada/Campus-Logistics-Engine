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

    public void closeRoad(String a, String b) {
        requireRoad(a, b);

        if (findEdge(a, b).isClosed())
            throw new IllegalArgumentException("Road " + a + "-" + b + " is already closed.");

        findEdge(a, b).setClosed(true);
        findEdge(b, a).setClosed(true);
    }

    public void reopenRoad(String a, String b) {
        requireRoad(a, b);

        if (!findEdge(a, b).isClosed())
            throw new IllegalArgumentException("Road " + a + "-" + b + " is not closed.");

        findEdge(a, b).setClosed(false);
        findEdge(b, a).setClosed(false);
    }

    public boolean isRoadClosed(String a, String b) {
        requireRoad(a, b);
        return findEdge(a, b).isClosed();
    }

    private Edge findEdge(String from, String to) {
        for (Edge edge : adjacencyList.get(from)) {
            if (edge.getDestination().equals(to))
                return edge;
        }
        return null;
    }

    private void requireRoad(String a, String b) {
        if (a == null || a.isBlank() || b == null || b.isBlank())
            throw new IllegalArgumentException("Invalid vertex name.");

        if (!containsVertex(a))
            throw new IllegalArgumentException("Unknown building " + a + ".");

        if (!containsVertex(b))
            throw new IllegalArgumentException("Unknown building " + b + ".");

        if (findEdge(a, b) == null || findEdge(b, a) == null)
            throw new IllegalArgumentException("No road between " + a + " and " + b + ".");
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