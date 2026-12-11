package tests;

import java.util.List;
import models.CampusPackage;
import structures.PackageBST;

public class PackageBSTTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {

        System.out.println("===== PACKAGE BST TESTS =====\n");

        run("testEmptyTree", PackageBSTTest::testEmptyTree);
        run("testInsertNull", PackageBSTTest::testInsertNull);
        run("testInsertAndFind", PackageBSTTest::testInsertAndFind);
        run("testDuplicateRejected", PackageBSTTest::testDuplicateRejected);
        run("testInOrderIsSorted", PackageBSTTest::testInOrderIsSorted);
        run("testFindMin", PackageBSTTest::testFindMin);
        run("testListingIsACopy", PackageBSTTest::testListingIsACopy);

        // The four deletion cases required by FR-2.1
        run("testDeleteFromEmptyTree", PackageBSTTest::testDeleteFromEmptyTree);
        run("testDeleteLeaf", PackageBSTTest::testDeleteLeaf);
        run("testDeleteNodeWithOnlyRightChild", PackageBSTTest::testDeleteNodeWithOnlyRightChild);
        run("testDeleteNodeWithOnlyLeftChild", PackageBSTTest::testDeleteNodeWithOnlyLeftChild);
        run("testDeleteNodeWithTwoChildren", PackageBSTTest::testDeleteNodeWithTwoChildren);
        run("testDeleteRootWithTwoChildren", PackageBSTTest::testDeleteRootWithTwoChildren);

        // Further deletion cases
        run("testDeleteOnlyNode", PackageBSTTest::testDeleteOnlyNode);
        run("testDeleteMissingKey", PackageBSTTest::testDeleteMissingKey);
        run("testDeleteEverything", PackageBSTTest::testDeleteEverything);
        run("testReinsertAfterDelete", PackageBSTTest::testReinsertAfterDelete);
        run("testDeleteKeepsPackageData", PackageBSTTest::testDeleteKeepsPackageData);
        run("testManyInsertsAndDeletes", PackageBSTTest::testManyInsertsAndDeletes);

        System.out.println("\n===== TEST SUMMARY =====");
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
        System.out.println("Total: " + (passed + failed));

        if (failed > 0) {
            throw new AssertionError("Some PackageBST tests failed!");
        }

        System.out.println("\nAll PackageBST tests passed!");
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

    private static CampusPackage pkg(int id) {
        return new CampusPackage(id, "A", "Package " + id);
    }

    private static PackageBST treeOf(int... ids) {
        PackageBST tree = new PackageBST();
        for (int id : ids) {
            tree.insert(pkg(id));
        }
        return tree;
    }

    //            50
    //          /    \
    //        30      70
    //       /  \    /  \
    //     20   40  60   80
    private static PackageBST exampleTree() {
        return treeOf(50, 30, 70, 20, 40, 60, 80);
    }

    // IDs in in-order traversal, e.g. "20 30 40 50"
    private static String inOrderIds(PackageBST tree) {
        StringBuilder sb = new StringBuilder();
        for (CampusPackage p : tree.getAllInOrder()) {
            if (sb.length() > 0) {
                sb.append(" ");
            }
            sb.append(p.getPackageId());
        }
        return sb.toString();
    }

    // True if every ID in the list can still be found in the tree.
    private static boolean allFindable(PackageBST tree, int... ids) {
        for (int id : ids) {
            CampusPackage found = tree.find(id);
            if (found == null || found.getPackageId() != id) {
                return false;
            }
        }
        return true;
    }

    // =====================================================================
    // Basic operations
    // =====================================================================

    private static void testEmptyTree() {
        PackageBST tree = new PackageBST();

        assertTrue("Empty tree - isEmpty", tree.isEmpty());
        assertNull("Empty tree - find returns null", tree.find(1));
        assertNull("Empty tree - findMin returns null", tree.findMin());
        assertEquals("Empty tree - listing is empty", "", inOrderIds(tree));
    }

    private static void testInsertNull() {
        PackageBST tree = new PackageBST();

        try {
            tree.insert(null);
            fail("Insert null - should throw");
        } catch (IllegalArgumentException e) {
            assertTrue("Insert null - throws IllegalArgumentException", true);
        }
        assertTrue("Insert null - tree still empty", tree.isEmpty());
    }

    private static void testInsertAndFind() {
        PackageBST tree = exampleTree();

        assertTrue("Insert and find - not empty", !tree.isEmpty());
        assertTrue("Insert and find - all 7 findable", allFindable(tree, 50, 30, 70, 20, 40, 60, 80));
        assertNull("Insert and find - missing key returns null", tree.find(55));
        assertEquals("Insert and find - correct package returned",
                "Package 40", tree.find(40).getDescription());
    }

    private static void testDuplicateRejected() {
        PackageBST tree = exampleTree();

        boolean inserted = tree.insert(new CampusPackage(40, "B", "Duplicate"));

        assertTrue("Duplicate - insert returns false", !inserted);
        assertEquals("Duplicate - original package kept", "Package 40", tree.find(40).getDescription());
        assertEquals("Duplicate - size unchanged", "20 30 40 50 60 70 80", inOrderIds(tree));
    }

    private static void testInOrderIsSorted() {
        PackageBST tree = treeOf(5, 2, 8, 1, 9, 3, 7);

        assertEquals("In-order - ascending regardless of insert order", "1 2 3 5 7 8 9", inOrderIds(tree));
    }

    private static void testFindMin() {
        assertEquals("findMin - smallest key", 20, exampleTree().findMin().getPackageId());
        assertEquals("findMin - single node", 7, treeOf(7).findMin().getPackageId());
    }

    private static void testListingIsACopy() {
        PackageBST tree = exampleTree();

        List<CampusPackage> list = tree.getAllInOrder();
        list.clear();

        assertEquals("Listing - clearing returned list does not affect tree",
                "20 30 40 50 60 70 80", inOrderIds(tree));
    }

    // =====================================================================
    // The four deletion cases (FR-2.1)
    // =====================================================================

    // Case 1: empty tree
    private static void testDeleteFromEmptyTree() {
        PackageBST tree = new PackageBST();

        assertTrue("Delete from empty tree - returns false", !tree.delete(10));
        assertTrue("Delete from empty tree - still empty", tree.isEmpty());
    }

    // Case 2: leaf node (no children)
    private static void testDeleteLeaf() {
        PackageBST tree = exampleTree();

        assertTrue("Delete leaf 20 - returns true", tree.delete(20));
        assertNull("Delete leaf 20 - no longer found", tree.find(20));
        assertEquals("Delete leaf 20 - remaining in order", "30 40 50 60 70 80", inOrderIds(tree));
        assertTrue("Delete leaf 20 - parent 30 and sibling 40 intact", allFindable(tree, 30, 40));
    }

    // Case 3a: node with one child (right only)
    private static void testDeleteNodeWithOnlyRightChild() {
        PackageBST tree = exampleTree();
        tree.delete(20); // now 30 has only the right child 40

        assertTrue("Delete one-child node 30 (right child) - returns true", tree.delete(30));
        assertNull("Delete one-child node 30 - no longer found", tree.find(30));
        assertTrue("Delete one-child node 30 - child 40 moved up and still found", allFindable(tree, 40));
        assertEquals("Delete one-child node 30 - remaining in order", "40 50 60 70 80", inOrderIds(tree));
    }

    // Case 3b: node with one child (left only)
    private static void testDeleteNodeWithOnlyLeftChild() {
        //      50
        //     /
        //   30
        //   /
        // 20
        PackageBST tree = treeOf(50, 30, 20);

        assertTrue("Delete one-child node 30 (left child) - returns true", tree.delete(30));
        assertNull("Delete one-child node 30 (left) - no longer found", tree.find(30));
        assertTrue("Delete one-child node 30 (left) - child 20 still found", allFindable(tree, 20, 50));
        assertEquals("Delete one-child node 30 (left) - remaining in order", "20 50", inOrderIds(tree));
    }

    // Case 4: node with two children (not the root)
    private static void testDeleteNodeWithTwoChildren() {
        PackageBST tree = exampleTree();

        assertTrue("Delete two-child node 70 - returns true", tree.delete(70));
        assertNull("Delete two-child node 70 - no longer found", tree.find(70));
        assertTrue("Delete two-child node 70 - both children still found", allFindable(tree, 60, 80));
        assertEquals("Delete two-child node 70 - remaining in order", "20 30 40 50 60 80", inOrderIds(tree));
    }

    // Case 4 on the root: replaced by its in-order successor (60)
    private static void testDeleteRootWithTwoChildren() {
        PackageBST tree = exampleTree();

        assertTrue("Delete root 50 - returns true", tree.delete(50));
        assertNull("Delete root 50 - no longer found", tree.find(50));
        assertTrue("Delete root 50 - all others still found", allFindable(tree, 20, 30, 40, 60, 70, 80));
        assertEquals("Delete root 50 - remaining in order", "20 30 40 60 70 80", inOrderIds(tree));
        assertEquals("Delete root 50 - successor 60 appears exactly once",
                1, countOccurrences(inOrderIds(tree), "60"));
    }

    // =====================================================================
    // Further deletion cases
    // =====================================================================

    private static void testDeleteOnlyNode() {
        PackageBST tree = treeOf(42);

        assertTrue("Delete only node - returns true", tree.delete(42));
        assertTrue("Delete only node - tree empty", tree.isEmpty());
        assertNull("Delete only node - findMin null", tree.findMin());
    }

    private static void testDeleteMissingKey() {
        PackageBST tree = exampleTree();

        assertTrue("Delete missing key - returns false", !tree.delete(55));
        assertEquals("Delete missing key - tree unchanged", "20 30 40 50 60 70 80", inOrderIds(tree));
    }

    private static void testDeleteEverything() {
        PackageBST tree = exampleTree();
        int[] order = {50, 20, 70, 30, 80, 40, 60};

        boolean allDeleted = true;
        for (int id : order) {
            if (!tree.delete(id)) {
                allDeleted = false;
            }
        }

        assertTrue("Delete everything - every delete returns true", allDeleted);
        assertTrue("Delete everything - tree empty", tree.isEmpty());
        assertEquals("Delete everything - listing empty", "", inOrderIds(tree));
    }

    private static void testReinsertAfterDelete() {
        PackageBST tree = exampleTree();
        tree.delete(40);

        assertTrue("Reinsert after delete - insert succeeds", tree.insert(pkg(40)));
        assertTrue("Reinsert after delete - found again", allFindable(tree, 40));
        assertEquals("Reinsert after delete - order", "20 30 40 50 60 70 80", inOrderIds(tree));
    }

    // When a two-child node is replaced by its successor, the remaining
    // packages must keep their own destinations and descriptions.
    private static void testDeleteKeepsPackageData() {
        PackageBST tree = new PackageBST();
        tree.insert(new CampusPackage(50, "A", "Fifty"));
        tree.insert(new CampusPackage(30, "B", "Thirty"));
        tree.insert(new CampusPackage(70, "C", "Seventy"));
        tree.insert(new CampusPackage(60, "D", "Sixty"));

        tree.delete(50);

        CampusPackage sixty = tree.find(60);
        assertTrue("Delete keeps data - 60 still found", sixty != null);
        assertEquals("Delete keeps data - 60 destination", "D", sixty == null ? null : sixty.getDestination());
        assertEquals("Delete keeps data - 60 description", "Sixty", sixty == null ? null : sixty.getDescription());
        assertEquals("Delete keeps data - 70 description", "Seventy", tree.find(70).getDescription());
    }

    private static void testManyInsertsAndDeletes() {
        PackageBST tree = new PackageBST();

        // Insert 1..40 in a scrambled order (17 and 40 share no factor)
        for (int i = 0; i < 40; i++) {
            tree.insert(pkg((i * 17) % 40 + 1));
        }

        // Delete every third key
        for (int id = 3; id <= 40; id += 3) {
            tree.delete(id);
        }

        StringBuilder expected = new StringBuilder();
        for (int id = 1; id <= 40; id++) {
            if (id % 3 != 0) {
                if (expected.length() > 0) {
                    expected.append(" ");
                }
                expected.append(id);
            }
        }

        assertEquals("Many inserts and deletes - remaining keys sorted", expected.toString(), inOrderIds(tree));

        boolean deletedGone = true;
        for (int id = 3; id <= 40; id += 3) {
            if (tree.find(id) != null) {
                deletedGone = false;
            }
        }
        assertTrue("Many inserts and deletes - deleted keys not found", deletedGone);
    }

    private static int countOccurrences(String spaceSeparated, String token) {
        int count = 0;
        for (String part : spaceSeparated.split(" ")) {
            if (part.equals(token)) {
                count++;
            }
        }
        return count;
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

    private static void assertNull(String name, Object actual) {
        assertTrue(name, actual == null);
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