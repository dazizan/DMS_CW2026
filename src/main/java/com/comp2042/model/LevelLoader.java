package com.comp2042.model;

import java.awt.Point;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads levels from the text files in resources/com/comp2042/levels. A file
 * has a name line, a target line, then one line per grid row, where '#' is
 * a wall and '.' is open floor:
 * <pre>
 * name=Walled box
 * target=10
 * ####################
 * #..................#
 * </pre>
 * The files are named level1.txt, level2.txt and so on. Adding the next
 * file adds a level without changing any code.
 */
public final class LevelLoader {

    private static final String FOLDER = "/com/comp2042/levels/";
    private static final char WALL = '#';
    private static final char FLOOR = '.';

    private LevelLoader() {
    }

    /**
     * Loads level1.txt, level2.txt and so on, stopping at the first number
     * that has no file.
     *
     * @param width  grid width in cells; every row must be this long
     * @param height grid height in cells; every file must have this many rows
     * @return the levels in order, at least one
     * @throws IllegalStateException    if there is no level1.txt
     * @throws IllegalArgumentException if a file is malformed; the message names the file and line
     */
    public static List<Level> loadAll(int width, int height) {
        List<Level> levels = new ArrayList<>();
        for (int n = 1; ; n++) {
            String file = "level" + n + ".txt";
            InputStream in = LevelLoader.class.getResourceAsStream(FOLDER + file);
            if (in == null) {
                break;
            }
            levels.add(parse(file, readLines(in), width, height));
        }
        if (levels.isEmpty()) {
            throw new IllegalStateException("No level files found in " + FOLDER);
        }
        return levels;
    }

    /**
     * Builds a level from the lines of a layout file.
     *
     * @param source file name used in error messages, e.g. "level2.txt"
     * @param lines  the file's lines; blank lines at the end are ignored
     * @param width  grid width in cells
     * @param height grid height in cells
     * @return the level
     * @throws IllegalArgumentException if the lines don't follow the format,
     *                                  or a wall covers the snake's starting cells
     */
    public static Level parse(String source, List<String> lines, int width, int height) {
        List<String> rows = new ArrayList<>(lines);
        while (!rows.isEmpty() && rows.get(rows.size() - 1).isBlank()) {
            rows.remove(rows.size() - 1);
        }
        if (rows.size() != height + 2) {
            throw new IllegalArgumentException(source + ": expected a name line, a target line and "
                    + height + " grid rows, found " + rows.size() + " lines");
        }
        String name = value(source, rows, 0, "name");
        int target = target(source, value(source, rows, 1, "target"));

        List<Point> walls = new ArrayList<>();
        for (int y = 0; y < height; y++) {
            String row = rows.get(y + 2);
            int line = y + 3;
            if (row.length() != width) {
                throw error(source, line, "expected " + width + " characters, found " + row.length());
            }
            for (int x = 0; x < width; x++) {
                char c = row.charAt(x);
                if (c == WALL) {
                    walls.add(new Point(x, y));
                } else if (c != FLOOR) {
                    throw error(source, line, "unexpected '" + c + "' in column " + (x + 1) + ", use '#' or '.'");
                }
            }
        }

        // The snake starts with its head in the middle and its tail one cell to the right
        checkOpen(source, walls, new Point(width / 2, height / 2));
        checkOpen(source, walls, new Point(width / 2 + 1, height / 2));
        return new Level(name, target, walls);
    }

    // Reads "key=value" from the given line and returns the value
    private static String value(String source, List<String> rows, int index, String key) {
        String row = rows.get(index);
        String prefix = key + "=";
        if (!row.startsWith(prefix) || row.substring(prefix.length()).isBlank()) {
            throw error(source, index + 1, "expected " + prefix + "..., found \"" + row + "\"");
        }
        return row.substring(prefix.length()).trim();
    }

    private static int target(String source, String value) {
        try {
            int target = Integer.parseInt(value);
            if (target >= 1) {
                return target;
            }
        } catch (NumberFormatException e) {
            // reported below, with the line number
        }
        throw error(source, 2, "target must be a whole number of 1 or more, found \"" + value + "\"");
    }

    private static void checkOpen(String source, List<Point> walls, Point cell) {
        if (walls.contains(cell)) {
            throw error(source, cell.y + 3, "wall on the snake's starting cell (" + cell.x + ", " + cell.y + ")");
        }
    }

    private static IllegalArgumentException error(String source, int line, String message) {
        return new IllegalArgumentException(source + " line " + line + ": " + message);
    }

    private static List<String> readLines(InputStream in) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            return reader.lines().toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}