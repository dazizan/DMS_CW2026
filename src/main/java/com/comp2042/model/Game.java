package com.comp2042.model;

import java.awt.Point;
import java.util.List;
import java.util.Objects;

/**
 * Game state for one round: board size, score, the current level and its
 * target, the number of coins needed to fill the board, speed and difficulty settings.
 * Holds no JavaFX objects, so it can be unit tested on its own.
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
    private final Difficulty difficulty;
    private final List<Level> levels;
    private int levelIndex;

    /**
     * Creates a game on an open grid with no levels.
     * It is won by filling the board
     *
     * @param x          grid width in cells
     * @param y          grid height in cells
     * @param powerUp    true to spawn power-up coins as well as red ones
     * @param difficulty sets the speed and whether the snake wraps at walls
     * @throws NullPointerException if difficulty is null
     */
    public Game(int x, int y, boolean powerUp, Difficulty difficulty) {
        this(x, y, powerUp, difficulty, List.of());
    }

    /**
     * Creates a game played through the given levels in order.
     * Eating a level's target number of coins finishes it.
     * Finishing the last level wins the game.
     *
     * @param x          grid width in cells
     * @param y          grid height in cells
     * @param powerUp    true to spawn power-up coins as well as red ones
     * @param difficulty sets the speed and whether the snake wraps at walls
     * @param levels     the levels in order; empty for one open board won by filling it
     * @throws NullPointerException if difficulty or levels is null
     */
    public Game(int x, int y, boolean powerUp, Difficulty difficulty, List<Level> levels) {
        this.difficulty = Objects.requireNonNull(difficulty, "difficulty");
        this.levels = List.copyOf(levels);
        speed = difficulty.getSpeed();
        noBorder = difficulty.isWrapAround();
        this.powerUp = powerUp;
        width = x;
        height = y;
        maxScore = fullMaxScore();
        if (height > 50) {
            multiplier = 10;
        } else {
            multiplier = 20;
        }
    }

    /**
     * {@return true once the board is full, or once the last level's target is reached}
     */
    public boolean gameWon() {
        return coinsEaten == maxScore || (isLevelComplete() && !hasNextLevel());
    }

    /**
     * {@return true once the coins eaten on this level reach its target}
     * Always false with no levels.
     */
    public boolean isLevelComplete() {
        return !levels.isEmpty() && coinsEaten >= levels.get(levelIndex).target();
    }

    /**
     * {@return true if another level follows this one}
     */
    public boolean hasNextLevel() {
        return levelIndex + 1 < levels.size();
    }

    /**
     * Moves on to the next level. The coin count starts again from 0, the
     * board-full target is worked out for the new walls, and any rainbow coin bonus ends.
     * Points carry over.
     *
     * @throws IllegalStateException if this is already the last level
     */
    public void nextLevel() {
        if (!hasNextLevel()) {
            throw new IllegalStateException("Already on the last level");
        }
        levelIndex++;
        coinsEaten = 0;
        maxScore = fullMaxScore();
        speedBonus = 0;
    }

    /**
     * {@return the current level's number, starting at 1}
     */
    public int getLevelNumber() {
        return levelIndex + 1;
    }

    /**
     * {@return the current level's name, or an empty string with no levels}
     */
    public String getLevelName() {
        return levels.isEmpty() ? "" : levels.get(levelIndex).name();
    }

    /**
     * {@return coins needed to finish this level, or to fill the board with no levels}
     */
    public int getLevelTarget() {
        return levels.isEmpty() ? maxScore : levels.get(levelIndex).target();
    }

    /**
     * {@return coins eaten on this level so far}
     */
    public int getCoinsEaten() {
        return coinsEaten;
    }

    /**
     * {@return the current level's wall cells}
     * Empty with no levels.
     */
    public List<Point> getWalls() {
        return levels.isEmpty() ? List.of() : levels.get(levelIndex).walls();
    }

    // Every open cell, minus the 2 the snake starts on
    private int fullMaxScore() {
        return width * height - 2 - getWalls().size();
    }

    /**
     * Counts one more coin eaten towards this level's target and the win target.
     */

    public void incScore() {
        coinsEaten++;
    }

    /**
     * Lowers the win target when a silver coin adds obstacles because each obstacle takes a cell the snake can no longer fill
     *
     * @param num number of obstacles actually added
     */
    public void decMaxScore(int num) {
        this.maxScore -= (num);
    }

    /**
     * {@return grid width in cells}
     */
    public int getWidth() {
        return width;
    }

    /**
     * {@return grid height in cells}
     */
    public int getHeight() {
        return height;
    }

    /**
     * Returns the number of coins that fill the board.
     * Starts at width * height - 2, minus the level's walls, and drops by one for every obstacle a silver coin adds.
     *
     * @return the coins eaten on this level at which the board is full
     */
    public int getMaxScore() {
        return maxScore;
    }

    /**
     * Starts a new round from level 1: clears the coins eaten and the points, and restores the full win target.
     * This isso earlier silver coin penalties don't carry over
     */
    public void resetScore() {
        levelIndex = 0;
        coinsEaten = 0;
        points = 0;
        maxScore = fullMaxScore();
        speedBonus = 0;
    }

    /**
     * {@return size of one grid cell in pixels: 20, or 10 on boards taller than 50 rows}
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
     * {@return points shown on screen}
     */
    public int getScorePoints() {
        return points;
    }

    /**
     * {@return true if power-up coins can spawn}
     */
    public boolean isPowerUp() {
        return powerUp;
    }

    /**
     * {@return moves per second for this difficulty}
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
     * {@return the difficulty this game is played on; high scores are kept per difficulty}
     */
    public Difficulty getDifficulty() {
        return difficulty;
    }

    /**
     * {@return true if the snake wraps around the edges instead of dying at a wall}
     */
    public boolean isNoBorder() {
        return noBorder;
    }
}
