# Snake (COMP2042 coursework)

Mohd Daniel Amzar Nasrullah Mohd Azizan

This is my version of the JavaFX Snake game we were given for COMP2042 Developing Maintainable Software. I fixed the bugs I found, split the code into model, view and controller packages, added unit tests, then added levels, high scores, timed power-ups, a poison coin and unlockable skins.

## GitHub

https://github.com/dazizan/DMS_CW2026

Each fix, refactor and feature has its own branch and pull request. There are 35 merged PRs on `main`, and the PR numbers below point to them.

## Compilation instructions

You need JDK 25. The pom compiles for Java 25 because JavaFX 25 won't run on anything older than Java 23. You don't need Maven installed: the wrapper (`mvnw`) downloads Maven 3.9.9 the first time it runs.

```
git clone https://github.com/dazizan/DMS_CW2026.git
cd DMS_CW2026
./mvnw clean javafx:run
```

On Windows, use `mvnw.cmd` wherever this says `./mvnw`.

| Command | What it does |
| --- | --- |
| `./mvnw clean javafx:run` | Builds and starts the game |
| `./mvnw test` | Runs the JUnit 5 tests (144 tests in 14 classes) |
| `./mvnw javadoc:javadoc` | Writes the Javadoc to `target/reports/apidocs/index.html` |
| `./mvnw clean package` | Builds `target/snake-javafx.jar`, which starts with `java -jar target/snake-javafx.jar` |

In IntelliJ, open the folder as a Maven project and set the project SDK to JDK 25. Then run `javafx:run` from the Maven tool window (Plugins > javafx), or run `com.comp2042.Launcher`. Running `Main` directly stops with "JavaFX runtime components are missing", which is why `Launcher` exists.

The game saves two small files in your home folder: `.dms-snake-highscores.properties` for best scores and `.dms-snake-skin.properties` for the chosen skin. Delete both to start again with every skin locked.

### Controls

- Arrow keys steer. The snake waits for the first arrow press.
- P or ESC pauses and resumes.
- `+` (or `=`, or `+` on the number pad) goes fullscreen; `-` comes back. This works on the main menu too.

## Implemented and working properly

### Settings menu and in-game panels (PR #26, #29)

The original code had Easy and Hard modes but no way to select them, and restarting or leaving a game used hidden keys (TAB and ESC). The main menu now has Start, Skins, Settings and Quit. Settings switches the difficulty and turns power-up coins on or off:

- Easy: 8.5 moves a second, and the snake wraps round the edges.
- Normal: 8.5 moves a second, and a wall kills you.
- Hard: 13 moves a second, and a wall kills you.

In a game, a panel comes up when you pause, when a level starts, when you die and when you win, with Resume (or Play), Restart and Menu buttons. The `+` and `-` zoom carries over between the menu and the game in both directions.

### Levels (PR #30)

There are three levels: Open field (10 coins), Walled box (10 coins) and Maze (15 coins). Each one is a text file in `src/main/resources/com/comp2042/levels` where `#` is a wall and `.` is floor. Eat the target number of coins and the next level starts; finish the Maze and you win. The HUD shows the score and level progress, for example `Score: 35   Level 2 (4/10)`. Adding a `level4.txt` adds a fourth level without touching the code.

### High scores (PR #31)

The game keeps a best score for each difficulty. The main menu shows it ("Best (Normal): 120"), and the game-over and win panels show it too, with "New best" when you beat it. A missing or damaged file just means starting from 0.

### Coins, timed power-ups and the poison coin (PR #24, #32)

| Coin | Points | Effect |
| --- | --- | --- |
| Red | 5 | None |
| Gold | 15 | None |
| Rainbow | 5 | 5 extra moves a second for 5 seconds |
| Blue | 5 | Pass through the edges for 5 seconds |
| Silver | 5 | Adds 3 or more obstacles and lowers the win target by the number added. Only appears when no silver-coin obstacles are on the board |
| Poison | -10 (never below 0) | Snake ends up 2 cells shorter. Doesn't count towards the level target, and turns into a red coin if you leave it for 5 seconds |

With power-ups on, each special coin has a 1 in 12 chance of being the next one; otherwise you get red. With power-ups off every coin is red. A countdown at the top of the board ("Speed 4s", "Wrap 2s") shows the running power-up, and eating another rainbow or blue coin replaces it.

### Unlockable skins (PR #33)

There are six snake skins. A best score on the skin's difficulty or a harder one unlocks it. Easy scores never count.

| Skin | Unlocks at |
| --- | --- |
| Green | Start |
| Blue | 100 on Normal or Hard |
| Purple | 150 on Normal or Hard |
| Red | 150 on Hard |
| Black | 200 on Hard |
| Gold | 250 on Hard |

The Skins screen has arrows to flip through them. A locked skin is greyed out behind a padlock, with your best score towards it. Your choice is saved and used from the next game. Black and Gold need power-ups on: without gold coins a full run tops out at 175 points. Gold is meant to be rare. It needs about eight gold coins in a single Hard run.

### Tests and documentation

There are 144 JUnit 5 tests in 14 test classes, all under `src/test/java/com/comp2042/model`. They cover the snake, game, obstacles, levels, coins, power-up timer, high scores and skins, and most of the bug fixes below have a regression test. The controllers and views need a JavaFX window, so I checked those by playing.

Every class has Javadoc, and PR #35 cleared the last Javadoc warnings. `Design.pdf` is the class diagram of the final code.

## Implemented but not working properly

Three things don't behave the way you might expect.

The silver coin's lower win target hardly matters any more. Since levels went in, each level ends after 10 to 15 coins. The target the silver coin lowers is the number of free cells on the board (398 on Open field), so you finish the level long before it comes into play. The obstacles still appear and the target still drops by the right amount (`GameTest` checks it).

The jar only runs on the kind of system that built it. `./mvnw clean package` bundles the JavaFX native libraries for the machine doing the build. I built mine on macOS, so it won't start on Windows or Linux. Build it on the machine you want to run it on, or use `javafx:run`.

High scores and unlocked skins belong to the user account, not to the copy of the game. `HighScoreStore` and `SkinChoice` save to `.dms-snake-highscores.properties` and `.dms-snake-skin.properties` in the home folder, outside the project. Unzipping a fresh copy, cloning the repository again or moving the folder doesn't reset anything: the new copy reads the same files and starts with the old best scores and skins already unlocked. A marker testing the skins on an account where someone already played won't see them locked. To start fresh, delete both files from the home folder. Saving them inside the project folder, or adding a "Reset progress" button to Settings, would fix this.

## Features not implemented

- An input buffer for quick turns. The game takes one direction change per tick, so a second arrow press in the same tick is ignored. Queuing up to two turns would make tight corners easier. I ran out of time.
- `<` and `>` arrows beside the best score on the main menu, to switch difficulty without opening Settings. Planned but not started.
- Splitting `Snake.ateCoin()` in two. It still checks for a coin and trims the tail in one method, which breaks command-query separation. It was an optional refactor and I left it.

## New Java classes

All paths are under `src/main/java/com/comp2042/`.

| Class | Package | Why it exists |
| --- | --- | --- |
| `Launcher` | root | Starts the game from the jar and from the IDE. It calls `Main.main`, so the Java launcher never sees a JavaFX `Application` as the entry class and refuses to start |
| `Direction` | `model` | Enum for UP, DOWN, LEFT and RIGHT with the x/y step, sprite angle and `isOpposite()`. Replaced the `'U'`/`'D'` characters and the static key fields behind two of the bugs |
| `Difficulty` | `model` | Enum for EASY, NORMAL and HARD with speed and wrap-around. Replaced a `char` where any letter but E, N or H left the speed at 0 |
| `GameContext` | `model` | Record of the game, snake, obstacles and `Random`, passed to `Coin.applyEffect()` |
| `Level` | `model` | Record of a level's name, coin target and wall cells |
| `LevelLoader` | `model` | Reads `level1.txt`, `level2.txt` and so on. A malformed file gives an error naming the file and line |
| `PowerUpTimer` | `model` | Counts down the running power-up and ends its effect at zero, or when another power-up replaces it |
| `HighScoreStore` | `model` | Best score per difficulty, saved in the home folder |
| `Skin` | `model` | Enum of the six skins with each one's unlock rule and sprite names |
| `SkinChoice` | `model` | Remembers the chosen skin. Falls back to green if that skin is locked or the file is damaged |
| `CoinFactory` | `model.coin` | Decides which coin comes next. The `Random` is passed in, which lets tests use a seeded one |
| `PoisonCoin` | `model.coin` | The poison coin |
| `Assets` | `view` | Loads and caches every sprite. The model classes no longer touch images |
| `SkinPreview` | `view` | Draws a small snake in a given skin on the Skins screen, greyed out with a padlock when it's locked |

New resources: the three level files, a set of head, body, corner and tail sprites for each new skin, `poisoncoin.png` and `lock.png`. The 14 test classes are new as well.

## Modified Java classes

All 13 original classes are still here. Only `Main` stays in `com.comp2042`; the others moved into `controller`, `model`, `model.coin` and `view`, and the resources moved from `src/main/resources/resources/views` to `src/main/resources/com/comp2042/views` (PR #19). The variable `snek` is now `snake` everywhere (PR #17).

| Class | What changed |
| --- | --- |
| `GameController` | Steers with `Direction` instead of characters and static fields. Calls `coin.applyEffect(ctx)` instead of a `getClass().equals(...)` chain, so a new coin type needs no controller change. Gets coins from `CoinFactory`. Shows the panels, moves to the next level, saves high scores, runs the power-up countdown and plays the coin sound. Dead code (`calculateBonusScore`, `legacyScoreMultiplier`, `unusedObstacleCount`) removed |
| `MainMenuController` | Settings panel, Skins screen, Quit button and best-score label. Builds each game with the chosen difficulty, power-up setting, skin and levels, and opens it zoomed in if the menu was |
| `ViewManager` | `+` and `-` zoom the menu, through a fullscreen listener so ESC also resets it. Leaves fullscreen before switching windows. `initalizeMainMenu` renamed `initializeMainMenu` |
| `GameView` | Public fields made private. Rotated sprites are drawn straight onto the canvas instead of snapshotting an `ImageView` for every segment on every tick (about 850 snapshots a second for a 100-cell snake). Draws the chosen skin, the HUD, the countdown and the panels. Removed the duplicate private `drawGrid` and its unused parameters, and fixed the swapped `xScaling`/`yScaling` names |
| `Game` | Uses `Difficulty`. Holds the levels and steps through them. `score` and `scorePoints` became `coinsEaten` (towards the target) and `points` (on screen). Adds the rainbow coin's speed bonus |
| `Snake` | One movement path instead of four near-identical copies, one per direction. No images. `shrink()` for the poison coin, `crash()` for wall and obstacle hits. Unused `headColor`/`bodyColor` removed |
| `Obstacle` | Places obstacles on free cells only. Keeps a level's walls separate from the obstacles a silver coin adds. Hands out a read-only list |
| `Coin` | Base class for the coin Strategy: points, `applyEffect`, duration, `endEffect`, whether it counts towards the target, expiry and sprite name. Picks its cell from the free cells, so a full board can't make it loop forever |
| `GoldCoin`, `RainbowCoin`, `BlueCoin`, `SilverCoin` | Each applies its own effect. Rainbow and blue now last 5 seconds. Silver adds its obstacles and lowers the target itself. No images |
| `Main` | Calls the renamed `initializeMainMenu`. Javadoc |

### Bugs fixed

| PR | Class | Problem | Fix |
| --- | --- | --- | --- |
| #1, #4 | `GameController` | Pressing DOWN while moving UP was allowed, so the snake turned back into itself and died | Compare DOWN with UP, not with itself. #4 is the same one-line fix as #1, so count it once. `Direction.isOpposite()` replaced it later, tested in `DirectionTest` |
| #2 | `GameController` (now `CoinFactory`) | Rainbow coins never appeared: two coin types shared the roll `ran == 1` | Every coin type has its own roll. `CoinFactoryTest` covers it |
| #3 | `Obstacle` | Obstacles were placed at x = 1 to 20 on a grid that runs 0 to 19, so some landed off the board | Use 0 to width - 1 |
| #5 | `Obstacle` | Obstacles could land on each other, which threw the count off, or right in front of the snake, which meant an unavoidable crash | Pick only from free cells, skipping the snake, the coin and a safe zone around the head |
| #6 | `Snake` | With wrap-around on (Easy, or a blue coin), the snake could pass through an obstacle on the far edge, because the obstacle check ran before the wrap | Check after wrapping. This also merged the four copies of the movement code |
| #7 | `GameController` | ESC to the menu left the old game ticking in the background, and the static direction fields carried into the next game, so your first turn could be refused and the snake reversed into its tail | Stop the timeline when leaving and reset the direction for each new game |
| #8 | `GameController` | After the winning coin the game kept going, the snake crashed and GAME OVER appeared on top of YOU WON | Stop the timeline on a win |
| #9 | `GameController`, `Game` | Finishes #3. The silver coin lowered the win target by one less than the obstacles added, the count #3 returned was never used, and a restart didn't reset the target | Use the returned count, subtract it exactly, reset it in `resetScore()`. `GameTest` covers it |
| #10 | `GameController` | `+` only matched `KeyCode.PLUS`, which most keyboards never send | Also accept `EQUALS` and `ADD`, and `SUBTRACT` for `-` |
| #11 | `GameView` | In fullscreen the snake sprites were scaled twice, about 2.6 times too big | Scale once, as the coins already did |
| #12 | `GameController` | The coin sound was set up but never played | Play `coinSound.wav` through an `AudioClip` |
| #13 | `GameView`, `GameController` | After a restart, corner sprites from the last game's turns showed up again. The array that stores turns was never cleared, and was sized from the menu's constants instead of the grid | Clear it on restart and size it from the grid |
| #14 | `pom.xml` | Compiled for Java 21, but JavaFX 25 needs Java 23 or newer, so the game failed on a Java 21 machine with `UnsupportedClassVersionError` | Compile for Java 25 |
| #18 | `pom.xml` | The jar stopped with "JavaFX runtime components are missing" | New `Launcher` class as the jar's entry point |
| #18 | `maven-wrapper.properties` | The wrapper downloaded Maven version "3", which doesn't exist, so `./mvnw` failed without Maven installed | Point it at 3.9.9 |
| #21 | `GameView` | The snake vanished in fullscreen and stayed gone after `-` | Put back the canvas resize my clean-up in #17 had deleted (see below) |
| #22 | `Game` | Not live yet: any difficulty letter but E, N or H left the speed at 0 and froze the game. The menu always passed N, but a difficulty setting would have hit it | The `Difficulty` enum |
| #28 | `GameController`, `ViewManager` | After a fullscreen game, Menu opened the menu stretched across the screen with its buttons stuck on the left, and `-` couldn't shrink it | Leave fullscreen and close the game window before showing the menu |
| #34 | `Snake`, `GameController`, `GameView` | Hitting a wall or obstacle left a body segment drawn under the head, and turning into a wall swung the head sideways | `Snake.crash()` puts the snake back exactly as it was. Three regression tests in `SnakeTest` |

### Refactoring

| PR | Change | Why |
| --- | --- | --- |
| #17 | Deleted dead code and fixed misleading names | Readability |
| #19 | Split into `model`, `model.coin`, `view` and `controller` packages | Package organisation, MVC |
| #20 | Moved image loading into `Assets` | MVC and single responsibility. It also made the model testable without JavaFX |
| #22 | `Direction` and `Difficulty` enums | Removed the magic characters that caused #1, #4 and #7 |
| #24 | `CoinFactory`, and coins that apply their own effect | Factory and Strategy patterns, open/closed: a new coin is a new subclass with no controller change |
| #25 | Private `GameView` fields, read-only obstacle list, faster drawing | Encapsulation and performance |

## Unexpected problems

The worst one was my own fault. In the dead-code clean-up (#17) I deleted a block in `GameView.scaleToFullscreen` that looked unused but actually resized the canvas. In fullscreen the snake was then drawn off the edge of a 400 × 400 canvas and disappeared. The tests didn't catch it because they only cover the model, and `GameView` has none. I found it by playing and put the lines back in #21. It's the clearest case in the project of a refactor that needed a play-test and not just `mvn test`.

PR #3 looked finished but wasn't. `newObstacles` returned the right count, but `GameController` never used it, the target was off by one, and a restart never reset it. #9 finished the job, and `GameTest` (#16) now pins it down.

Three build problems never showed on my Mac, because I had JDK 25 and Maven installed: the Java 21 setting in the pom, the jar's entry point and the broken wrapper URL. Only someone running the game on another machine, like a marker, would have hit them.

Testing had to wait for the refactor. `Snake` and every coin loaded PNGs in their constructors, and you can't do that in a unit test without JavaFX. Moving image loading into `Assets` (#20) is what made `SnakeTest`, `ObstacleTest` and the coin tests possible.

Fullscreen on macOS was fiddly (#28). Showing the menu while the game window was still fullscreen gave a stretched menu, so the fix closes the game window first. The catch is that JavaFX can quit when its last window closes. It doesn't here, because it waits until the click has been handled and the menu is open by then. Any delay before showing the menu, though, and the program would close.

The crash bug (#34) was hiding behind another check. Because of the extra body cell, `hitSelf()` returned true after every wall crash, so an `if` in the controller that looked as if it skipped the last frame was always true. Fixing the model would have made that `if` start skipping frames for real, so I removed it and the board is now drawn on every tick.
