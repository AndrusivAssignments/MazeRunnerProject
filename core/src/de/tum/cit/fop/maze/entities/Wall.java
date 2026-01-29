package de.tum.cit.fop.maze.entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

public class Wall extends GameObject {
    private static Texture tilesTexture;
    private static TextureRegion wallRegion;

    // Tree scale factor - makes trees appear larger and more prominent
    private static final float TREE_DRAW_SIZE = 32f;
    private static final float TREE_OFFSET = -8f; // Center the larger sprite

    public Wall(float x, float y) {
        this.position = new Vector2(x, y);
        this.bounds = new Rectangle(x, y, 16, 16); // Keep collision at 16x16

        // 1. Load the texture ONLY ONCE
        if (tilesTexture == null) {
            tilesTexture = new Texture(Gdx.files.internal("maps/tree.png"));
            tilesTexture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);

            // Use entire texture as wall region (will be scaled to larger size in draw)
            wallRegion = new TextureRegion(tilesTexture);
        }
    }

    @Override
    public void update(float deltaTime) {
    }

    @Override
    public void render(SpriteBatch batch) {
        draw(batch);
    }

    @Override
    public void draw(SpriteBatch batch) {
        // Draw tree at larger size (32x32) centered on the 16x16 tile
        if (wallRegion != null) {
            batch.draw(wallRegion, position.x + TREE_OFFSET, position.y + TREE_OFFSET,
                    TREE_DRAW_SIZE, TREE_DRAW_SIZE);
        }
    }
}
