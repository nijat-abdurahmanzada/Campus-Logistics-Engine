package tests;

import dispatcher.Assignment;
import dispatcher.Dispatcher;
import graph.Graph;
import java.util.List;
import models.CampusPackage;
import models.EmergencyRequest;
import models.Request;
import models.RequestStatus;
import models.RoutineRequest;
import models.Vehicle;
import structures.PackageBST;
import structures.VehicleList;

public class DispatcherTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {

        System.out.println("===== DISPATCHER TESTS =====\n");

        // construction
        run("testConstructorRejectsNull", DispatcherTest::testConstructorRejectsNull);

        // adding requests
        run("testAddRoutineRequest", DispatcherTest::testAddRoutineRequest);
        run("testAddEmergencyRequest", DispatcherTest::testAddEmergencyRequest);
        run("testDuplicateIdAcrossTypes", DispatcherTest::testDuplicateIdAcrossTypes);
        run("testUnknownPackageRejected", DispatcherTest::testUnknownPackageRejected);
        run("testUnknownDestinationRejected", DispatcherTest::testUnknownDestinationRejected);
        run("testInvalidUrgencyRejected", DispatcherTest::testInvalidUrgencyRejected);
        run("testArrivalOrderAndRejectedRequests", DispatcherTest::testArrivalOrderAndRejectedRequests);

        // dispatch rules
        run("testDispatchWithNoRequests", DispatcherTest::testDispatchWithNoRequests);
        run("testDispatchWithNoVehicles", DispatcherTest::testDispatchWithNoVehicles);
        run("testReferenceScenario", DispatcherTest::testReferenceScenario);
        run("testHigherUrgencyFirst", DispatcherTest::testHigherUrgencyFirst);
        run("testEqualUrgencyEarlierArrivalFirst", DispatcherTest::testEqualUrgencyEarlierArrivalFirst);
        run("testRoutineOnlyVehicleNeverTakesEmergency", DispatcherTest::testRoutineOnlyVehicleNeverTakesEmergency);
        run("testEmergencyOnlyVehicleNeverTakesRoutine", DispatcherTest::testEmergencyOnlyVehicleNeverTakesRoutine);
        run("testClosestVehicleChosen", DispatcherTest::testClosestVehicleChosen);
        run("testTieBrokenBySmallerVehicleId", DispatcherTest::testTieBrokenBySmallerVehicleId);
        run("testBusyVehicleNotChosen", DispatcherTest::testBusyVehicleNotChosen);
        run("testShortestPathBeatsDirectRoad", DispatcherTest::testShortestPathBeatsDirectRoad);
        run("testSkipUnreachableEmergency", DispatcherTest::testSkipUnreachableEmergency);
        run("testSkipUnreachableRoutineKeepsOrder", DispatcherTest::testSkipUnreachableRoutineKeepsOrder);
        run("testNoAssignmentPossibleChangesNothing", DispatcherTest::testNoAssignmentPossibleChangesNothing);

        // complete
        run("testCompleteMovesAndFreesVehicle", DispatcherTest::testCompleteMovesAndFreesVehicle);
        run("testNextTripStartsFromNewLocation", DispatcherTest::testNextTripStartsFromNewLocation);
        run("testCompletePendingRejected", DispatcherTest::testCompletePendingRejected);
        run("testCompleteTwiceRejected", DispatcherTest::testCompleteTwiceRejected);
        run("testCompleteUnknownRejected", DispatcherTest::testCompleteUnknownRejected);
        run("testCompleteCancelledRejected", DispatcherTest::testCompleteCancelledRejected);

        // cancel
        run("testCancelPendingEmergency", DispatcherTest::testCancelPendingEmergency);
        run("testCancelPendingRoutine", DispatcherTest::testCancelPendingRoutine);
        run("testCancelMiddleRoutineKeepsOrder", DispatcherTest::testCancelMiddleRoutineKeepsOrder);
        run("testCancelAssignedRejected", DispatcherTest::testCancelAssignedRejected);
        run("testCancelCompletedRejected", DispatcherTest::testCancelCompletedRejected);
        run("testCancelTwiceRejected", DispatcherTest::testCancelTwiceRejected);
        run("testCancelUnknownRejected", DispatcherTest::testCancelUnknownRejected);
        run("testCancelledIdCannotBeReused", DispatcherTest::testCancelledIdCannotBeReused);

        // package delete guard
        run("testCanDeletePackage", DispatcherTest::testCanDeletePackage);

        // inspection
        run("testGetters", DispatcherTest::testGetters);

        // end-to-end
        run("testLargerScenario", DispatcherTest::testLargerScenario);

        System.out.println("\n===== TEST SUMMARY =====");
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
        System.out.println("Total: " + (passed + failed));

        if (failed > 0) {
            throw new AssertionError("Some Dispatcher tests failed!");
        }

        System.out.println("\nAll Dispatcher tests passed!");
    }

    // Runs one test method. An unexpected exception counts as a FAIL
    // instead of stopping the whole test run.
    private static void run(String testName, Runnable test) {
        try {
            test.run();
        } catch (Exception e) {
            System.out.println("[FAIL] " + testName + " crashed: "
                    + e.getClass().getSimpleName() + ": " + e.getMessage());
            failed++;
        }
    }

    // =====================================================================
    // Helpers
    // =====================================================================

    // Reference map from the spec: A-B 2, B-C 3, A-C 8, C-D 2, B-D 7.
    // If withIsland is true, vertex E is added with no roads (unreachable).
    private static Graph referenceMap(boolean withIsland) {
        Graph graph = new Graph();
        graph.addVertex("A");
        graph.addVertex("B");
        graph.addVertex("C");
        graph.addVertex("D");
        if (withIsland) {
            graph.addVertex("E");
        }
        graph.addEdge("A", "B", 2);
        graph.addEdge("B", "C", 3);
        graph.addEdge("A", "C", 8);
        graph.addEdge("C", "D", 2);
        graph.addEdge("B", "D", 7);
        return graph;
    }

    // Packages 1..4: package 1 -> C, 2 -> B, 3 -> C, 4 -> D
    private static PackageBST packages() {
        PackageBST bst = new PackageBST();
        bst.insert(new CampusPackage(1, "C", "Package 1"));
        bst.insert(new CampusPackage(2, "B", "Package 2"));
        bst.insert(new CampusPackage(3, "C", "Package 3"));
        bst.insert(new CampusPackage(4, "D", "Package 4"));
        return bst;
    }

    private static Vehicle both(int id, String location) {
        return new Vehicle(id, location, true, true, true);
    }

    private static Vehicle routineOnly(int id, String location) {
        return new Vehicle(id, location, true, false, true);
    }

    private static Vehicle emergencyOnly(int id, String location) {
        return new Vehicle(id, location, false, true, true);
    }

    private static VehicleList fleet(Vehicle... vehicles) {
        VehicleList list = new VehicleList();
        for (Vehicle v : vehicles) {
            list.add(v);
        }
        return list;
    }

    // Short description of an assignment, e.g. "2->V1 [A, B, C, D] 7", or "none"
    private static String describe(Assignment a) {
        if (a == null) {
            return "none";
        }
        return a.getRequest().getRequestId() + "->V" + a.getVehicle().getVehicleId()
                + " " + a.getPath().getPath() + " " + a.getPath().getTotalCost();
    }

    private static String ids(List<? extends Request> list) {
        StringBuilder sb = new StringBuilder();
        for (Request r : list) {
            if (sb.length() > 0) {
                sb.append(" ");
            }
            sb.append(r.getRequestId());
        }
        return sb.toString();
    }

    private static RequestStatus statusOf(Dispatcher d, int requestId) {
        Request r = d.getRequest(requestId);
        return r == null ? null : r.getStatus();
    }

    // =====================================================================
    // Construction
    // =====================================================================

    private static void testConstructorRejectsNull() {
        expectThrows("Constructor - null graph", IllegalArgumentException.class,
                () -> new Dispatcher(null, new VehicleList(), new PackageBST()));
        expectThrows("Constructor - null vehicle list", IllegalArgumentException.class,
                () -> new Dispatcher(referenceMap(false), null, new PackageBST()));
        expectThrows("Constructor - null package tree", IllegalArgumentException.class,
                () -> new Dispatcher(referenceMap(false), new VehicleList(), null));
    }

    // =====================================================================
    // Adding requests
    // =====================================================================

    private static void testAddRoutineRequest() {
        Dispatcher d = new Dispatcher(referenceMap(false), new VehicleList(), packages());

        d.addRoutineRequest(10, 1);

        Request r = d.getRequest(10);
        assertTrue("Add routine - stored in registry", r != null);
        assertTrue("Add routine - is a RoutineRequest", r instanceof RoutineRequest);
        assertEquals("Add routine - status PENDING", RequestStatus.PENDING, r.getStatus());
        assertEquals("Add routine - destination from package", "C", r.getDestination());
        assertEquals("Add routine - in routine queue", "10", ids(d.getPendingRoutines()));
        assertEquals("Add routine - not in emergency heap", "", ids(d.getPendingEmergencies()));
    }

    private static void testAddEmergencyRequest() {
        Dispatcher d = new Dispatcher(referenceMap(false), new VehicleList(), packages());

        d.addEmergencyRequest(20, "D", 4);

        Request r = d.getRequest(20);
        assertTrue("Add emergency - stored in registry", r != null);
        assertTrue("Add emergency - is an EmergencyRequest", r instanceof EmergencyRequest);
        assertEquals("Add emergency - status PENDING", RequestStatus.PENDING, r.getStatus());
        assertEquals("Add emergency - destination", "D", r.getDestination());
        assertEquals("Add emergency - urgency", 4, ((EmergencyRequest) r).getUrgency());
        assertEquals("Add emergency - in emergency heap", "20", ids(d.getPendingEmergencies()));
        assertEquals("Add emergency - not in routine queue", "", ids(d.getPendingRoutines()));
    }

    private static void testDuplicateIdAcrossTypes() {
        Dispatcher d = new Dispatcher(referenceMap(false), new VehicleList(), packages());
        d.addRoutineRequest(1, 1);
        d.addEmergencyRequest(2, "D", 3);

        expectThrows("Duplicate ID - emergency reusing routine ID", IllegalArgumentException.class,
                () -> d.addEmergencyRequest(1, "C", 3));
        expectThrows("Duplicate ID - routine reusing emergency ID", IllegalArgumentException.class,
                () -> d.addRoutineRequest(2, 2));
        expectThrows("Duplicate ID - routine reusing routine ID", IllegalArgumentException.class,
                () -> d.addRoutineRequest(1, 2));

        assertEquals("Duplicate ID - registry unchanged", 2, d.getAllRequests().size());
        assertEquals("Duplicate ID - queue unchanged", "1", ids(d.getPendingRoutines()));
        assertEquals("Duplicate ID - heap unchanged", "2", ids(d.getPendingEmergencies()));
    }

    private static void testUnknownPackageRejected() {
        Dispatcher d = new Dispatcher(referenceMap(false), new VehicleList(), packages());

        expectThrows("Unknown package - rejected", IllegalArgumentException.class,
                () -> d.addRoutineRequest(1, 99));

        assertNull("Unknown package - not in registry", d.getRequest(1));
        assertEquals("Unknown package - queue empty", "", ids(d.getPendingRoutines()));
    }

    private static void testUnknownDestinationRejected() {
        Dispatcher d = new Dispatcher(referenceMap(false), new VehicleList(), packages());

        expectThrows("Unknown destination - rejected", IllegalArgumentException.class,
                () -> d.addEmergencyRequest(1, "Z", 3));
        expectThrows("Null destination - rejected", IllegalArgumentException.class,
                () -> d.addEmergencyRequest(2, null, 3));

        assertEquals("Unknown destination - registry empty", 0, d.getAllRequests().size());
        assertEquals("Unknown destination - heap empty", "", ids(d.getPendingEmergencies()));
    }

    private static void testInvalidUrgencyRejected() {
        Dispatcher d = new Dispatcher(referenceMap(false), new VehicleList(), packages());

        expectThrows("Urgency 0 - rejected", IllegalArgumentException.class,
                () -> d.addEmergencyRequest(1, "D", 0));
        expectThrows("Urgency 6 - rejected", IllegalArgumentException.class,
                () -> d.addEmergencyRequest(2, "D", 6));

        assertEquals("Invalid urgency - registry empty", 0, d.getAllRequests().size());
        assertEquals("Invalid urgency - heap empty", "", ids(d.getPendingEmergencies()));
    }

    // Rejected requests must not use up an arrival number.
    private static void testArrivalOrderAndRejectedRequests() {
        Dispatcher d = new Dispatcher(referenceMap(false), new VehicleList(), packages());

        d.addRoutineRequest(1, 1);
        try { d.addRoutineRequest(2, 99); } catch (IllegalArgumentException ignored) { }
        try { d.addEmergencyRequest(3, "D", 9); } catch (IllegalArgumentException ignored) { }
        try { d.addEmergencyRequest(4, "Z", 2); } catch (IllegalArgumentException ignored) { }
        d.addEmergencyRequest(5, "D", 2);

        long first = d.getRequest(1).getArrivalOrder();
        long second = d.getRequest(5).getArrivalOrder();

        assertEquals("Arrival order - consecutive despite 3 rejected requests", first + 1, second);
    }

    // =====================================================================
    // Dispatch rules
    // =====================================================================

    private static void testDispatchWithNoRequests() {
        Dispatcher d = new Dispatcher(referenceMap(false), fleet(both(1, "A")), packages());

        assertNull("Dispatch with no requests - none", d.dispatch());
    }

    private static void testDispatchWithNoVehicles() {
        Dispatcher d = new Dispatcher(referenceMap(false), new VehicleList(), packages());
        d.addRoutineRequest(1, 1);
        d.addEmergencyRequest(2, "D", 5);

        assertNull("Dispatch with no vehicles - none", d.dispatch());
        assertEquals("Dispatch with no vehicles - routine still pending", RequestStatus.PENDING, statusOf(d, 1));
        assertEquals("Dispatch with no vehicles - emergency still pending", RequestStatus.PENDING, statusOf(d, 2));
    }

    // Spec section 4: V1 at A; R1 (package to C) arrives, then E1 (to D, urgency 5).
    // DISPATCH must assign E1 to V1 via A-B-C-D with cost 7.
    private static void testReferenceScenario() {
        VehicleList vehicles = fleet(both(1, "A"));
        Dispatcher d = new Dispatcher(referenceMap(false), vehicles, packages());
        d.addRoutineRequest(1, 1);
        d.addEmergencyRequest(2, "D", 5);

        Assignment a = d.dispatch();

        assertEquals("Reference - emergency beats earlier routine", "2->V1 [A, B, C, D] 7", describe(a));
        assertEquals("Reference - emergency ASSIGNED", RequestStatus.ASSIGNED, statusOf(d, 2));
        assertEquals("Reference - routine still PENDING", RequestStatus.PENDING, statusOf(d, 1));
        assertTrue("Reference - V1 busy", !vehicles.findById(1).isAvailable());
        assertEquals("Reference - heap now empty", "", ids(d.getPendingEmergencies()));
        assertEquals("Reference - routine still queued", "1", ids(d.getPendingRoutines()));
        assertEquals("Reference - one active assignment", 1, d.getActiveAssignments().size());

        d.complete(2);
        assertEquals("Reference - after COMPLETE, V1 at D", "D", vehicles.findById(1).getCurrentLocation());

        assertEquals("Reference - next DISPATCH takes R1 from D", "1->V1 [D, C] 2", describe(d.dispatch()));
    }

    private static void testHigherUrgencyFirst() {
        Dispatcher d = new Dispatcher(referenceMap(false), fleet(both(1, "A")), packages());
        d.addEmergencyRequest(1, "B", 2);
        d.addEmergencyRequest(2, "C", 5);
        d.addEmergencyRequest(3, "D", 3);

        assertEquals("Higher urgency first - urgency 5 chosen", 2, d.dispatch().getRequest().getRequestId());
    }

    private static void testEqualUrgencyEarlierArrivalFirst() {
        Dispatcher d = new Dispatcher(referenceMap(false), fleet(both(1, "A")), packages());
        d.addEmergencyRequest(7, "D", 4);
        d.addEmergencyRequest(3, "B", 4); // closer, but arrived later

        assertEquals("Equal urgency - earlier arrival wins", 7, d.dispatch().getRequest().getRequestId());
    }

    private static void testRoutineOnlyVehicleNeverTakesEmergency() {
        VehicleList vehicles = fleet(routineOnly(1, "C"));
        Dispatcher d = new Dispatcher(referenceMap(false), vehicles, packages());
        d.addEmergencyRequest(1, "D", 5);

        assertNull("Routine-only vehicle - not sent to emergency", d.dispatch());
        assertEquals("Routine-only vehicle - emergency still pending", RequestStatus.PENDING, statusOf(d, 1));
        assertTrue("Routine-only vehicle - still available", vehicles.findById(1).isAvailable());
    }

    private static void testEmergencyOnlyVehicleNeverTakesRoutine() {
        // Emergency-only V3 is right at the package destination; routine-only V2 is further away.
        Dispatcher d = new Dispatcher(referenceMap(false),
                fleet(emergencyOnly(3, "C"), routineOnly(2, "A")), packages());
        d.addRoutineRequest(1, 1); // to C

        assertEquals("Emergency-only vehicle - routine goes to routine-capable V2",
                "1->V2 [A, B, C] 5", describe(d.dispatch()));
    }

    private static void testClosestVehicleChosen() {
        Dispatcher d = new Dispatcher(referenceMap(false),
                fleet(both(1, "A"), both(2, "B"), both(3, "C")), packages());
        d.addEmergencyRequest(1, "D", 5);

        assertEquals("Closest vehicle - V3 at C (cost 2)", "1->V3 [C, D] 2", describe(d.dispatch()));
    }

    private static void testTieBrokenBySmallerVehicleId() {
        // V9 is added before V4, both at C, both cost 2 to D.
        Dispatcher d = new Dispatcher(referenceMap(false),
                fleet(both(9, "C"), both(4, "C")), packages());
        d.addEmergencyRequest(1, "D", 5);

        assertEquals("Tie on cost - smaller vehicle ID wins", 4, d.dispatch().getVehicle().getVehicleId());
    }

    private static void testBusyVehicleNotChosen() {
        Dispatcher d = new Dispatcher(referenceMap(false),
                fleet(both(1, "C"), both(2, "A")), packages());
        d.addEmergencyRequest(1, "D", 5);
        d.addEmergencyRequest(2, "D", 4);

        d.dispatch(); // V1 (closest) takes request 1

        assertEquals("Busy vehicle - second request goes to V2", "2->V2 [A, B, C, D] 7", describe(d.dispatch()));
    }

    private static void testShortestPathBeatsDirectRoad() {
        // From D to B: direct road costs 7, D-C-B costs 2 + 3 = 5.
        Dispatcher d = new Dispatcher(referenceMap(false), fleet(both(1, "D")), packages());
        d.addRoutineRequest(1, 2); // package 2 -> B

        assertEquals("Shortest path - D-C-B (5) instead of direct D-B (7)",
                "1->V1 [D, C, B] 5", describe(d.dispatch()));
    }

    private static void testSkipUnreachableEmergency() {
        Dispatcher d = new Dispatcher(referenceMap(true), fleet(both(1, "A")), packages());
        d.addEmergencyRequest(1, "E", 5); // unreachable, highest urgency
        d.addEmergencyRequest(2, "D", 3);

        assertEquals("Skip unreachable emergency - next one served", "2->V1 [A, B, C, D] 7", describe(d.dispatch()));
        assertEquals("Skip unreachable emergency - skipped stays PENDING", RequestStatus.PENDING, statusOf(d, 1));
        assertEquals("Skip unreachable emergency - skipped still in heap", "1", ids(d.getPendingEmergencies()));
    }

    private static void testSkipUnreachableRoutineKeepsOrder() {
        PackageBST bst = packages();
        bst.insert(new CampusPackage(9, "E", "Package to the island"));
        Dispatcher d = new Dispatcher(referenceMap(true), fleet(both(1, "A")), bst);
        d.addRoutineRequest(1, 9); // unreachable
        d.addRoutineRequest(2, 1);
        d.addRoutineRequest(3, 2);

        assertEquals("Skip unreachable routine - second one served", 2, d.dispatch().getRequest().getRequestId());
        assertEquals("Skip unreachable routine - skipped keeps its place", "1 3", ids(d.getPendingRoutines()));
    }

    private static void testNoAssignmentPossibleChangesNothing() {
        VehicleList vehicles = fleet(both(1, "A"));
        Dispatcher d = new Dispatcher(referenceMap(true), vehicles, packages());
        d.addEmergencyRequest(1, "E", 5);
        d.addRoutineRequest(2, 1);
        d.dispatch(); // V1 takes routine 2 (emergency 1 is unreachable)

        Assignment a = d.dispatch();

        assertNull("No assignment possible - returns null", a);
        assertEquals("No assignment possible - emergency still pending", "1", ids(d.getPendingEmergencies()));
        assertEquals("No assignment possible - active assignments unchanged", 1, d.getActiveAssignments().size());
    }

    // =====================================================================
    // Complete
    // =====================================================================

    private static void testCompleteMovesAndFreesVehicle() {
        VehicleList vehicles = fleet(both(1, "A"));
        Dispatcher d = new Dispatcher(referenceMap(false), vehicles, packages());
        d.addEmergencyRequest(1, "D", 5);
        d.dispatch();

        d.complete(1);

        Vehicle v1 = vehicles.findById(1);
        assertEquals("Complete - request COMPLETED", RequestStatus.COMPLETED, statusOf(d, 1));
        assertEquals("Complete - vehicle moved to destination", "D", v1.getCurrentLocation());
        assertTrue("Complete - vehicle available again", v1.isAvailable());
        assertEquals("Complete - assignment removed", 0, d.getActiveAssignments().size());
    }

    private static void testNextTripStartsFromNewLocation() {
        Dispatcher d = new Dispatcher(referenceMap(false), fleet(both(1, "A")), packages());
        d.addEmergencyRequest(1, "D", 5);
        d.addRoutineRequest(2, 2); // to B
        d.dispatch();
        d.complete(1);

        assertEquals("Next trip - starts from D, not A", "2->V1 [D, C, B] 5", describe(d.dispatch()));
    }

    private static void testCompletePendingRejected() {
        VehicleList vehicles = fleet(both(1, "A"));
        Dispatcher d = new Dispatcher(referenceMap(false), vehicles, packages());
        d.addRoutineRequest(1, 1);

        expectThrows("Complete pending - rejected", IllegalArgumentException.class, () -> d.complete(1));
        assertEquals("Complete pending - still PENDING", RequestStatus.PENDING, statusOf(d, 1));
        assertEquals("Complete pending - vehicle not moved", "A", vehicles.findById(1).getCurrentLocation());
    }

    private static void testCompleteTwiceRejected() {
        Dispatcher d = new Dispatcher(referenceMap(false), fleet(both(1, "A")), packages());
        d.addEmergencyRequest(1, "D", 5);
        d.dispatch();
        d.complete(1);

        expectThrows("Complete twice - rejected", IllegalArgumentException.class, () -> d.complete(1));
        assertEquals("Complete twice - still COMPLETED", RequestStatus.COMPLETED, statusOf(d, 1));
    }

    private static void testCompleteUnknownRejected() {
        Dispatcher d = new Dispatcher(referenceMap(false), fleet(both(1, "A")), packages());

        expectThrows("Complete unknown ID - rejected", IllegalArgumentException.class, () -> d.complete(42));
    }

    private static void testCompleteCancelledRejected() {
        Dispatcher d = new Dispatcher(referenceMap(false), fleet(both(1, "A")), packages());
        d.addRoutineRequest(1, 1);
        d.cancel(1);

        expectThrows("Complete cancelled - rejected", IllegalArgumentException.class, () -> d.complete(1));
        assertEquals("Complete cancelled - still CANCELLED", RequestStatus.CANCELLED, statusOf(d, 1));
    }

    // =====================================================================
    // Cancel
    // =====================================================================

    private static void testCancelPendingEmergency() {
        Dispatcher d = new Dispatcher(referenceMap(false), fleet(both(1, "A")), packages());
        d.addEmergencyRequest(1, "D", 5);
        d.addEmergencyRequest(2, "C", 2);

        d.cancel(1);

        assertEquals("Cancel emergency - CANCELLED", RequestStatus.CANCELLED, statusOf(d, 1));
        assertEquals("Cancel emergency - removed from heap", "2", ids(d.getPendingEmergencies()));
        assertEquals("Cancel emergency - next dispatch skips it", 2, d.dispatch().getRequest().getRequestId());
    }

    private static void testCancelPendingRoutine() {
        Dispatcher d = new Dispatcher(referenceMap(false), fleet(both(1, "A")), packages());
        d.addRoutineRequest(1, 1);
        d.addRoutineRequest(2, 2);

        d.cancel(1);

        assertEquals("Cancel routine - CANCELLED", RequestStatus.CANCELLED, statusOf(d, 1));
        assertEquals("Cancel routine - removed from queue", "2", ids(d.getPendingRoutines()));
        assertEquals("Cancel routine - next dispatch skips it", 2, d.dispatch().getRequest().getRequestId());
    }

    private static void testCancelMiddleRoutineKeepsOrder() {
        Dispatcher d = new Dispatcher(referenceMap(false), new VehicleList(), packages());
        d.addRoutineRequest(1, 1);
        d.addRoutineRequest(2, 2);
        d.addRoutineRequest(3, 3);
        d.addRoutineRequest(4, 4);

        d.cancel(3);

        assertEquals("Cancel middle routine - order kept", "1 2 4", ids(d.getPendingRoutines()));
    }

    private static void testCancelAssignedRejected() {
        VehicleList vehicles = fleet(both(1, "A"));
        Dispatcher d = new Dispatcher(referenceMap(false), vehicles, packages());
        d.addEmergencyRequest(1, "D", 5);
        d.dispatch();

        expectThrows("Cancel assigned - rejected", IllegalArgumentException.class, () -> d.cancel(1));
        assertEquals("Cancel assigned - still ASSIGNED", RequestStatus.ASSIGNED, statusOf(d, 1));
        assertTrue("Cancel assigned - vehicle still busy", !vehicles.findById(1).isAvailable());
        assertEquals("Cancel assigned - assignment kept", 1, d.getActiveAssignments().size());
    }

    private static void testCancelCompletedRejected() {
        Dispatcher d = new Dispatcher(referenceMap(false), fleet(both(1, "A")), packages());
        d.addEmergencyRequest(1, "D", 5);
        d.dispatch();
        d.complete(1);

        expectThrows("Cancel completed - rejected", IllegalArgumentException.class, () -> d.cancel(1));
        assertEquals("Cancel completed - still COMPLETED", RequestStatus.COMPLETED, statusOf(d, 1));
    }

    private static void testCancelTwiceRejected() {
        Dispatcher d = new Dispatcher(referenceMap(false), new VehicleList(), packages());
        d.addRoutineRequest(1, 1);
        d.cancel(1);

        expectThrows("Cancel twice - rejected", IllegalArgumentException.class, () -> d.cancel(1));
    }

    private static void testCancelUnknownRejected() {
        Dispatcher d = new Dispatcher(referenceMap(false), new VehicleList(), packages());

        expectThrows("Cancel unknown ID - rejected", IllegalArgumentException.class, () -> d.cancel(42));
    }

    private static void testCancelledIdCannotBeReused() {
        Dispatcher d = new Dispatcher(referenceMap(false), new VehicleList(), packages());
        d.addRoutineRequest(1, 1);
        d.cancel(1);

        expectThrows("Cancelled ID - cannot be reused", IllegalArgumentException.class,
                () -> d.addEmergencyRequest(1, "D", 3));
    }

    // =====================================================================
    // Package delete guard
    // =====================================================================

    private static void testCanDeletePackage() {
        Dispatcher d = new Dispatcher(referenceMap(false), fleet(both(1, "A")), packages());

        assertTrue("Package guard - unused package can be deleted", d.canDeletePackage(4));

        d.addRoutineRequest(1, 1);
        assertTrue("Package guard - PENDING request blocks deletion", !d.canDeletePackage(1));

        d.dispatch(); // request 1 assigned
        assertTrue("Package guard - ASSIGNED request blocks deletion", !d.canDeletePackage(1));

        d.complete(1);
        assertTrue("Package guard - COMPLETED request allows deletion", d.canDeletePackage(1));

        d.addRoutineRequest(2, 2);
        d.cancel(2);
        assertTrue("Package guard - CANCELLED request allows deletion", d.canDeletePackage(2));

        // Package 1 now has a completed request AND a new pending one
        d.addRoutineRequest(3, 1);
        assertTrue("Package guard - one pending among finished ones still blocks", !d.canDeletePackage(1));

        d.addEmergencyRequest(4, "C", 3);
        assertTrue("Package guard - emergencies (no package) do not crash it", d.canDeletePackage(3));
    }

    // =====================================================================
    // Inspection
    // =====================================================================

    private static void testGetters() {
        Dispatcher d = new Dispatcher(referenceMap(false), fleet(both(1, "A")), packages());
        d.addRoutineRequest(1, 1);
        d.addEmergencyRequest(2, "D", 2);
        d.addEmergencyRequest(3, "C", 5);
        d.addRoutineRequest(4, 2);
        d.cancel(4);

        assertNull("Getters - unknown request is null", d.getRequest(99));
        assertEquals("Getters - all requests, every state", 4, d.getAllRequests().size());
        assertEquals("Getters - pending emergencies in priority order", "3 2", ids(d.getPendingEmergencies()));
        assertEquals("Getters - pending routines in FIFO order", "1", ids(d.getPendingRoutines()));
        assertEquals("Getters - no active assignments yet", 0, d.getActiveAssignments().size());

        expectThrows("Getters - registry cannot be modified from outside",
                UnsupportedOperationException.class, () -> d.getAllRequests().clear());
        assertEquals("Getters - registry intact", 4, d.getAllRequests().size());
    }

    // =====================================================================
    // End-to-end: every rule in one sequence
    // =====================================================================

    // Map with unreachable E. V1 at A handles both; V2 at D is routine-only.
    // R1 (package 1 -> C), E2 (D, urgency 3), E3 (E, urgency 5, unreachable), R4 (package 2 -> B).
    private static void testLargerScenario() {
        VehicleList vehicles = fleet(both(1, "A"), routineOnly(2, "D"));
        Dispatcher d = new Dispatcher(referenceMap(true), vehicles, packages());
        d.addRoutineRequest(1, 1);
        d.addEmergencyRequest(2, "D", 3);
        d.addEmergencyRequest(3, "E", 5);
        d.addRoutineRequest(4, 2);

        assertEquals("Larger - DISPATCH 1: E3 skipped, E2 -> V1", "2->V1 [A, B, C, D] 7", describe(d.dispatch()));
        assertEquals("Larger - DISPATCH 2: routine fallback R1 -> V2", "1->V2 [D, C] 2", describe(d.dispatch()));
        assertEquals("Larger - DISPATCH 3: nothing possible", "none", describe(d.dispatch()));

        d.complete(2);
        assertEquals("Larger - V1 now at D", "D", vehicles.findById(1).getCurrentLocation());

        assertEquals("Larger - DISPATCH 4: R4 -> V1 from D", "4->V1 [D, C, B] 5", describe(d.dispatch()));

        expectThrows("Larger - CANCEL assigned R1 rejected", IllegalArgumentException.class, () -> d.cancel(1));
        d.cancel(3);
        assertEquals("Larger - CANCEL E3 empties heap", "", ids(d.getPendingEmergencies()));

        d.complete(1);
        d.complete(4);
        assertEquals("Larger - V2 ends at C", "C", vehicles.findById(2).getCurrentLocation());
        assertEquals("Larger - V1 ends at B", "B", vehicles.findById(1).getCurrentLocation());
        assertEquals("Larger - no active assignments left", 0, d.getActiveAssignments().size());
        assertEquals("Larger - DISPATCH 5: nothing left", "none", describe(d.dispatch()));

        // Consistency: every request ended in a final state
        boolean allFinal = true;
        for (Request r : d.getAllRequests()) {
            if (r.getStatus() == RequestStatus.PENDING || r.getStatus() == RequestStatus.ASSIGNED) {
                allFinal = false;
            }
        }
        assertTrue("Larger - every request completed or cancelled", allFinal);
    }

    // =====================================================================
    // Assertions
    // =====================================================================

    private static void assertTrue(String name, boolean condition) {
        if (condition) {
            System.out.println("[PASS] " + name);
            passed++;
        } else {
            System.out.println("[FAIL] " + name);
            failed++;
        }
    }

    private static void assertNull(String name, Object actual) {
        if (actual != null) {
            System.out.println("       expected: null, actual: " + actual);
        }
        assertTrue(name, actual == null);
    }

    private static void assertEquals(String name, Object expected, Object actual) {
        boolean equal = (expected == null) ? actual == null : expected.equals(actual);
        if (!equal) {
            System.out.println("       expected: " + expected + ", actual: " + actual);
        }
        assertTrue(name, equal);
    }

    private static void assertEquals(String name, long expected, long actual) {
        if (expected != actual) {
            System.out.println("       expected: " + expected + ", actual: " + actual);
        }
        assertTrue(name, expected == actual);
    }

    private static void expectThrows(String name, Class<? extends Exception> expected, Runnable action) {
        try {
            action.run();
            System.out.println("       expected " + expected.getSimpleName() + ", but nothing was thrown");
            assertTrue(name, false);
        } catch (Exception e) {
            boolean right = expected.isInstance(e);
            if (!right) {
                System.out.println("       expected " + expected.getSimpleName()
                        + ", got " + e.getClass().getSimpleName() + ": " + e.getMessage());
            }
            assertTrue(name, right);
        }
    }
}