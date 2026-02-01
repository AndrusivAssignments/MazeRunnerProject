package de.tum.cit.fop.maze.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import de.tum.cit.fop.maze.game.MazeRunnerGame;

public class VictoryScreen extends BaseScreen {
    private String nextMapPath;
    private int score;
    private float timeTaken;
    private com.badlogic.gdx.scenes.scene2d.ui.Table statsTable;

    public VictoryScreen(MazeRunnerGame game, String currentMapPath, int score, float timeTaken) {
        super(game);
        this.score = score;
        this.timeTaken = timeTaken;

        // Add score as XP to SkillManager for skill tree progression
        if (game.getSkillManager() != null && score > 0) {
            game.getSkillManager().addXP(score);
            Gdx.app.log("VictoryScreen", "Added " + score + " XP to skill tree");
        }

        // Save player's inventory to global persistent storage
        if (game.getGameScreen() != null && game.getGameScreen().getPlayer() != null) {
            game.savePlayerInventoryToGlobal(game.getGameScreen().getPlayer());
            Gdx.app.log("VictoryScreen", "Saved player inventory to global storage");
        }

        // Unlock the next level
        int currentLevel = LevelScreen.getLevelNumberFromPath(currentMapPath);
        if (currentLevel > 0 && currentLevel < 4) {
            LevelScreen.unlockLevel(currentLevel + 1);
            Gdx.app.log("VictoryScreen", "Unlocked level " + (currentLevel + 1));
        }

        if (backgroundTexture != null)
            backgroundTexture.dispose();
        backgroundTexture = new Texture(Gdx.files.internal("screens/victory_background.jpg"));

        // Calculate next level - supports both TMX and properties files
        if (currentMapPath != null) {
            try {
                // TMX level progression (hardcoded order since TMX files don't follow a
                // numbering pattern)
                if (currentMapPath.contains("Level_1.tmx") || currentMapPath.contains("level1")) {
                    // Day 1 -> Day 2 (level3 map)
                    nextMapPath = "maps/level3/level3-map.tmx";
                    Gdx.app.log("VictoryScreen", "Next level: Day 2 (level3-map)");
                } else if (currentMapPath.contains("level3-map.tmx") || currentMapPath.contains("level3/")) {
                    // Day 2 -> Day 3 (Level_4 map)
                    nextMapPath = "maps/Level_4/Level_4.tmx";
                    Gdx.app.log("VictoryScreen", "Next level: Day 3 (Level_4)");
                } else if (currentMapPath.contains("Level_4.tmx") || currentMapPath.contains("Level_4/")) {
                    // Day 3 -> Day 4 (Level_2 map - final level)
                    nextMapPath = "maps/Level_2/Level_2.tmx";
                    Gdx.app.log("VictoryScreen", "Next level: Day 4 (Level_2) - Final!");
                } else if (currentMapPath.contains("Level_2.tmx") || currentMapPath.contains("Level_2/")) {
                    // Day 4 is the final level - no next level
                    nextMapPath = null;
                    Gdx.app.log("VictoryScreen", "Final level completed! No next level.");
                } else if (currentMapPath.endsWith(".properties")) {
                    // Properties file fallback (legacy support)
                    com.badlogic.gdx.files.FileHandle currentFile = Gdx.files.internal(currentMapPath);
                    String filename = currentFile.name();

                    if (filename.startsWith("level-")) {
                        String numberPart = filename.substring(6, filename.indexOf(".properties"));
                        int propertiesLevel = Integer.parseInt(numberPart);
                        int nextLevel = propertiesLevel + 1;
                        String nextFilename = "level-" + nextLevel + ".properties";

                        com.badlogic.gdx.files.FileHandle nextFile = currentFile.parent().child(nextFilename);
                        if (nextFile.exists()) {
                            nextMapPath = nextFile.path();
                            Gdx.app.log("VictoryScreen", "Next level found: " + nextMapPath);
                        }
                    }
                }
            } catch (Exception e) {
                Gdx.app.error("VictoryScreen", "Error calculating next level path", e);
            }
        }

        // Rebuild UI now that nextMapPath and score are available
        table.clear();
        createUI();
    }

    @Override
    protected void createUI() {
        // Main container (already 'table' from BaseScreen)
        table.pad(50);

        // --- Left Side: Stats Block ---
        statsTable = new com.badlogic.gdx.scenes.scene2d.ui.Table();
        statsTable.pad(40);

        Label message = new Label("You found the Way!", game.getSkin());
        statsTable.add(message).padBottom(20).row();

        Label enemiesLabel = new Label("Enemies Killed: " + game.getScoreManager().getEnemiesKilled(), game.getSkin());
        statsTable.add(enemiesLabel).padBottom(10).row();

        int minutes = (int) (timeTaken / 60);
        int seconds = (int) (timeTaken % 60);
        Label timeLabel = new Label(String.format("Time: %02d:%02d", minutes, seconds), game.getSkin());
        statsTable.add(timeLabel).padBottom(10).row();

        Label scoreLabel = new Label("Total Score: " + score, game.getSkin());
        statsTable.add(scoreLabel).row();

        // --- Right Side: Buttons ---
        com.badlogic.gdx.scenes.scene2d.ui.Table buttonsTable = new com.badlogic.gdx.scenes.scene2d.ui.Table();

        if (nextMapPath != null) {
            TextButton nextLevelButton = new TextButton("Next Day", game.getSkin());
            buttonsTable.add(nextLevelButton).width(250).padBottom(20).row();
            nextLevelButton.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    game.goToGame(nextMapPath);
                }
            });
        }

        TextButton selectLevelButton = new TextButton("Select Level", game.getSkin());
        buttonsTable.add(selectLevelButton).width(250).padBottom(20).row();
        selectLevelButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.goToLevelScreen();
            }
        });

        TextButton menuButton = new TextButton("Main Menu", game.getSkin());
        buttonsTable.add(menuButton).width(250).row();
        menuButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.goToMenu();
            }
        });

        // Add both blocks to the main table
        table.add(statsTable).width(500).height(400).padRight(50);
        table.add(buttonsTable);
    }
}
