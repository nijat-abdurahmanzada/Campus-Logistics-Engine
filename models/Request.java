package models;

public abstract class Request {
    private int requestId;
    private CampusPackage campusPackage;
    private RequestStatus status;
    private long arrivalOrder;
    private String destination;

    public Request(int requestId, CampusPackage campusPackage, long arrivalOrder) {
        if (campusPackage == null)
            throw new IllegalArgumentException("Package cannot be null.");

        this.requestId = requestId;
        this.campusPackage = campusPackage;
        this.destination = campusPackage.getDestination();
        this.arrivalOrder = arrivalOrder;
        this.status = RequestStatus.PENDING;
    }

    public Request(int requestId, String destination, long arrivalOrder) {
        if (destination == null || destination.isBlank())
            throw new IllegalArgumentException("Destination cannot be empty.");

        this.requestId = requestId;
        this.campusPackage = null;
        this.destination = destination;
        this.arrivalOrder = arrivalOrder;
        this.status = RequestStatus.PENDING;
    }

    public String getDestination() {
        return destination;
    }

    public int getRequestId() {
        return this.requestId;
    }

    public CampusPackage getCampusPackage() {
        return this.campusPackage;
    }

    public RequestStatus getStatus() {
        return this.status;
    }

    public long getArrivalOrder() {
        return this.arrivalOrder;
    }

    public void setStatus(RequestStatus newStatus) {
        if (newStatus == null)
            throw new IllegalArgumentException("Status cannot be null.");

        boolean validTransition = (status == RequestStatus.PENDING &&
                (newStatus == RequestStatus.ASSIGNED ||
                        newStatus == RequestStatus.CANCELLED))
                ||
                (status == RequestStatus.ASSIGNED &&
                        newStatus == RequestStatus.COMPLETED);

        if (!validTransition)
            throw new IllegalStateException(
                    "Invalid status transition: " + status + " -> " + newStatus);

        this.status = newStatus;
    }

    public abstract RequestType getRequestType();

}