package com.comp2042.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link LevelLoader}: reading a layout, the game's own
 * level files, and the clear errors for a malformed file.
 */
class LevelLoaderTest {

    // A 5 x 4 grid: the snake starts with its head on (2, 2) and its tail on (3, 2)
    private static final int WIDTH = 5;
    private static final int HEIGHT = 4;

    private static List<String> file(String name, String target, String... rows) {
        List<String> lines = new ArrayList<>();
        lines.add(name);
        lines.add(target);
        lines.addAll(List.of(rows));
        return lines;
    }

    private static Level parse(List<String> lines) {
        return LevelLoader.parse("test.txt", lines, WIDTH, HEIGHT);
    }

    // Parses the lines, which must fail, and returns the error message
    private static String errorFor(List<String> lines) {
        return assertThrows(IllegalArgumentException.class, () -> parse(lines)).getMessage();
    }

    // ----- Normal cases -----

    @Test
    @DisplayName("Reads the name, the target and every wall")
    void parsesLayout() {
        Level level = parse(file("name=Corners", "target=3",
                "#....",
                ".....",
                ".....",
                "....#"));

        assertAll(
                () -> assertEquals("Corners", level.name()),
                () -> assertEquals(3, level.target()),
                () -> assertEquals(List.of(new Point(0, 0), new Point(4, 3)), level.walls()));
    }

    @Test
    @DisplayName("Loads the game's own level files, open field first")
    void loadsTheGamesLevels() {
        List<Level> levels = LevelLoader.loadAll(20, 20);

        assertEquals(3, levels.size());
        assertTrue(levels.get(0).walls().isEmpty(), "level 1 should have no walls");
        for (Level level : levels) {
            assertTrue(level.target() >= 1, level.name());
        }
    }

    // ----- Edge cases -----

    @Test
    @DisplayName("An all-floor layout has no walls")
    void emptyLayoutHasNoWalls() {
        Level level = parse(file("name=Open", "target=1", ".....", ".....", ".....", "....."));
        assertTrue(level.walls().isEmpty());
    }

    @Test
    @DisplayName("Blank lines at the end of the file are ignored")
    void trailingBlankLinesIgnored() {
        Level level = parse(file("name=Open", "target=1", ".....", ".....", ".....", ".....", "", "  "));
        assertEquals("Open", level.name());
    }

    // ----- Error cases -----

    @Test
    @DisplayName("A row of the wrong length names its line")
    void wrongRowLength() {
        String message = errorFor(file("name=Bad", "target=1", ".....", "....", ".....", "....."));
        assertTrue(message.contains("test.txt line 4"), message);
        assertTrue(message.contains("expected 5 characters, found 4"), message);
    }

    @Test
    @DisplayName("A character other than # or . is rejected")
    void unknownCharacter() {
        String message = errorFor(file("name=Bad", "target=1", ".....", "..x..", ".....", "....."));
        assertTrue(message.contains("line 4"), message);
        assertTrue(message.contains("unexpected 'x' in column 3"), message);
    }

    @Test
    @DisplayName("Missing rows are reported")
    void tooFewRows() {
        String message = errorFor(file("name=Bad", "target=1", ".....", "....."));
        assertTrue(message.contains("expected a name line, a target line and 4 grid rows"), message);
    }

    @Test
    @DisplayName("The second line must be target=")
    void missingTarget() {
        String message = errorFor(file("name=Bad", "speed=3", ".....", ".....", ".....", "....."));
        assertTrue(message.contains("line 2: expected target="), message);
    }

    @Test
    @DisplayName("A target that isn't a whole number of 1 or more is rejected")
    void badTarget() {
        assertTrue(errorFor(file("name=Bad", "target=ten", ".....", ".....", ".....", "....."))
                .contains("target must be a whole number"));
        assertTrue(errorFor(file("name=Bad", "target=0", ".....", ".....", ".....", "....."))
                .contains("target must be a whole number"));
    }

    @Test
    @DisplayName("A wall on the snake's starting cells is rejected")
    void wallOnStart() {
        String message = errorFor(file("name=Bad", "target=1", ".....", ".....", "..#..", "....."));
        assertTrue(message.contains("starting cell (2, 2)"), message);
    }
}