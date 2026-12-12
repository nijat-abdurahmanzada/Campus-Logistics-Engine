package models;

public class ServiceWindow {
    private final int windowId;
    private final int vehicleId;
    private final int start;
    private final int end;

    public ServiceWindow(int windowId, int vehicleId, int start, int end) {
        if (windowId <= 0) {
            throw new IllegalArgumentException("Window ID must be positive.");
        }
        if (vehicleId <= 0) {
            throw new IllegalArgumentException("Vehicle ID must be positive.");
        }
        if (start < 0) {
            throw new IllegalArgumentException("Window start cannot be negative.");
        }
        if (end <= start) {
            throw new IllegalArgumentException("Window end must be greater than its start.");
        }

        this.windowId = windowId;
        this.vehicleId = vehicleId;
        this.start = start;
        this.end = end;
    }

    public int getWindowId() {
        return windowId;
    }

    public int getVehicleId() {
        return vehicleId;
    }

    public int getStart() {
        return start;
    }

    public int getEnd() {
        return end;
    }

    public boolean overlaps(ServiceWindow other) {
        return start < other.end && other.start < end;
    }

    @Override
    public String toString() {
        return "W" + windowId + " [" + start + "-" + end + "]";
    }
}
