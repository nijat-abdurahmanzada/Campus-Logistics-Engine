package dispatcher;

import models.Vehicle;
import graph.PathResult;
import models.Request;

public class Assignment{
    private final Vehicle vehicle;
    private final PathResult path;
    private final Request request;
    public Assignment(Request request, Vehicle vehicle, PathResult path){
        this.request=request;
        this.vehicle=vehicle;
        this.path=path;
    }

    public Vehicle getVehicle(){
        return vehicle;
    }

    public PathResult getPath(){
        return path;
    }

    public Request getRequest(){
        return request;
    }

}