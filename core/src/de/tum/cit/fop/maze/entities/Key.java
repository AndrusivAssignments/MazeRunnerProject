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
    private static String texturePath = "textures/heart.png";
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

    public static void setTexturePath(String path) {
        if (path == null || path.isEmpty())
            return;
        if (!path.equals(texturePath)) {
            texturePath = path;
            keyTexture = null;
            keyAnimation = null;
        }
    }

    private static void ensureTextureLoaded() {
        if (keyTexture == null) {
            keyTexture = new Texture(Gdx.files.internal(texturePath));
            if ("textures/heart.png".equals(texturePath)) {
                TextureRegion[][] frames = TextureRegion.split(keyTexture, 16, 16);
                keyAnimation = new Animation<>(0.1f, frames[0]);
            } else if ("textures/keys/Key_corr.png".equals(texturePath)) {
                TextureRegion region = new TextureRegion(keyTexture);
                keyAnimation = new Animation<>(0.1f, region);
            } else {
                TextureRegion region = new TextureRegion(keyTexture, 0, 0, 16, 16);
                keyAnimation = new Animation<>(0.1f, region);
            }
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
        boolean isCorr = "textures/keys/Key_corr.png".equals(texturePath);
        float baseSize = isCorr ? 16f : 8f;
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
            float width = currentSize;
            float height = currentSize;
            float offsetX = (16 - width) / 2f;
            float offsetY = (16 - height) / 2f;
            if (isCorr) {
                width = currentSize * 1.4f;
                height = currentSize;
                offsetX = (16 - width) / 2f;
            }

            // Apply scale
            batch.draw(currentFrame, position.x + offsetX, position.y + offsetY, width, height);
        }
    }
}
