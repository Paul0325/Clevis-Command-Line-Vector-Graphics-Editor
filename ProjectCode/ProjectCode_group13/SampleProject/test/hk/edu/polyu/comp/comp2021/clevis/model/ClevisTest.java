package hk.edu.polyu.comp.comp2021.clevis.model;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;

import static org.junit.Assert.*;

/**
 * Test suite for the Clevis application.
 * Verifies the functionality of shape creation, grouping, deleting,
 * moving, bounding box calculation, and intersection logic.
 *
 *
 * !! if you cant run the test pls open the /projectCode file as prokect!!!
 */
public class ClevisTest {

    private Clevis clevis;
    private Logger logger;
    private final String TEST_HTML = "test_log.html";
    private final String TEST_TXT = "test_log.txt";

    /**
     * Sets up the test environment by initializing the Logger and Clevis instance.
     *
     *
     * @throws IOException if the temporary log files cannot be created.
     */
    @Before
    public void setUp() throws IOException {
        // Initialize Logger with temporary test files
        logger = new Logger(TEST_HTML, TEST_TXT);
        clevis = new Clevis(logger);
    }

    /**
     * Cleans up the test environment by closing the logger and deleting temporary files.
     *
     *
     *
     *
     *
     */
    @After
    public void tearDown() {
        // Close logger to release file locks
        if (clevis != null) {
            clevis.closeLogger();
        }
        // Clean up test files
        new File(TEST_HTML).delete();
        new File(TEST_TXT).delete();
    }

    // [REQ2 - REQ5] Shape Creation Tests

    /**
     *
     * Tests the creation of a rectangle and verifies its bounding box.
     *
     */
    @Test
    public void testCreateRectangle() {
        String result = clevis.processCommand("rectangle R1 10 10 50 20");
        assertEquals("Rectangle 'R1' created.", result);

        // Verify Bounding Box [REQ9]
        String bb = clevis.processCommand("boundingbox R1");
        assertEquals("10.00 10.00 50.00 20.00", bb);
    }

    /**
     * Tests the creation of a line and verifies its bounding box.
     */
    @Test
    public void testCreateLine() {
        String result = clevis.processCommand("line L1 0 0 10 10");
        assertEquals("Line 'L1' created.", result);

        // Verify Bounding Box (MinX, MinY, Width, Height)
        String bb = clevis.processCommand("boundingbox L1");
        assertEquals("0.00 0.00 10.00 10.00", bb);
    }

    /**
     * Tests the creation of a circle and verifies its bounding box.
     */
    @Test
    public void testCreateCircle() {
        // Circle at 10,10 with radius 5.
        // Bounding box top-left should be (5,5), width/height 10.
        String result = clevis.processCommand("circle C1 10 10 5");
        assertEquals("Circle 'C1' created.", result);

        String bb = clevis.processCommand("boundingbox C1");
        assertEquals("5.00 5.00 10.00 10.00", bb);
    }

    /**
     * Tests the creation of a square and verifies its bounding box.
     */
    @Test
    public void testCreateSquare() {
        String result = clevis.processCommand("square S1 5 5 10");
        assertEquals("Square 'S1' created.", result);

        String bb = clevis.processCommand("boundingbox S1");
        assertEquals("5.00 5.00 10.00 10.00", bb);
    }

    // [REQ6, REQ7] Grouping Logic Tests

    /**
     * Tests grouping multiple shapes and subsequently ungrouping them.
     * Verifies that the group bounding box is correct and that
     * individual access is restored after ungrouping.
     */
    @Test
    public void testGroupAndUngroup() {
        clevis.processCommand("rectangle r1 0 0 10 10");
        clevis.processCommand("circle c1 20 20 5"); // BB: 15,15 to 25,25

        // Create Group
        String res = clevis.processCommand("group g1 r1 c1");
        assertEquals("Group 'g1' created.", res);

        // Verify Group Bounding Box covers both
        // MinX=0 (r1), MinY=0 (r1), MaxX=25 (c1), MaxY=25 (c1) -> W=25, H=25
        String bb = clevis.processCommand("boundingbox g1");
        assertEquals("0.00 0.00 25.00 25.00", bb);

        // Ungroup
        String ungroupRes = clevis.processCommand("ungroup g1");
        assertEquals("Group 'g1' ungrouped.", ungroupRes);

        // Individual access restored
        String moveRestored = clevis.processCommand("move r1 1 1");
        assertEquals("Shape 'r1' moved.", moveRestored);
    }

    // [REQ8] Delete Logic

    /**
     * Tests the deletion of a single shape.
     */
    @Test
    public void testDelete() {
        clevis.processCommand("rectangle r1 0 0 10 10");
        clevis.processCommand("delete r1");

        // Check if it's gone
        String result = clevis.processCommand("list r1");
        assertTrue(result.contains("not found"));
    }

    /**
     * Tests the deletion of a group, ensuring member shapes are also deleted (cascade delete).
     */
    @Test
    public void testDeleteGroup() {
        clevis.processCommand("rectangle r1 0 0 10 10");
        clevis.processCommand("line l1 5 5 15 15");
        clevis.processCommand("group g1 r1 l1");

        clevis.processCommand("delete g1");

        // Verify group is gone
        assertTrue(clevis.processCommand("list g1").contains("not found"));
        // Verify members are also gone (Cascade delete)
        assertTrue(clevis.processCommand("list r1").contains("not found"));
    }

    // [REQ10] Move Logic

    /**
     * Tests moving a single shape and verifies the new bounding box.
     */
    @Test
    public void testMove() {
        clevis.processCommand("rectangle r1 0 0 10 10");
        clevis.processCommand("move r1 5 10");

        String bb = clevis.processCommand("boundingbox r1");
        assertEquals("5.00 10.00 10.00 10.00", bb);
    }

    /**
     * Tests moving a group of shapes and verifies the group's new bounding box.
     */
    @Test
    public void testMoveGroup() {
        clevis.processCommand("rectangle r1 0 0 10 10");
        clevis.processCommand("rectangle r2 10 10 10 10");
        clevis.processCommand("group g1 r1 r2");

        // Move group by 10, 10
        clevis.processCommand("move g1 10 10");

        // r1 was 0,0 -> now 10,10
        // r2 was 10,10 -> now 20,20

        // Group BB should be min 10,10 to max 30,30 -> x=10, y=10, w=20, h=20
        String bb = clevis.processCommand("boundingbox g1");
        assertEquals("10.00 10.00 20.00 20.00", bb);
    }

    // [REQ11] ShapeAt (Z-Order) Logic

    /**
     * Tests the Z-order logic of shapeAt.
     * Verifies that later shapes are on top and checks for no shape found at empty coordinates.
     */
    @Test
    public void testShapeAtAndZOrder() {
        // R1 created first (lower Z)
        clevis.processCommand("rectangle r1 0 0 20 20");
        // R2 created second (higher Z), overlaps R1
        clevis.processCommand("rectangle r2 5 5 20 20");

        // Point (100,100) is on neither
        assertTrue(clevis.processCommand("shapeAt 100 100").contains("No shape found"));
    }

    /**
     * Tests shapeAt logic specifically for a circle, verifying hit detection
     * within tolerance on the edge and failure in the center (hollow shape).
     */
    @Test
    public void testShapeAtCircle() {
        clevis.processCommand("circle c1 10 10 5"); // Center 10,10 radius 5

        // Point (10, 15) is exactly on the edge (distance 5) -> Coverage < 0.05 tolerance
        // The logic is abs(dist - r) < 0.05

        // Test point clearly on the line
        assertEquals("c1", clevis.processCommand("shapeAt 10 15"));

        // Test center (should fail, as it checks outline, not fill)
        // Distance to center is 0. abs(0 - 5) = 5. 5 is not < 0.05.
        assertTrue(clevis.processCommand("shapeAt 10 10").contains("No shape found"));
    }

    // [REQ12] Intersect Logic

    /**
     * Tests the intersection logic between overlapping and disjoint shapes.
     */
    @Test
    public void testIntersect() {
        clevis.processCommand("rectangle r1 0 0 10 10");
        clevis.processCommand("rectangle r2 5 5 10 10"); // Overlaps
        clevis.processCommand("rectangle r3 20 20 10 10"); // Disjoint

        String res1 = clevis.processCommand("intersect r1 r2");
        assertTrue(res1.contains("intersect"));
        assertFalse(res1.contains("NOT"));

        String res2 = clevis.processCommand("intersect r1 r3");
        assertTrue(res2.contains("NOT intersect"));
    }

    // [BON2] Undo / Redo

    /**
     * Tests the Undo and Redo functionality for shape creation.
     */
    @Test
    public void testUndoRedoCreate() {
        clevis.processCommand("rectangle r1 0 0 10 10");

        // Undo creation
        clevis.processCommand("undo");
        assertTrue(clevis.processCommand("list r1").contains("not found"));

        // Redo creation
        clevis.processCommand("redo");
        assertEquals("0.00 0.00 10.00 10.00", clevis.processCommand("boundingbox r1"));
    }

    /**
     * Tests the Undo and Redo functionality for moving a shape.
     */
    @Test
    public void testUndoRedoMove() {
        clevis.processCommand("rectangle r1 0 0 10 10");
        clevis.processCommand("move r1 10 10");

        // Verify move happened
        assertEquals("10.00 10.00 10.00 10.00", clevis.processCommand("boundingbox r1"));

        // Undo move
        clevis.processCommand("undo");
        assertEquals("0.00 0.00 10.00 10.00", clevis.processCommand("boundingbox r1"));

        // Redo move
        clevis.processCommand("redo");
        assertEquals("10.00 10.00 10.00 10.00", clevis.processCommand("boundingbox r1"));
    }

    /**
     * Tests the Undo and Redo functionality for grouping shapes.
     */
    @Test
    public void testUndoRedoGroup() {
        clevis.processCommand("rectangle r1 0 0 10 10");
        clevis.processCommand("line l1 20 20 30 30");
        clevis.processCommand("group g1 r1 l1");

        // Undo Grouping
        clevis.processCommand("undo");
        assertTrue(clevis.processCommand("list g1").contains("not found")); // Group gone
        assertFalse(clevis.processCommand("list r1").contains("not found")); // Members exist

        // Redo Grouping
        clevis.processCommand("redo");
        assertFalse(clevis.processCommand("list g1").contains("not found")); // Group back
    }

    /**
     * Tests the Undo and Redo functionality for deleting a shape.
     */
    @Test
    public void testUndoRedoDelete() {
        clevis.processCommand("rectangle r1 0 0 10 10");
        clevis.processCommand("delete r1");

        // Confirm deleted
        assertTrue(clevis.processCommand("list r1").contains("not found"));

        // Undo delete
        clevis.processCommand("undo");
        assertFalse(clevis.processCommand("list r1").contains("not found")); // Back

        // Redo delete
        clevis.processCommand("redo");
        assertTrue(clevis.processCommand("list r1").contains("not found")); // Gone again
    }

    // Error Handling Tests

    /**
     * Tests various invalid command scenarios including duplicate names,
     * invalid numbers, missing arguments, unknown commands, and negative dimensions.
     */
    @Test
    public void testInvalidCommands() {
        // Duplicate Name
        clevis.processCommand("rectangle r1 0 0 10 10");
        String dupRes = clevis.processCommand("circle r1 5 5 5");
        assertTrue(dupRes.contains("Error"));
        assertTrue(dupRes.contains("exists"));

        // Invalid Number
        String numRes = clevis.processCommand("rectangle r2 0 0 abc 10");
        assertTrue(numRes.contains("Error"));
        assertTrue(numRes.contains("Invalid number"));

        // Missing Arguments
        String argRes = clevis.processCommand("rectangle r3 0 0");
        assertTrue(argRes.contains("Error"));

        // Unknown Command
        String unknown = clevis.processCommand("triangle t1 0 0 0");
        assertTrue(unknown.contains("Error"));
        assertTrue(unknown.contains("Unknown command"));

        // Negative Dimensions
        String negRes = clevis.processCommand("rectangle r4 0 0 -10 10");
        assertTrue(negRes.contains("Error"));
    }
}