package models;

public class CampusPackage {
    private int packageId;
    private String destination;
    private String description;

    public CampusPackage(int id, String destination, String description) {
        this.packageId = id;
        this.destination = destination;
        this.description = description;
    }

    public int getPackageId() {
        return this.packageId;
    }

    public String getDestination() {
        return this.destination;
    }

    public String getDescription() {
        return this.description;
    }

    public void setPackageId(int id) {
        this.packageId = id;
    }

    public void setDestination(String destination) {
        this.destination = destination;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
