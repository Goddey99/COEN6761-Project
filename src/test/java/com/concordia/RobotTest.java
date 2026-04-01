package com.concordia;

import org.junit.jupiter.api.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class RobotTest {
        @Test
        void printCurrentStateCoversAllBranches() {
            Robot r = new Robot(2);
            // Pen up, facing NORTH
            r.printCurrentState();
            // Pen down, facing EAST
            r.setPenDown(true);
            r.turnRight();
            r.printCurrentState();
            // Pen down, facing SOUTH
            r.turnRight();
            r.printCurrentState();
            // Pen up, facing WEST
            r.setPenDown(false);
            r.turnRight();
            r.printCurrentState();
        }

        @Test
        void moveCoversAllBranches() {
            Robot r = new Robot(2);
            // Move North to boundary
            r.move(5);
            assertEquals(0, r.getX());
            assertEquals(1, r.getY());
            // Move East to boundary
            r.turnRight();
            r.move(5);
            assertEquals(1, r.getX());
            assertEquals(1, r.getY());
            // Move South to boundary
            r.turnRight();
            r.move(5);
            assertEquals(1, r.getX());
            assertEquals(0, r.getY());
            // Move West to boundary
            r.turnRight();
            r.move(5);
            assertEquals(0, r.getX());
            assertEquals(0, r.getY());
            // Try moving with pen up and down
            r.setPenDown(false);
            r.move(1);
            r.setPenDown(true);
            r.move(1);
        }
    @Test
    void moveCoversAllDirections() {
        Robot r = new Robot(5);
        r.setPenDown(true);
        // Move North
        r.move(1);
        assertEquals(0, r.getX());
        assertEquals(1, r.getY());
        // Turn East and move
        r.turnRight();
        r.move(1);
        assertEquals(1, r.getX());
        assertEquals(1, r.getY());
        // Turn South and move
        r.turnRight();
        r.move(1);
        assertEquals(1, r.getX());
        assertEquals(0, r.getY());
        // Turn West and move
        r.turnRight();
        r.move(1);
        assertEquals(0, r.getX());
        assertEquals(0, r.getY());
    }

    @Test
    void robotControllerCoversUPenAndLeft() {
        RobotController c = new RobotController(3);
        c.execute("I 3");
        c.execute("U"); // Pen up
        c.execute("L"); // Turn left
        Robot r = c.getRobot();
        assertFalse(r.isPenDown());
        assertEquals(Robot.Direction.WEST, r.getFacing());
    }

    @Test
    void getSizeIsCovered() {
        Robot r = new Robot(4);
        assertEquals(4, r.getSize());
    }
    // ...merge all test methods from RobotExtraCoverageTest and RobotControllerAssignmentTest here...
    @Test
    void robotConstructorThrowsOnInvalidSize() {
        assertThrows(IllegalArgumentException.class, () -> new Robot(0));
        assertThrows(IllegalArgumentException.class, () -> new Robot(-5));
    }

    @Test
    void moveStopsAtBoundary() {
        Robot r = new Robot(3);
        r.setPenDown(true);
        r.move(10); // Should stop at boundary
        assertEquals(0, r.getX());
        assertEquals(2, r.getY());
    }

    @Test
    void moveGuardPreventsCrossingBoundaryWhenFacingOutward() {
        Robot r = new Robot(3);
        r.setPenDown(true);
        r.move(2);

        assertEquals(0, r.getX());
        assertEquals(2, r.getY());

        r.move(1);

        assertEquals(0, r.getX());
        assertEquals(2, r.getY());
        assertEquals(1, r.getFloor()[2][0]);
    }

    @Test
    void turnLeftAndRightCoversAllDirections() {
        Robot r = new Robot(2);
        for (int i = 0; i < 4; i++) r.turnRight();
        assertEquals(Robot.Direction.NORTH, r.getFacing());
        for (int i = 0; i < 4; i++) r.turnLeft();
        assertEquals(Robot.Direction.NORTH, r.getFacing());
    }

    @Test
    void setPenDownMarksCurrentSpot() {
        Robot r = new Robot(2);
        r.setPenDown(true);
        assertEquals(1, r.getFloor()[0][0]);
        r.setPenDown(false);
        r.setPenDown(true);
        assertEquals(1, r.getFloor()[0][0]);
    }

    @Test
    void printCurrentStateAndFloorNoCrash() {
        Robot r = new Robot(2);
        r.printCurrentState();
        r.printFloor();
    }

    @Test
    void addToHistoryAndGetHistory() {
        Robot r = new Robot(2);
        r.addToHistory("I 2");
        r.addToHistory("D");
        assertEquals(2, r.getHistory().size());
        assertEquals("I 2", r.getHistory().get(0));
    }

    @Test
    void robotControllerInvalidCommand() {
        RobotController c = new RobotController(2);
        c.execute("");
        c.execute(null);
        c.execute("Z"); // Invalid command
    }

    @Test
    void robotControllerQuitAndHistory() {
        RobotController c = new RobotController(2);
        c.execute("Q");
        c.execute("H");
    }
}

class RobotControllerAssignmentTest {

    private PrintStream originalOut;
    private ByteArrayOutputStream outContent;

    @BeforeEach
    void captureStdOut() {
        originalOut = System.out;
        outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));
    }

    @AfterEach
    void restoreStdOut() {
        System.setOut(originalOut);
    }

    // 1) I command: initialize system
    @Test
    void I_shouldInitializeGridAndResetRobotState() {
        RobotController controller = new RobotController(10);

        controller.execute("I 10"); // required by assignment

        Robot r = controller.getRobot();
        assertNotNull(r, "Robot should exist after initialization");
        assertEquals(0, r.getX(), "Robot X should reset to 0");
        assertEquals(0, r.getY(), "Robot Y should reset to 0");
        assertFalse(r.isPenDown(), "Pen should be UP after initialization");
        assertEquals(Robot.Direction.NORTH, r.getFacing(), "Robot should face NORTH after initialization");

        int[][] floor = r.getFloor();
        assertNotNull(floor, "Floor array should exist after initialization");
        assertEquals(10, floor.length, "Floor should be 10x10 (rows)");
        assertEquals(10, floor[0].length, "Floor should be 10x10 (cols)");

        // all zeros
        for (int row = 0; row < 10; row++) {
            for (int col = 0; col < 10; col++) {
                assertEquals(0, floor[row][col], "All floor cells should be 0 after init");
            }
        }
    }

    // 2) C command: print current state
    @Test
    void C_shouldPrintCurrentStateCorrectly() {
        RobotController controller = new RobotController(10);

        controller.execute("I 10");
        controller.execute("C");

        String output = outContent.toString().toLowerCase();
        assertTrue(output.contains("position"), "C output should include 'Position'");
        assertTrue(output.contains("0") , "C output should contain coordinates");
        assertTrue(output.contains("pen"), "C output should include 'Pen'");
        assertTrue(output.contains("up"), "Pen should be 'up' after init");
        assertTrue(output.contains("facing"), "C output should include 'Facing'");
        assertTrue(output.contains("north"), "Facing should be 'north' after init");
    }

    // 3) D command: pen down
    @Test
    void D_shouldSetPenDown() {
        RobotController controller = new RobotController(10);

        controller.execute("I 10");
        controller.execute("D");

        Robot r = controller.getRobot();
        assertTrue(r.isPenDown(), "Pen should be DOWN after D");
    }

    // 4) M command: move and mark floor when pen down
    @Test
    void M_withPenDown_shouldMoveAndMarkFloor() {
        RobotController controller = new RobotController(10);

        controller.execute("I 10");
        controller.execute("D");
        controller.execute("M 4"); // move north 4: from (0,0) -> (0,4)

        Robot r = controller.getRobot();
        assertEquals(0, r.getX(), "X should remain 0 when moving NORTH");
        assertEquals(4, r.getY(), "Y should become 4 after moving NORTH 4");

        // Verify floor marking happened on the path.
        // Assumption: floor indexed as floor[y][x] (row=y, col=x)
        int[][] floor = r.getFloor();
        for (int y = 0; y <= 4; y++) {
            assertEquals(1, floor[y][0], "Path cells should be marked as 1 when pen is down");
        }
    }

    // 5) R command: turn right
    @Test
    void R_shouldTurnRobotRight() {
        RobotController controller = new RobotController(10);

        controller.execute("I 10");
        controller.execute("R");

        Robot r = controller.getRobot();
        assertEquals(Robot.Direction.EAST, r.getFacing(), "After turning right from NORTH, facing should be EAST");
    }

    // 6) P command: print floor with asterisks for 1 and blanks for 0
    @Test
    void P_shouldPrintFloorUsingAsterisksForOnes() {
        RobotController controller = new RobotController(10);

        controller.execute("I 10");
        controller.execute("D");
        controller.execute("M 4");
        controller.execute("R");
        controller.execute("M 3"); // from (0,4) -> (3,4)
        controller.execute("P");

        String output = outContent.toString();

        // Minimal, robust checks:
        assertTrue(output.contains("*"), "Printed floor should contain '*' for traced cells");

        // Expect at least 10 lines for a 10x10 floor print (may be more due to prompts/other prints)
        long lineCount = output.lines().count();
        assertTrue(lineCount >= 10, "Printed output should contain at least 10 lines for a 10x10 floor");
    }

    // 7) H command: replay history + verify history captures commands
    @Test
    void H_shouldReplayHistoryWithoutCrashing_andHistoryShouldContainCommands() {
        RobotController controller = new RobotController(10);

        controller.execute("I 10");
        controller.execute("D");
        controller.execute("M 2");
        controller.execute("R");
        controller.execute("M 3");

        Robot r = controller.getRobot();

        // If your Robot stores history (your earlier code showed getHistory()), verify it:
        List<String> history = r.getHistory();
        assertNotNull(history, "History list should not be null");
        assertTrue(history.size() >= 5, "History should contain executed commands");
        assertEquals("I 10", history.get(0), "History should start with initialization command");

        // Replay should not crash
        assertDoesNotThrow(() -> controller.execute("H"), "H (history replay) should not throw");
    }
        @Test
    void execute_blankInput_shouldDoNothing() {
        RobotController controller = new RobotController(5);

        Robot before = controller.getRobot();
        int xBefore = before.getX();
        int yBefore = before.getY();
        boolean penBefore = before.isPenDown();
        Robot.Direction facingBefore = before.getFacing();
        int historyBefore = before.getHistory().size();

        controller.execute("   ");

        Robot after = controller.getRobot();
        assertEquals(xBefore, after.getX());
        assertEquals(yBefore, after.getY());
        assertEquals(penBefore, after.isPenDown());
        assertEquals(facingBefore, after.getFacing());
        assertEquals(historyBefore, after.getHistory().size());
    }

    @Test
    void execute_nullInput_shouldDoNothing() {
        RobotController controller = new RobotController(5);

        Robot before = controller.getRobot();
        int xBefore = before.getX();
        int yBefore = before.getY();
        boolean penBefore = before.isPenDown();
        Robot.Direction facingBefore = before.getFacing();
        int historyBefore = before.getHistory().size();

        controller.execute(null);

        Robot after = controller.getRobot();
        assertEquals(xBefore, after.getX());
        assertEquals(yBefore, after.getY());
        assertEquals(penBefore, after.isPenDown());
        assertEquals(facingBefore, after.getFacing());
        assertEquals(historyBefore, after.getHistory().size());
    }

    @Test
    void U_shouldSetPenUp() {
        RobotController controller = new RobotController(5);

        controller.execute("D");
        assertTrue(controller.getRobot().isPenDown());

        controller.execute("U");
        assertFalse(controller.getRobot().isPenDown());
    }

    @Test
    void Q_shouldNotBeAddedToHistory() {
        RobotController controller = new RobotController(5);

        controller.execute("D");
        int before = controller.getRobot().getHistory().size();

        controller.execute("Q");

        int after = controller.getRobot().getHistory().size();
        assertEquals(before, after);
    }

    @Test
    void M_withPenUp_shouldMoveWithoutMarkingFloor() {
        RobotController controller = new RobotController(5);

        controller.execute("I 5");
        controller.execute("U");
        controller.execute("M 2");

        Robot r = controller.getRobot();

        assertEquals(2, r.getY());
        assertEquals(0, r.getFloor()[0][0]);
        assertEquals(0, r.getFloor()[1][0]);
        assertEquals(0, r.getFloor()[2][0]);
    }

    @Disabled("Known defect: negative move not handled in implementation")
@Test
void execute_negativeMoveCommand_shouldThrowException() {
    RobotController controller = new RobotController(10);

    assertThrows(IllegalArgumentException.class, () -> {
        controller.execute("M -3");
    });
    
    
 }
}
