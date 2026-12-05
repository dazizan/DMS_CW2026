package com.comp2042.model;

import java.awt.*;
import java.util.ArrayList;

/**
 * The snake's head and body on the grid. Each tick it moves one cell in a
 * {@link Direction}, then either wraps around or dies at a wall, and dies if
 * it runs into an obstacle or its own body. It grows by keeping its tail
 * when it eats a coin.
 */
public class Snake {
    private boolean dead = false;
    private final Point head = new Point();
    private final ArrayList<Point> body = new ArrayList<>();
    private final int gx;
    private final int gy;
    private boolean ignoreBorders = false;
    private boolean noBorder;
    private Obstacle obstacle;
    private Direction direction = Direction.LEFT;

    /**
     * Places a two-cell snake in the middle of the grid, facing left.
     *
     * @param x        grid width in cells
     * @param y        grid height in cells
     * @param noBorder true if the snake wraps around the edges instead of dying
     * @param obstacle the obstacles the snake can crash into
     */
    public Snake(int x, int y, boolean noBorder, Obstacle obstacle) {
        this.obstacle = obstacle;
        this.noBorder = noBorder;
        this.head.setLocation(x / 2, y / 2);
        this.body.add(new Point(x / 2 + 1, y / 2));
        this.gx = x;
        this.gy = y;
    }

    /**
     * Moves the head one cell. At a wall the snake wraps or dies; it also
     * dies on an obstacle, checked after any wrap, or on its own body.
     * The body grows by one here, and ateCoin trims it again when no coin was eaten.
     * A crash into a wall or an obstacle leaves the whole snake where it was
     *
     * @param dir direction to move in
     */
    public void move(Direction dir) {
        body.add(new Point(head));
        Point previous = new Point(head);
        head.translate(dir.getDx(), dir.getDy());

        if (borderControl()) {
            if (ignoreBorders || noBorder) {
                head.setLocation(Math.floorMod(head.x, gx), Math.floorMod(head.y, gy));
            } else {
                crash(previous);
                return;
            }
        }
        if (obstacle.getObstacles().contains(head)) {
            crash(previous);
            return;
        }
        direction = dir;

        if (body.size() > 4 && hitSelf() && !body.get(0).equals(head)) {
            dead = true;
        }
    }


    // Puts the head back on the cell it came from and takes off the body
    // cell that move() added for this step.
    // Left on, that cell is the head's own cell, so a body sprite is drawn under the head
    private void crash(Point previous) {
        head.setLocation(previous);
        body.remove(body.size() - 1);
        dead = true;
    }

    /**
     * Returns the rotation for a straight body sprite.
     *
     * @param bodyCount index of the segment in the body list
     * @return 270 if the segment lies horizontally, otherwise 0
     */
    public int getBodyDir(int bodyCount) {
        if (bodyCount == 0) {
            return 0;
        } else if (body.get(bodyCount).getY() == body.get(bodyCount - 1).getY()) {
            return 270;
        } else {
            return 0;
        }
    }

    /**
     * Checks whether the head is on the coin. If it isn't, the tail is
     * trimmed so the snake keeps its length; if it is, the snake grows by one.
     *
     * @param coinPos the coin's cell
     * @return true if the head is on the coin
     */
    public boolean ateCoin(Point coinPos) {
        if (!head.equals(coinPos)) {
            body.remove(0);
        }
        return head.equals(coinPos);
    }

    private boolean borderControl() {
        return head.getX() < 0 || head.getY() < 0 || head.getX() >= gx || head.getY() >= gy;
    }

    /**
     * Cuts up to the given number of cells off the tail,
     * always keeping at least one body cell behind the head.
     * Used by the poison coin.
     *
     * @param cells how many tail cells to cut
     * @return how many were cut
     */
    public int shrink(int cells) {
        int cut = 0;
        while (cut < cells && body.size() > 1) {
            body.remove(0);
            cut++;
        }
        return cut;
    }

    /**
     * {@return true if the head is on one of the body's cells}
     */
    public boolean hitSelf() {
        return body.contains(head);
    }

    /**
     * {@return a copy of the body cells, tail first; changing it doesn't move the snake}
     */
    public ArrayList<Point> getBody() {
        return new ArrayList<>(body);
    }

    /**
     * {@return a copy of the head's cell}
     */
    public Point getHead() {
        return new Point(head);
    }

    /**
     * {@return true once the snake has crashed}
     */
    public boolean getDead() {
        return dead;
    }

    /**
     * Turns wrapping on or off for this snake, used by the blue coin.
     *
     * @param ign true to pass through walls until the next coin
     */
    public void ignoreBorders(boolean ign) {
        ignoreBorders = ign;
    }

    /**
     * {@return the direction of the last move}
     */
    public Direction getDirection() {
        return direction;
    }
}
