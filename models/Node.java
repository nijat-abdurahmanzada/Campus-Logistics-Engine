package models;

public class Node {
    private final String vertex;
    private final int distance;

    public Node(String vertex, int distance) {
        this.vertex = vertex;
        this.distance = distance;
    }

    public String getVertex() {
        return vertex;
    }

    public int getDistance() {
        return distance;
    }
}