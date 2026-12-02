package com.comp2042.view;

import javafx.scene.image.Image;

import java.net.URL;
import java.util.HashMap;
import java.util.Map;

/**
 * Loads each sprite from the resources folder once and hands out the same
 * {@link Image} on every later call. The model never touches images; only
 * the view asks this class for them.
 */
public final class Assets {

    private static final String SPRITE_FOLDER = "/com/comp2042/views/res/";
    private static final Map<String, Image> CACHE = new HashMap<>();

    private Assets() {
    }

    /**
     * Returns a sprite, loading it the first time it is asked for.
     *
     * @param fileName file name inside the res folder, e.g. "redcoin.png"
     * @return the loaded image, shared by every caller
     * @throws IllegalArgumentException if the file is not on the classpath
     */
    public static Image sprite(String fileName) {
        return CACHE.computeIfAbsent(fileName, Assets::load);
    }

    private static Image load(String fileName) {
        URL url = Assets.class.getResource(SPRITE_FOLDER + fileName);
        if (url == null) {
            throw new IllegalArgumentException("Missing sprite: " + SPRITE_FOLDER + fileName);
        }
        return new Image(url.toExternalForm());
    }
}