package structures;

import java.util.ArrayList;
import java.util.List;
import models.ServiceWindow;

public class WindowScheduler {
    private final List<ServiceWindow> windows = new ArrayList<>();

    public boolean add(ServiceWindow window) {
        if (window == null) {
            throw new IllegalArgumentException("Window cannot be null.");
        }
        if (find(window.getWindowId()) != null) {
            return false;
        }

        windows.add(window);
        return true;
    }

    public ServiceWindow find(int windowId) {
        for (ServiceWindow window : windows) {
            if (window.getWindowId() == windowId) {
                return window;
            }
        }
        return null;
    }

    public boolean remove(int windowId) {
        for (int i = 0; i < windows.size(); i++) {
            if (windows.get(i).getWindowId() == windowId) {
                windows.remove(i);
                return true;
            }
        }
        return false;
    }

    public int removeAllForVehicle(int vehicleId) {
        int removed = 0;
        for (int i = windows.size() - 1; i >= 0; i--) {
            if (windows.get(i).getVehicleId() == vehicleId) {
                windows.remove(i);
                removed++;
            }
        }
        return removed;
    }

    public int size() {
        return windows.size();
    }

    public List<ServiceWindow> getForVehicle(int vehicleId) {
        List<ServiceWindow> result = new ArrayList<>();
        for (ServiceWindow window : windows) {
            if (window.getVehicleId() == vehicleId) {
                result.add(window);
            }
        }
        return result;
    }


    public List<ServiceWindow> select(int vehicleId) {
        List<ServiceWindow> sorted = sortByFinishTime(getForVehicle(vehicleId));
        List<ServiceWindow> selected = new ArrayList<>();

        int lastEnd = Integer.MIN_VALUE;
        for (ServiceWindow window : sorted) {
            if (selected.isEmpty() || window.getStart() >= lastEnd) {
                selected.add(window);
                lastEnd = window.getEnd();
            }
        }

        return selected;
    }

    private List<ServiceWindow> sortByFinishTime(List<ServiceWindow> input) {
        List<ServiceWindow> sorted = new ArrayList<>(input);

        for (int i = 1; i < sorted.size(); i++) {
            ServiceWindow current = sorted.get(i);
            int j = i - 1;

            while (j >= 0 && comesAfter(sorted.get(j), current)) {
                sorted.set(j + 1, sorted.get(j));
                j--;
            }

            sorted.set(j + 1, current);
        }

        return sorted;
    }

    private boolean comesAfter(ServiceWindow a, ServiceWindow b) {
        if (a.getEnd() != b.getEnd()) {
            return a.getEnd() > b.getEnd();
        }
        return a.getWindowId() > b.getWindowId();
    }
}
