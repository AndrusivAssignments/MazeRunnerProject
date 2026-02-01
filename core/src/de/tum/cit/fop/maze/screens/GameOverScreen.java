package de.tum.cit.fop.maze.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import de.tum.cit.fop.maze.game.MazeRunnerGame;

public class GameOverScreen extends BaseScreen {
    private String mapPath;
    private float fadeTimer = 0f;
    private static final float FADE_DURATION = 1.5f; // 1.5 seconds fade-in

    public GameOverScreen(MazeRunnerGame game, String mapPath) {
        super(game);
        this.mapPath = mapPath;
        if (backgroundTexture != null) backgroundTexture.dispose();
        backgroundTexture = new Texture(Gdx.files.internal("screens/defeat_background.jpg"));
    }

    @Override
    protected void createUI() {
        Label title = new Label("GAME OVER", game.getSkin());
        title.setFontScale(2.0f);
        table.add(title).padBottom(50).row();

        TextButton restartButton = new TextButton("Restart Day", game.getSkin());
        table.add(restartButton).width(300).padBottom(20).row();
        restartButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                if (mapPath != null) {
                    game.goToGame(mapPath);
                } else {
                    game.goToLevelScreen();
                }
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

    @Override
    public void render(float delta) {
        // Update fade timer
        fadeTimer += delta;
        float alpha = Math.min(fadeTimer / FADE_DURATION, 1f);

        // Clear screen
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // Enable blending for fade effect
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        // Draw background with fade-in alpha
        game.getSpriteBatch().begin();
        Color c = game.getSpriteBatch().getColor();
        game.getSpriteBatch().setColor(c.r, c.g, c.b, alpha);
        game.getSpriteBatch().draw(backgroundTexture, 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        game.getSpriteBatch().setColor(c.r, c.g, c.b, 1f); // Reset alpha
        game.getSpriteBatch().end();

        // Draw UI with fade-in
        table.getColor().a = alpha;
        stage.act(Math.min(delta, 1 / 30f));
        stage.draw();
    }

    @Override
    public void show() {
        super.show();
        fadeTimer = 0f; // Reset fade on show
    }
}
