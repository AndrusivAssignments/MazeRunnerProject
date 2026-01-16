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

    public void render(SpriteBatch batch, Player player, float delta, boolean isPaused) {
        if (player == null) return;

        if (!isPaused) {
            elapsedTime += delta;
        }

        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        // 1. Draw Hearts (Top Left)
        int lives = player.getLives();
        int maxLives = 5;

        int startX = PADDING;
        int startY = (int) camera.viewportHeight - HEART_SIZE - PADDING;

        for (int i = 0; i < maxLives; i++) {
            TextureRegion icon = (i < lives) ? fullHeart : emptyHeart;
            batch.draw(icon, startX + i * (HEART_SIZE + 6), startY, HEART_SIZE, HEART_SIZE);
        }

        // 1.5 Draw Stamina Bar (Below Hearts)
        float staminaPercentage = player.getCurrentStamina() / player.getMaxStamina();
        float barX = startX;
        float barY = startY - STAMINA_BAR_HEIGHT - 5;

        // Draw background (dark gray)
        batch.setColor(0.2f, 0.2f, 0.2f, 1f);
        batch.draw(whitePixel, barX, barY, STAMINA_BAR_WIDTH, STAMINA_BAR_HEIGHT);

        // Draw foreground (green)
        batch.setColor(250f, 250f, 0f, 1f);
        batch.draw(whitePixel, barX, barY, STAMINA_BAR_WIDTH * staminaPercentage, STAMINA_BAR_HEIGHT);

        // Reset color
        batch.setColor(1f, 1f, 1f, 1f);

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
