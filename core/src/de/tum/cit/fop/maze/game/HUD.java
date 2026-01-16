package de.tum.cit.fop.maze.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Disposable;
import de.tum.cit.fop.maze.entities.Player;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;

public class HUD implements Disposable {
    private final OrthographicCamera camera;
    private final Texture objectsTexture;
    private final TextureRegion fullHeart;
    private final TextureRegion emptyHeart;
    private final TextureRegion keyIcon;
    private final BitmapFont font;
    private final ShapeRenderer shapeRenderer;

    private float elapsedTime = 0f;

    private static final int HEART_SIZE = 24;
    private static final int KEY_SIZE = 24;
    private static final int PADDING = 10;

    public HUD(float viewportWidth, float viewportHeight, BitmapFont font) {
        this.camera = new OrthographicCamera();
        this.camera.setToOrtho(false, viewportWidth, viewportHeight);
        this.font = font;
        this.shapeRenderer = new ShapeRenderer();

        objectsTexture = new Texture(Gdx.files.internal("textures/objects.png"));
        objectsTexture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);

        TextureRegion[][] tiles = TextureRegion.split(objectsTexture, 16, 16);

        // Hearts: Row 0, Cols 4 & 8
        fullHeart = tiles[0][4];
        emptyHeart = tiles[0][8];

        // Key: Row 5, Col 0 (Same as Key entity)
        keyIcon = tiles[5][0];
    }

    public void resize(int width, int height) {
        camera.setToOrtho(false, width, height);
        camera.update();
    }

    /**
     * Renders fixed UI elements (Timer, Keys) in SCREEN coordinates.
     */
    public void renderUI(SpriteBatch batch, Player player, float delta, boolean isPaused, int score) {
        if (player == null) return;

        if (!isPaused) {
            elapsedTime += delta;
        }

        float barHeight = 70f;
        float barWidth = camera.viewportWidth / 2f;

        // --- Draw Translucent Top Bar Background ---
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        
        shapeRenderer.setProjectionMatrix(camera.combined);
        
        // Background Fill
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.rect(
            0, camera.viewportHeight - barHeight, 
            barWidth, barHeight,
            new Color(0f, 0f, 0.5f, 0f),  // Bottom Left
            new Color(0f, 0f, 0.5f, 0f),  // Bottom Right
            new Color(0f, 0f, 0.5f, 0.8f), // Top Right
            new Color(0f, 0f, 0.5f, 0.8f)  // Top Left
        );
        shapeRenderer.end();
        
        // White Frame
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(Color.WHITE);
        shapeRenderer.rect(0, camera.viewportHeight - barHeight, barWidth, barHeight);
        shapeRenderer.end();
        
        Gdx.gl.glDisable(GL20.GL_BLEND);


        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        // Scale Font Down
        float originalScaleX = font.getData().scaleX;
        float originalScaleY = font.getData().scaleY;
        font.getData().setScale(0.5f);

        // Stats Text (Vertical)
        float startX = 20;
        float startY = camera.viewportHeight - 15;
        float gap = 18;
        
        // HP
        int hp = player.getLives() * 20;
        font.draw(batch, "HP: " + hp + "/100", startX, startY);
        
        // Stamina
        int stamina = (int) ((player.getCurrentStamina() / player.getMaxStamina()) * 100);
        font.draw(batch, "Stamina: " + stamina + "/100", startX, startY - gap);
        
        // Points
        font.draw(batch, "Points: " + score, startX, startY - gap * 2);

        // Reset Font Scale
        font.getData().setScale(originalScaleX, originalScaleY);


        // 2. Draw Timer (Top Right)
        int minutes = (int) (elapsedTime / 60);
        int seconds = (int) (elapsedTime % 60);
        String timerText = String.format("%02d:%02d", minutes, seconds);

        // Position timer in top right
        float timerX = camera.viewportWidth - 80 - PADDING;
        float timerY = camera.viewportHeight - PADDING - 5;
        font.draw(batch, timerText, timerX, timerY);

        // 3. Draw Key Status (Below Timer or next to it)
        if (player.hasKey()) {
            float keyX = timerX - KEY_SIZE - 5;
            float keyY = camera.viewportHeight - KEY_SIZE - PADDING;
            batch.draw(keyIcon, keyX, keyY, KEY_SIZE, KEY_SIZE);
        }

        batch.end();
    }

    @Override
    public void dispose() {
        objectsTexture.dispose();
        shapeRenderer.dispose();
        // Font is owned by GameScreen/Skin, so we don't dispose it here if passed in.
    }
    
    public float getElapsedTime() {
        return elapsedTime;
    }
}
