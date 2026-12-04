package com.comp2042.model;

import java.awt.Point;
import java.util.List;

/**
 * One playable level: its name, how many coins finish it, and the wall
 * cells read from its layout file.
 *
 * @param name   shown on the panel when the level starts, e.g. "Walled box"
 * @param target coins to eat on this level to finish it
 * @param walls  the blocked cells, fixed for the whole level
 */
public record Level(String name, int target, List<Point> walls) {

    /**
     * Copies the walls, so changing the list or a Point passed in can't
     * move a wall later.
     */
    public Level {
        walls = walls.stream().map(Point::new).toList();
    }
}