package com.comp2042.model;

/**
 * Difficulty levels. Each sets how fast the snake moves and whether it wraps
 * around the edges instead of dying at a wall.
 */
public enum Difficulty {
    /** 8.5 moves a second; the snake wraps around the edges. */
    EASY(8.5, true, "Easy"),
    /** 8.5 moves a second; hitting a wall ends the game. */
    NORMAL(8.5, false, "Normal"),
    /** 13 moves a second; hitting a wall ends the game. */
    HARD(13, false, "Hard");

    private final double speed;
    private final boolean wrapAround;
    private final String label;

    Difficulty(double speed, boolean wrapAround, String label) {
        this.speed = speed;
        this.wrapAround = wrapAround;
        this.label = label;
    }

    /** {@return moves per second} */
    public double getSpeed() {
        return speed;
    }

    /** {@return true if the snake comes out on the other side at a wall} */
    public boolean isWrapAround() {
        return wrapAround;

}


/**
 * {@return the name shown on the settings button, e.g. "Normal"}
 */
public String getLabel() {
    return label;
}

/**
 * Steps to the next difficulty, as the settings button does on each click.
 *
 * @return EASY gives NORMAL, NORMAL gives HARD, and HARD goes back to EASY
 */
public Difficulty next() {
    Difficulty[] all = values();
    return all[(ordinal() + 1) % all.length];
    }
}