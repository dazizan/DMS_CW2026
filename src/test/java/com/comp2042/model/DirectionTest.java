package com.comp2042.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link Direction}. isOpposite is what stops the snake
 * reversing into itself, the bug fixed in PR #1 and again in PR #4.
 */
class DirectionTest {

    @ParameterizedTest(name = "{0} and {1} are opposite")
    @CsvSource({"UP, DOWN", "DOWN, UP", "LEFT, RIGHT", "RIGHT, LEFT"})
    void reversePairsAreOpposite(Direction a, Direction b) {
        assertTrue(a.isOpposite(b));
    }

    @ParameterizedTest(name = "{0} then {1} is a legal turn")
    @CsvSource({"UP, LEFT", "UP, RIGHT", "DOWN, LEFT", "DOWN, RIGHT",
            "LEFT, UP", "LEFT, DOWN", "RIGHT, UP", "RIGHT, DOWN"})
    void turnsAreNotOpposite(Direction a, Direction b) {
        assertFalse(a.isOpposite(b));
    }

    @ParameterizedTest(name = "{0} is not opposite itself")
    @EnumSource(Direction.class)
    void sameDirectionIsNotOpposite(Direction d) {
        assertFalse(d.isOpposite(d));
    }

    @Test
    @DisplayName("Every direction moves exactly one cell")
    void eachStepIsOneCell() {
        for (Direction d : Direction.values()) {
            assertEquals(1, Math.abs(d.getDx()) + Math.abs(d.getDy()), d.name());
        }
    }
}