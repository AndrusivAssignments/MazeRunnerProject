package de.tum.cit.fop.maze.entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

public class Key extends GameObject {
    private static Texture keyTexture;
    private static Animation<TextureRegion> keyAnimation;
    private boolean isCollected = false;
    private float stateTime = 0f;

    public Key(float x, float y) {
        this.position = new Vector2(x, y);
        this.bounds = new Rectangle(x, y, 16, 16);
        ensureTextureLoaded();
    }
    
    public static TextureRegion getKeyTextureRegion() {
        ensureTextureLoaded();
        return keyAnimation.getKeyFrame(0);
    }

    private static void ensureTextureLoaded() {
        if (keyTexture == null) {
            keyTexture = new Texture(Gdx.files.internal("textures/Apple.png"));
            TextureRegion[][] frames = TextureRegion.split(keyTexture, 16, 16);
            // Assuming horizontal strip (row 0)
            keyAnimation = new Animation<>(0.1f, frames[0]);
            keyAnimation.setPlayMode(Animation.PlayMode.LOOP);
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
        stateTime += deltaTime;
    }

    @Override
    public void render(SpriteBatch batch) {
        draw(batch);
    }

    @Override
    public void draw(SpriteBatch batch) {
        if (!isCollected) {
            TextureRegion currentFrame = keyAnimation.getKeyFrame(stateTime, true);
            batch.draw(currentFrame, position.x, position.y, 16, 16);
        }
    }
}
