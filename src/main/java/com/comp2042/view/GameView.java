package com.comp2042.view;

import com.comp2042.model.Game;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;
import com.comp2042.model.coin.Coin;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Screen;
import javafx.stage.Stage;
import java.awt.*;
import java.util.List;
import com.comp2042.model.Direction;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.StackPane;

public class GameView {

    private static final Color BACKGROUND = Color.web("feffe4");
    private static final Color OBSTACLE_COLOR = Color.BLACK;

    private final Image headSprite = Assets.sprite("snakehead.png");
    private final Image bodySprite = Assets.sprite("snakebody.png");
    private final Image turnSprite = Assets.sprite("snaketurnleft.png");
    private final Image tailSprite = Assets.sprite("snaketail.png");

    private Canvas gridCanvas;
    private GraphicsContext gc;

    private Label gameOverLabel;
    private Label gameWonLabel;
    private Label scoreLabel;
    private boolean gameOverVis = false;
    private boolean gameWonVis = false;

    private final Game game;
    private double initX;
    private double initY;
    private double fullScale = 1;
    private boolean fullsize = false;
    private int[][] turnArray;

    public GameView(Game game) {

        this.game = game;
        this.turnArray = new int[game.getWidth()][game.getHeight()];
    }

    public void resetTurns() {
        turnArray = new int[game.getWidth()][game.getHeight()];
    }

    public void makeScene(Scene scene, Snake snake, Coin coin, Obstacle obstacle) {
        Scene gameScene = scene;
        gridCanvas = new Canvas(gameScene.getWidth(), gameScene.getHeight());
        initX = scene.getWidth();
        initY = scene.getHeight();
        gc = gridCanvas.getGraphicsContext2D();
        drawGrid(coin, snake, obstacle);

        gameOverLabel = new Label("GAME OVER");
        gameOverLabel.setId("gameOverLabel");
        String css = "com/comp2042/views/styling.css";
        gameOverLabel.getStylesheets().add(css);
        gameOverLabel.setVisible(false);

        gameWonLabel = new Label("YOU WON!");
        gameWonLabel.setId("gameWonLabel");
        gameWonLabel.getStylesheets().add(css);
        gameWonLabel.setVisible(false);

        scoreLabel = new Label("Score: " + game.getScorePoints());
        scoreLabel.setId("scoreLabel");
        scoreLabel.getStylesheets().add(css);
        scoreLabel.setFont(new Font("Arial", 20));
        scoreLabel.setVisible(true);
    }

    /**
     * Puts the canvas and the three labels into the game window's pane and positions the labels
     *
     * @param pane the pane at the root of the game scene
     */
    public void addTo(StackPane pane) {
        pane.getChildren().addAll(gridCanvas, gameOverLabel, gameWonLabel, scoreLabel);
        pane.setPadding(new Insets(20));
        StackPane.setAlignment(gameOverLabel, Pos.TOP_CENTER);
        StackPane.setAlignment(gameWonLabel, Pos.TOP_CENTER);
        StackPane.setAlignment(scoreLabel, Pos.BOTTOM_CENTER);
    }

    public void scaleToFullscreen(boolean fullScreen, Stage primaryStage, Obstacle obstacle, Snake snake, Coin coin) {
        primaryStage.setFullScreen(fullScreen);

        double heightScale =
                Screen.getPrimary().getVisualBounds().getHeight() / initY;
        double widthScale =
                Screen.getPrimary().getVisualBounds().getWidth() / initX;

        if (fullScreen && !fullsize){
            fullScale = Math.min(heightScale, widthScale);
            gridCanvas.setWidth(initX * fullScale);
            gridCanvas.setHeight(initY * fullScale);
            fullsize = true;
        }   else if (!fullScreen){
            fullScale = 1;
            gridCanvas.setWidth(initX);
            gridCanvas.setHeight(initY);
            fullsize = false;
        }

        gameOverLabel.setFont(new Font("Arial", 25 * fullScale));
        gameWonLabel.setFont(new Font("Arial", 25 * fullScale));

        if (fullScreen) {
            setLabelSizes(50,35);
        }   else{
            setLabelSizes(15, 15);
        }
        drawGrid(coin, snake, obstacle);
    }

    private void setLabelSizes(int messageSize, int scoreSize){
        gameOverLabel.setStyle("-fx-font-size: " + messageSize + ";");
        gameWonLabel.setStyle("-fx-font-size: " + messageSize + ";");
        scoreLabel.setStyle("-fx-font-size: " + scoreSize + ";");
    }

    public void drawGrid(Coin coin, Snake snake, Obstacle obstacle) {
        gc.setFill(BACKGROUND);
        gc.fillRect(0, 0, gridCanvas.getWidth(), gridCanvas.getHeight());

        gc.drawImage(Assets.sprite(coin.getSpriteName()), (coin.getPos().x * game.getMultiplier()) * fullScale, (coin.getPos().y * game.getMultiplier()) * fullScale, game.getMultiplier() * fullScale - 3 * fullScale, game.getMultiplier() * fullScale - 3 * fullScale);

        List<Point> body = snake.getBody();
        for (int i = 0; i < body.size(); i++) {
            drawBody(snake, body, i);
        }

        drawHead(snake);

        gc.setFill(OBSTACLE_COLOR);
        for (Point point : obstacle.getObstacles()) {
            gc.fillRect(point.x * game.getMultiplier() * fullScale, point.y * game.getMultiplier() * fullScale, game.getMultiplier() * fullScale, game.getMultiplier() * fullScale);
        }
    }

    private void drawHead(Snake snake) {
        drawSprite(headSprite, snake.getDirection().getAngle(), snake.getHead());
    }

    private void drawBody(Snake snake, List<Point> body, int index) {
        Point point = body.get(index);
        Image sprite;
        double angle;
        if (body.size() <= 1) {
            sprite = tailSprite;
            angle = snake.getDirection().getAngle();
        } else if (index == 0) {
            sprite = tailSprite;
            angle = tailAngle(body.get(0), body.get(1));
        } else if (turnArray[point.x][point.y] != 0) {
            sprite = turnSprite;
            angle = 90 * turnArray[point.x][point.y];
        } else {
            sprite = bodySprite;
            angle = snake.getBodyDir(index);
        }

        Point tail = body.get(0);
        turnArray[tail.x][tail.y] = 0;

        drawSprite(sprite, angle, point);
    }

    // The tail sprite points away from the segment in front of it
    private static int tailAngle(Point tail, Point next) {
        if (next.x == tail.x && next.y == tail.y - 1) {
            return 0;
        } else if (next.x == tail.x && next.y == tail.y + 1) {
            return 180;
        } else if (next.x == tail.x - 1 && next.y == tail.y) {
            return 270;
        }
        return 90;
    }

    /**
     * Draws a sprite into one grid cell, turned clockwise around the cell's
     * centre. Rotating the canvas replaces the old ImageView.snapshot() call,
     * which built a new image for every segment on every tick.
     */
    private void drawSprite(Image sprite, double angle, Point cell) {
        double size = game.getMultiplier() * fullScale;
        gc.save();
        gc.translate(cell.x * size + size / 2, cell.y * size + size / 2);
        gc.rotate(angle);
        gc.drawImage(sprite, -size / 2, -size / 2, size, size);
        gc.restore();
    }

    public void turnDir(Snake snake, Direction from, Direction to) {
        int turn;
        if ((from == Direction.LEFT && to == Direction.UP) || (from == Direction.DOWN && to == Direction.RIGHT)) {
            turn = 2;
        } else if ((from == Direction.LEFT && to == Direction.DOWN) || (from == Direction.UP && to == Direction.RIGHT)) {
            turn = 3;
        } else if ((from == Direction.RIGHT && to == Direction.UP) || (from == Direction.DOWN && to == Direction.LEFT)) {
            turn = 1;
        } else if ((from == Direction.UP && to == Direction.LEFT) || (from == Direction.RIGHT && to == Direction.DOWN)) {
            turn = 4;
        } else {
            turn = 0;
        }
        Point head = snake.getHead();
        turnArray[head.x][head.y] = turn;
    }

    public void gameOver(Snake snake) {
        if (snake.getDead() && !gameOverVis) {
            gameOverVis = true;
            gameOverLabel.setVisible(true);
        } else if (!snake.getDead() && gameOverVis) {
            gameOverLabel.setVisible(false);
            gameOverVis = false;
        }
    }

    public void gameWon() {
        if (game.gameWon() && !gameWonVis) {
            gameWonVis = true;
            gameWonLabel.setVisible(true);
        } else if (!game.gameWon() && gameWonVis) {
            gameWonVis = false;
            gameWonLabel.setVisible(false);
        }
    }

    public void updateScoreLabel() {
        scoreLabel.setText("Score: " + game.getScorePoints());
    }

}
