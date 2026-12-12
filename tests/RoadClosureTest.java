package tests;

import cli.CommandHandler;
import graph.Dijkstra;
import graph.Graph;
import graph.PathResult;

import java.util.List;

public class RoadClosureTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {

        System.out.println("===== ROAD CLOSURE TESTS (bonus B-2) =====\n");

        run("testCloseChangesRoute", RoadClosureTest::testCloseChangesRoute);
        run("testCloseMakesDestinationUnreachable", RoadClosureTest::testCloseMakesDestinationUnreachable);
        run("testReopenRestoresShortestRoute", RoadClosureTest::testReopenRestoresShortestRoute);
        run("testClosedRoadWorksBothDirections", RoadClosureTest::testClosedRoadWorksBothDirections);
        run("testCloseReopenErrors", RoadClosureTest::testCloseReopenErrors);
        run("testWeightUpdateKeepsRoadClosed", RoadClosureTest::testWeightUpdateKeepsRoadClosed);
        run("testCommandsRouteAfterClosure", RoadClosureTest::testCommandsRouteAfterClosure);
        run("testDispatchSkipsUnreachableRequest", RoadClosureTest::testDispatchSkipsUnreachableRequest);
        run("testClosuresAreInAuditLog", RoadClosureTest::testClosuresAreInAuditLog);
        run("testMalformedCloseReopen", RoadClosureTest::testMalformedCloseReopen);

        System.out.println("\n===== TEST SUMMARY =====");
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
        System.out.println("Total: " + (passed + failed));

        if (failed > 0) {
            throw new AssertionError("Some road closure tests failed!");
        }

        System.out.println("\nAll road closure tests passed!");
    }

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

    // Reference map from the specification: A-B 2, B-C 3, A-C 8, C-D 2, B-D 7.
    private static Graph referenceGraph() {
        Graph g = new Graph();
        for (String v : new String[] { "A", "B", "C", "D" }) {
            g.addVertex(v);
        }
        g.addEdge("A", "B", 2);
        g.addEdge("B", "C", 3);
        g.addEdge("A", "C", 8);
        g.addEdge("C", "D", 2);
        g.addEdge("B", "D", 7);
        return g;
    }

    private static CommandHandler referenceHandler() {
        CommandHandler h = new CommandHandler();
        h.execute("BUILDING A");
        h.execute("BUILDING B");
        h.execute("BUILDING C");
        h.execute("BUILDING D");
        h.execute("ROAD A B 2");
        h.execute("ROAD B C 3");
        h.execute("ROAD A C 8");
        h.execute("ROAD C D 2");
        h.execute("ROAD B D 7");
        return h;
    }

    private static boolean throwsIllegalArgument(Runnable action) {
        try {
            action.run();
            return false;
        } catch (IllegalArgumentException e) {
            return e.getMessage() != null && !e.getMessage().isBlank();
        }
    }

    // =====================================================================
    // Graph + Dijkstra level
    // =====================================================================

    private static void testCloseChangesRoute() {
        Graph g = referenceGraph();

        PathResult before = Dijkstra.findShortestPath(g, "A", "D");
        assertEquals("open map: path", List.of("A", "B", "C", "D"), before.getPath());
        assertEquals("open map: cost", 7, before.getTotalCost());

        g.closeRoad("B", "C");

        PathResult after = Dijkstra.findShortestPath(g, "A", "D");
        assertEquals("B-C closed: path", List.of("A", "B", "D"), after.getPath());
        assertEquals("B-C closed: cost", 9, after.getTotalCost());
        assertTrue("B-C closed: isRoadClosed", g.isRoadClosed("B", "C"));
    }

    private static void testCloseMakesDestinationUnreachable() {
        Graph g = referenceGraph();

        g.closeRoad("B", "D");
        g.closeRoad("C", "D");

        PathResult result = Dijkstra.findShortestPath(g, "A", "D");
        assertTrue("D cut off: not reachable", !result.isReachable());
        assertTrue("D cut off: empty path", result.getPath().isEmpty());

        // Other vertices are still reachable.
        assertTrue("C still reachable", Dijkstra.findShortestPath(g, "A", "C").isReachable());
    }

    private static void testReopenRestoresShortestRoute() {
        Graph g = referenceGraph();

        g.closeRoad("B", "C");
        g.closeRoad("B", "D");
        assertEquals("two roads closed: cost", 10,
                Dijkstra.findShortestPath(g, "A", "D").getTotalCost());

        g.reopenRoad("B", "C");
        PathResult r1 = Dijkstra.findShortestPath(g, "A", "D");
        assertEquals("B-C reopened: path", List.of("A", "B", "C", "D"), r1.getPath());
        assertEquals("B-C reopened: cost", 7, r1.getTotalCost());

        g.reopenRoad("B", "D");
        assertTrue("B-D reopened: isRoadClosed false", !g.isRoadClosed("B", "D"));
        assertEquals("all reopened: cost", 7,
                Dijkstra.findShortestPath(g, "A", "D").getTotalCost());
    }

    private static void testClosedRoadWorksBothDirections() {
        Graph g = referenceGraph();

        // Argument order must not matter.
        g.closeRoad("C", "B");
        assertTrue("closed as C-B: B-C is closed", g.isRoadClosed("B", "C"));
        assertEquals("D to A avoids closed road: cost", 9,
                Dijkstra.findShortestPath(g, "D", "A").getTotalCost());

        g.reopenRoad("B", "C");
        assertTrue("reopened as B-C: C-B is open", !g.isRoadClosed("C", "B"));
    }

    private static void testCloseReopenErrors() {
        Graph g = referenceGraph();
        g.addVertex("E"); // building with no roads

        assertTrue("close unknown building", throwsIllegalArgument(() -> g.closeRoad("A", "Z")));
        assertTrue("close unknown building (first arg)", throwsIllegalArgument(() -> g.closeRoad("Z", "A")));
        assertTrue("close nonexistent road", throwsIllegalArgument(() -> g.closeRoad("A", "D")));
        assertTrue("close road to isolated building", throwsIllegalArgument(() -> g.closeRoad("A", "E")));
        assertTrue("close blank name", throwsIllegalArgument(() -> g.closeRoad(" ", "A")));
        assertTrue("close null name", throwsIllegalArgument(() -> g.closeRoad(null, "A")));
        assertTrue("reopen road that is not closed", throwsIllegalArgument(() -> g.reopenRoad("A", "B")));
        assertTrue("reopen nonexistent road", throwsIllegalArgument(() -> g.reopenRoad("A", "D")));

        g.closeRoad("A", "B");
        assertTrue("close road twice", throwsIllegalArgument(() -> g.closeRoad("A", "B")));
        assertTrue("close road twice (reverse)", throwsIllegalArgument(() -> g.closeRoad("B", "A")));

        // A failed command must not change the graph.
        assertTrue("A-B still closed after failed commands", g.isRoadClosed("A", "B"));
        assertTrue("A-C untouched", !g.isRoadClosed("A", "C"));
    }

    private static void testWeightUpdateKeepsRoadClosed() {
        Graph g = referenceGraph();

        g.closeRoad("B", "C");
        g.addEdge("B", "C", 1); // ROAD on an existing road only updates the weight

        assertTrue("weight update: still closed", g.isRoadClosed("B", "C"));
        assertEquals("weight update: route still avoids B-C", 9,
                Dijkstra.findShortestPath(g, "A", "D").getTotalCost());

        g.reopenRoad("B", "C");
        // A-B 2 + B-C 1 + C-D 2 = 5
        assertEquals("reopened with new weight: cost", 5,
                Dijkstra.findShortestPath(g, "A", "D").getTotalCost());
    }

    // =====================================================================
    // Command level (CommandHandler)
    // =====================================================================

    private static void testCommandsRouteAfterClosure() {
        CommandHandler h = referenceHandler();

        assertEquals("ROUTE before", "Route A to D: A-B-C-D. Cost: 7.", h.execute("ROUTE A D"));
        assertEquals("CLOSE B C", "Road B-C closed.", h.execute("CLOSE B C"));
        assertEquals("ROUTE after CLOSE", "Route A to D: A-B-D. Cost: 9.", h.execute("ROUTE A D"));

        h.execute("CLOSE B D");
        h.execute("CLOSE C D");
        assertEquals("ROUTE unreachable", "No route from A to D.", h.execute("ROUTE A D"));

        assertEquals("REOPEN C D", "Road C-D reopened.", h.execute("REOPEN C D"));
        assertEquals("ROUTE via A-C", "Route A to D: A-C-D. Cost: 10.", h.execute("ROUTE A D"));

        h.execute("REOPEN B C");
        assertEquals("ROUTE restored", "Route A to D: A-B-C-D. Cost: 7.", h.execute("ROUTE A D"));

        // Case-insensitive commands, like the other commands.
        assertEquals("lowercase close", "Road A-B closed.", h.execute("close A B"));

        // Error messages.
        assertEquals("CLOSE twice", "ERROR: Road A-B is already closed.", h.execute("CLOSE A B"));
        assertEquals("REOPEN open road", "ERROR: Road A-C is not closed.", h.execute("REOPEN A C"));
        assertEquals("CLOSE no road", "ERROR: No road between A and D.", h.execute("CLOSE A D"));
        assertEquals("CLOSE unknown", "ERROR: Unknown building Z.", h.execute("CLOSE A Z"));

        // ROAD on a closed road keeps it closed and says so.
        String update = h.execute("ROAD A B 5");
        assertTrue("ROAD on closed road mentions closed", update.contains("still closed"));
    }

    private static void testDispatchSkipsUnreachableRequest() {
        CommandHandler h = referenceHandler();
        h.execute("VEHICLE V1 A BOTH");
        h.execute("BUILDING E");
        h.execute("ROAD D E 1");
        h.execute("EMERGENCY E1 E 5");
        h.execute("PACKAGE P1 C Books");
        h.execute("ROUTINE R2 P1");

        // E is reachable only through D, so closing D-E strands E1 but not R2 (request
        // IDs are shared between R and E).
        h.execute("CLOSE D E");
        String first = h.execute("DISPATCH");
        assertTrue("unreachable emergency skipped, routine served", first.startsWith("R2 assigned to V1"));

        // E1 stays pending after being skipped.
        assertTrue("E1 still pending", h.execute("SHOW_REQUEST E1").toLowerCase().contains("pending"));

        h.execute("COMPLETE R2");
        assertEquals("nothing serviceable while D-E closed", "No assignment possible.", h.execute("DISPATCH"));

        h.execute("REOPEN D E");
        String second = h.execute("DISPATCH");
        assertTrue("E1 served after reopen", second.startsWith("E1 assigned to V1"));
    }

    private static void testClosuresAreInAuditLog() {
        CommandHandler h = referenceHandler();
        h.execute("CLOSE B C");
        h.execute("CLOSE B C"); // error, must also be logged
        h.execute("REOPEN B C");

        String log = h.execute("LOG");
        assertTrue("log has CLOSE success", log.contains("CLOSE B C -> Road B-C closed."));
        assertTrue("log has CLOSE error", log.contains("CLOSE B C -> ERROR: Road B-C is already closed."));
        assertTrue("log has REOPEN", log.contains("REOPEN B C -> Road B-C reopened."));
    }

    private static void testMalformedCloseReopen() {
        CommandHandler h = referenceHandler();

        assertTrue("CLOSE without args", h.execute("CLOSE").startsWith("ERROR: Usage: CLOSE"));
        assertTrue("CLOSE one arg", h.execute("CLOSE A").startsWith("ERROR: Usage: CLOSE"));
        assertTrue("REOPEN without args", h.execute("REOPEN").startsWith("ERROR: Usage: REOPEN"));
        assertTrue("REOPEN one arg", h.execute("REOPEN A").startsWith("ERROR: Usage: REOPEN"));
        assertTrue("HELP lists CLOSE and REOPEN",
                h.execute("HELP").contains("CLOSE <from> <to>") && h.execute("HELP").contains("REOPEN <from> <to>"));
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

    private static void assertEquals(String name, Object expected, Object actual) {
        boolean equal = (expected == null) ? actual == null : expected.equals(actual);
        if (!equal) {
            System.out.println("       expected: " + expected);
            System.out.println("       actual:   " + actual);
        }
        assertTrue(name, equal);
    }
}