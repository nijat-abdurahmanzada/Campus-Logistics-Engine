package tests;

import java.util.List;
import java.util.NoSuchElementException;
import models.EmergencyRequest;
import structures.EmergencyHeap;

public class EmergencyHeapTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {

        System.out.println("===== EMERGENCY HEAP TESTS =====\n");

        testEmptyHeap();
        testEmptyExtractThrows();
        testInsertNull();
        testSingleElement();
        testPeekDoesNotRemove();
        testUrgencyOrder();
        testTieBrokenByArrivalOrder();
        testAllEqualUrgencies();
        testSpecStyleMixedExample();
        testRemoveRoot();
        testRemoveMiddle();
        testRemoveLastSlot();
        testRemoveMissingId();
        testRemoveFromEmptyHeap();
        testRemoveThenInsert();
        testExtractAndReinsertKeepsOrder();
        testListingInPriorityOrder();
        testListingDoesNotModifyHeap();
        testListingEmptyHeap();
        testManyRequests();

        System.out.println("\n===== TEST SUMMARY =====");
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
        System.out.println("Total: " + (passed + failed));

        if (failed > 0) {
            throw new AssertionError("Some EmergencyHeap tests failed!");
        }

        System.out.println("\nAll EmergencyHeap tests passed!");
    }

    // ---------- helpers ----------

    // IDs are deliberately different from arrival numbers,
    // so a lookup by the wrong field would be caught.
    private static EmergencyRequest req(int id, long arrival, int urgency) {
        return new EmergencyRequest(id, "A", arrival, urgency);
    }

    // Example heap used by several tests:
    // ID 10 (urgency 3, arrival 1), ID 20 (5, 2), ID 30 (5, 4), ID 40 (1, 5)
    // Expected priority order: 20, 30, 10, 40
    private static EmergencyHeap buildExampleHeap() {
        EmergencyHeap heap = new EmergencyHeap();
        heap.insert(req(10, 1, 3));
        heap.insert(req(20, 2, 5));
        heap.insert(req(30, 4, 5));
        heap.insert(req(40, 5, 1));
        return heap;
    }

    // Extracts everything and returns the IDs in extraction order, e.g. "20 30 10 40"
    private static String drainIds(EmergencyHeap heap) {
        StringBuilder sb = new StringBuilder();
        while (!heap.isEmpty()) {
            if (sb.length() > 0) {
                sb.append(" ");
            }
            sb.append(heap.extractMax().getRequestId());
        }
        return sb.toString();
    }

    // Returns the request's ID, or -1 for null, so a wrong result is reported as FAIL instead of crashing
    private static int idOf(EmergencyRequest request) {
        return request == null ? -1 : request.getRequestId();
    }

    private static String listIds(List<EmergencyRequest> list) {
        StringBuilder sb = new StringBuilder();
        for (EmergencyRequest r : list) {
            if (sb.length() > 0) {
                sb.append(" ");
            }
            sb.append(r.getRequestId());
        }
        return sb.toString();
    }

    // ---------- empty / invalid input ----------

    private static void testEmptyHeap() {
        EmergencyHeap heap = new EmergencyHeap();

        assertTrue("Empty heap - isEmpty", heap.isEmpty());
        assertEquals("Empty heap - size", 0, heap.size());
        assertNull("Empty heap - peek returns null", heap.peek());
    }

    private static void testEmptyExtractThrows() {
        EmergencyHeap heap = new EmergencyHeap();

        try {
            heap.extractMax();
            fail("Extract from empty heap - should throw");
        } catch (NoSuchElementException e) {
            assertEquals("Extract from empty heap - message",
                    "No pending emergency requests.", e.getMessage());
        }
    }

    private static void testInsertNull() {
        EmergencyHeap heap = new EmergencyHeap();

        try {
            heap.insert(null);
            fail("Insert null - should throw");
        } catch (IllegalArgumentException e) {
            assertTrue("Insert null - throws IllegalArgumentException", true);
        }

        assertTrue("Insert null - heap still empty", heap.isEmpty());
    }

    // ---------- basic operations ----------

    private static void testSingleElement() {
        EmergencyHeap heap = new EmergencyHeap();
        EmergencyRequest only = req(7, 1, 4);

        heap.insert(only);

        assertEquals("Single element - size", 1, heap.size());
        assertSame("Single element - peek", only, heap.peek());
        assertSame("Single element - extract", only, heap.extractMax());
        assertTrue("Single element - empty after extract", heap.isEmpty());
    }

    private static void testPeekDoesNotRemove() {
        EmergencyHeap heap = buildExampleHeap();

        heap.peek();
        heap.peek();

        assertEquals("Peek does not remove - size", 4, heap.size());
        assertEquals("Peek does not remove - top is ID 20", 20, idOf(heap.peek()));
    }

    // ---------- ordering ----------

    private static void testUrgencyOrder() {
        EmergencyHeap heap = new EmergencyHeap();
        heap.insert(req(101, 1, 3));
        heap.insert(req(102, 2, 5));
        heap.insert(req(103, 3, 1));
        heap.insert(req(104, 4, 4));

        assertEquals("Urgency order - highest first", "102 104 101 103", drainIds(heap));
    }

    private static void testTieBrokenByArrivalOrder() {
        EmergencyHeap heap = new EmergencyHeap();
        // Inserted in the "wrong" order on purpose: the later arrival goes in first.
        heap.insert(req(201, 9, 5));
        heap.insert(req(202, 3, 5));

        assertEquals("Tie - earlier arrival first", "202 201", drainIds(heap));
    }

    private static void testAllEqualUrgencies() {
        EmergencyHeap heap = new EmergencyHeap();
        heap.insert(req(301, 1, 5));
        heap.insert(req(302, 2, 5));
        heap.insert(req(303, 3, 5));
        heap.insert(req(304, 4, 5));

        assertEquals("All equal urgencies - arrival order", "301 302 303 304", drainIds(heap));
    }

    private static void testSpecStyleMixedExample() {
        assertEquals("Mixed urgencies and ties", "20 30 10 40", drainIds(buildExampleHeap()));
    }

    // ---------- remove by ID (CANCEL) ----------

    private static void testRemoveRoot() {
        EmergencyHeap heap = buildExampleHeap();

        EmergencyRequest removed = heap.remove(20);

        assertEquals("Remove root - returns ID 20", 20, idOf(removed));
        assertEquals("Remove root - size", 3, heap.size());
        assertEquals("Remove root - remaining order", "30 10 40", drainIds(heap));
    }

    private static void testRemoveMiddle() {
        EmergencyHeap heap = buildExampleHeap();

        EmergencyRequest removed = heap.remove(10);

        assertEquals("Remove middle - returns ID 10", 10, idOf(removed));
        assertEquals("Remove middle - remaining order", "20 30 40", drainIds(heap));
    }

    private static void testRemoveLastSlot() {
        EmergencyHeap heap = buildExampleHeap();

        EmergencyRequest removed = heap.remove(40);

        assertEquals("Remove last slot - returns ID 40", 40, idOf(removed));
        assertEquals("Remove last slot - remaining order", "20 30 10", drainIds(heap));
    }

    private static void testRemoveMissingId() {
        EmergencyHeap heap = buildExampleHeap();

        // 1 is an arrival number in the heap, but not a request ID.
        assertNull("Remove missing ID - returns null", heap.remove(1));
        assertEquals("Remove missing ID - size unchanged", 4, heap.size());
        assertEquals("Remove missing ID - order unchanged", "20 30 10 40", drainIds(heap));
    }

    private static void testRemoveFromEmptyHeap() {
        EmergencyHeap heap = new EmergencyHeap();

        assertNull("Remove from empty heap - returns null", heap.remove(10));
    }

    private static void testRemoveThenInsert() {
        EmergencyHeap heap = buildExampleHeap();

        heap.remove(20);
        heap.insert(req(50, 6, 5));

        // ID 30 (urgency 5, arrival 4) still beats ID 50 (urgency 5, arrival 6)
        assertEquals("Remove then insert - order", "30 50 10 40", drainIds(heap));
    }

    // Simulates the dispatcher skipping unserviceable requests:
    // take the top two out, then put them back. Order must not change.
    private static void testExtractAndReinsertKeepsOrder() {
        EmergencyHeap heap = buildExampleHeap();

        EmergencyRequest first = heap.extractMax();
        EmergencyRequest second = heap.extractMax();
        heap.insert(second);
        heap.insert(first);

        assertEquals("Extract and reinsert - same order", "20 30 10 40", drainIds(heap));
    }

    // ---------- listing (inspect command) ----------

    private static void testListingInPriorityOrder() {
        EmergencyHeap heap = buildExampleHeap();

        assertEquals("Listing - priority order", "20 30 10 40", listIds(heap.getAllInPriorityOrder()));
    }

    private static void testListingDoesNotModifyHeap() {
        EmergencyHeap heap = buildExampleHeap();

        heap.getAllInPriorityOrder();

        assertEquals("Listing - heap size unchanged", 4, heap.size());
        assertEquals("Listing - heap top unchanged", 20, idOf(heap.peek()));
        assertEquals("Listing - heap still drains correctly", "20 30 10 40", drainIds(heap));
    }

    private static void testListingEmptyHeap() {
        EmergencyHeap heap = new EmergencyHeap();

        assertTrue("Listing empty heap - empty list", heap.getAllInPriorityOrder().isEmpty());
    }

    // ---------- larger input ----------

    private static void testManyRequests() {
        EmergencyHeap heap = new EmergencyHeap();

        // 30 requests in a scrambled order: arrival numbers are a permutation of 0..29,
        // urgencies cycle through 1..5.
        for (int i = 0; i < 30; i++) {
            long arrival = (i * 7) % 30;
            int urgency = (i % 5) + 1;
            heap.insert(req(1000 + i, arrival, urgency));
        }

        assertEquals("Many requests - size", 30, heap.size());

        boolean ordered = true;
        EmergencyRequest previous = heap.extractMax();
        int count = 1;

        while (!heap.isEmpty()) {
            EmergencyRequest current = heap.extractMax();
            count++;

            boolean correct = previous.getUrgency() > current.getUrgency()
                    || (previous.getUrgency() == current.getUrgency()
                            && previous.getArrivalOrder() < current.getArrivalOrder());

            if (!correct) {
                ordered = false;
            }
            previous = current;
        }

        assertEquals("Many requests - all extracted", 30, count);
        assertTrue("Many requests - every pair in priority order", ordered);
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