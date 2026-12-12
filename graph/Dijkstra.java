package graph;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import models.Edge;
import models.Node;

public class Dijkstra {
    public static PathResult findShortestPath(Graph graph, String start, String destination) {
        if (graph == null || start == null || start.isBlank() || destination == null || destination.isBlank())
            throw new IllegalArgumentException();

        if (!graph.containsVertex(start) || !graph.containsVertex(destination))
            throw new IllegalArgumentException();

        Map<String, Integer> distances = new HashMap<>();
        Map<String, String> parent = new HashMap<>();
        MinPriorityQueue queue = new MinPriorityQueue();

        for (String vertex : graph.getVertices()) {
            if (vertex.equals(start)) {
                distances.put(vertex, 0);
                queue.insert(new Node(vertex, 0));
            } else
                distances.put(vertex, Integer.MAX_VALUE);
        }

        while (!queue.isEmpty()) {
            Node curr = queue.extractMin();

            if (curr.getDistance() != distances.get(curr.getVertex()))
                continue;

            for (Edge neigh : graph.getNeighbors(curr.getVertex())) {

                if (neigh.isClosed())
                    continue;

                int newDistance = distances.get(curr.getVertex()) + neigh.getWeight();

                if (newDistance < distances.get(neigh.getDestination())) {
                    distances.put(neigh.getDestination(), newDistance);
                    parent.put(neigh.getDestination(), curr.getVertex());
                    queue.insert(new Node(neigh.getDestination(), newDistance));
                }
            }
        }

        if (distances.get(destination) == Integer.MAX_VALUE)
            return new PathResult(List.of(), 0);
        String p = destination;
        List<String> path = new ArrayList<>();

        while (p != null) {
            path.add(p);
            p = parent.get(p);
        }

        path = path.reversed();

        return new PathResult(path, distances.get(destination));
    }
}