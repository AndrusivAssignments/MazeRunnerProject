package de.tum.cit.fop.maze.entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

public class Key extends GameObject {
    private static Texture keyTexture;
    private static TextureRegion keyTextureRegion;
    private boolean isCollected = false;

    public Key(float x, float y) {
        this.position = new Vector2(x, y);
        this.bounds = new Rectangle(x, y, 16, 16);

        if (keyTexture == null) {
            keyTexture = new Texture(Gdx.files.internal("textures/objects.png"));

            // 1. Split the image into 16x16 tiles
            TextureRegion[][] tmp = TextureRegion.split(keyTexture, 16, 16);

            // 2. Select the Coin
            // Row 3 (4th from top), Column 0 (1st from left)
            keyTextureRegion = tmp[5][0];
        }
    }

    public void collect() {
        this.isCollected = true;
    }

    public boolean isCollected() {
        return isCollected;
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
        if (!isCollected) {
            batch.draw(keyTextureRegion, position.x, position.y, 16, 16);
        }
    }
}
