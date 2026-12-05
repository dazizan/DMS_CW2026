package com.comp2042.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link Skin}:
 * which best scores unlock each skin, the text the Skins screen shows, and the sprite file names.
 * The scores live in a store in a temporary folder, as in HighScoreStoreTest
 */
class SkinTest {

    @TempDir
    Path folder;

    private HighScoreStore scores;

    @BeforeEach
    void setUp() {
        scores = new HighScoreStore(folder.resolve("scores.properties"));
    }

    // ----- Normal cases -----

    @Test
    @DisplayName("With no scores yet, only green is unlocked")
    void onlyGreenAtFirst() {
        for (Skin skin : Skin.values()) {
            assertEquals(skin == Skin.GREEN, skin.isUnlocked(scores), skin.name());
        }
    }

    @Test
    @DisplayName("A Hard score also counts for the Normal skins")
    void harderScoreCounts() {
        scores.submit(Difficulty.HARD, 150);

        assertAll(
                () -> assertTrue(Skin.BLUE.isUnlocked(scores)),
                () -> assertTrue(Skin.PURPLE.isUnlocked(scores)),
                () -> assertTrue(Skin.RED.isUnlocked(scores)),
                () -> assertFalse(Skin.BLACK.isUnlocked(scores)));
    }

    @Test
    @DisplayName("bestTowards takes the highest best on the skin's difficulty or a harder one, never an easier one")
    void bestTowardsTakesHighest() {
        scores.submit(Difficulty.EASY, 160);
        scores.submit(Difficulty.NORMAL, 90);
        scores.submit(Difficulty.HARD, 110);

        assertAll(
                () -> assertEquals(110, Skin.BLUE.bestTowards(scores)),
                () -> assertEquals(110, Skin.RED.bestTowards(scores)),
                () -> assertEquals(0, Skin.GREEN.bestTowards(new HighScoreStore(folder.resolve("none.properties")))));
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource({
            "GREEN, Unlocked from the start",
            "BLUE, Score 100 on Normal or harder",
            "PURPLE, Score 150 on Normal or harder",
            "GOLD, Score 250 on Hard"})
    void requirementIsWhatTheSkinsScreenShows(Skin skin, String text) {
        assertEquals(text, skin.getRequirement());
    }

    @Test
    @DisplayName("Green keeps the original sprite names; other skins add their colour")
    void spriteNames() {
        assertAll(
                () -> assertEquals("snakehead.png", Skin.GREEN.getHeadSprite()),
                () -> assertEquals("snakehead_gold.png", Skin.GOLD.getHeadSprite()),
                () -> assertEquals("snakebody_gold.png", Skin.GOLD.getBodySprite()),
                () -> assertEquals("snaketurnleft_gold.png", Skin.GOLD.getTurnSprite()),
                () -> assertEquals("snaketail_gold.png", Skin.GOLD.getTailSprite()));
    }

    @Test
    @DisplayName("next and previous step through every skin and wrap around")
    void nextAndPreviousWrap() {
        assertAll(
                () -> assertEquals(Skin.BLUE, Skin.GREEN.next()),
                () -> assertEquals(Skin.GREEN, Skin.GOLD.next()),
                () -> assertEquals(Skin.GOLD, Skin.GREEN.previous()));
        for (Skin skin : Skin.values()) {
            assertEquals(skin, skin.next().previous(), skin.name());
        }
    }

    // ----- Edge cases -----

    @ParameterizedTest(name = "{0} unlocks at exactly its score, not one below")
    @EnumSource(value = Skin.class, mode = EnumSource.Mode.EXCLUDE, names = "GREEN")
    void unlocksAtExactScore(Skin skin) {
        scores.submit(skin.getDifficulty(), skin.getScore() - 1);
        assertFalse(skin.isUnlocked(scores));

        scores.submit(skin.getDifficulty(), skin.getScore());
        assertTrue(skin.isUnlocked(scores));
    }

    @Test
    @DisplayName("An easier difficulty never counts, however high the score")
    void easierScoreNeverCounts() {
        scores.submit(Difficulty.EASY, 500);
        scores.submit(Difficulty.NORMAL, 500);

        assertAll(
                () -> assertTrue(Skin.BLUE.isUnlocked(scores)),
                () -> assertTrue(Skin.PURPLE.isUnlocked(scores)),
                () -> assertFalse(Skin.RED.isUnlocked(scores)),
                () -> assertFalse(Skin.GOLD.isUnlocked(scores)));
    }

    @Test
    @DisplayName("Each skin is harder to earn than the one before: a higher score, a harder difficulty, or both")
    void eachSkinIsHarder() {
        Skin[] all = Skin.values();
        for (int i = 1; i < all.length; i++) {
            int harder = all[i].getDifficulty().compareTo(all[i - 1].getDifficulty());
            int higher = all[i].getScore() - all[i - 1].getScore();
            assertTrue(harder >= 0 && higher >= 0, all[i].name() + " is easier than the skin before it");
            assertTrue(harder > 0 || higher > 0, all[i].name() + " is no harder than the skin before it");
        }
        assertEquals(Skin.GOLD, all[all.length - 1], "Gold should be the last and hardest");
    }
}