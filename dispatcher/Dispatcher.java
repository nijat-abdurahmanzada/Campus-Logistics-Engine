package dispatcher;

import graph.*;
import structures.*;
import models.*;
import java.util.*;

public class Dispatcher{

    private final EmergencyHeap emergencyHeap;
    private final RoutineQueue routineQueue;
    private final VehicleList vehicleList;
    private final List<Request> requests;
    private final Graph graph;
    private final PackageBST packages;
    private final List<Assignment> assignments;
    private long nextArrivalOrder;

    public Dispatcher(Graph graph, VehicleList vehicleList, PackageBST packages){
        if(graph==null || vehicleList==null || packages==null){
            throw new IllegalArgumentException("Initial values cannot be null");
        }
        emergencyHeap=new EmergencyHeap();
        routineQueue=new RoutineQueue();
        this.vehicleList=vehicleList;
        requests=new ArrayList<>();
        assignments=new ArrayList<>();
        this.graph=graph;
        this.packages=packages;
        nextArrivalOrder=1;
    }

    public void addRoutineRequest(int requestId,int packageId){
        if(findRequest(requestId)!=null){
            throw new IllegalArgumentException("Request ID "+requestId+" already exists.");
        }
        CampusPackage thePackage=packages.find(packageId);
        if(thePackage==null){
            throw new IllegalArgumentException("Package "+packageId+" not exist.");
        }
        RoutineRequest request=new RoutineRequest(requestId, thePackage, nextArrivalOrder);
        ++nextArrivalOrder;
        requests.add(request);
        routineQueue.enqueue(request);
    }

    public void addEmergencyRequest(int requestId, String destination, int urgency){
         if(findRequest(requestId)!=null){
            throw new IllegalArgumentException("Request ID "+requestId+" already exists.");
        }

        if(!graph.containsVertex(destination)){
            throw new IllegalArgumentException("Unknown destination "+destination);
        }

        EmergencyRequest emergency=new EmergencyRequest(requestId, destination, nextArrivalOrder, urgency);
        ++nextArrivalOrder;
        requests.add(emergency);
        emergencyHeap.insert(emergency);
    }

    private Request findRequest(int requestId){
        for(Request request: requests){
            if(request.getRequestId()==requestId){
                return request;
            }
        }
        return null;
    }

    private Assignment findBestAssignment(Request request){
        Vehicle assignedVehicle=null;
        int distance=Integer.MAX_VALUE;
        PathResult bestPath=null;
        for(Vehicle vehicle: vehicleList.getAllVehicles()){
            if(vehicle.isAvailable()){
                if(request.getRequestType()==RequestType.EMERGENCY && vehicle.canHandleEmergency()){
                    PathResult result=Dijkstra.findShortestPath(graph, vehicle.getCurrentLocation(), request.getDestination());
                    if(result.isReachable() && (distance>result.getTotalCost() ||
                     (distance==result.getTotalCost() && vehicle.getVehicleId()<assignedVehicle.getVehicleId()))){
                        assignedVehicle=vehicle;
                        distance=result.getTotalCost();
                        bestPath=result;
                    }
                } else if(request.getRequestType()==RequestType.ROUTINE && vehicle.canHandleRoutine()){
                    PathResult result=Dijkstra.findShortestPath(graph, vehicle.getCurrentLocation(), request.getDestination());
                    if(result.isReachable() && (distance>result.getTotalCost() ||
                     (distance==result.getTotalCost() && vehicle.getVehicleId()<assignedVehicle.getVehicleId()))){
                        assignedVehicle=vehicle;
                        distance=result.getTotalCost();
                        bestPath=result;
                    }
                }
            }
        }
        if(assignedVehicle==null) return null;
        return new Assignment(request, assignedVehicle, bestPath);
    }

    public Assignment dispatch(){
        Assignment chosen=null;
        for(EmergencyRequest emergency: emergencyHeap.getAllInPriorityOrder()){
            Assignment a=findBestAssignment(emergency);
            if(a!=null){
                chosen=a;
                break;
            }
        }
        if(chosen==null){
            for(RoutineRequest routine: routineQueue.getAllInOrder()){
                Assignment a=findBestAssignment(routine);
                if(a!=null){
                    chosen=a;
                    break;
                }
            }
        }
        if(chosen==null) return null;
        Request request=chosen.getRequest();
        if(request.getRequestType()==RequestType.EMERGENCY){
            emergencyHeap.remove(request.getRequestId());
        } else{
            routineQueue.cancel(request.getRequestId());
        }
        request.setStatus(RequestStatus.ASSIGNED);
        chosen.getVehicle().setAvailable(false);
        assignments.add(chosen);
        return chosen;
    }

    public String complete(int requestId){
        Request request = findRequest(requestId);
        if(request==null) throw new IllegalArgumentException("Request "+requestId+" does not exist.");
        if(request.getStatus()!=RequestStatus.ASSIGNED){
            throw new IllegalArgumentException("Request "+requestId+" cannot be completed: it is "+request.getStatus());
        }
        Assignment theAssignment=null;
        for(Assignment assignment: assignments){
            if(assignment.getRequest().getRequestId()==requestId){
                theAssignment=assignment;
                break;
            }
        }
        Vehicle theVehicle=theAssignment.getVehicle();
        theVehicle.setCurrentLocation(theAssignment.getRequest().getDestination());
        theVehicle.setAvailable(true);
        theAssignment.getRequest().setStatus(RequestStatus.COMPLETED);
        assignments.remove(theAssignment);
        return "V"+theVehicle.getVehicleId()+" is now available at "+theVehicle.getCurrentLocation()+".";
    }

    public void cancel(int requestId){
        Request request=findRequest(requestId);
        if(request==null){
            throw new IllegalArgumentException("Request "+requestId+" does not exist.");
        }
        if(request.getStatus()!=RequestStatus.PENDING){
            String s=" ";
            if(request.getStatus()==RequestStatus.CANCELLED) s=" already ";
            throw new IllegalArgumentException("Request "+requestId+" cannot be cancelled: it is"+s+request.getStatus()+".");
        }
        if(request.getRequestType()==RequestType.EMERGENCY){
            emergencyHeap.remove(request.getRequestId());
        } else{
            routineQueue.cancel(request.getRequestId());
        }
        request.setStatus(RequestStatus.CANCELLED);
    }

    public boolean canDeletePackage(int packageId){
        for(Request request: requests){
            if(request.getRequestType()!=RequestType.ROUTINE) continue;
            RoutineRequest routine=(RoutineRequest) request;
            CampusPackage thePackage=routine.getCampusPackage();
            if(thePackage==null || thePackage.getPackageId()!=packageId) continue;
            RequestStatus status=routine.getStatus();
            if(status==RequestStatus.PENDING || status==RequestStatus.ASSIGNED){
                return false;
            }
        }
        return true;
    }

    public Request getRequest(int requestId){
        return findRequest(requestId);
    }

    public List<Request> getAllRequests(){
        return Collections.unmodifiableList(requests);
    }

    public List<EmergencyRequest> getPendingEmergencies(){
        return emergencyHeap.getAllInPriorityOrder();
    }

    public List<RoutineRequest> getPendingRoutines(){
        return routineQueue.getAllInOrder();
    }

    public List<Assignment> getActiveAssignments(){
        return Collections.unmodifiableList(assignments);
    }
}