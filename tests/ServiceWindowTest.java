package tests;

import cli.CommandHandler;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import models.ServiceWindow;
import structures.WindowScheduler;

public class ServiceWindowTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {

        System.out.println("===== SERVICE WINDOW TESTS (bonus B-4) =====\n");

        run("testClassicExample", ServiceWindowTest::testClassicExample);
        run("testGreedyBeatsLongestFirst", ServiceWindowTest::testGreedyBeatsLongestFirst);
        run("testEndpointRule", ServiceWindowTest::testEndpointRule);
        run("testTieRuleSmallerIdWins", ServiceWindowTest::testTieRuleSmallerIdWins);
        run("testInputOrderDoesNotMatter", ServiceWindowTest::testInputOrderDoesNotMatter);
        run("testEmptySingleAndAllOverlapping", ServiceWindowTest::testEmptySingleAndAllOverlapping);
        run("testOnlyOneVehicleIsScheduled", ServiceWindowTest::testOnlyOneVehicleIsScheduled);
        run("testSelectionIsOptimalAgainstBruteForce", ServiceWindowTest::testSelectionIsOptimalAgainstBruteForce);
        run("testServiceWindowValidation", ServiceWindowTest::testServiceWindowValidation);
        run("testSchedulerAddRemoveFind", ServiceWindowTest::testSchedulerAddRemoveFind);
        run("testCommands", ServiceWindowTest::testCommands);
        run("testCommandErrors", ServiceWindowTest::testCommandErrors);
        run("testRemoveVehicleRemovesItsWindows", ServiceWindowTest::testRemoveVehicleRemovesItsWindows);
        run("testWindowCommandsInAuditLog", ServiceWindowTest::testWindowCommandsInAuditLog);

        System.out.println("\n===== TEST SUMMARY =====");
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
        System.out.println("Total: " + (passed + failed));

        if (failed > 0) {
            throw new AssertionError("Some service window tests failed!");
        }

        System.out.println("\nAll service window tests passed!");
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

    private static WindowScheduler schedulerWith(int vehicleId, int[][] intervals) {
        WindowScheduler scheduler = new WindowScheduler();
        for (int i = 0; i < intervals.length; i++) {
            scheduler.add(new ServiceWindow(i + 1, vehicleId, intervals[i][0], intervals[i][1]));
        }
        return scheduler;
    }

    private static List<Integer> ids(List<ServiceWindow> windows) {
        List<Integer> result = new ArrayList<>();
        for (ServiceWindow window : windows) {
            result.add(window.getWindowId());
        }
        return result;
    }

    private static boolean throwsIllegalArgument(Runnable action) {
        try {
            action.run();
            return false;
        } catch (IllegalArgumentException e) {
            return e.getMessage() != null && !e.getMessage().isBlank();
        }
    }

    private static CommandHandler handlerWithVehicles() {
        CommandHandler h = new CommandHandler();
        h.execute("BUILDING A");
        h.execute("VEHICLE V1 A BOTH");
        h.execute("VEHICLE V2 A BOTH");
        return h;
    }

    // =====================================================================
    // Scheduler level
    // =====================================================================

    private static void testClassicExample() {
        // 11 windows; the maximum set of non-overlapping windows has size 4.
        int[][] data = { { 1, 4 }, { 3, 5 }, { 0, 6 }, { 5, 7 }, { 3, 9 }, { 5, 9 },
                { 6, 10 }, { 8, 11 }, { 8, 12 }, { 2, 14 }, { 12, 16 } };
        WindowScheduler scheduler = schedulerWith(1, data);

        List<ServiceWindow> selected = scheduler.select(1);
        assertEquals("classic example: selected IDs", List.of(1, 4, 8, 11), ids(selected));
        assertEquals("classic example: count", 4, selected.size());
    }

    private static void testGreedyBeatsLongestFirst() {
        // Picking the longest window first would give only 1; earliest finish gives 3.
        WindowScheduler scheduler = schedulerWith(1, new int[][] { { 0, 10 }, { 1, 2 }, { 3, 4 }, { 5, 6 } });
        assertEquals("long window skipped", List.of(2, 3, 4), ids(scheduler.select(1)));
    }

    private static void testEndpointRule() {
        // Touching endpoints are compatible: [1-3] then [3-5].
        WindowScheduler touching = schedulerWith(1, new int[][] { { 1, 3 }, { 3, 5 } });
        assertEquals("touching windows both selected", List.of(1, 2), ids(touching.select(1)));

        // One unit of overlap is a conflict: [1-4] and [3-5].
        WindowScheduler overlapping = schedulerWith(1, new int[][] { { 1, 4 }, { 3, 5 } });
        assertEquals("overlapping windows: only earliest finish", List.of(1), ids(overlapping.select(1)));

        assertTrue("overlaps(): touching is false",
                !new ServiceWindow(1, 1, 1, 3).overlaps(new ServiceWindow(2, 1, 3, 5)));
        assertTrue("overlaps(): shared time is true",
                new ServiceWindow(1, 1, 1, 4).overlaps(new ServiceWindow(2, 1, 3, 5)));
    }

    private static void testTieRuleSmallerIdWins() {
        // W1 [2-5] and W2 [1-5] finish together: the smaller ID (W1) is selected.
        WindowScheduler scheduler = new WindowScheduler();
        scheduler.add(new ServiceWindow(2, 1, 1, 5));
        scheduler.add(new ServiceWindow(1, 1, 2, 5));
        scheduler.add(new ServiceWindow(3, 1, 5, 8));
        assertEquals("tie on end time: smaller ID selected", List.of(1, 3), ids(scheduler.select(1)));

        // Identical intervals with different IDs.
        WindowScheduler identical = new WindowScheduler();
        identical.add(new ServiceWindow(7, 1, 1, 3));
        identical.add(new ServiceWindow(4, 1, 1, 3));
        assertEquals("identical intervals: smaller ID selected", List.of(4), ids(identical.select(1)));
    }

    private static void testInputOrderDoesNotMatter() {
        int[][] data = { { 1, 4 }, { 3, 5 }, { 0, 6 }, { 5, 7 }, { 3, 9 }, { 5, 9 },
                { 6, 10 }, { 8, 11 }, { 8, 12 }, { 2, 14 }, { 12, 16 } };

        WindowScheduler forward = new WindowScheduler();
        WindowScheduler backward = new WindowScheduler();
        for (int i = 0; i < data.length; i++) {
            forward.add(new ServiceWindow(i + 1, 1, data[i][0], data[i][1]));
        }
        for (int i = data.length - 1; i >= 0; i--) {
            backward.add(new ServiceWindow(i + 1, 1, data[i][0], data[i][1]));
        }

        assertEquals("reverse insertion order: same result", ids(forward.select(1)), ids(backward.select(1)));
    }

    private static void testEmptySingleAndAllOverlapping() {
        WindowScheduler scheduler = new WindowScheduler();
        assertTrue("no windows: empty selection", scheduler.select(1).isEmpty());

        scheduler.add(new ServiceWindow(1, 1, 4, 9));
        assertEquals("single window selected", List.of(1), ids(scheduler.select(1)));

        WindowScheduler all = schedulerWith(1, new int[][] { { 0, 10 }, { 2, 8 }, { 4, 12 }, { 1, 9 } });
        assertEquals("all overlapping: exactly one selected", 1, all.select(1).size());
        assertEquals("all overlapping: earliest finish", List.of(2), ids(all.select(1)));
    }

    private static void testOnlyOneVehicleIsScheduled() {
        WindowScheduler scheduler = new WindowScheduler();
        scheduler.add(new ServiceWindow(1, 1, 1, 3));
        scheduler.add(new ServiceWindow(2, 2, 2, 4)); // overlaps in time, but another vehicle
        scheduler.add(new ServiceWindow(3, 1, 3, 5));

        assertEquals("V1 windows only", List.of(1, 3), ids(scheduler.select(1)));
        assertEquals("V2 windows only", List.of(2), ids(scheduler.select(2)));
        assertTrue("unknown vehicle: empty", scheduler.select(99).isEmpty());
    }

    private static void testSelectionIsOptimalAgainstBruteForce() {
        Random random = new Random(2304); // fixed seed: repeatable
        boolean allOptimal = true;
        boolean allValid = true;

        for (int trial = 0; trial < 200; trial++) {
            int n = 1 + random.nextInt(10);
            int[][] data = new int[n][2];
            for (int i = 0; i < n; i++) {
                int start = random.nextInt(20);
                data[i][0] = start;
                data[i][1] = start + 1 + random.nextInt(8);
            }

            WindowScheduler scheduler = schedulerWith(1, data);
            List<ServiceWindow> selected = scheduler.select(1);

            if (selected.size() != bruteForceMax(data)) {
                allOptimal = false;
            }
            for (int i = 0; i < selected.size(); i++) {
                for (int j = i + 1; j < selected.size(); j++) {
                    if (selected.get(i).overlaps(selected.get(j))) {
                        allValid = false;
                    }
                }
            }
        }

        assertTrue("200 random sets: greedy count equals brute-force maximum", allOptimal);
        assertTrue("200 random sets: selected windows never overlap", allValid);
    }

    // Tries every subset (n <= 10) and returns the biggest non-overlapping one.
    private static int bruteForceMax(int[][] data) {
        int n = data.length;
        int best = 0;

        for (int mask = 1; mask < (1 << n); mask++) {
            boolean ok = true;
            int count = 0;

            for (int i = 0; i < n && ok; i++) {
                if ((mask & (1 << i)) == 0) {
                    continue;
                }
                count++;
                for (int j = i + 1; j < n; j++) {
                    if ((mask & (1 << j)) != 0 && data[i][0] < data[j][1] && data[j][0] < data[i][1]) {
                        ok = false;
                        break;
                    }
                }
            }

            if (ok && count > best) {
                best = count;
            }
        }

        return best;
    }

    private static void testServiceWindowValidation() {
        assertTrue("zero-length window rejected", throwsIllegalArgument(() -> new ServiceWindow(1, 1, 5, 5)));
        assertTrue("end before start rejected", throwsIllegalArgument(() -> new ServiceWindow(1, 1, 7, 3)));
        assertTrue("negative start rejected", throwsIllegalArgument(() -> new ServiceWindow(1, 1, -1, 3)));
        assertTrue("window ID 0 rejected", throwsIllegalArgument(() -> new ServiceWindow(0, 1, 1, 3)));
        assertTrue("vehicle ID 0 rejected", throwsIllegalArgument(() -> new ServiceWindow(1, 0, 1, 3)));
        assertTrue("null window rejected", throwsIllegalArgument(() -> new WindowScheduler().add(null)));
        assertEquals("toString", "W2 [1-3]", new ServiceWindow(2, 1, 1, 3).toString());
    }

    private static void testSchedulerAddRemoveFind() {
        WindowScheduler scheduler = new WindowScheduler();

        assertTrue("add W1", scheduler.add(new ServiceWindow(1, 1, 1, 3)));
        assertTrue("duplicate ID rejected", !scheduler.add(new ServiceWindow(1, 2, 5, 9)));
        assertEquals("size after duplicate", 1, scheduler.size());
        assertTrue("find existing", scheduler.find(1) != null);
        assertTrue("find missing", scheduler.find(9) == null);
        assertTrue("remove missing", !scheduler.remove(9));
        assertTrue("remove existing", scheduler.remove(1));
        assertEquals("size after remove", 0, scheduler.size());

        scheduler.add(new ServiceWindow(1, 1, 1, 3));
        scheduler.add(new ServiceWindow(2, 2, 1, 3));
        scheduler.add(new ServiceWindow(3, 1, 4, 6));
        assertEquals("removeAllForVehicle count", 2, scheduler.removeAllForVehicle(1));
        assertEquals("other vehicle's window remains", 1, scheduler.size());
    }

    // =====================================================================
    // Command level
    // =====================================================================

    private static void testCommands() {
        CommandHandler h = handlerWithVehicles();

        assertEquals("WINDOW", "Window W1 [1-3] added for V1.", h.execute("WINDOW V1 W1 1 3"));
        h.execute("WINDOW V1 W2 3 5");
        h.execute("WINDOW V1 W3 2 6");

        assertEquals("WINDOWS",
                "Service windows of V1 (3):\n  W1 [1-3]\n  W2 [3-5]\n  W3 [2-6]", h.execute("WINDOWS V1"));
        assertEquals("SCHEDULE",
                "Schedule for V1: 2 of 3 windows selected.\n  W1 [1-3]\n  W2 [3-5]", h.execute("SCHEDULE V1"));

        assertEquals("REMOVE_WINDOW", "Window W2 removed.", h.execute("REMOVE_WINDOW W2"));
        assertEquals("SCHEDULE after removal",
                "Schedule for V1: 1 of 2 windows selected.\n  W1 [1-3]", h.execute("SCHEDULE V1"));

        assertEquals("WINDOWS for vehicle with none", "V2 has no service windows.", h.execute("WINDOWS V2"));
        assertEquals("SCHEDULE for vehicle with none", "V2 has no service windows.", h.execute("SCHEDULE V2"));

        // Bare numbers and lowercase work like the other ID commands.
        assertEquals("bare IDs, lowercase command", "Window W9 [1-2] added for V2.", h.execute("window 2 9 1 2"));
        assertTrue("HELP lists window commands",
                h.execute("HELP").contains("WINDOW <vehicleId> <windowId> <start> <end>")
                        && h.execute("HELP").contains("SCHEDULE <vehicleId>"));
    }

    private static void testCommandErrors() {
        CommandHandler h = handlerWithVehicles();
        h.execute("WINDOW V1 W1 1 3");

        assertEquals("duplicate window ID", "ERROR: Window W1 already exists.", h.execute("WINDOW V1 W1 4 6"));
        assertEquals("duplicate window ID on another vehicle", "ERROR: Window W1 already exists.",
                h.execute("WINDOW V2 W1 4 6"));
        assertEquals("unknown vehicle", "ERROR: Vehicle V9 does not exist.", h.execute("WINDOW V9 W2 1 3"));
        assertEquals("zero-length", "ERROR: Window end must be greater than its start.", h.execute("WINDOW V1 W2 4 4"));
        assertEquals("end before start", "ERROR: Window end must be greater than its start.",
                h.execute("WINDOW V1 W2 6 4"));
        assertEquals("negative start", "ERROR: Window start cannot be negative.", h.execute("WINDOW V1 W2 -2 4"));
        assertEquals("non-numeric start", "ERROR: Start must be a whole number, not x.", h.execute("WINDOW V1 W2 x 4"));
        assertEquals("non-numeric end", "ERROR: End must be a whole number, not y.", h.execute("WINDOW V1 W2 1 y"));
        assertTrue("wrong ID prefix", h.execute("WINDOW V1 R2 1 4").startsWith("ERROR: Invalid ID"));
        assertTrue("missing args", h.execute("WINDOW V1 W2 1").startsWith("ERROR: Usage: WINDOW"));
        assertTrue("SCHEDULE without args", h.execute("SCHEDULE").startsWith("ERROR: Usage: SCHEDULE"));
        assertTrue("WINDOWS without args", h.execute("WINDOWS").startsWith("ERROR: Usage: WINDOWS"));
        assertTrue("REMOVE_WINDOW without args", h.execute("REMOVE_WINDOW").startsWith("ERROR: Usage: REMOVE_WINDOW"));
        assertEquals("SCHEDULE unknown vehicle", "ERROR: Vehicle V9 does not exist.", h.execute("SCHEDULE V9"));
        assertEquals("WINDOWS unknown vehicle", "ERROR: Vehicle V9 does not exist.", h.execute("WINDOWS V9"));
        assertEquals("REMOVE_WINDOW missing", "ERROR: Window W42 does not exist.", h.execute("REMOVE_WINDOW W42"));

        // None of the failed commands changed the state.
        assertEquals("state unchanged after errors",
                "Service windows of V1 (1):\n  W1 [1-3]", h.execute("WINDOWS V1"));
    }

    private static void testRemoveVehicleRemovesItsWindows() {
        CommandHandler h = handlerWithVehicles();
        h.execute("WINDOW V1 W1 1 3");
        h.execute("WINDOW V2 W2 1 3");

        assertEquals("REMOVE_VEHICLE", "Vehicle V1 removed.", h.execute("REMOVE_VEHICLE V1"));
        assertEquals("V1's window is gone", "ERROR: Window W1 does not exist.", h.execute("REMOVE_WINDOW W1"));
        assertEquals("V2's window remains", "Service windows of V2 (1):\n  W2 [1-3]", h.execute("WINDOWS V2"));

        // The ID can be reused after the vehicle and its windows are gone.
        h.execute("VEHICLE V1 A BOTH");
        assertEquals("window ID reusable", "Window W1 [5-7] added for V1.", h.execute("WINDOW V1 W1 5 7"));
    }

    private static void testWindowCommandsInAuditLog() {
        CommandHandler h = handlerWithVehicles();
        h.execute("WINDOW V1 W1 1 3");
        h.execute("WINDOW V1 W1 1 3"); // error, must also be logged
        h.execute("SCHEDULE V1");

        String log = h.execute("LOG");
        assertTrue("log has WINDOW success", log.contains("WINDOW V1 W1 1 3 -> Window W1 [1-3] added for V1."));
        assertTrue("log has WINDOW error", log.contains("WINDOW V1 W1 1 3 -> ERROR: Window W1 already exists."));
        assertTrue("log has SCHEDULE", log.contains("SCHEDULE V1 -> Schedule for V1: 1 of 1 windows selected."));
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
