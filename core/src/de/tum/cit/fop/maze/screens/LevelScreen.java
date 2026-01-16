package de.tum.cit.fop.maze.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.files.FileHandle;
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

    public LevelScreen(MazeRunnerGame game) {
        this.game = game;
        this.stage = new Stage(new ScreenViewport());
        this.backgroundTexture = new Texture(Gdx.files.internal("textures/Gemini_Generated_Image_chm37kchm37kchm3.png"));

        Table table = new Table();
        table.setFillParent(true);
        stage.addActor(table);

        Label titleLabel = new Label("Select a Day", game.getSkin());
        table.add(titleLabel).padBottom(40).row();

        Table levelButtonTable = new Table(game.getSkin());

        FileHandle mapsDir = Gdx.files.internal("maps");
        Gdx.app.log("LevelScreen", "Checking maps directory: " + mapsDir.file().getAbsolutePath() + ", exists: " + mapsDir.exists() + ", isDirectory: " + mapsDir.isDirectory());
        
        if (!mapsDir.exists() || !mapsDir.isDirectory()) {
            mapsDir = Gdx.files.internal("assets/maps");
             Gdx.app.log("LevelScreen", "Checking assets/maps directory: " + mapsDir.file().getAbsolutePath() + ", exists: " + mapsDir.exists() + ", isDirectory: " + mapsDir.isDirectory());
        }

        FileHandle[] levelFiles = mapsDir.list(".properties");
        if (levelFiles == null || levelFiles.length == 0) {
            Gdx.app.log("LevelScreen", "No files found via list(). Attempting fallback...");
            java.util.List<FileHandle> fallbackFiles = new java.util.ArrayList<>();
            String[] prefixes = {"maps/", "assets/maps/"};
            
            for (String prefix : prefixes) {
                for (int i = 1; i <= 5; i++) {
                    String filename = "level-" + i + ".properties";
                    FileHandle f = Gdx.files.internal(prefix + filename);
                    if (f.exists()) {
                        fallbackFiles.add(f);
                        Gdx.app.log("LevelScreen", "Fallback found: " + f.path());
                    }
                }
                if (!fallbackFiles.isEmpty()) break; // If we found files in this prefix, stop checking others
            }
            levelFiles = fallbackFiles.toArray(new FileHandle[0]);
        } else {
             Gdx.app.log("LevelScreen", "Found " + levelFiles.length + " files.");
             for (FileHandle file : levelFiles) {
                 Gdx.app.log("LevelScreen", " - " + file.name());
             }
        }

        java.util.Arrays.sort(levelFiles, new java.util.Comparator<FileHandle>() {
            @Override
            public int compare(FileHandle f1, FileHandle f2) {
                return f1.name().compareTo(f2.name());
            }
        });
        for (FileHandle levelFile : levelFiles) {
            String levelName = levelFile.nameWithoutExtension();
            // Transform "level-1" to "Day 1"
            if (levelName.startsWith("level-")) {
                levelName = levelName.replace("level-", "Day ");
            }
            
            TextButton levelButton = new TextButton(levelName, game.getSkin());
            levelButton.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    game.goToGame(levelFile.path());
                }
            });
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
