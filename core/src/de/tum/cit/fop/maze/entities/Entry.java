package de.tum.cit.fop.maze.entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

public class Entry extends GameObject {
    private static Texture tilesTexture;
    private static TextureRegion entryRegion;

    public Entry(float x, float y) {
        this.position = new Vector2(x, y);
        // Entries usually don't need collision bounds, but we set it just in case
        this.bounds = new Rectangle(x, y, 16, 16);

        if (tilesTexture == null) {
            // Reusing basictiles.png
            tilesTexture = new Texture(Gdx.files.internal("textures/basictiles.png"));
            TextureRegion[][] tmp = TextureRegion.split(tilesTexture, 16, 16);

            // Row 2, Column 1 is a wooden signpost in basictiles.png
            // This makes a nice "Start Here" marker
            entryRegion = tmp[2][1];
        }
    }

    @Override
    public void update(float deltaTime) {}

    @Override
    public void render(SpriteBatch batch) {
        draw(batch);
    }

    @Override
    public void draw(SpriteBatch batch) {
        if (entryRegion != null) {
            batch.draw(entryRegion, position.x, position.y, 16, 16);
        }
    }
}
