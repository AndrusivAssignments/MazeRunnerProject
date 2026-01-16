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

    public VictoryScreen(MazeRunnerGame game, String currentMapPath) {
        super(game); // This calls createUI(), but nextMapPath is null here!
        if (backgroundTexture != null) backgroundTexture.dispose();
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
        
        // Rebuild UI now that nextMapPath is calculated
        table.clear();
        createUI();
    }

    @Override
    protected void createUI() {
        Label title = new Label("VICTORY!", game.getSkin());
        title.setFontScale(2.0f);
        table.add(title).padBottom(50).row();

        Label message = new Label("You escaped the maze!", game.getSkin());
        table.add(message).padBottom(30).row();
        
        if (nextMapPath != null) {
            TextButton nextLevelButton = new TextButton("Next Day", game.getSkin());
            table.add(nextLevelButton).width(300).padBottom(20).row();
            nextLevelButton.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    game.goToGame(nextMapPath);
                }
            });
        }

        TextButton selectLevelButton = new TextButton("Select Level", game.getSkin());
        table.add(selectLevelButton).width(300).padBottom(20).row();
        selectLevelButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.goToLevelScreen();
            }
        });

        TextButton menuButton = new TextButton("Main Menu", game.getSkin());
        table.add(menuButton).width(300).row();
        menuButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.goToMenu();
            }
        });
    }
}
