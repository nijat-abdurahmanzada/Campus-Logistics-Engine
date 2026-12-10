
package tests;

import java.util.List;
import models.Vehicle;
import structures.VehicleList;

public class VehicleListTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {

        System.out.println("===== VEHICLE LIST TESTS =====\n");

        testAddValidVehicle();
        testAddNullVehicle();
        testAddDuplicateId();
        testFindExistingVehicle();
        testFindNonExistingVehicle();
        testContainsExistingId();
        testContainsNonExistingId();
        testRemoveExistingVehicle();
        testRemoveNonExistingVehicle();
        testCheckEmptyList();
        testGetAllVehicles();

        testUpdateStatusToBusy();
        testUpdateStatusToAvailable();
        testUpdateStatusNonExistingVehicle();

        System.out.println("\n===== TEST SUMMARY =====");
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
        System.out.println("Total: " + (passed + failed));

        if (failed > 0) {
            throw new AssertionError("Some VehicleList tests failed!");
        }

        System.out.println("\nAll VehicleList tests passed!");
    }

    private static Vehicle createVehicle(int id, boolean available) {
        return new Vehicle(id, "A", true, true, available);
    }

    private static void testAddValidVehicle() {
        VehicleList list = new VehicleList();

        boolean result = list.add(createVehicle(1, true));

        assertTrue("Add valid vehicle", result);
    }

    private static void testAddNullVehicle() {
        VehicleList list = new VehicleList();

        boolean result = list.add(null);

        assertFalse("Add null vehicle", result);
    }

    private static void testAddDuplicateId() {
        VehicleList list = new VehicleList();

        list.add(createVehicle(1, true));

        boolean result = list.add(createVehicle(1, false));

        assertFalse("Add duplicate ID", result);
    }

    private static void testFindExistingVehicle() {
        VehicleList list = new VehicleList();

        Vehicle vehicle = createVehicle(1, true);
        list.add(vehicle);

        assertSame("Find existing vehicle", vehicle, list.findById(1));
    }

    private static void testFindNonExistingVehicle() {
        VehicleList list = new VehicleList();

        assertNull("Find non-existing vehicle", list.findById(99));
    }

    private static void testContainsExistingId() {
        VehicleList list = new VehicleList();
        list.add(createVehicle(1, true));

        assertTrue("Contains existing ID", list.contains(1));
    }

    private static void testContainsNonExistingId() {
        VehicleList list = new VehicleList();

        assertFalse("Contains non-existing ID", list.contains(99));
    }

    private static void testRemoveExistingVehicle() {
        VehicleList list = new VehicleList();
        list.add(createVehicle(1, true));

        boolean result = list.remove(1);

        assertTrue("Remove existing vehicle", result);
        assertNull("Removed vehicle not found", list.findById(1));
    }

    private static void testRemoveNonExistingVehicle() {
        VehicleList list = new VehicleList();
        list.add(createVehicle(1, true));

        boolean result = list.remove(99);

        assertFalse("Remove non-existing vehicle", result);
        assertTrue("Original vehicle still exists", list.contains(1));
    }

    private static void testCheckEmptyList() {
        VehicleList list = new VehicleList();

        assertTrue("Check empty list", list.isEmpty());

        list.add(createVehicle(1, true));

        assertFalse("Check non-empty list", list.isEmpty());
    }

    private static void testGetAllVehicles() {
        VehicleList list = new VehicleList();

        Vehicle v1 = createVehicle(1, true);
        Vehicle v2 = createVehicle(2, false);

        list.add(v1);
        list.add(v2);

        List<Vehicle> vehicles = list.getAllVehicles();

        assertTrue("Get all vehicles - size", vehicles.size() == 2);
        assertSame("Get all vehicles - first", v1, vehicles.get(0));
        assertSame("Get all vehicles - second", v2, vehicles.get(1));

        // Check defensive copy
        vehicles.clear();

        assertTrue(
                "Get all vehicles - defensive copy",
                !list.isEmpty()
        );
    }

    private static void testUpdateStatusToBusy() {
        VehicleList list = new VehicleList();

        Vehicle vehicle = createVehicle(1, true);
        list.add(vehicle);

        boolean result = list.updateStatus(1, false);

        assertTrue("Update status to busy - result", result);
        assertFalse("Update status to busy - status", vehicle.isAvailable());
    }

    private static void testUpdateStatusToAvailable() {
        VehicleList list = new VehicleList();

        Vehicle vehicle = createVehicle(1, false);
        list.add(vehicle);

        boolean result = list.updateStatus(1, true);

        assertTrue("Update status to available - result", result);
        assertTrue("Update status to available - status", vehicle.isAvailable());
    }

    private static void testUpdateStatusNonExistingVehicle() {
        VehicleList list = new VehicleList();

        boolean result = list.updateStatus(99, false);

        assertFalse("Update status of non-existing vehicle", result);
    }

    // Assertion helpers

    private static void assertTrue(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("[PASS] " + name);
        } else {
            failed++;
            System.out.println("[FAIL] " + name);
        }
    }

    private static void assertFalse(String name, boolean condition) {
        assertTrue(name, !condition);
    }

    private static void assertNull(String name, Object actual) {
        assertTrue(name, actual == null);
    }

    private static void assertSame(String name, Object expected, Object actual) {
        assertTrue(name, expected == actual);
    }
}
