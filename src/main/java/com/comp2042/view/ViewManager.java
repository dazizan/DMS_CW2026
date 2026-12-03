package com.comp2042.view;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import javafx.scene.input.KeyCombination;

import java.io.IOException;

/**
 * Owns the game's two windows, the main menu and the game itself, and
 * switches between them. The main menu is loaded from MainMenu.fxml.
 */
public class ViewManager {

    private Stage primaryStage = new Stage();
    private AnchorPane root;

    private Stage gameStage;

    private final Image snakeLogo = Assets.sprite("SnakeLogoWhite.png");

    /**
     * Creates the manager; call {@link #initializeMainMenu()} to show the menu.
     */
    public ViewManager() {
    }

    /**
     * Loads MainMenu.fxml into the primary window and shows it.
     */
    public void initializeMainMenu() {
        try {
            FXMLLoader loader = new FXMLLoader();
            loader.setLocation(ViewManager.class.getResource("/com/comp2042/views/MainMenu.fxml"));
            root = loader.load();
        } catch (IOException exception) {
            exception.printStackTrace();
        }

        Scene mainScene = new Scene(root);

        primaryStage.setScene(mainScene);
        primaryStage.setResizable(false);
        primaryStage.getIcons().add(snakeLogo);
        primaryStage.setTitle("Snake Game");
        primaryStage.show();
    }

    /**
     * @return the main menu window
     */
    public Stage getPrimaryStage() {
        return primaryStage;
    }

    /**
     * Shows the main menu again after a game, at its own 550 x 400 size
     * and centred on the screen.
     */
    public void showMainMenu() {
        primaryStage.sizeToScene();
        primaryStage.centerOnScreen();
        primaryStage.show();
    }

    /**
     * Creates a fresh, non-resizable game window with the game's title and icon.
     */
    public void initGameStage() {
        gameStage = new Stage();
        gameStage.setTitle("Snake Game");
        gameStage.getIcons().add(snakeLogo);
        gameStage.setResizable(false);

        gameStage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);
        gameStage.setFullScreenExitHint("Press - to leave fullscreen");
    }



    /**
     * @return the game window, or null before {@link #initGameStage()} is called
     */
    public Stage getGameStage() {
        return gameStage;
    }
}
