package de.tum.cit.fop.maze.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import de.tum.cit.fop.maze.game.MazeRunnerGame;

import com.badlogic.gdx.graphics.Texture;

public class LevelScreen implements Screen {

    private final MazeRunnerGame game;
    private final Stage stage;
    private Texture backgroundTexture;

    private static final String PREFS_NAME = "MazeRunnerProgress";
    private static final String KEY_UNLOCKED_LEVEL = "unlockedLevel";

    public LevelScreen(MazeRunnerGame game) {
        this.game = game;
        this.stage = new Stage(new ScreenViewport());
        this.backgroundTexture = new Texture(
                Gdx.files.internal("screens/level_selection_background.jpg"));

        Table table = new Table();
        table.setFillParent(true);
        stage.addActor(table);

        Label titleLabel = new Label("Select a Day", game.getSkin());
        table.add(titleLabel).padBottom(40).row();

        Table levelButtonTable = new Table(game.getSkin());

        // Get unlocked level (1-based, default is 1 = only Day 1 unlocked)
        int unlockedLevel = getUnlockedLevel();

        // Hardcoded level paths - reorganized level order
        String[][] levels = {
                { "Day 1", "maps/level1/Level_1.tmx" },
                { "Day 2", "maps/level3/level3-map.tmx" },
                { "Day 3", "maps/Level_4/Level_4.tmx" },
                { "Day 4", "maps/Level_2/Level_2.tmx" }
        };

        for (int i = 0; i < levels.length; i++) {
            String dayName = levels[i][0];
            String path = levels[i][1];
            int levelNumber = i + 1;
            boolean isUnlocked = levelNumber <= unlockedLevel;

            TextButton levelButton = new TextButton(dayName + (isUnlocked ? "" : " 🔒"), game.getSkin());

            if (isUnlocked) {
                final int lvlNum = levelNumber;
                levelButton.addListener(new ChangeListener() {
                    @Override
                    public void changed(ChangeEvent event, Actor actor) {
                        Gdx.app.log("LevelScreen", "Loading " + dayName + " from " + path);
                        // Show story intro for all days
                        if (lvlNum == 1) {
                            game.setScreen(new StoryIntroScreen(game, "screens/day1_intro.jpg", path));
                        } else if (lvlNum == 2) {
                            game.setScreen(new StoryIntroScreen(game, "screens/day2_intro.jpg", path));
                        } else if (lvlNum == 3) {
                            game.setScreen(new StoryIntroScreen(game, "screens/day3_intro.jpg", path));
                        } else if (lvlNum == 4) {
                            game.setScreen(new StoryIntroScreen(game, "screens/day4_intro.jpg", path));
                        } else {
                            game.goToGame(path);
                        }
                    }
                });
            } else {
                // Disable locked levels visually
                levelButton.setColor(0.5f, 0.5f, 0.5f, 1f);
                levelButton.addListener(new ChangeListener() {
                    @Override
                    public void changed(ChangeEvent event, Actor actor) {
                        // Do nothing for locked levels, or show a message
                        Gdx.app.log("LevelScreen", dayName + " is locked. Beat the previous level first!");
                    }
                });
            }
            levelButtonTable.add(levelButton).width(150).height(50).pad(10);
        }

        table.add(levelButtonTable).row();

        TextButton backButton = new TextButton("Back", game.getSkin());
        table.add(backButton).width(200).height(50).padTop(40).row();
        backButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.goToMenu();
            }
        });
    }

    /**
     * Get the highest unlocked level number (1-based).
     */
    public static int getUnlockedLevel() {
        Preferences prefs = Gdx.app.getPreferences(PREFS_NAME);
        return prefs.getInteger(KEY_UNLOCKED_LEVEL, 1);
    }

    /**
     * Unlock a specific level (and all previous levels).
     */
    public static void unlockLevel(int levelNumber) {
        Preferences prefs = Gdx.app.getPreferences(PREFS_NAME);
        int current = prefs.getInteger(KEY_UNLOCKED_LEVEL, 1);
        if (levelNumber > current) {
            prefs.putInteger(KEY_UNLOCKED_LEVEL, levelNumber);
            prefs.flush();
            Gdx.app.log("LevelScreen", "Unlocked level " + levelNumber);
        }
    }

    /**
     * Get the level number from a map path.
     */
    public static int getLevelNumberFromPath(String mapPath) {
        if (mapPath == null)
            return 0;
        if (mapPath.contains("Level_1.tmx") || mapPath.contains("level1/"))
            return 1;
        if (mapPath.contains("level3-map.tmx") || mapPath.contains("level3/"))
            return 2;
        if (mapPath.contains("Level_4.tmx") || mapPath.contains("Level_4/"))
            return 3;
        if (mapPath.contains("Level_2.tmx") || mapPath.contains("Level_2/"))
            return 4;
        return 0;
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(0, 0, 0.2f, 1);
        game.getSpriteBatch().begin();
        game.getSpriteBatch().draw(backgroundTexture, 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        game.getSpriteBatch().end();
        stage.act(Math.min(Gdx.graphics.getDeltaTime(), 1 / 30f));
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }

    @Override
    public void hide() {
        Gdx.input.setInputProcessor(null);
    }

    @Override
    public void dispose() {
        stage.dispose();
        backgroundTexture.dispose();
    }
}
