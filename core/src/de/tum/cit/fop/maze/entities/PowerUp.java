package de.tum.cit.fop.maze.entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

/**
 * PowerUp entity - displays as good mushroom (8x8 size).
 * Increases player HP by 20 when picked up.
 */
public class PowerUp extends GameObject {

    private static final int SIZE = 8; // 8x8 mushroom size

    private static Texture goodMushroomTexture;
    private static TextureRegion mushroomRegion;

    public PowerUp(float x, float y) {
        // Center the 8x8 mushroom in the 16x16 tile
        this.position = new Vector2(x + 4, y + 4);
        this.bounds = new Rectangle(x + 4, y + 4, SIZE, SIZE);

        ensureLoaded();
    }

    private static void ensureLoaded() {
        if (goodMushroomTexture == null) {
            goodMushroomTexture = new Texture(Gdx.files.internal("textures/goodmushroom.png"));
            goodMushroomTexture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
            mushroomRegion = new TextureRegion(goodMushroomTexture);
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
        if (mushroomRegion != null) {
            batch.draw(mushroomRegion, position.x, position.y, SIZE, SIZE);
        }
    }
}
