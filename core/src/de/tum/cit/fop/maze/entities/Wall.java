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

    public Wall(float x, float y) {
        this.position = new Vector2(x, y);
        this.bounds = new Rectangle(x, y, 16, 16);

        // 1. Load the texture ONLY ONCE
        if (tilesTexture == null) {
            tilesTexture = new Texture(Gdx.files.internal("maps/tree.png"));
            tilesTexture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);

            // Use entire texture as wall region (will be scaled to 16x16 in draw)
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
        // Draw the specific sliced region, not the whole texture
        if (wallRegion != null) {
            batch.draw(wallRegion, position.x, position.y, 16, 16);
        }
    }
}
