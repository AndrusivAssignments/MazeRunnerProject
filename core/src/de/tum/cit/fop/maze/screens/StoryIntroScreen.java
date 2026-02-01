package de.tum.cit.fop.maze.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import de.tum.cit.fop.maze.game.MazeRunnerGame;

/**
 * A story intro screen that displays a full-screen image with text,
 * fades in, and waits for user input to proceed.
 */
public class StoryIntroScreen implements Screen {
    private final MazeRunnerGame game;
    private final String imagePath;
    private final String nextMapPath;
    private Texture introTexture;
    
    private float fadeTimer = 0f;
    private static final float FADE_DURATION = 2.0f;
    private boolean fadeComplete = false;

    public StoryIntroScreen(MazeRunnerGame game, String imagePath, String nextMapPath) {
        this.game = game;
        this.imagePath = imagePath;
        this.nextMapPath = nextMapPath;
    }

    @Override
    public void show() {
        introTexture = new Texture(Gdx.files.internal(imagePath));
        fadeTimer = 0f;
        fadeComplete = false;
        
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override
            public boolean touchDown(int screenX, int screenY, int pointer, int button) {
                if (fadeComplete) {
                    proceedToGame();
                }
                return true;
            }

            @Override
            public boolean keyDown(int keycode) {
                if (fadeComplete && (keycode == Input.Keys.SPACE || keycode == Input.Keys.ENTER)) {
                    proceedToGame();
                }
                return true;
            }
        });
    }

    private void proceedToGame() {
        game.goToGame(nextMapPath);
    }

    @Override
    public void render(float delta) {
        // Update fade timer
        fadeTimer += delta;
        float alpha = Math.min(fadeTimer / FADE_DURATION, 1f);
        
        if (alpha >= 1f) {
            fadeComplete = true;
        }

        // Clear screen to black
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // Enable blending for fade effect
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        // Draw intro image with fade-in alpha
        game.getSpriteBatch().begin();
        Color c = game.getSpriteBatch().getColor();
        game.getSpriteBatch().setColor(c.r, c.g, c.b, alpha);
        game.getSpriteBatch().draw(introTexture, 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        game.getSpriteBatch().setColor(c.r, c.g, c.b, 1f); // Reset alpha
        game.getSpriteBatch().end();
    }

    @Override
    public void resize(int width, int height) {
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
        if (introTexture != null) {
            introTexture.dispose();
        }
    }
}
