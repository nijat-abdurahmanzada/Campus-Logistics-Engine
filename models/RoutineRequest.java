package models;

public class RoutineRequest extends Request {
    public RoutineRequest(int requestId, CampusPackage campusPackage, long arrivalOrder) {
        super(requestId, campusPackage, arrivalOrder);
    }

    @Override
    public RequestType getRequestType() {
        return RequestType.ROUTINE;
    }
}