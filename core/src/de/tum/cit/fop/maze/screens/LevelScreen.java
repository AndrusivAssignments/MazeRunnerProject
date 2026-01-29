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
        this.backgroundTexture = new Texture(
                Gdx.files.internal("textures/Gemini_Generated_Image_chm37kchm37kchm3.png"));

        Table table = new Table();
        table.setFillParent(true);
        stage.addActor(table);

        Label titleLabel = new Label("Select a Day", game.getSkin());
        table.add(titleLabel).padBottom(40).row();

        Table levelButtonTable = new Table(game.getSkin());

        // Hardcoded level paths - reorganized level order
        java.util.Map<String, String> levels = new java.util.LinkedHashMap<>();
        levels.put("Day 1", "maps/level1/Level_1.tmx");
        levels.put("Day 2", "maps/level3/level3-map.tmx"); // Was Day 3
        levels.put("Day 3", "maps/Level_4/Level_4.tmx"); // Level 4 assets
        levels.put("Day 4", "maps/Level_2/Level_2.tmx"); // Was Day 2, now final level

        for (java.util.Map.Entry<String, String> entry : levels.entrySet()) {
            String dayName = entry.getKey();
            String path = entry.getValue();

            TextButton levelButton = new TextButton(dayName, game.getSkin());
            levelButton.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    Gdx.app.log("LevelScreen", "Loading " + dayName + " from " + path);
                    game.goToGame(path);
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
