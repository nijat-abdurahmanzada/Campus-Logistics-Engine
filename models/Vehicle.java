package models;

public class Vehicle {
    private int vehicleId;
    private String currentLocation;
    private boolean canHandleRoutine;
    private boolean canHandleEmergency;
    private String status;

    public Vehicle(int id, String currentLocation, boolean canHandleRoutine, boolean canHandleEmergency, String status) {
        this.vehicleId = id;
        this.currentLocation = currentLocation;
        this.canHandleRoutine = canHandleRoutine;
        this.canHandleEmergency = canHandleEmergency;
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

    public String getStatus() {
        return this.status;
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

    public void setStatus(String status) {
        this.status = status;
    }
}
