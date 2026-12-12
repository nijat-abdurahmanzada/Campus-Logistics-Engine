package cli;

import dispatcher.*;
import graph.*;
import java.util.*;
import models.*;
import structures.*;
import utils.*;

public class CommandHandler {

    private final Graph graph;
    private final VehicleList vehicleList;
    private final PackageBST packages;
    private final Dispatcher dispatcher;
    private final AuditLog auditLog;
    private final WindowScheduler windowScheduler;

    public CommandHandler() {
        graph = new Graph();
        vehicleList = new VehicleList();
        packages = new PackageBST();
        dispatcher = new Dispatcher(graph, vehicleList, packages);
        auditLog = new AuditLog();
        windowScheduler = new WindowScheduler();
    }

    public String execute(String line) {
        if (line == null || line.isBlank() || line.trim().startsWith("#")) {
            return "";
        }
        String[] parts = line.trim().split("\\s+");
        String command = parts[0].toUpperCase();

        String result;
        try {
            result = switch (command) {
                case "BUILDING" -> addBuilding(parts);
                case "ROAD" -> addRoad(parts);
                case "CLOSE" -> closeRoad(parts);
                case "REOPEN" -> reopenRoad(parts);
                case "WINDOW" -> addWindow(parts);
                case "REMOVE_WINDOW" -> removeWindow(parts);
                case "WINDOWS" -> showWindows(parts);
                case "SCHEDULE" -> showSchedule(parts);
                case "VEHICLE" -> addVehicle(parts);
                case "PACKAGE" -> addPackage(parts);
                case "ROUTINE" -> addRoutine(parts);
                case "EMERGENCY" -> addEmergency(parts);
                case "DISPATCH" -> dispatch(parts);
                case "COMPLETE" -> complete(parts);
                case "CANCEL" -> cancel(parts);
                case "REMOVE_VEHICLE" -> removeVehicle(parts);
                case "DELETE_PACKAGE" -> deletePackage(parts);
                case "SHOW_REQUEST" -> showRequest(parts);
                case "REQUESTS" -> showRequests();
                case "QUEUES" -> showQueues();
                case "VEHICLES" -> showVehicles();
                case "PACKAGES" -> showPackages();
                case "ROUTE" -> showRoute(parts);
                case "LOG" -> showLog();
                case "HELP" -> help();
                default -> "ERROR: Unknown command: " + parts[0] + ". Type HELP.";
            };
        } catch (IllegalArgumentException | IllegalStateException e) {
            result = "ERROR: " + e.getMessage();
        } catch (RuntimeException e) {
            String detail = e.getClass().getSimpleName();
            if (e.getMessage() != null) {
                detail += ": " + e.getMessage();
            }
            result = "ERROR: Internal error: " + detail;
        }

        String logged = result;
        int newline = result.indexOf('\n');
        if (newline != -1) {
            logged = result.substring(0, newline);
        }
        auditLog.append(line.trim() + " -> " + logged);
        return result;
    }

    private String addBuilding(String[] parts) {
        requireArgs(parts, 1, "BUILDING <name>");
        String name = parts[1];
        if (graph.containsVertex(name)) {
            throw new IllegalArgumentException("Building " + name + " already exists.");
        }
        graph.addVertex(name);
        return "Building " + name + " added.";
    }

    private String addRoad(String[] parts) {
        requireArgs(parts, 3, "ROAD <from> <to> <weight>");
        String from = parts[1];
        String to = parts[2];
        int weight = parseNumber(parts[3], "Weight");

        boolean existed = roadExists(from, to);
        graph.addEdge(from, to, weight);
        if (existed) {
            String note = graph.isRoadClosed(from, to) ? " The road is still closed." : "";
            return "Road " + from + "-" + to + " updated to weight " + weight + "." + note;
        }
        return "Road " + from + "-" + to + " added with weight " + weight + ".";
    }

    private String addWindow(String[] parts) {
        requireArgs(parts, 4, "WINDOW <vehicleId> <windowId> <start> <end>");
        int vehicleId = IdValidator.parse(parts[1], 'V');
        int windowId = IdValidator.parse(parts[2], 'W');
        int start = parseNumber(parts[3], "Start");
        int end = parseNumber(parts[4], "End");

        if (vehicleList.findById(vehicleId) == null) {
            throw new IllegalArgumentException("Vehicle V" + vehicleId + " does not exist.");
        }
        ServiceWindow window = new ServiceWindow(windowId, vehicleId, start, end);
        if (!windowScheduler.add(window)) {
            throw new IllegalArgumentException("Window W" + windowId + " already exists.");
        }
        return "Window " + window + " added for V" + vehicleId + ".";
    }

    private String removeWindow(String[] parts) {
        requireArgs(parts, 1, "REMOVE_WINDOW <windowId>");
        int windowId = IdValidator.parse(parts[1], 'W');
        if (!windowScheduler.remove(windowId)) {
            throw new IllegalArgumentException("Window W" + windowId + " does not exist.");
        }
        return "Window W" + windowId + " removed.";
    }

    private String showWindows(String[] parts) {
        requireArgs(parts, 1, "WINDOWS <vehicleId>");
        int vehicleId = IdValidator.parse(parts[1], 'V');
        if (vehicleList.findById(vehicleId) == null) {
            throw new IllegalArgumentException("Vehicle V" + vehicleId + " does not exist.");
        }
        List<ServiceWindow> all = windowScheduler.getForVehicle(vehicleId);
        if (all.isEmpty()) {
            return "V" + vehicleId + " has no service windows.";
        }
        String result = "Service windows of V" + vehicleId + " (" + all.size() + "):";
        for (ServiceWindow window : all) {
            result += "\n  " + window;
        }
        return result;
    }

    private String showSchedule(String[] parts) {
        requireArgs(parts, 1, "SCHEDULE <vehicleId>");
        int vehicleId = IdValidator.parse(parts[1], 'V');
        if (vehicleList.findById(vehicleId) == null) {
            throw new IllegalArgumentException("Vehicle V" + vehicleId + " does not exist.");
        }
        int total = windowScheduler.getForVehicle(vehicleId).size();
        if (total == 0) {
            return "V" + vehicleId + " has no service windows.";
        }
        List<ServiceWindow> selected = windowScheduler.select(vehicleId);
        String result = "Schedule for V" + vehicleId + ": " + selected.size() + " of " + total + " windows selected.";
        for (ServiceWindow window : selected) {
            result += "\n  " + window;
        }
        return result;
    }

    private String closeRoad(String[] parts) {
        requireArgs(parts, 2, "CLOSE <from> <to>");
        graph.closeRoad(parts[1], parts[2]);
        return "Road " + parts[1] + "-" + parts[2] + " closed.";
    }

    private String reopenRoad(String[] parts) {
        requireArgs(parts, 2, "REOPEN <from> <to>");
        graph.reopenRoad(parts[1], parts[2]);
        return "Road " + parts[1] + "-" + parts[2] + " reopened.";
    }

    private String addVehicle(String[] parts) {
        requireArgs(parts, 3, "VEHICLE <id> <location> <ROUTINE|EMERGENCY|BOTH>");
        int id = IdValidator.parse(parts[1], 'V');
        String location = parts[2];
        String type = parts[3].toUpperCase();

        if (!graph.containsVertex(location)) {
            throw new IllegalArgumentException("Unknown building " + location + ".");
        }
        if (!type.equals("ROUTINE") && !type.equals("EMERGENCY") && !type.equals("BOTH")) {
            throw new IllegalArgumentException(
                    "Vehicle type must be ROUTINE, EMERGENCY or BOTH, not " + parts[3] + ".");
        }
        boolean canHandleRoutine = type.equals("ROUTINE") || type.equals("BOTH");
        boolean canHandleEmergency = type.equals("EMERGENCY") || type.equals("BOTH");

        Vehicle vehicle = new Vehicle(id, location, canHandleRoutine, canHandleEmergency, true);
        if (!vehicleList.add(vehicle)) {
            throw new IllegalArgumentException("Vehicle V" + id + " already exists.");
        }
        return "Vehicle V" + id + " (" + type + ") added at " + location + ".";
    }

    private String addPackage(String[] parts) {
        requireArgs(parts, 2, "PACKAGE <id> <destination> [description]");
        int id = IdValidator.parse(parts[1], 'P');
        String destination = parts[2];

        if (!graph.containsVertex(destination)) {
            throw new IllegalArgumentException("Unknown building " + destination + ".");
        }
        String description = "";
        if (parts.length > 3) {
            description = String.join(" ", Arrays.copyOfRange(parts, 3, parts.length));
        }

        if (!packages.insert(new CampusPackage(id, destination, description))) {
            throw new IllegalArgumentException("Package P" + id + " already exists.");
        }
        return "Package P" + id + " added for " + destination + ".";
    }

    private String addRoutine(String[] parts) {
        requireArgs(parts, 2, "ROUTINE <requestId> <packageId>");
        int requestId = IdValidator.parse(parts[1], 'R');
        int packageId = IdValidator.parse(parts[2], 'P');

        dispatcher.addRoutineRequest(requestId, packageId);
        Request request = dispatcher.getRequest(requestId);
        return "Routine request " + label(request) + " queued: package P" + packageId + " to "
                + request.getDestination() + ".";
    }

    private String addEmergency(String[] parts) {
        requireArgs(parts, 3, "EMERGENCY <requestId> <destination> <urgency>");
        int requestId = IdValidator.parse(parts[1], 'E');
        String destination = parts[2];
        int urgency = parseNumber(parts[3], "Urgency");

        dispatcher.addEmergencyRequest(requestId, destination, urgency);
        Request request = dispatcher.getRequest(requestId);
        return "Emergency request " + label(request) + " added: " + destination + ", urgency " + urgency + ".";
    }

    private String dispatch(String[] parts) {
        Assignment assignment = dispatcher.dispatch();
        if (assignment == null) {
            return "No assignment possible.";
        }
        Request request = assignment.getRequest();
        PathResult path = assignment.getPath();
        String route = String.join("-", path.getPath());
        return label(request) + " assigned to V" + assignment.getVehicle().getVehicleId()
                + ". Route: " + route + ". Cost: " + path.getTotalCost() + ".";
    }

    private String complete(String[] parts) {
        requireArgs(parts, 1, "COMPLETE <requestId>");
        int requestId = IdValidator.parseRequest(parts[1]);
        Request request = dispatcher.getRequest(requestId);
        checkRequestPrefix(parts[1], request);

        String message = dispatcher.complete(requestId);
        return label(request) + " completed. " + message;
    }

    private String cancel(String[] parts) {
        requireArgs(parts, 1, "CANCEL <requestId>");
        int requestId = IdValidator.parseRequest(parts[1]);
        Request request = dispatcher.getRequest(requestId);
        checkRequestPrefix(parts[1], request);

        dispatcher.cancel(requestId);
        return label(request) + " cancelled.";
    }

    private String removeVehicle(String[] parts) {
        requireArgs(parts, 1, "REMOVE_VEHICLE <id>");
        int id = IdValidator.parse(parts[1], 'V');
        Vehicle vehicle = vehicleList.findById(id);
        if (vehicle == null) {
            throw new IllegalArgumentException("Vehicle V" + id + " does not exist.");
        }
        if (!vehicle.isAvailable()) {
            Assignment assignment = assignmentForVehicle(id);
            String job = assignment == null ? "" : " with " + label(assignment.getRequest());
            throw new IllegalArgumentException("Vehicle V" + id + " is busy" + job + " and cannot be removed.");
        }
        vehicleList.remove(id);
        windowScheduler.removeAllForVehicle(id);
        return "Vehicle V" + id + " removed.";
    }

    private String deletePackage(String[] parts) {
        requireArgs(parts, 1, "DELETE_PACKAGE <id>");
        int id = IdValidator.parse(parts[1], 'P');
        if (packages.find(id) == null) {
            throw new IllegalArgumentException("Package P" + id + " does not exist.");
        }
        if (!dispatcher.canDeletePackage(id)) {
            throw new IllegalArgumentException(
                    "Package P" + id + " belongs to a pending or assigned request and cannot be deleted.");
        }
        packages.delete(id);
        return "Package P" + id + " deleted.";
    }

    private String showRequest(String[] parts) {
        requireArgs(parts, 1, "SHOW_REQUEST <requestId>");
        int requestId = IdValidator.parseRequest(parts[1]);
        Request request = dispatcher.getRequest(requestId);
        if (request == null) {
            throw new IllegalArgumentException("Request " + requestId + " does not exist.");
        }
        checkRequestPrefix(parts[1], request);
        return describeRequest(request);
    }

    private String showRequests() {
        List<Request> all = dispatcher.getAllRequests();
        if (all.isEmpty()) {
            return "No requests.";
        }
        String result = "Requests (" + all.size() + "), in arrival order:";
        for (Request request : all) {
            result += "\n  " + describeRequest(request);
        }
        return result;
    }

    private String showQueues() {
        String result = "Pending emergencies (priority order):";
        List<EmergencyRequest> emergencies = dispatcher.getPendingEmergencies();
        if (emergencies.isEmpty()) {
            result += " none";
        }
        for (EmergencyRequest emergency : emergencies) {
            result += "\n  " + label(emergency) + " urgency " + emergency.getUrgency() + ", to "
                    + emergency.getDestination();
        }

        result += "\nPending routine (FIFO order):";
        List<RoutineRequest> routines = dispatcher.getPendingRoutines();
        if (routines.isEmpty()) {
            result += " none";
        }
        for (RoutineRequest routine : routines) {
            result += "\n  " + label(routine) + " package P" + routine.getCampusPackage().getPackageId() + ", to "
                    + routine.getDestination();
        }
        return result;
    }

    private String showVehicles() {
        List<Vehicle> vehicles = vehicleList.getAllVehicles();
        if (vehicles.isEmpty()) {
            return "No vehicles.";
        }
        String result = "Vehicles (" + vehicles.size() + "):";
        for (Vehicle vehicle : vehicles) {
            result += "\n  V" + vehicle.getVehicleId() + " at " + vehicle.getCurrentLocation() + ", " + typeOf(vehicle)
                    + ", ";
            if (vehicle.isAvailable()) {
                result += "available";
            } else {
                Assignment assignment = assignmentForVehicle(vehicle.getVehicleId());
                result += "busy";
                if (assignment != null) {
                    result += " with " + label(assignment.getRequest());
                }
            }
        }
        return result;
    }

    private String showPackages() {
        List<CampusPackage> all = packages.getAllInOrder();
        if (all.isEmpty()) {
            return "No packages.";
        }
        String result = "Packages (" + all.size() + "):";
        for (CampusPackage campusPackage : all) {
            result += "\n  P" + campusPackage.getPackageId() + " to " + campusPackage.getDestination();
            if (!campusPackage.getDescription().isBlank()) {
                result += ": " + campusPackage.getDescription();
            }
        }
        return result;
    }

    private String showRoute(String[] parts) {
        requireArgs(parts, 2, "ROUTE <from> <to>");
        String from = parts[1];
        String to = parts[2];
        if (!graph.containsVertex(from)) {
            throw new IllegalArgumentException("Unknown building " + from + ".");
        }
        if (!graph.containsVertex(to)) {
            throw new IllegalArgumentException("Unknown building " + to + ".");
        }
        PathResult path = Dijkstra.findShortestPath(graph, from, to);
        if (!path.isReachable()) {
            return "No route from " + from + " to " + to + ".";
        }
        return "Route " + from + " to " + to + ": " + String.join("-", path.getPath()) + ". Cost: "
                + path.getTotalCost() + ".";
    }

    private String showLog() {
        List<AuditLog.Entry> entries = auditLog.getAllEntries();
        if (entries.isEmpty()) {
            return "Audit log is empty.";
        }
        String result = "Audit log (" + entries.size() + " entries):";
        for (AuditLog.Entry entry : entries) {
            result += "\n  " + entry;
        }
        return result;
    }

    private String help() {
        return "Commands:"
                + "\n  BUILDING <name>"
                + "\n  ROAD <from> <to> <weight>"
                + "\n  CLOSE <from> <to>"
                + "\n  REOPEN <from> <to>"
                + "\n  WINDOW <vehicleId> <windowId> <start> <end>"
                + "\n  REMOVE_WINDOW <windowId>"
                + "\n  WINDOWS <vehicleId>"
                + "\n  SCHEDULE <vehicleId>"
                + "\n  VEHICLE <id> <location> <ROUTINE|EMERGENCY|BOTH>"
                + "\n  REMOVE_VEHICLE <id>"
                + "\n  PACKAGE <id> <destination> [description]"
                + "\n  DELETE_PACKAGE <id>"
                + "\n  ROUTINE <requestId> <packageId>"
                + "\n  EMERGENCY <requestId> <destination> <urgency 1-5>"
                + "\n  DISPATCH"
                + "\n  COMPLETE <requestId>"
                + "\n  CANCEL <requestId>"
                + "\n  SHOW_REQUEST <requestId>"
                + "\n  REQUESTS | QUEUES | VEHICLES | PACKAGES | LOG"
                + "\n  ROUTE <from> <to>"
                + "\n  HELP | EXIT"
                + "\nIDs are written V1, P1, R1, E1 (a bare 1 also works). Lines starting with # are ignored.";
    }

    private String describeRequest(Request r) {
        String result = label(r) + ": " + r.getRequestType() + ", " + r.getStatus() + ", to " + r.getDestination();
        if (r.getRequestType() == RequestType.EMERGENCY) {
            result += ", urgency " + ((EmergencyRequest) r).getUrgency();
        } else {
            CampusPackage campusPackage = r.getCampusPackage();
            result += ", package P" + campusPackage.getPackageId();
            if (!campusPackage.getDescription().isBlank()) {
                result += " (" + campusPackage.getDescription() + ")";
            }
        }
        Assignment assignment = assignmentForRequest(r.getRequestId());
        if (assignment != null) {
            result += ", vehicle V" + assignment.getVehicle().getVehicleId();
        }
        return result;
    }

    private Assignment assignmentForRequest(int requestId) {
        for (Assignment assignment : dispatcher.getActiveAssignments()) {
            if (assignment.getRequest().getRequestId() == requestId) {
                return assignment;
            }
        }
        return null;
    }

    private Assignment assignmentForVehicle(int vehicleId) {
        for (Assignment assignment : dispatcher.getActiveAssignments()) {
            if (assignment.getVehicle().getVehicleId() == vehicleId) {
                return assignment;
            }
        }
        return null;
    }

    private String typeOf(Vehicle vehicle) {
        if (vehicle.canHandleRoutine() && vehicle.canHandleEmergency()) {
            return "BOTH";
        }
        if (vehicle.canHandleEmergency()) {
            return "EMERGENCY";
        }
        return "ROUTINE";
    }

    private void requireArgs(String[] parts, int n, String usage) {
        if (parts.length - 1 < n) {
            throw new IllegalArgumentException("Usage: " + usage);
        }
    }

    private String label(Request r) {
        if (r.getRequestType() == RequestType.EMERGENCY) {
            return "E" + r.getRequestId();
        }
        return "R" + r.getRequestId();
    }

    private int parseNumber(String value, String name) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(name + " must be a whole number, not " + value + ".");
        }
    }

    private boolean roadExists(String from, String to) {
        for (Edge edge : graph.getNeighbors(from)) {
            if (edge.getDestination().equals(to)) {
                return true;
            }
        }
        return false;
    }

    private void checkRequestPrefix(String token, Request request) {
        if (request == null) {
            return;
        }
        char prefix = Character.toUpperCase(token.trim().charAt(0));
        if (!Character.isLetter(prefix)) {
            return;
        }
        String actual = label(request);
        if (prefix != actual.charAt(0)) {
            String type = request.getRequestType() == RequestType.EMERGENCY ? "an emergency" : "a routine";
            throw new IllegalArgumentException(
                    "Request " + request.getRequestId() + " is " + type + " request. Use " + actual + ".");
        }
    }
}