package tests;

import cli.CommandHandler;

public class IntegrationTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {

        System.out.println("===== INTEGRATION TESTS (CommandHandler end to end) =====\n");

        run("testReferenceScenario", IntegrationTest::testReferenceScenario);
        run("testLargerScenario", IntegrationTest::testLargerScenario);
        run("testMalformedCommandsDoNotCrash", IntegrationTest::testMalformedCommandsDoNotCrash);
        run("testIdRules", IntegrationTest::testIdRules);
        run("testIllegalTransitions", IntegrationTest::testIllegalTransitions);
        run("testRemoveVehicle", IntegrationTest::testRemoveVehicle);
        run("testDeletePackageGuard", IntegrationTest::testDeletePackageGuard);
        run("testInspectCommands", IntegrationTest::testInspectCommands);
        run("testAuditLog", IntegrationTest::testAuditLog);
        run("testBlankAndCommentLines", IntegrationTest::testBlankAndCommentLines);
        run("testCommandsAreCaseInsensitive", IntegrationTest::testCommandsAreCaseInsensitive);
        run("testDeterministicOutput", IntegrationTest::testDeterministicOutput);

        System.out.println("\n===== TEST SUMMARY =====");
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
        System.out.println("Total: " + (passed + failed));

        if (failed > 0) {
            throw new AssertionError("Some integration tests failed!");
        }

        System.out.println("\nAll integration tests passed!");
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

    // The reference map from section 4 of the specification:
    // A-B 2, B-C 3, A-C 8, C-D 2, B-D 7.
    private static final String[] REFERENCE_MAP = {
        "BUILDING A",
        "BUILDING B",
        "BUILDING C",
        "BUILDING D",
        "ROAD A B 2",
        "ROAD B C 3",
        "ROAD A C 8",
        "ROAD C D 2",
        "ROAD B D 7"
    };

    // A handler with the reference map already loaded. Fails the test if any setup line errors.
    private static CommandHandler withReferenceMap(String name) {
        CommandHandler handler = new CommandHandler();
        for (String line : REFERENCE_MAP) {
            String result = handler.execute(line);
            if (result.startsWith("ERROR")) {
                fail(name + " - setup failed on '" + line + "': " + result);
            }
        }
        return handler;
    }

    // Runs setup lines that are expected to succeed.
    private static void setup(CommandHandler handler, String name, String... lines) {
        for (String line : lines) {
            String result = handler.execute(line);
            if (result.startsWith("ERROR")) {
                fail(name + " - setup failed on '" + line + "': " + result);
            }
        }
    }

    private static boolean isError(String result) {
        return result.startsWith("ERROR:");
    }

    // =====================================================================
    // Scenarios
    // =====================================================================

    // Section 4 of the specification, with R1 and E2 (request numbers are
    // shared between routine and emergency requests, so E1 would clash with R1).
    private static void testReferenceScenario() {
        String name = "Reference scenario";
        CommandHandler h = withReferenceMap(name);
        setup(h, name,
                "VEHICLE V1 A BOTH",
                "PACKAGE P1 C Lab books",
                "ROUTINE R1 P1",
                "EMERGENCY E2 D 5");

        assertEquals(name + " - DISPATCH sends E2 via A-B-C-D, cost 7",
                "E2 assigned to V1. Route: A-B-C-D. Cost: 7.", h.execute("DISPATCH"));
        assertEquals(name + " - COMPLETE E2 frees V1 at D",
                "E2 completed. V1 is now available at D.", h.execute("COMPLETE E2"));
        assertEquals(name + " - next DISPATCH takes R1 from D",
                "R1 assigned to V1. Route: D-C. Cost: 2.", h.execute("DISPATCH"));
        assertEquals(name + " - COMPLETE R1",
                "R1 completed. V1 is now available at C.", h.execute("COMPLETE R1"));
        assertEquals(name + " - nothing left",
                "No assignment possible.", h.execute("DISPATCH"));
    }

    // Unreachable emergency skipped, routine fallback, capabilities, shortest path.
    private static void testLargerScenario() {
        String name = "Larger scenario";
        CommandHandler h = withReferenceMap(name);
        setup(h, name,
                "BUILDING E",
                "VEHICLE V1 A BOTH",
                "VEHICLE V2 D ROUTINE",
                "PACKAGE P1 C",
                "PACKAGE P2 B",
                "ROUTINE R1 P1",
                "EMERGENCY E2 D 3",
                "EMERGENCY E3 E 5",
                "ROUTINE R4 P2");

        assertEquals(name + " - DISPATCH 1: E3 unreachable and skipped, E2 to V1",
                "E2 assigned to V1. Route: A-B-C-D. Cost: 7.", h.execute("DISPATCH"));
        assertEquals(name + " - DISPATCH 2: no emergency vehicle free, R1 to routine-only V2",
                "R1 assigned to V2. Route: D-C. Cost: 2.", h.execute("DISPATCH"));
        assertEquals(name + " - DISPATCH 3: nothing possible",
                "No assignment possible.", h.execute("DISPATCH"));

        assertTrue(name + " - COMPLETE E2", !isError(h.execute("COMPLETE E2")));
        assertEquals(name + " - DISPATCH 4: R4 from D via D-C-B (5), not direct D-B (7)",
                "R4 assigned to V1. Route: D-C-B. Cost: 5.", h.execute("DISPATCH"));

        assertTrue(name + " - E3 still pending in the queues", h.execute("QUEUES").contains("E3 urgency 5"));
        assertEquals(name + " - CANCEL E3", "E3 cancelled.", h.execute("CANCEL E3"));
        assertTrue(name + " - queues empty after cancel",
                h.execute("QUEUES").contains("Pending emergencies (priority order): none"));
    }

    // =====================================================================
    // Error handling (FR-1.1: malformed commands must not crash)
    // =====================================================================

    private static void testMalformedCommandsDoNotCrash() {
        CommandHandler h = withReferenceMap("Malformed");
        setup(h, "Malformed", "VEHICLE V1 A BOTH", "PACKAGE P1 C");

        String[] bad = {
            "FOO",
            "BUILDING",
            "BUILDING A",
            "ROAD A B",
            "ROAD A B x",
            "ROAD A B -3",
            "ROAD A A 1",
            "ROAD A Z 1",
            "VEHICLE V4 A",
            "VEHICLE V1 A BOTH",
            "VEHICLE V2 Z BOTH",
            "VEHICLE V3 A TRUCK",
            "VEHICLE Vx A BOTH",
            "VEHICLE V0 A BOTH",
            "VEHICLE V99999999999 A BOTH",
            "PACKAGE P1 D",
            "PACKAGE P2 Z",
            "PACKAGE",
            "ROUTINE R1",
            "ROUTINE R1 P9",
            "EMERGENCY E1 D",
            "EMERGENCY E1 D 9",
            "EMERGENCY E1 D 0",
            "EMERGENCY E1 D high",
            "EMERGENCY E1 Z 3",
            "COMPLETE",
            "COMPLETE R99",
            "CANCEL",
            "CANCEL abc",
            "SHOW_REQUEST",
            "SHOW_REQUEST R99",
            "ROUTE A",
            "ROUTE A Z",
            "REMOVE_VEHICLE V9",
            "DELETE_PACKAGE P9"
        };

        boolean allErrors = true;
        boolean anyCrash = false;
        for (String line : bad) {
            try {
                String result = h.execute(line);
                if (!isError(result)) {
                    System.out.println("       not reported as an error: '" + line + "' -> " + result);
                    allErrors = false;
                }
            } catch (Exception e) {
                System.out.println("       crashed on '" + line + "': " + e);
                anyCrash = true;
            }
        }

        assertTrue("Malformed - no command crashes the handler (" + bad.length + " commands)", !anyCrash);
        assertTrue("Malformed - every bad command reported as ERROR", allErrors);
        assertEquals("Malformed - system still works afterwards",
                "Building Z added.", h.execute("BUILDING Z"));
    }

    private static void testIdRules() {
        String name = "ID rules";
        CommandHandler h = withReferenceMap(name);
        setup(h, name, "VEHICLE V1 A BOTH", "PACKAGE P1 C", "ROUTINE R1 P1", "EMERGENCY E2 D 4");

        assertTrue(name + " - E1 clashes with R1 (shared request numbers)", isError(h.execute("EMERGENCY E1 D 3")));
        assertTrue(name + " - wrong prefix for a vehicle", isError(h.execute("VEHICLE P2 A BOTH")));
        assertTrue(name + " - wrong prefix for a routine request", isError(h.execute("ROUTINE E5 P1")));
        assertEquals(name + " - CANCEL with the wrong type letter",
                "ERROR: Request 1 is a routine request. Use R1.", h.execute("CANCEL E1"));
        assertTrue(name + " - lower-case prefix accepted", !isError(h.execute("VEHICLE v7 B ROUTINE")));
        assertTrue(name + " - bare number accepted", !isError(h.execute("SHOW_REQUEST 2")));
    }

    private static void testIllegalTransitions() {
        String name = "Illegal transitions";
        CommandHandler h = withReferenceMap(name);
        setup(h, name, "VEHICLE V1 A BOTH", "PACKAGE P1 C", "ROUTINE R1 P1", "EMERGENCY E2 D 5");

        assertTrue(name + " - COMPLETE a pending request", isError(h.execute("COMPLETE R1")));
        h.execute("DISPATCH"); // E2 assigned
        assertTrue(name + " - CANCEL an assigned request", isError(h.execute("CANCEL E2")));
        h.execute("COMPLETE E2");
        assertTrue(name + " - COMPLETE twice", isError(h.execute("COMPLETE E2")));
        assertTrue(name + " - CANCEL a completed request", isError(h.execute("CANCEL E2")));
        assertEquals(name + " - CANCEL a pending request", "R1 cancelled.", h.execute("CANCEL R1"));
        assertTrue(name + " - CANCEL twice", isError(h.execute("CANCEL R1")));
        assertTrue(name + " - COMPLETE a cancelled request", isError(h.execute("COMPLETE R1")));
    }

    // =====================================================================
    // Removal
    // =====================================================================

    private static void testRemoveVehicle() {
        String name = "Remove vehicle";
        CommandHandler h = withReferenceMap(name);
        setup(h, name, "VEHICLE V1 A BOTH", "VEHICLE V2 B BOTH", "EMERGENCY E1 D 5");

        h.execute("DISPATCH"); // V2 at B is closer to D (cost 5) than V1 at A (cost 7)

        assertEquals(name + " - busy vehicle rejected",
                "ERROR: Vehicle V2 is busy with E1 and cannot be removed.", h.execute("REMOVE_VEHICLE V2"));
        assertEquals(name + " - free vehicle removed", "Vehicle V1 removed.", h.execute("REMOVE_VEHICLE V1"));
        assertTrue(name + " - removed vehicle gone from VEHICLES", !h.execute("VEHICLES").contains("V1 at"));
        assertTrue(name + " - removing it again fails", isError(h.execute("REMOVE_VEHICLE V1")));

        h.execute("COMPLETE E1");
        assertEquals(name + " - after COMPLETE, V2 can be removed", "Vehicle V2 removed.", h.execute("REMOVE_VEHICLE V2"));
        assertEquals(name + " - fleet empty", "No vehicles.", h.execute("VEHICLES"));
    }

    private static void testDeletePackageGuard() {
        String name = "Delete package";
        CommandHandler h = withReferenceMap(name);
        setup(h, name, "VEHICLE V1 A BOTH", "PACKAGE P1 C", "PACKAGE P2 B", "ROUTINE R1 P1");

        assertTrue(name + " - pending request blocks deletion", isError(h.execute("DELETE_PACKAGE P1")));
        h.execute("DISPATCH");
        assertTrue(name + " - assigned request blocks deletion", isError(h.execute("DELETE_PACKAGE P1")));
        h.execute("COMPLETE R1");
        assertEquals(name + " - completed request allows deletion", "Package P1 deleted.", h.execute("DELETE_PACKAGE P1"));
        assertEquals(name + " - unused package deleted", "Package P2 deleted.", h.execute("DELETE_PACKAGE P2"));
        assertTrue(name + " - deleting again fails", isError(h.execute("DELETE_PACKAGE P2")));
        assertEquals(name + " - no packages left", "No packages.", h.execute("PACKAGES"));
    }

    // =====================================================================
    // Inspection
    // =====================================================================

    private static void testInspectCommands() {
        String name = "Inspect";
        CommandHandler h = withReferenceMap(name);
        setup(h, name,
                "VEHICLE V1 A BOTH",
                "PACKAGE P5 C Lab books",
                "PACKAGE P2 B",
                "ROUTINE R1 P5",
                "EMERGENCY E2 D 3",
                "EMERGENCY E3 C 5");

        String queues = h.execute("QUEUES");
        assertTrue(name + " - QUEUES lists E3 before E2 (urgency 5 before 3)",
                queues.indexOf("E3") >= 0 && queues.indexOf("E3") < queues.indexOf("E2"));
        assertTrue(name + " - QUEUES lists routine R1", queues.contains("R1 package P5"));

        String packages = h.execute("PACKAGES");
        assertTrue(name + " - PACKAGES sorted by ID (P2 before P5)", packages.indexOf("P2") < packages.indexOf("P5"));
        assertTrue(name + " - PACKAGES shows description", packages.contains("Lab books"));

        assertEquals(name + " - ROUTE", "Route A to D: A-B-C-D. Cost: 7.", h.execute("ROUTE A D"));

        h.execute("DISPATCH"); // E3 (urgency 5) to V1
        assertTrue(name + " - SHOW_REQUEST shows assigned vehicle",
                h.execute("SHOW_REQUEST E3").contains("ASSIGNED") && h.execute("SHOW_REQUEST E3").contains("vehicle V1"));
        assertTrue(name + " - VEHICLES shows busy job", h.execute("VEHICLES").contains("busy with E3"));

        String requests = h.execute("REQUESTS");
        assertTrue(name + " - REQUESTS lists all three", requests.contains("R1") && requests.contains("E2") && requests.contains("E3"));
        assertTrue(name + " - HELP lists commands", h.execute("HELP").contains("DISPATCH"));
    }

    private static void testAuditLog() {
        String name = "Audit log";
        CommandHandler h = new CommandHandler();

        h.execute("BUILDING A");
        h.execute("BUILDING A");          // error
        h.execute("FOO");                 // unknown command

        String log = h.execute("LOG");

        assertTrue(name + " - accepted command logged with result",
                log.contains("#1 - BUILDING A -> Building A added."));
        assertTrue(name + " - rejected command logged with error",
                log.contains("#2 - BUILDING A -> ERROR: Building A already exists."));
        assertTrue(name + " - unknown command logged", log.contains("#3 - FOO -> ERROR"));
        assertTrue(name + " - entries numbered in order", log.indexOf("#1 ") < log.indexOf("#2 ") && log.indexOf("#2 ") < log.indexOf("#3 "));
    }

    private static void testBlankAndCommentLines() {
        String name = "Blank and comment lines";
        CommandHandler h = new CommandHandler();

        assertEquals(name + " - blank line ignored", "", h.execute("   "));
        assertEquals(name + " - empty line ignored", "", h.execute(""));
        assertEquals(name + " - comment ignored", "", h.execute("# just a comment"));
        assertEquals(name + " - null ignored", "", h.execute(null));
        assertEquals(name + " - none of them logged", "Audit log is empty.", h.execute("LOG").split("\n")[0]);
    }

    private static void testCommandsAreCaseInsensitive() {
        String name = "Case";
        CommandHandler h = withReferenceMap(name);
        setup(h, name, "vehicle v1 A both", "emergency e1 D 4");

        assertEquals(name + " - lower-case dispatch", "E1 assigned to V1. Route: A-B-C-D. Cost: 7.", h.execute("dispatch"));
    }

    // Same input must always give the same output.
    private static void testDeterministicOutput() {
        String[] script = {
            "BUILDING A", "BUILDING B", "BUILDING C", "BUILDING D",
            "ROAD A B 2", "ROAD B C 3", "ROAD A C 8", "ROAD C D 2", "ROAD B D 7",
            "VEHICLE V9 C BOTH", "VEHICLE V4 C BOTH", "VEHICLE V1 A ROUTINE",
            "PACKAGE P3 B", "PACKAGE P1 D",
            "ROUTINE R1 P3", "EMERGENCY E2 D 4", "EMERGENCY E3 B 4", "ROUTINE R4 P1",
            "DISPATCH", "DISPATCH", "DISPATCH", "DISPATCH",
            "VEHICLES", "QUEUES", "REQUESTS", "PACKAGES", "LOG"
        };

        StringBuilder first = new StringBuilder();
        StringBuilder second = new StringBuilder();
        CommandHandler a = new CommandHandler();
        CommandHandler b = new CommandHandler();
        for (String line : script) {
            first.append(a.execute(line)).append("\n");
            second.append(b.execute(line)).append("\n");
        }

        assertEquals("Deterministic - two runs give identical output", first.toString(), second.toString());
        assertTrue("Deterministic - tie between V9 and V4 goes to V4",
                first.toString().contains("E2 assigned to V4."));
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

    private static void fail(String name) {
        assertTrue(name, false);
    }
}