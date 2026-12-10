package graph;

import java.util.ArrayList;
import java.util.List;

public class PathResult {
    private final List<String> path;
    private final int totalCost;

    public PathResult(List<String> path, int totalCost) {
        if (path == null)
            throw new NullPointerException();
        this.path = new ArrayList<>(path);
        this.totalCost = totalCost;
    }

    public List<String> getPath() {
        return new ArrayList<>(path);
    }

    public int getTotalCost() {
        if (totalCost < 0)
            throw new IllegalArgumentException();
        return totalCost;
    }

    public boolean isReachable() {
        return !path.isEmpty();
    }
}