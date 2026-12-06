package models;

public class EmergencyRequest extends Request {
    private int urgency;

    public EmergencyRequest(int requestId, CampusPackage campusPackage, long arrivalOrder, int urgency) {
        super(requestId, campusPackage, arrivalOrder);

        if (urgency < 1 || urgency > 5) {
            throw new IllegalArgumentException("Urgency must be between 1-5.");
        }

        this.urgency = urgency;
    }

    public int getUrgency() {
        return urgency;
    }

    public void setUrgency(int urgency) {
        if (urgency < 1 || urgency > 5) {
            throw new IllegalArgumentException("Urgency must be between 1-5.");
        }

        this.urgency = urgency;
    }

    @Override
    public RequestType getRequestType() {
        return RequestType.EMERGENCY;
    }
}