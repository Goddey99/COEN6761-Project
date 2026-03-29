package com.concordia;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Supplementary Data Flow Tests for Robot.move(int steps)
 *
 * These tests complement RobotMoveDataFlowTest.java by covering:
 * - DU10 (penDown toggled false after true)
 * - DU12 on all 4 wall boundaries (not just NORTH)
 * - steps=1 exactly at boundary (boundary precision)
 * - DU10 distinguishing setPenDown() side effect vs move() floor marking
 */
public class RobotMoveDataFlowTest {

    private Robot robot;

    @BeforeEach
    void setUp() {
        robot = new Robot(10);
    }

    // -------------------------------------------------------
    // DU10 supplement: setPenDown(false) after true — floor NOT marked on
    // subsequent move
    // -------------------------------------------------------

    @Test
    @DisplayName("DU10 — pen toggled back up: move after pen-up does NOT mark floor")
    void testMove_PenToggledBackUp_FloorNotMarked() {
        robot.setPenDown(true);
        robot.setPenDown(false); // toggle back up
        robot.move(3);
        int[][] floor = robot.getFloor();
        // floor[0][0] was marked when pen went down (setPenDown side effect)
        // but cells 1,2,3 should NOT be marked since pen is back up
        assertEquals(0, floor[1][0], "Cell y=1 should not be marked after pen toggled up");
        assertEquals(0, floor[2][0], "Cell y=2 should not be marked after pen toggled up");
        assertEquals(0, floor[3][0], "Cell y=3 should not be marked after pen toggled up");
    }

    // -------------------------------------------------------
    // DU10: clarify setPenDown side effect vs move() marking
    // -------------------------------------------------------

    @Test
    @DisplayName("DU10 — setPenDown marks current cell; move() marks cells visited during movement")
    void testMove_PenDown_SideEffectVsMovement() {
        // setPenDown marks [0][0] immediately (side effect in setPenDown, not move)
        robot.setPenDown(true);
        int[][] floor = robot.getFloor();
        assertEquals(1, floor[0][0], "setPenDown itself marks current cell [0][0]");

        // Now move — move() should mark [1][0], [2][0]
        robot.move(2);
        assertEquals(1, floor[1][0], "move() marks cell [1][0]");
        assertEquals(1, floor[2][0], "move() marks cell [2][0]");
        assertEquals(0, floor[3][0], "Cell beyond move should remain 0");
    }

    // -------------------------------------------------------
    // DU12 — SOUTH wall boundary (y=0 is the bottom)
    // -------------------------------------------------------

    @Test
    @DisplayName("DU12/DU7 — SOUTH boundary: robot stops at y=0, does not go negative")
    void testMove_South_StopsAtYZero() {
        // Robot starts at y=0 facing NORTH, move up first
        robot.move(3); // now at y=3
        robot.turnRight(); // EAST
        robot.turnRight(); // SOUTH
        robot.move(10); // try to go past y=0
        assertEquals(0, robot.getY(), "Robot should stop at y=0 (south wall)");
    }

    // -------------------------------------------------------
    // DU12 — EAST wall boundary (x=9 is the right edge on 10x10)
    // -------------------------------------------------------

    @Test
    @DisplayName("DU12/DU4 — EAST boundary: robot stops at x=9, does not exceed grid")
    void testMove_East_StopsAtXMax() {
        robot.turnRight(); // EAST
        robot.move(20); // try to go well past x=9
        assertEquals(9, robot.getX(), "Robot should stop at x=9 (east wall)");
    }

    // -------------------------------------------------------
    // DU12 — WEST wall boundary (x=0 is the left edge)
    // -------------------------------------------------------

    @Test
    @DisplayName("DU12/DU5 — WEST boundary: robot stops at x=0, does not go negative")
    void testMove_West_StopsAtXZero() {
        robot.turnRight(); // EAST
        robot.move(5); // move to x=5 first
        robot.turnRight(); // SOUTH
        robot.turnRight(); // WEST
        robot.move(20); // try to go well past x=0
        assertEquals(0, robot.getX(), "Robot should stop at x=0 (west wall)");
    }

    // -------------------------------------------------------
    // DU12 — NORTH wall boundary (y=9 is top edge on 10x10)
    // -------------------------------------------------------

    @Test
    @DisplayName("DU12/DU6 — NORTH boundary: robot stops at y=9, does not exceed grid")
    void testMove_North_StopsAtYMax() {
        robot.move(20); // already tested in main file but confirmed here for completeness
        assertEquals(9, robot.getY(), "Robot should stop at y=9 (north wall)");
    }

    // -------------------------------------------------------
    // Boundary precision: steps=1 from edge — lands exactly on edge, no break
    // -------------------------------------------------------

    @Test
    @DisplayName("DU6/DU12 — steps=1 from one cell before edge: lands exactly on boundary")
    void testMove_OneStepToExactBoundary_NoBoundaryBreak() {
        robot.move(8); // now at y=8, one step from y=9
        robot.move(1); // should land exactly at y=9, no break
        assertEquals(9, robot.getY(), "Robot should land exactly at y=9");
    }

    @Test
    @DisplayName("DU4/DU12 — steps=1 from one cell before east edge: lands exactly on boundary")
    void testMove_OneStepToExactEastBoundary() {
        robot.turnRight(); // EAST
        robot.move(8); // at x=8
        robot.move(1); // should land at x=9 exactly
        assertEquals(9, robot.getX(), "Robot should land exactly at x=9");
    }

    // -------------------------------------------------------
    // DU12 — already at boundary, move 1 → break immediately
    // -------------------------------------------------------

    @Test
    @DisplayName("DU12 — robot already at north wall, move 1: break fires on first iteration")
    void testMove_AlreadyAtBoundary_BreakOnFirstStep() {
        robot.move(9); // at y=9 (north wall)
        int yBefore = robot.getY();
        robot.move(1); // should break immediately
        assertEquals(yBefore, robot.getY(), "Position must not change when already at boundary");
    }

    // -------------------------------------------------------
    // DU8/DU9 — floor marking stops at boundary even with pen down
    // -------------------------------------------------------

    @Test
    @DisplayName("DU8/DU9/DU12 — pen down, hits EAST wall: floor marked up to x=9, not beyond")
    void testMove_East_PenDown_StopsMarkingAtBoundary() {
        robot.setPenDown(true);
        robot.turnRight(); // EAST
        robot.move(20); // will stop at x=9
        int[][] floor = robot.getFloor();
        for (int col = 0; col <= 9; col++) {
            assertEquals(1, floor[0][col], "Col " + col + " should be marked");
        }
        assertEquals(9, robot.getX());
    }
}
