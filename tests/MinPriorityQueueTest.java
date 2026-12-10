
package tests;

import graph.MinPriorityQueue;
import java.util.NoSuchElementException;

public class MinPriorityQueueTest {

    public static void main(String[] args) {
        testMinPriorityQueue();
        testEmptyQueueException();

        System.out.println("All MinPriorityQueue tests passed!");
    }

    private static void testMinPriorityQueue() {
        MinPriorityQueue queue = new MinPriorityQueue();

        // Test 1: Empty queue
        assertTrue(queue.isEmpty(), "New queue should be empty");

        // Test 2: Insert elements
        queue.insert(new MinPriorityQueue.Node("A", 8));
        queue.insert(new MinPriorityQueue.Node("B", 4));
        queue.insert(new MinPriorityQueue.Node("C", 10));
        queue.insert(new MinPriorityQueue.Node("D", 2));

        assertEquals(4, queue.size(), "Queue size should be 4");

        // Test 3: Extract minimum elements
        assertEquals(2, queue.extractMin().getDistance(), "First minimum");
        assertEquals(4, queue.extractMin().getDistance(), "Second minimum");
        assertEquals(8, queue.extractMin().getDistance(), "Third minimum");
        assertEquals(10, queue.extractMin().getDistance(), "Fourth minimum");

        // Test 4: Queue should be empty
        assertTrue(queue.isEmpty(), "Queue should be empty after extraction");
    }

    private static void testEmptyQueueException() {
        MinPriorityQueue queue = new MinPriorityQueue();

        try {
            queue.extractMin();
            throw new AssertionError("Expected NoSuchElementException");
        } catch (NoSuchElementException e) {
            System.out.println("Empty queue exception test passed");
        }
    }

    private static void assertEquals(int expected, int actual, String message) {
        if (expected != actual) {
            throw new AssertionError(
                    message + ": expected " + expected + ", but got " + actual);
        }
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
