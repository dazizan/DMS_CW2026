package com.comp2042.model.coin;

import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;

import java.util.Random;

public class RainbowCoin extends Coin {

    public RainbowCoin(int x, int y, Snake snake, Obstacle obstacle, Random random)
    {
        super(x, y, snake, obstacle, random);
    }

    public int getPoints() {
        int points = 5;
        return points;
    }

    public double getSpeedBonus() {
        double speedBonus = 5;
        return speedBonus;
    }

    @Override
    public String getSpriteName() {
        return "rainbowcoin.png";
    }
}