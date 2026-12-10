package tests;

import java.util.List;
import models.CampusPackage;
import models.RoutineRequest;
import structures.RoutineQueue;

public class RoutineQueueTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {

        System.out.println("===== ROUTINE QUEUE TESTS =====\n");

        testEmptyQueue();
        testEnqueueNull();
        testSingleElement();
        testPeekDoesNotRemove();
        testFifoOrder();
        testSizeTracking();
        testReuseAfterEmptying();
        testCancelFront();
        testCancelMiddle();
        testCancelLastThenEnqueue();
        testCancelOnlyElementThenEnqueue();
        testCancelMissingId();
        testCancelUsesRequestIdNotArrival();
        testCancelOnEmptyQueue();
        testCancelSameIdTwice();
        testCancelThenDequeue();
        testListingInFifoOrder();
        testListingDoesNotModifyQueue();
        testListingIsACopy();
        testListingEmptyQueue();
        testManyRequestsWithCancellations();

        System.out.println("\n===== TEST SUMMARY =====");
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
        System.out.println("Total: " + (passed + failed));

        if (failed > 0) {
            throw new AssertionError("Some RoutineQueue tests failed!");
        }

        System.out.println("\nAll RoutineQueue tests passed!");
    }

    // ---------- helpers ----------

    private static final CampusPackage PACKAGE = new CampusPackage(1, "C", "Test package");

    // IDs are deliberately different from arrival numbers,
    // so a lookup by the wrong field would be caught.
    private static RoutineRequest req(int id, long arrival) {
        return new RoutineRequest(id, PACKAGE, arrival);
    }

    // Queue used by several tests: IDs 101, 102, 103, 104 with arrivals 1, 2, 3, 4
    private static RoutineQueue buildExampleQueue() {
        RoutineQueue queue = new RoutineQueue();
        queue.enqueue(req(101, 1));
        queue.enqueue(req(102, 2));
        queue.enqueue(req(103, 3));
        queue.enqueue(req(104, 4));
        return queue;
    }

    // Returns the request's ID, or -1 for null, so a wrong result is reported as FAIL instead of crashing
    private static int idOf(RoutineRequest request) {
        return request == null ? -1 : request.getRequestId();
    }

    // Dequeues everything and returns the IDs in order, e.g. "101 102 103"
    private static String drainIds(RoutineQueue queue) {
        StringBuilder sb = new StringBuilder();
        while (!queue.isEmpty()) {
            if (sb.length() > 0) {
                sb.append(" ");
            }
            sb.append(idOf(queue.dequeue()));
        }
        return sb.toString();
    }

    private static String listIds(List<RoutineRequest> list) {
        StringBuilder sb = new StringBuilder();
        for (RoutineRequest r : list) {
            if (sb.length() > 0) {
                sb.append(" ");
            }
            sb.append(idOf(r));
        }
        return sb.toString();
    }

    // ---------- empty / invalid input ----------

    private static void testEmptyQueue() {
        RoutineQueue queue = new RoutineQueue();

        assertTrue("Empty queue - isEmpty", queue.isEmpty());
        assertEquals("Empty queue - size", 0, queue.size());
        assertNull("Empty queue - peek returns null", queue.peek());
        assertNull("Empty queue - dequeue returns null", queue.dequeue());
        assertEquals("Empty queue - size still 0 after dequeue", 0, queue.size());
    }

    private static void testEnqueueNull() {
        RoutineQueue queue = new RoutineQueue();

        try {
            queue.enqueue(null);
            fail("Enqueue null - should throw");
        } catch (IllegalArgumentException e) {
            assertEquals("Enqueue null - message",
                    "Routine request cannot be null.", e.getMessage());
        }

        assertTrue("Enqueue null - queue still empty", queue.isEmpty());
        assertEquals("Enqueue null - size still 0", 0, queue.size());
    }

    // ---------- basic operations ----------

    private static void testSingleElement() {
        RoutineQueue queue = new RoutineQueue();
        RoutineRequest only = req(7, 1);

        queue.enqueue(only);

        assertEquals("Single element - size", 1, queue.size());
        assertSame("Single element - peek", only, queue.peek());
        assertSame("Single element - dequeue", only, queue.dequeue());
        assertTrue("Single element - empty after dequeue", queue.isEmpty());
    }

    private static void testPeekDoesNotRemove() {
        RoutineQueue queue = buildExampleQueue();

        queue.peek();
        queue.peek();

        assertEquals("Peek does not remove - size", 4, queue.size());
        assertEquals("Peek does not remove - front is 101", 101, idOf(queue.peek()));
    }

    private static void testFifoOrder() {
        assertEquals("FIFO order - first in, first out", "101 102 103 104", drainIds(buildExampleQueue()));
    }

    private static void testSizeTracking() {
        RoutineQueue queue = new RoutineQueue();

        queue.enqueue(req(1, 10));
        queue.enqueue(req(2, 11));
        queue.enqueue(req(3, 12));
        assertEquals("Size tracking - after 3 enqueues", 3, queue.size());

        queue.dequeue();
        assertEquals("Size tracking - after 1 dequeue", 2, queue.size());

        queue.dequeue();
        queue.dequeue();
        assertEquals("Size tracking - after emptying", 0, queue.size());
    }

    // After the queue becomes empty, front AND rear must be reset,
    // otherwise the next enqueue is lost.
    private static void testReuseAfterEmptying() {
        RoutineQueue queue = new RoutineQueue();

        queue.enqueue(req(1, 1));
        queue.enqueue(req(2, 2));
        queue.dequeue();
        queue.dequeue();

        queue.enqueue(req(3, 3));
        queue.enqueue(req(4, 4));

        assertEquals("Reuse after emptying - size", 2, queue.size());
        assertEquals("Reuse after emptying - order", "3 4", drainIds(queue));
    }

    // ---------- cancel by request ID ----------

    private static void testCancelFront() {
        RoutineQueue queue = buildExampleQueue();

        RoutineRequest cancelled = queue.cancel(101);

        assertEquals("Cancel front - returns 101", 101, idOf(cancelled));
        assertEquals("Cancel front - size", 3, queue.size());
        assertEquals("Cancel front - new front is 102", 102, idOf(queue.peek()));
        assertEquals("Cancel front - remaining order", "102 103 104", drainIds(queue));
    }

    private static void testCancelMiddle() {
        RoutineQueue queue = buildExampleQueue();

        RoutineRequest cancelled = queue.cancel(103);

        assertEquals("Cancel middle - returns 103", 103, idOf(cancelled));
        assertEquals("Cancel middle - size", 3, queue.size());
        assertEquals("Cancel middle - remaining order", "101 102 104", drainIds(queue));
    }

    // If rear is not moved back when the last node is cancelled,
    // the next enqueue attaches to a removed node and disappears.
    private static void testCancelLastThenEnqueue() {
        RoutineQueue queue = buildExampleQueue();

        RoutineRequest cancelled = queue.cancel(104);
        queue.enqueue(req(105, 5));

        assertEquals("Cancel last - returns 104", 104, idOf(cancelled));
        assertEquals("Cancel last then enqueue - size", 4, queue.size());
        assertEquals("Cancel last then enqueue - new request not lost", "101 102 103 105", drainIds(queue));
    }

    private static void testCancelOnlyElementThenEnqueue() {
        RoutineQueue queue = new RoutineQueue();
        queue.enqueue(req(201, 1));

        RoutineRequest cancelled = queue.cancel(201);

        assertEquals("Cancel only element - returns 201", 201, idOf(cancelled));
        assertTrue("Cancel only element - queue empty", queue.isEmpty());
        assertEquals("Cancel only element - size 0", 0, queue.size());
        assertNull("Cancel only element - peek null", queue.peek());

        queue.enqueue(req(202, 2));
        assertEquals("Cancel only element then enqueue - order", "202", drainIds(queue));
    }

    private static void testCancelMissingId() {
        RoutineQueue queue = buildExampleQueue();

        assertNull("Cancel missing ID - returns null", queue.cancel(999));
        assertEquals("Cancel missing ID - size unchanged", 4, queue.size());
        assertEquals("Cancel missing ID - order unchanged", "101 102 103 104", drainIds(queue));
    }

    // 2 is an arrival number in the queue, but not a request ID.
    private static void testCancelUsesRequestIdNotArrival() {
        RoutineQueue queue = buildExampleQueue();

        assertNull("Cancel by arrival number - not treated as an ID", queue.cancel(2));
        assertEquals("Cancel by arrival number - size unchanged", 4, queue.size());
    }

    private static void testCancelOnEmptyQueue() {
        RoutineQueue queue = new RoutineQueue();

        assertNull("Cancel on empty queue - returns null", queue.cancel(101));
        assertEquals("Cancel on empty queue - size 0", 0, queue.size());
    }

    private static void testCancelSameIdTwice() {
        RoutineQueue queue = buildExampleQueue();

        queue.cancel(102);
        RoutineRequest second = queue.cancel(102);

        assertNull("Cancel same ID twice - second returns null", second);
        assertEquals("Cancel same ID twice - size", 3, queue.size());
    }

    private static void testCancelThenDequeue() {
        RoutineQueue queue = buildExampleQueue();

        queue.cancel(102);

        assertEquals("Cancel then dequeue - first", 101, idOf(queue.dequeue()));
        assertEquals("Cancel then dequeue - second skips cancelled", 103, idOf(queue.dequeue()));
        assertEquals("Cancel then dequeue - size", 1, queue.size());
    }

    // ---------- listing (inspect command, dispatcher skipping) ----------

    private static void testListingInFifoOrder() {
        RoutineQueue queue = buildExampleQueue();

        assertEquals("Listing - FIFO order", "101 102 103 104", listIds(queue.getAllInOrder()));
    }

    private static void testListingDoesNotModifyQueue() {
        RoutineQueue queue = buildExampleQueue();

        queue.getAllInOrder();

        assertEquals("Listing - size unchanged", 4, queue.size());
        assertEquals("Listing - front unchanged", 101, idOf(queue.peek()));
        assertEquals("Listing - queue still drains correctly", "101 102 103 104", drainIds(queue));
    }

    private static void testListingIsACopy() {
        RoutineQueue queue = buildExampleQueue();

        List<RoutineRequest> list = queue.getAllInOrder();
        list.clear();

        assertEquals("Listing - clearing returned list does not affect queue", 4, queue.size());
    }

    private static void testListingEmptyQueue() {
        RoutineQueue queue = new RoutineQueue();

        assertTrue("Listing empty queue - empty list", queue.getAllInOrder().isEmpty());
    }

    // ---------- larger input ----------

    private static void testManyRequestsWithCancellations() {
        RoutineQueue queue = new RoutineQueue();

        for (int i = 1; i <= 30; i++) {
            queue.enqueue(req(1000 + i, i));
        }

        // Cancel every third request: 1003, 1006, ..., 1030 (10 requests)
        for (int i = 3; i <= 30; i += 3) {
            queue.cancel(1000 + i);
        }

        assertEquals("Many requests - size after cancellations", 20, queue.size());

        StringBuilder expected = new StringBuilder();
        for (int i = 1; i <= 30; i++) {
            if (i % 3 != 0) {
                if (expected.length() > 0) {
                    expected.append(" ");
                }
                expected.append(1000 + i);
            }
        }

        assertEquals("Many requests - remaining in FIFO order", expected.toString(), drainIds(queue));
    }

    // ---------- assertions ----------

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
        assertTrue(name, actual == null);
    }

    private static void assertSame(String name, Object expected, Object actual) {
        assertTrue(name, expected == actual);
    }

    private static void assertEquals(String name, Object expected, Object actual) {
        boolean equal = (expected == null) ? actual == null : expected.equals(actual);
        if (!equal) {
            System.out.println("       expected: " + expected + ", actual: " + actual);
        }
        assertTrue(name, equal);
    }

    private static void fail(String name) {
        assertTrue(name, false);
    }
}
