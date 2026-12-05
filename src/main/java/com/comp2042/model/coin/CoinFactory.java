package com.comp2042.model.coin;

import com.comp2042.model.Game;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;

import java.util.Random;

/**
 * Creates every coin in the game: decides which kind comes next and lets it
 * pick a free cell. The Random is passed in, so a test can control both.
 */
public class CoinFactory {

    private final Random random;

    /**
     * Creates a factory that draws every coin's type and cell from one Random.
     *
     * @param random source of random numbers for coin type and position
     */
    public CoinFactory(Random random) {
        this.random = random;
    }

    /**
     * Creates the next coin.
     * With power-ups on, a roll from 0 to 11 picks it: 1 gold, 2 rainbow, 3 blue, 4 silver
     * (only while no silver coin obstacles are on the board,
     * walls don't count), 5 poison, anything else red.
     * With power-ups off it is always red
     *
     * @param game     supplies the board size and the power-up setting
     * @param snake    the coin is never placed on the snake
     * @param obstacle the coin is never placed on an obstacle
     * @return the new coin
     */
    public Coin create(Game game, Snake snake, Obstacle obstacle) {
        int w = game.getWidth();
        int h = game.getHeight();
        if (!game.isPowerUp()) {
            return new Coin(w, h, snake, obstacle, random);
        }
        int roll = random.nextInt(12);
        if (roll == 1) {
            return new GoldCoin(w, h, snake, obstacle, random);
        } else if (roll == 2) {
            return new RainbowCoin(w, h, snake, obstacle, random);
        } else if (roll == 3) {
            return new BlueCoin(w, h, snake, obstacle, random);
        } else if (roll == 4 && !obstacle.hasAddedObstacles()) {
            return new SilverCoin(w, h, snake, obstacle, random);
        } else if (roll == 5) {
            return new PoisonCoin(w, h, snake, obstacle, random);
        }
        return new Coin(w, h, snake, obstacle, random);
    }

    /**
     * Creates a plain red coin, used when a game starts or restarts.
     *
     * @param game     supplies the board size
     * @param snake    the coin is never placed on the snake
     * @param obstacle the coin is never placed on an obstacle
     * @return a red coin on a free cell
     */
    public Coin createRedCoin(Game game, Snake snake, Obstacle obstacle) {
        return new Coin(game.getWidth(), game.getHeight(), snake, obstacle, random);
    }
}
