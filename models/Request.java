package models;

public abstract class Request {
    private int requestId;
    private CampusPackage campusPackage;
    private RequestStatus status;
    private long arrivalOrder;

    public Request(int requestId, CampusPackage campusPackage, long arrivalOrder) {
        this.requestId = requestId;
        this.campusPackage = campusPackage;
        this.arrivalOrder = arrivalOrder;
        this.status = RequestStatus.PENDING;
    }

    public int getRequestId() {
        return this.requestId;
    }

    public CampusPackage getCampusPackage() {
        return this.campusPackage;
    }

    public String getDestination() {
        return this.campusPackage.getDestination();
    }

    public RequestStatus getStatus() {
        return this.status;
    }

    public long getArrivalOrder() {
        return this.arrivalOrder;
    }

    public void setStatus(RequestStatus status) {
        this.status = status;
    }

    public abstract RequestType getRequestType();

}