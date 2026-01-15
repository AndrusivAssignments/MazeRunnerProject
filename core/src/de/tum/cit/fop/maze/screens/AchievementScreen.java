package de.tum.cit.fop.maze.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener.ChangeEvent;
import de.tum.cit.fop.maze.game.MazeRunnerGame;
import de.tum.cit.fop.maze.game.gamedata.AchievementManager;


public class AchievementScreen implements Screen
{
    private final MazeRunnerGame game;
    private final Stage stage;
    private final Texture backgroundTexture;

    public AchievementScreen(MazeRunnerGame game)
    {
        this.game = game;
        this.stage = new Stage(new ScreenViewport());

        // Load the same background as your menu for consistency
        this.backgroundTexture = new Texture(Gdx.files.internal("textures/story-screen.png"));

        // Main table for layout
        Table rootTable = new Table();
        rootTable.setFillParent(true);
        stage.addActor(rootTable);

        // Title
        Label titleLabel = new Label("ACHIEVEMENTS", game.getSkin());
        titleLabel.setFontScale(1.5f);
        rootTable.add(titleLabel).padTop(20).padBottom(20).row();

        // Inner table for the list of achievements
        Table listTable = new Table();
        listTable.top().left();

        // Loop through achievements from your Manager
        for (AchievementManager.Achievement ach : AchievementManager.getInstance().getAchievements()) {
            String statusText = ach.unlocked ? "[ UNLOCKED ] " : "[  LOCKED  ] ";

            // Create a container for each achievement row
            Table row = new Table();

            Label title = new Label(statusText + ach.title, game.getSkin());
            Label desc = new Label(ach.description, game.getSkin());
            desc.setFontScale(0.8f);

            if (ach.unlocked) {
                title.setColor(Color.GOLD);
                desc.setColor(Color.WHITE);
            } else {
                title.setColor(Color.GRAY);
                desc.setColor(Color.DARK_GRAY);
            }

            row.add(title).left().row();
            row.add(desc).left().padLeft(20).padBottom(15);

            listTable.add(row).left().expandX().fillX().row();
        }

        // Add a ScrollPane in case you have many achievements
        ScrollPane scrollPane = new ScrollPane(listTable, game.getSkin());
        scrollPane.setFadeScrollBars(false);
        rootTable.add(scrollPane).expand().fill().pad(20).row();

        // Back Button
        TextButton backButton = new TextButton("Back to Menu", game.getSkin());
        backButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.goToMenu();
            }
        });
        int unlockedCount = 0;
        Array<AchievementManager.Achievement> allAch = AchievementManager.getInstance().getAchievements();

        for (AchievementManager.Achievement a : allAch) {
            if (a.unlocked) unlockedCount++;
        }

        Label progressLabel = new Label("Progress: " + unlockedCount + " / " + allAch.size, game.getSkin());
        progressLabel.setColor(Color.CYAN);
        rootTable.add(progressLabel).padBottom(10).row();
        rootTable.add(backButton).width(250).height(50).padBottom(20);

    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
    }

    @Override
    public void render(float delta) {
        // Clear screen
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // Draw background
        game.getSpriteBatch().begin();
        game.getSpriteBatch().draw(backgroundTexture, 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        game.getSpriteBatch().end();

        // Update and draw stage
        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void pause() {}

    @Override
    public void resume() {}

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
