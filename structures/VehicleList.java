package structures;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import models.Vehicle;

public class VehicleList {
    private final List<Vehicle> vehicles = new ArrayList<>();

    public boolean add(Vehicle vehicle) {
        if (vehicle == null) {
            return false;
        }

        if (findById(vehicle.getVehicleId()) != null) {
            return false;
        }

        vehicles.add(vehicle);
        return true;
    }

    public Vehicle findById(int id) {
        Iterator<Vehicle> it = vehicles.iterator();
        Vehicle vehicle;

        while (it.hasNext()) {
            vehicle = it.next();
            if (vehicle.getVehicleId() == id) {
                return vehicle;
            }
        }
        return null;
    }

    public boolean remove(int id) {
        Iterator<Vehicle> it = vehicles.iterator();
        Vehicle vehicle;

        while (it.hasNext()) {
            vehicle = it.next();
            if (vehicle.getVehicleId() == id) {
                it.remove();
                return true;
            }
        }
        return false;
    }

    public boolean isEmpty() {
        return vehicles.isEmpty();
    }

    public void displayAll() {
        Iterator<Vehicle> it = vehicles.iterator();
        Vehicle vehicle;

        while (it.hasNext()) {
            vehicle = it.next();

            System.out.println(vehicle.toString());
        }
    }

    public List<Vehicle> getAllVehicles() {
        return new ArrayList<>(vehicles);
    }

    public boolean contains(int id) {
        for (Vehicle vehicle : vehicles) {
            if (vehicle.getVehicleId() == id) {
                return true;
            }
        }
        return false;
    }

    public boolean updateStatus(int id, boolean available) {
        Vehicle vehicle = findById(id);

        if (vehicle == null) {
            return false;
        }

        vehicle.setAvailable(available);
        return true;
    }
}