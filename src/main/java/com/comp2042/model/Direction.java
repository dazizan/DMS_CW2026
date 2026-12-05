package com.comp2042.model;

/**
 * The four directions the snake can move in. Each one knows its step on the
 * grid, the rotation its sprites need, and which direction reverses it.
 */
public enum Direction {
    /** One row up the screen; the sprite is not turned. */
    UP(0, -1, 0),
    /** One row down the screen; the sprite turns 180 degrees. */
    DOWN(0, 1, 180),
    /** One column left; the sprite turns 270 degrees. */
    LEFT(-1, 0, 270),
    /** One column right; the sprite turns 90 degrees. */
    RIGHT(1, 0, 90);

    private final int dx;
    private final int dy;
    private final int angle;

    Direction(int dx, int dy, int angle) {
        this.dx = dx;
        this.dy = dy;
        this.angle = angle;
    }

    /** {@return change in x for one step (-1, 0 or 1)} */
    public int getDx() {
        return dx;
    }

    /** {@return change in y for one step (-1, 0 or 1); y grows downwards} */
    public int getDy() {
        return dy;
    }

    /** {@return clockwise rotation in degrees for a sprite drawn facing up} */
    public int getAngle() {
        return angle;
    }

    /**
     * Tells whether turning to {@code other} would reverse the snake into itself.
     *
     * @param other the direction the player asked for
     * @return true if {@code other} points exactly the opposite way
     */
    public boolean isOpposite(Direction other) {
        return dx == -other.dx && dy == -other.dy;
    }
}