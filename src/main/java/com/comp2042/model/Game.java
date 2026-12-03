package com.comp2042.model;

import java.util.Objects;

/**
 * Game state for one round: board size, score, the number of coins needed
 * to win, speed and difficulty settings. Holds no JavaFX objects, so it can
 * be unit tested on its own.
 */
public class Game {
    private int width;
    private int height;
    private int coinsEaten;
    private int maxScore;
    private double multiplier;
    private int points;
    private double speed;
    private double speedBonus;
    private boolean powerUp;
    private boolean noBorder;

    /**
     * Creates a game on a grid of the given size.
     *
     * @param x          grid width in cells
     * @param y          grid height in cells
     * @param powerUp    true to spawn power-up coins as well as red ones
     * @param difficulty sets the speed and whether the snake wraps at walls
     * @throws NullPointerException if difficulty is null
     */
    public Game(int x, int y, boolean powerUp, Difficulty difficulty) {
        Objects.requireNonNull(difficulty, "difficulty");
        speed = difficulty.getSpeed();
        noBorder = difficulty.isWrapAround();
        this.powerUp = powerUp;
        width = x;
        height = y;
        maxScore = x * y - 2;
        if (height > 50) {
            multiplier = 10;
        } else {
            multiplier = 20;
        }
    }

    /**
     * @return true once the coins eaten equal the win target
     */
    public boolean gameWon() {
        return coinsEaten == maxScore;
    }

    /**
     * Counts one more coin eaten towards the win target.
     */
    public void incScore() {
        coinsEaten++;
    }

    /**
     * Lowers the win target when a silver coin adds obstacles, because each
     * obstacle takes a cell the snake can no longer fill (bug B1).
     *
     * @param num number of obstacles actually added
     */
    public void decMaxScore(int num) {
        this.maxScore -= (num);
    }

    /**
     * @return grid width in cells
     */
    public int getWidth() {
        return width;
    }

    /**
     * @return grid height in cells
     */
    public int getHeight() {
        return height;
    }

    /**
     * Returns the number of coins needed to win. Starts at width * height - 2
     * and drops by one for every obstacle a silver coin adds
     *
     * @return the score at which the game is won
     */
    public int getMaxScore() {
        return maxScore;
    }

    /**
     * Starts a new round: clears the coins eaten and the points, and restores
     * the full win target so earlier silver coin penalties don't carry over
     * (bug B1).
     */
    public void resetScore() {
        coinsEaten = 0;
        points = 0;
        maxScore = width * height - 2;
        speedBonus = 0;
    }

    /**
     * @return size of one grid cell in pixels: 20, or 10 on boards taller than 50 rows
     */
    public double getMultiplier() {
        return multiplier;
    }

    /**
     * Adds a coin's points to the score shown on screen.
     *
     * @param n points to add
     */
    public void addPoints(int n) {
        points += n;
    }

    /**
     * @return points shown on screen
     */
    public int getScorePoints() {
        return points;
    }

    /**
     * @return true if power-up coins can spawn
     */
    public boolean isPowerUp() {
        return powerUp;
    }

    /**
     * @return moves per second for this difficulty
     */
    public double getSpeed() {
        return speed;
    }

    /**
     * Sets the extra speed from a rainbow coin. Setting it to 0 removes it.
     *
     * @param bonus extra moves per second
     */
    public void setSpeedBonus(double bonus) {
        speedBonus = bonus;
    }

    /**
     * Returns the speed the game should run at right now
     *
     * @return base speed plus any rainbow coin bonus, in move per second
     */
    public double getCurrentSpeed() {
        return speed + speedBonus;
    }

    /**
     * @return true if the snake wraps around the edges instead of dying at a wall
     */
    public boolean isNoBorder() {
        return noBorder;
    }
}
