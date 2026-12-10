package models;

public class Vehicle {
    private int vehicleId;
    private String currentLocation;
    private boolean canHandleRoutine;
    private boolean canHandleEmergency;
    private boolean available;

    public Vehicle(int id, String currentLocation, boolean canHandleRoutine, boolean canHandleEmergency, boolean available) {
        this.vehicleId = id;
        this.currentLocation = currentLocation;
        this.canHandleRoutine = canHandleRoutine;
        this.canHandleEmergency = canHandleEmergency;
        this.available = available;
    }

    public int getVehicleId() {
        return this.vehicleId;
    }

    public String getCurrentLocation() {
        return this.currentLocation;
    }

    public boolean canHandleRoutine() {
        return this.canHandleRoutine;
    }

    public boolean canHandleEmergency() {
        return this.canHandleEmergency;
    }

    public boolean isAvailable() {
        return this.available;
    }

    public void setVehicleId(int id) {
        this.vehicleId = id;
    }

    public void setCurrentLocation(String currentLocation) {
        this.currentLocation = currentLocation;
    }

    public void setCanHandleRoutine(boolean canHandleRoutine) {
        this.canHandleRoutine = canHandleRoutine;
    }   

    public void setCanHandleEmergency(boolean canHandleEmergency) {
        this.canHandleEmergency = canHandleEmergency;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    @Override
    public String toString() {
        return "Vehicle{" + "vehicleId=" + vehicleId + ", currentLocation='" + currentLocation + '\'' + ", canHandleRoutine=" + canHandleRoutine + ", canHandleEmergency=" + canHandleEmergency + ", available=" + available + '}';
        }

}
