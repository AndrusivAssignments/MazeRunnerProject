package de.tum.cit.fop.maze.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Disposable;
import de.tum.cit.fop.maze.entities.Player;

public class HUD implements Disposable {
    private final OrthographicCamera camera;
    private final Texture objectsTexture;
    private final Texture whitePixel;
    private final TextureRegion fullHeart;
    private final TextureRegion emptyHeart;
    private final TextureRegion keyIcon;
    private final BitmapFont font;

    private float elapsedTime = 0f;

    private static final int HEART_SIZE = 24;
    private static final int KEY_SIZE = 24;
    private static final int PADDING = 10;
    private static final int STAMINA_BAR_WIDTH = 100;
    private static final int STAMINA_BAR_HEIGHT = 10;

    public HUD(float viewportWidth, float viewportHeight, BitmapFont font) {
        this.camera = new OrthographicCamera();
        this.camera.setToOrtho(false, viewportWidth, viewportHeight);
        this.font = font;

        objectsTexture = new Texture(Gdx.files.internal("textures/objects.png"));
        objectsTexture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);

        // Create a 1x1 white pixel texture for the stamina bar
        com.badlogic.gdx.graphics.Pixmap pixmap = new com.badlogic.gdx.graphics.Pixmap(1, 1, com.badlogic.gdx.graphics.Pixmap.Format.RGBA8888);
        pixmap.setColor(com.badlogic.gdx.graphics.Color.WHITE);
        pixmap.fill();
        whitePixel = new Texture(pixmap);
        pixmap.dispose();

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
     * Renders floating status bars (Health, Stamina) above the player in WORLD coordinates.
     * Must be called within the main game world SpriteBatch (between begin/end).
     */
    public void renderStatusBars(SpriteBatch batch, Player player) {
        if (player == null) return;

        float playerX = player.getPosition().x;
        float playerY = player.getPosition().y;
        float playerWidth = 16f; // Assuming 16 world units width
        float playerHeight = 32f; // Assuming 32 world units height

        float barWidth = 24f;
        float barHeight = 3f;
        float padding = 1f;
        float startY = playerY + playerHeight + 2f; // Just above player

        // --- Stamina Bar (Bottom) ---
        float staminaPercentage = player.getCurrentStamina() / player.getMaxStamina();
        
        // Background
        batch.setColor(0.2f, 0.2f, 0.2f, 1f);
        batch.draw(whitePixel, playerX + (playerWidth - barWidth) / 2f, startY, barWidth, barHeight);
        
        // Foreground (Yellow)
        batch.setColor(1f, 1f, 0f, 1f);
        batch.draw(whitePixel, playerX + (playerWidth - barWidth) / 2f, startY, barWidth * staminaPercentage, barHeight);

        // --- Health Bar (Top) ---
        float healthPercentage = Math.max(0, (float) player.getLives() / 5f); // Assuming max lives is 5
        float healthY = startY + barHeight + padding;

        // Background
        batch.setColor(0.2f, 0.2f, 0.2f, 1f);
        batch.draw(whitePixel, playerX + (playerWidth - barWidth) / 2f, healthY, barWidth, barHeight);

        // Foreground (Red)
        batch.setColor(1f, 0f, 0f, 1f);
        batch.draw(whitePixel, playerX + (playerWidth - barWidth) / 2f, healthY, barWidth * healthPercentage, barHeight);

        // Reset color
        batch.setColor(1f, 1f, 1f, 1f);
    }

    /**
     * Renders fixed UI elements (Timer, Keys) in SCREEN coordinates.
     */
    public void renderUI(SpriteBatch batch, Player player, float delta, boolean isPaused) {
        if (player == null) return;

        if (!isPaused) {
            elapsedTime += delta;
        }

        batch.setProjectionMatrix(camera.combined);
        batch.begin();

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
        whitePixel.dispose();
        // Font is owned by GameScreen/Skin, so we don't dispose it here if passed in.
    }
    
    public float getElapsedTime() {
        return elapsedTime;
    }
}
