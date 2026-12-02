package com.comp2042.model;

/**
 * Difficulty levels. Each sets how fast the snake moves and whether it wraps
 * around the edges instead of dying at a wall.
 */
public enum Difficulty {
    EASY(8.5, true),
    NORMAL(8.5, false),
    HARD(13, false);

    private final double speed;
    private final boolean wrapAround;

    Difficulty(double speed, boolean wrapAround) {
        this.speed = speed;
        this.wrapAround = wrapAround;
    }

    /** @return moves per second */
    public double getSpeed() {
        return speed;
    }

    /** @return true if the snake comes out on the other side at a wall */
    public boolean isWrapAround() {
        return wrapAround;
    }
}