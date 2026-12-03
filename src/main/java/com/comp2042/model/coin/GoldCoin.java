package com.comp2042.model.coin;

import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;

import java.util.Random;

/**
 * Gold coin: worth 15 points instead of 5, with no other effect
 */
public class GoldCoin extends Coin {

    /**
     * Places a gold coin on a random free cell
     *
     * @param x        grid width in cells
     * @param y        grid height in cells
     * @param snake    the coin is never placed on the snake
     * @param obstacle the coin is never placed on an obstacle
     * @param random   picks the cell
     */
    public GoldCoin(int x, int y, Snake snake, Obstacle obstacle, Random random) {
        super(x, y, snake, obstacle, random);
    }

    public int getPoints() {
        int points = 15;
        return points;
    }

    @Override
    public String getSpriteName() {
        return "goldcoin.png";
    }
}
