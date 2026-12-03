package com.comp2042.model;

import java.util.Random;

/**
 * Everything a coin may change when it is eaten, bundled so that
 * {@link com.comp2042.model.coin.Coin#applyEffect} needs one parameter.
 *
 * @param game     score, win target and speed
 * @param snake    the snake that ate the coin
 * @param obstacle the obstacles on the board
 * @param random   source of random numbers; tests pass a predictable one
 */
public record GameContext(Game game, Snake snake, Obstacle obstacle, Random random) {
}