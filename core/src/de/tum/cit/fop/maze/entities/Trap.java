package de.tum.cit.fop.maze.entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

/**
 * Trap entity - displays as bad mushroom (8x8 size).
 * Reduces player HP by 10 when picked up.
 */
public class Trap extends GameObject {

    private static final int SIZE = 8; // 8x8 mushroom size
    private final boolean visible;

    private static Texture badMushroomTexture;
    private static TextureRegion mushroomRegion;

    public Trap(float x, float y) {
        this(x, y, true);
    }

    public Trap(float x, float y, boolean visible) {
        // Center the 8x8 mushroom in the 16x16 tile
        this.position = new Vector2(x + 4, y + 4);
        this.bounds = new Rectangle(x + 4, y + 4, SIZE, SIZE);
        this.visible = visible;

        ensureLoaded();
    }

    public Trap(float x, float y, float width, float height, boolean visible) {
        this.position = new Vector2(x, y);
        this.bounds = new Rectangle(x, y, width, height);
        this.visible = visible;
        ensureLoaded();
    }

    private static void ensureLoaded() {
        if (badMushroomTexture == null) {
            badMushroomTexture = new Texture(Gdx.files.internal("textures/badmushroom.png"));
            badMushroomTexture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
            mushroomRegion = new TextureRegion(badMushroomTexture);
        }
    }

    @Override
    public void update(float deltaTime) {
        // Static mushroom, no animation needed
    }

    @Override
    public void render(SpriteBatch batch) {
        draw(batch);
    }

    @Override
    public void draw(SpriteBatch batch) {
        if (visible && mushroomRegion != null) {
            batch.draw(mushroomRegion, position.x, position.y, SIZE, SIZE);
        }
    }
}
