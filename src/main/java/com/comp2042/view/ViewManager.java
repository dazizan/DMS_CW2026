package com.comp2042.view;

import com.comp2042.controller.MainMenuController;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import javafx.scene.input.KeyCombination;
import javafx.geometry.Rectangle2D;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.StackPane;
import javafx.stage.Screen;

import java.io.IOException;

/**
 * Owns the game's two windows, the main menu and the game itself, and
 * switches between them. The main menu is loaded from MainMenu.fxml.
 */
public class ViewManager {

    private Stage primaryStage = new Stage();
    private AnchorPane root;
    private MainMenuController menuController;

    private Stage gameStage;

    private final Image snakeLogo = Assets.sprite("SnakeLogoWhite.png");

    /**
     * Creates the manager; call {@link #initializeMainMenu()} to show the menu.
     */
    public ViewManager() {
    }

    /**
     * Loads MainMenu.fxml into the primary window and shows it. + and - zoom the menu in and out
     */
    public void initializeMainMenu() {
        try {
            FXMLLoader loader = new FXMLLoader();
            loader.setLocation(ViewManager.class.getResource("/com/comp2042/views/MainMenu.fxml"));
            root = loader.load();
            menuController = loader.getController();
        } catch (IOException exception) {
            exception.printStackTrace();
        }

        // The StackPane keeps the 550 x 400 menu centred when it is zoomed in.
        // It takes the menu's stylesheet, so the .root rule keeps the background white.
        StackPane menuPane = new StackPane(root);
        menuPane.getStylesheets().setAll(root.getStylesheets());
        Scene mainScene = new Scene(menuPane);
        mainScene.setOnKeyPressed(this::handleMenuKey);

        primaryStage.setScene(mainScene);
        primaryStage.setResizable(false);
        primaryStage.getIcons().add(snakeLogo);
        primaryStage.setTitle("Snake Game");
        primaryStage.setFullScreenExitHint("Press - or ESC to leave fullscreen");
        primaryStage.fullScreenProperty().addListener(
                (property, wasFullScreen, isFullScreen) -> scaleMainMenu(isFullScreen));
        primaryStage.show();
    }

    /**
     * Shows the main menu again after a game, centred on the screen at its
     * own 550 x 400 size, or zoomed in if the game was.
     * The best score on the menu is refreshed first
     *
     * @param zoomedIn true to show the menu zoomed in
     */
    public void showMainMenu(boolean zoomedIn) {
        menuController.showBestScore();
        primaryStage.sizeToScene();
        primaryStage.centerOnScreen();
        primaryStage.setFullScreen(zoomedIn);
        primaryStage.show();
    }


    /**
     * Hides the main menu when a game starts. It leaves fullscreen first, so
     * the game window never opens while the menu fills the screen.
     */
    public void hideMainMenu() {
        primaryStage.setFullScreen(false);
        primaryStage.close();
    }

    /**
     * {@return true if the main menu is zoomed in, that is fullscreen}
     */
    public boolean isMenuZoomedIn() {
        return primaryStage.isFullScreen();
    }

    // + and - zoom the menu in and out, the same keys as in the game
    private void handleMenuKey(KeyEvent event) {
        KeyCode code = event.getCode();
        if (code == KeyCode.PLUS || code == KeyCode.EQUALS || code == KeyCode.ADD) {
            primaryStage.setFullScreen(true);
        } else if (code == KeyCode.MINUS || code == KeyCode.SUBTRACT) {
            primaryStage.setFullScreen(false);
        }
    }

    // Runs on every change to fullscreen, including ESC, so the scale always matches the window
    private void scaleMainMenu(boolean fullScreen) {
        double scale = 1;
        if (fullScreen) {
            Rectangle2D screen = Screen.getPrimary().getVisualBounds();
            scale = Math.min(screen.getWidth() / root.getPrefWidth(),
                    screen.getHeight() / root.getPrefHeight());
        }
        root.setScaleX(scale);
        root.setScaleY(scale);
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
     * {@return the game window, or null before {@link #initGameStage()} is called}
     */
    public Stage getGameStage() {
        return gameStage;
    }
}
