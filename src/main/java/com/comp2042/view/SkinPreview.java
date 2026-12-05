package com.comp2042.view;

import com.comp2042.model.Direction;
import com.comp2042.model.Skin;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;

/**
 * The snake shown on the Skins screen: a tail, two body cells and a head, heading right.
 * A locked skin is drawn at half opacity behind a padlock.
 * MainMenu.fxml places it.
 * The menu controller tells it which skin to show
 */
public class SkinPreview extends StackPane {

    private static final double CELL = 50;
    private static final double LOCK_SIZE = 70;
    private static final double LOCKED_OPACITY = 0.5;

    private final ImageView tail = cell(90);
    private final ImageView body = cell(270);
    private final ImageView neck = cell(270);
    private final ImageView head = cell(Direction.RIGHT.getAngle());
    private final HBox snake = new HBox(tail, body, neck, head);
    private final ImageView lock = new ImageView(Assets.sprite("lock.png"));

    /**
     * Creates the preview showing the green snake. FXMLLoader calls this.
     */
    public SkinPreview() {
        lock.setFitWidth(LOCK_SIZE);
        lock.setFitHeight(LOCK_SIZE);
        snake.setMaxSize(CELL * 4, CELL);
        getChildren().addAll(snake, lock);
        show(Skin.GREEN, true);
    }

    /**
     * Shows a skin, greyed out with a padlock in front if it is locked
     *
     * @param skin     the skin to show
     * @param unlocked false to grey it out and show the padlock
     */
    public void show(Skin skin, boolean unlocked) {
        tail.setImage(Assets.sprite(skin.getTailSprite()));
        body.setImage(Assets.sprite(skin.getBodySprite()));
        neck.setImage(Assets.sprite(skin.getBodySprite()));
        head.setImage(Assets.sprite(skin.getHeadSprite()));
        snake.setOpacity(unlocked ? 1 : LOCKED_OPACITY);
        lock.setVisible(!unlocked);
    }

    // One grid cell, turned the way GameView turns it for a snake heading right
    private static ImageView cell(double angle) {
        ImageView view = new ImageView();
        view.setFitWidth(CELL);
        view.setFitHeight(CELL);
        view.setRotate(angle);
        return view;
    }
}