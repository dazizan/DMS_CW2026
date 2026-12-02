package com.comp2042.model;

import javafx.scene.paint.Color;

public class Game {
    private Color color = Color.web("feffe4");
    private int width;
    private int height;
    private int coinsEaten;
    private int maxScore;
    private double multiplier;
    private int points;
    private double speed;
    private boolean powerUp;
    private boolean noBorder;

    public Game(int x, int y, boolean powerUp, char difficulty) {
        if (difficulty == 'E') {
            speed = 8.5;
            noBorder = true;
        } else if (difficulty == 'N') {
            speed = 8.5;
            noBorder = false;
        } else if (difficulty == 'H') {
            speed = 13;
            noBorder = false;
        }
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

    public boolean gameWon() {
        return coinsEaten == maxScore;
    }

    public void incScore() {
        coinsEaten++;
    }

    public void decMaxScore(int num) {
        this.maxScore -= (num);
    }

    public int getWidth() {
        return width;
    }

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

    public void resetScore() {
        coinsEaten = 0;
        points = 0;
        maxScore = width * height - 2;
    }

    public Color getColor() {
        return color;
    }

    public double getMultiplier() {
        return multiplier;
    }

    public void addPoints(int n) {
        points += n;
    }

    public int getScorePoints() {
        return points;
    }

    public boolean isPowerUp() {
        return powerUp;
    }

    public double getSpeed() {
        return speed;
    }

    public boolean isNoBorder() {
        return noBorder;
    }
}
