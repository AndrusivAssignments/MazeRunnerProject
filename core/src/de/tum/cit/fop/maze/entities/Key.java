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

    // Animation
    private boolean isCollecting = false;
    private float collectTimer = 0f;
    private static final float ANIMATION_DURATION = 0.5f;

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
            // Use heart texture instead of apple
            keyTexture = new Texture(Gdx.files.internal("textures/heart.png"));
            TextureRegion[][] frames = TextureRegion.split(keyTexture, 16, 16);
            // Assuming horizontal strip (row 0)
            keyAnimation = new Animation<>(0.1f, frames[0]);
            keyAnimation.setPlayMode(Animation.PlayMode.LOOP);
        }
    }

    public void collect() {
        this.isCollected = true;
        this.isCollecting = true;
        this.collectTimer = 0f;
    }

    public boolean isCollected() {
        return isCollected;
    }

    public boolean isAnimationFinished() {
        return isCollecting && collectTimer >= ANIMATION_DURATION;
    }

    @Override
    public void update(float deltaTime) {
        stateTime += deltaTime;
        if (isCollecting) {
            collectTimer += deltaTime;
        }
    }

    @Override
    public void render(SpriteBatch batch) {
        draw(batch);
    }

    @Override
    public void draw(SpriteBatch batch) {
        // Base size: Scale down apple to 8x8 (instead of 16x16)
        float baseSize = 8f;
        float scale = 1.0f;

        if (isCollecting) {
            float progress = Math.min(collectTimer / ANIMATION_DURATION, 1f);
            // Ease-In-Out (SmoothStep-like)
            float alpha = progress < 0.5f ? 2 * progress * progress : 1 - (float) Math.pow(-2 * progress + 2, 2) / 2;
            scale = 1.0f - alpha;
        }

        if (scale > 0) {
            TextureRegion currentFrame = keyAnimation.getKeyFrame(stateTime, true);
            float currentSize = baseSize * scale;
            float offset = (16 - currentSize) / 2f; // Center in 16x16 tile

            // Apply scale
            batch.draw(currentFrame, position.x + offset, position.y + offset, currentSize, currentSize);
        }
    }
}
