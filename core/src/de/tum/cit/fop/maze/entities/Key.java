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
        ensureTextureLoaded();
    }
    
    public static TextureRegion getKeyTextureRegion() {
        ensureTextureLoaded();
        return keyTextureRegion;
    }

    private static void ensureTextureLoaded() {
        if (keyTexture == null) {
            keyTexture = new Texture(Gdx.files.internal("textures/objects.png"));
            TextureRegion[][] tmp = TextureRegion.split(keyTexture, 16, 16);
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
