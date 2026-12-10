
package tests;

import graph.Dijkstra;
import graph.Graph;
import graph.PathResult;

import java.util.List;

public class DijkstraTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {

        System.out.println("===== DIJKSTRA TESTS =====\n");

        testReferenceScenario();
        testDirectPath();
        testSameStartAndDestination();
        testUnreachableDestination();
        testAlternativeShorterPath();
        testDifferentStartingVertex();
        testUndirectedGraph();
        testNullGraph();
        testNullStart();
        testNullDestination();
        testBlankStart();
        testBlankDestination();
        testNonExistingStart();
        testNonExistingDestination();

        System.out.println("\n===== TEST SUMMARY =====");
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
        System.out.println("Total: " + (passed + failed));

        if (failed > 0) {
            throw new AssertionError("Some Dijkstra tests failed!");
        }

        System.out.println("\nAll Dijkstra tests passed!");
    }

    // 1. Reference scenario from project specification
    private static void testReferenceScenario() {

        Graph graph = createReferenceGraph();

        PathResult result =
                Dijkstra.findShortestPath(graph, "A", "D");

        assertPath(
                "Reference scenario",
                result,
                List.of("A", "B", "C", "D"),
                7
        );
    }

    // 2. Direct path
    private static void testDirectPath() {

        Graph graph = new Graph();

        graph.addVertex("A");
        graph.addVertex("B");
        graph.addVertex("C");

        graph.addEdge("A", "B", 5);
        graph.addEdge("A", "C", 10);

        PathResult result =
                Dijkstra.findShortestPath(graph, "A", "B");

        assertPath(
                "Direct path",
                result,
                List.of("A", "B"),
                5
        );
    }

    // 3. Start and destination are the same
    private static void testSameStartAndDestination() {

        Graph graph = createReferenceGraph();

        PathResult result =
                Dijkstra.findShortestPath(graph, "A", "A");

        assertPath(
                "Same start and destination",
                result,
                List.of("A"),
                0
        );
    }

    // 4. Destination is unreachable
    private static void testUnreachableDestination() {

        Graph graph = new Graph();

        graph.addVertex("A");
        graph.addVertex("B");
        graph.addVertex("C");

        graph.addEdge("A", "B", 5);

        PathResult result =
                Dijkstra.findShortestPath(graph, "A", "C");

        assertPath(
                "Unreachable destination",
                result,
                List.of(),
                0
        );

        assertFalse(
                "Unreachable destination status",
                result.isReachable()
        );
    }

    // 5. A longer path is discovered before a shorter one
    private static void testAlternativeShorterPath() {

        Graph graph = new Graph();

        graph.addVertex("A");
        graph.addVertex("B");
        graph.addVertex("C");
        graph.addVertex("D");

        graph.addEdge("A", "B", 10);
        graph.addEdge("A", "C", 2);
        graph.addEdge("C", "B", 3);
        graph.addEdge("B", "D", 2);

        PathResult result =
                Dijkstra.findShortestPath(graph, "A", "D");

        assertPath(
                "Alternative shorter path",
                result,
                List.of("A", "C", "B", "D"),
                7
        );
    }

    // 6. Starting from a different vertex
    private static void testDifferentStartingVertex() {

        Graph graph = createReferenceGraph();

        PathResult result =
                Dijkstra.findShortestPath(graph, "D", "A");

        assertPath(
                "Different starting vertex",
                result,
                List.of("D", "C", "B", "A"),
                7
        );
    }

    // 7. Graph edges are undirected
    private static void testUndirectedGraph() {

        Graph graph = new Graph();

        graph.addVertex("A");
        graph.addVertex("B");

        graph.addEdge("A", "B", 4);

        PathResult result =
                Dijkstra.findShortestPath(graph, "B", "A");

        assertPath(
                "Undirected graph",
                result,
                List.of("B", "A"),
                4
        );
    }

    // 8. Null graph
    private static void testNullGraph() {

        assertThrows(
                "Null graph",
                () -> Dijkstra.findShortestPath(null, "A", "B")
        );
    }

    // 9. Null start
    private static void testNullStart() {

        Graph graph = createReferenceGraph();

        assertThrows(
                "Null start",
                () -> Dijkstra.findShortestPath(graph, null, "B")
        );
    }

    // 10. Null destination
    private static void testNullDestination() {

        Graph graph = createReferenceGraph();

        assertThrows(
                "Null destination",
                () -> Dijkstra.findShortestPath(graph, "A", null)
        );
    }

    // 11. Blank start
    private static void testBlankStart() {

        Graph graph = createReferenceGraph();

        assertThrows(
                "Blank start",
                () -> Dijkstra.findShortestPath(graph, "   ", "B")
        );
    }

    // 12. Blank destination
    private static void testBlankDestination() {

        Graph graph = createReferenceGraph();

        assertThrows(
                "Blank destination",
                () -> Dijkstra.findShortestPath(graph, "A", "   ")
        );
    }

    // 13. Start vertex does not exist
    private static void testNonExistingStart() {

        Graph graph = createReferenceGraph();

        assertThrows(
                "Non-existing start",
                () -> Dijkstra.findShortestPath(graph, "X", "B")
        );
    }

    // 14. Destination vertex does not exist
    private static void testNonExistingDestination() {

        Graph graph = createReferenceGraph();

        assertThrows(
                "Non-existing destination",
                () -> Dijkstra.findShortestPath(graph, "A", "X")
        );
    }

    // Helper: create reference graph
    private static Graph createReferenceGraph() {

        Graph graph = new Graph();

        graph.addVertex("A");
        graph.addVertex("B");
        graph.addVertex("C");
        graph.addVertex("D");

        graph.addEdge("A", "B", 2);
        graph.addEdge("B", "C", 3);
        graph.addEdge("A", "C", 8);
        graph.addEdge("C", "D", 2);
        graph.addEdge("B", "D", 7);

        return graph;
    }

    // Helper: compare expected path and cost
    private static void assertPath(
            String testName,
            PathResult result,
            List<String> expectedPath,
            int expectedCost) {

        boolean pathCorrect =
                result.getPath().equals(expectedPath);

        boolean costCorrect =
                result.getTotalCost() == expectedCost;

        boolean reachableCorrect =
                result.isReachable() == !expectedPath.isEmpty();

        if (pathCorrect && costCorrect && reachableCorrect) {
            passed++;
            System.out.println("[PASS] " + testName);
        } else {
            failed++;
            System.out.println("[FAIL] " + testName);

            System.out.println("Expected path: " + expectedPath);
            System.out.println("Actual path:   " + result.getPath());

            System.out.println("Expected cost: " + expectedCost);
            System.out.println("Actual cost:   " + result.getTotalCost());
        }
    }

    // Helper: check whether an exception is thrown
    private static void assertThrows(
            String testName,
            Runnable operation) {

        try {
            operation.run();

            failed++;
            System.out.println("[FAIL] " + testName);
            System.out.println("Expected IllegalArgumentException");

        } catch (IllegalArgumentException e) {

            passed++;
            System.out.println("[PASS] " + testName);
        }
    }

    // Helper: assert false
    private static void assertFalse(
            String testName,
            boolean actual) {

        if (!actual) {
            passed++;
            System.out.println("[PASS] " + testName);
        } else {
            failed++;
            System.out.println("[FAIL] " + testName);
        }
    }
}
