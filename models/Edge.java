package models;

public class Edge {
    private final String destination;
    private int weight;
    private boolean closed = false;

    public Edge(String destination, int weight) {
        if (destination == null || destination.isBlank() || weight < 0) {
            throw new IllegalArgumentException("Invalid edge parameters");
        }
        this.destination = destination;
        this.weight = weight;
    }

    public String getDestination() {
        return destination;
    }

    public int getWeight() {
        return weight;
    }

    public boolean isClosed() {
        return closed;
    }

    public void setClosed(boolean closed) {
        this.closed = closed;
    }

    public void setWeight(int weight) {
        if (weight < 0) {
            throw new IllegalArgumentException("Weight cannot be negative.");
        }

        this.weight = weight;
    }
}