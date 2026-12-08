
package tests;

import models.Vehicle;
import structures.VehicleList;

public class VehicleListTest {

    public static void main(String[] args) {

        VehicleList vehicleList = new VehicleList();

        // Test 1: Add a valid vehicle
        Vehicle v1 = new Vehicle(1, "Building A", true, false, true);
        check("Add valid vehicle", vehicleList.add(v1), true);

        // Test 2: Add null vehicle
        check("Add null vehicle", vehicleList.add(null), false);

        // Test 3: Add duplicate vehicle ID
        Vehicle duplicate = new Vehicle(1, "Building B", false, true, true);
        check("Add duplicate ID", vehicleList.add(duplicate), false);

        // Test 4: Find existing vehicle
        check("Find existing vehicle",
                vehicleList.findById(1) != null, true);

        // Test 5: Find non-existing vehicle
        check("Find non-existing vehicle",
                vehicleList.findById(99) == null, true);

        // Test 6: Check contains existing ID
        check("Contains existing ID", vehicleList.contains(1), true);

        // Test 7: Check contains non-existing ID
        check("Contains non-existing ID", vehicleList.contains(99), false);

        // Test 8: Remove existing vehicle
        check("Remove existing vehicle", vehicleList.remove(1), true);

        // Test 9: Remove non-existing vehicle
        check("Remove non-existing vehicle", vehicleList.remove(99), false);

        // Test 10: Check empty list
        check("Check empty list", vehicleList.isEmpty(), true);

        // Test 11: Get all vehicles
        check("Get all vehicles", vehicleList.getAllVehicles().isEmpty(), true);

        System.out.println("\nAll tests completed.");
    }

    private static void check(String testName, boolean actual, boolean expected) {
        if (actual == expected) {
            System.out.println("[PASS] " + testName);
        } else {
            System.out.println("[FAIL] " + testName
                    + " | Expected: " + expected
                    + " | Actual: " + actual);
        }
    }
}
