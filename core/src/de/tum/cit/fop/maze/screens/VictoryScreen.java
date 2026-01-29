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
        if (backgroundTexture != null)
            backgroundTexture.dispose();
        backgroundTexture = new Texture(Gdx.files.internal("textures/victory.jpg"));

        // Calculate next level using FileHandle for safety
        if (currentMapPath != null) {
            try {
                com.badlogic.gdx.files.FileHandle currentFile = Gdx.files.internal(currentMapPath);
                String filename = currentFile.name();

                if (filename.startsWith("level-") && filename.endsWith(".properties")) {
                    String numberPart = filename.substring(6, filename.indexOf(".properties"));
                    int currentLevel = Integer.parseInt(numberPart);
                    int nextLevel = currentLevel + 1;
                    String nextFilename = "level-" + nextLevel + ".properties";

                    // Check in the same directory as the current map
                    com.badlogic.gdx.files.FileHandle nextFile = currentFile.parent().child(nextFilename);

                    if (nextFile.exists()) {
                        nextMapPath = nextFile.path();
                        Gdx.app.log("VictoryScreen", "Next level found: " + nextMapPath);
                    } else {
                        // Fallback: Check standard locations just in case parent() resolution was weird
                        com.badlogic.gdx.files.FileHandle mapDirFile = Gdx.files.internal("maps/" + nextFilename);
                        if (mapDirFile.exists()) {
                            nextMapPath = "maps/" + nextFilename;
                            Gdx.app.log("VictoryScreen", "Next level found in maps/: " + nextMapPath);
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
