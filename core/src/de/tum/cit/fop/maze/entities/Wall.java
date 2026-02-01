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
    private static Texture endlessTexture;
    private static TextureRegion endlessWallRegion;

    // Tree scale factor - makes trees appear larger and more prominent
    private static final float TREE_DRAW_SIZE = 32f;
    private static final float TREE_OFFSET = -8f; // Center the larger sprite

    private boolean isEndlessMode = false;

    public Wall(float x, float y) {
        this(x, y, false);
    }

    public Wall(float x, float y, boolean endlessMode) {
        this.position = new Vector2(x, y);
        this.bounds = new Rectangle(x, y, 16, 16); // Keep collision at 16x16
        this.isEndlessMode = endlessMode;

        // Load textures ONLY ONCE
        if (tilesTexture == null) {
            tilesTexture = new Texture(Gdx.files.internal("maps/tree.png"));
            tilesTexture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
            wallRegion = new TextureRegion(tilesTexture);
        }

        if (endlessTexture == null) {
            endlessTexture = new Texture(Gdx.files.internal("maps/bush.png"));
            endlessTexture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
            endlessWallRegion = new TextureRegion(endlessTexture);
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
        // Draw wall at larger size (32x32) centered on the 16x16 tile
        // Use bush texture for endless mode, tree texture for regular mode
        TextureRegion region = isEndlessMode ? endlessWallRegion : wallRegion;
        if (region != null) {
            batch.draw(region, position.x + TREE_OFFSET, position.y + TREE_OFFSET,
                    TREE_DRAW_SIZE, TREE_DRAW_SIZE);
        }
    }
}
