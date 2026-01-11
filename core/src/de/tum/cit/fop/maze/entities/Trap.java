package de.tum.cit.fop.maze.entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

public class Trap extends GameObject {

    // Your game uses 16x16 tiles
    private static final int TILE_SIZE = 16;

    // Fire animation: 7 frames (left -> right)
    private static final int FIRE_FRAME_COUNT = 7;
    private static final float FRAME_DURATION = 0.10f;

    private static final int FIRE_ROW = 3;
    private static final int FIRE_COL_START = 4;

    // Loaded once for all traps
    private static Texture objectsTexture;
    private static Animation<TextureRegion> fireAnim;

    // Per trap instance animation timer
    private float stateTime = 0f;

    public Trap(float x, float y) {
        this.position = new Vector2(x, y);
        this.bounds = new Rectangle(x, y, TILE_SIZE, TILE_SIZE);

        ensureLoaded();
    }

    /**
     * Load the sprite sheet + build animation only once (static shared).
     */
    private static void ensureLoaded() {
        if (objectsTexture == null) {
            // Make sure the file is in: assets/textures/objects.png
            objectsTexture = new Texture(Gdx.files.internal("textures/objects.png"));
            objectsTexture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);

        }

        if (fireAnim == null) {
            // Split entire sheet into 16x16 tiles. Indexing is [row][col] from TOP-LEFT.
            TextureRegion[][] tiles = TextureRegion.split(objectsTexture, TILE_SIZE, TILE_SIZE);

            TextureRegion[] frames = new TextureRegion[FIRE_FRAME_COUNT];
            for (int i = 0; i < FIRE_FRAME_COUNT; i++) {
                frames[i] = tiles[FIRE_ROW][FIRE_COL_START + i];
            }

            fireAnim = new Animation<>(FRAME_DURATION, frames);
            fireAnim.setPlayMode(Animation.PlayMode.LOOP);
        }
    }

    @Override
    public void update(float deltaTime) {
        // Advance animation time so the fire animates
        stateTime += deltaTime;
    }

    @Override
    public void render(SpriteBatch batch) {
        draw(batch);
    }

    @Override
    public void draw(SpriteBatch batch) {
        TextureRegion frame = fireAnim.getKeyFrame(stateTime, true);
        batch.draw(frame, position.x, position.y, TILE_SIZE, TILE_SIZE);
    }
}
