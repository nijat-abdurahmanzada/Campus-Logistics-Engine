
package tests;

import models.*;

public class RequestTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        System.out.println("===== REQUEST TESTS =====");

        // EmergencyRequest tests
        testEmergencyCreation();
        testEmergencyDestination();
        testEmergencyHasNoPackage();
        testInvalidUrgencyLow();
        testInvalidUrgencyHigh();
        testInvalidDestinationNull();
        testInvalidDestinationBlank();

        // Valid status transitions
        testPendingToAssigned();
        testPendingToCancelled();
        testAssignedToCompleted();

        // Invalid status transitions
        testPendingToPending();
        testPendingToCompleted();
        testAssignedToCancelled();
        testCompletedToPending();
        testCancelledToAssigned();
        testNullStatus();

        System.out.println("\n===== TEST SUMMARY =====");
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
        System.out.println("Total: " + (passed + failed));
    }

    private static void check(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("[PASS] " + name);
        } else {
            failed++;
            System.out.println("[FAIL] " + name);
        }
    }

    private static void expectException(
            String name,
            Class<? extends Exception> expected,
            Runnable action) {

        try {
            action.run();
            check(name, false);
        } catch (Exception e) {
            check(name, expected.isInstance(e));
        }
    }

    // EmergencyRequest tests

    private static void testEmergencyCreation() {
        EmergencyRequest request =
                new EmergencyRequest(1, "Building-A", 1, 5);

        check("Create emergency request",
                request != null);
    }

    private static void testEmergencyDestination() {
        EmergencyRequest request =
                new EmergencyRequest(2, "Building-B", 2, 3);

        check("Emergency destination",
                request.getDestination().equals("Building-B"));
    }

    private static void testEmergencyHasNoPackage() {
        EmergencyRequest request =
                new EmergencyRequest(3, "Building-C", 3, 4);

        check("Emergency request has no package",
                request.getCampusPackage() == null);
    }

    private static void testInvalidUrgencyLow() {
        expectException("Urgency below 1",
                IllegalArgumentException.class,
                () -> new EmergencyRequest(4, "Building-A", 4, 0));
    }

    private static void testInvalidUrgencyHigh() {
        expectException("Urgency above 5",
                IllegalArgumentException.class,
                () -> new EmergencyRequest(5, "Building-A", 5, 6));
    }

    private static void testInvalidDestinationNull() {
        expectException("Null emergency destination",
                IllegalArgumentException.class,
                () -> new EmergencyRequest(6, null, 6, 3));
    }

    private static void testInvalidDestinationBlank() {
        expectException("Blank emergency destination",
                IllegalArgumentException.class,
                () -> new EmergencyRequest(7, "   ", 7, 3));
    }

    // Valid status transitions

    private static void testPendingToAssigned() {
        EmergencyRequest request =
                new EmergencyRequest(8, "A", 8, 3);

        request.setStatus(RequestStatus.ASSIGNED);

        check("PENDING -> ASSIGNED",
                request.getStatus() == RequestStatus.ASSIGNED);
    }

    private static void testPendingToCancelled() {
        EmergencyRequest request =
                new EmergencyRequest(9, "A", 9, 3);

        request.setStatus(RequestStatus.CANCELLED);

        check("PENDING -> CANCELLED",
                request.getStatus() == RequestStatus.CANCELLED);
    }

    private static void testAssignedToCompleted() {
        EmergencyRequest request =
                new EmergencyRequest(10, "A", 10, 3);

        request.setStatus(RequestStatus.ASSIGNED);
        request.setStatus(RequestStatus.COMPLETED);

        check("ASSIGNED -> COMPLETED",
                request.getStatus() == RequestStatus.COMPLETED);
    }

    // Invalid status transitions

    private static void testPendingToPending() {
        EmergencyRequest request =
                new EmergencyRequest(11, "A", 11, 3);

        expectException("PENDING -> PENDING",
                IllegalStateException.class,
                () -> request.setStatus(RequestStatus.PENDING));
    }

    private static void testPendingToCompleted() {
        EmergencyRequest request =
                new EmergencyRequest(12, "A", 12, 3);

        expectException("PENDING -> COMPLETED",
                IllegalStateException.class,
                () -> request.setStatus(RequestStatus.COMPLETED));
    }

    private static void testAssignedToCancelled() {
        EmergencyRequest request =
                new EmergencyRequest(13, "A", 13, 3);

        request.setStatus(RequestStatus.ASSIGNED);

        expectException("ASSIGNED -> CANCELLED",
                IllegalStateException.class,
                () -> request.setStatus(RequestStatus.CANCELLED));
    }

    private static void testCompletedToPending() {
        EmergencyRequest request =
                new EmergencyRequest(14, "A", 14, 3);

        request.setStatus(RequestStatus.ASSIGNED);
        request.setStatus(RequestStatus.COMPLETED);

        expectException("COMPLETED -> PENDING",
                IllegalStateException.class,
                () -> request.setStatus(RequestStatus.PENDING));
    }

    private static void testCancelledToAssigned() {
        EmergencyRequest request =
                new EmergencyRequest(15, "A", 15, 3);

        request.setStatus(RequestStatus.CANCELLED);

        expectException("CANCELLED -> ASSIGNED",
                IllegalStateException.class,
                () -> request.setStatus(RequestStatus.ASSIGNED));
    }

    private static void testNullStatus() {
        EmergencyRequest request =
                new EmergencyRequest(16, "A", 16, 3);

        expectException("Null status",
                IllegalArgumentException.class,
                () -> request.setStatus(null));
    }
}
