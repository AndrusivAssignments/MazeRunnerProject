package de.tum.cit.fop.maze.components;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.MathUtils;

public class FloatingText {
    private final Vector2 position;
    private final String text;
    private final float maxLifeTime;
    private float lifeTime;
    private float velocityX;
    private float velocityY;
    private final Color color;
    private final float charsPerSecond;
    private float elapsed;
    private final boolean bounce;
    private float scale;
    private static final float GRAVITY = -120f;

    public FloatingText(float x, float y, String text, float maxLifeTime, float velocityY) {
        this.position = new Vector2(x, y);
        this.text = text;
        this.maxLifeTime = maxLifeTime;
        this.lifeTime = maxLifeTime;
        this.velocityX = 0f;
        this.velocityY = velocityY;
        this.color = new Color(1, 0, 0, 1);
        this.charsPerSecond = 0f;
        this.elapsed = 0f;
        this.bounce = false;
        this.scale = 1f;
    }

    public FloatingText(float x, float y, String text, float maxLifeTime, float velocityY, Color color,
            float charsPerSecond) {
        this.position = new Vector2(x, y);
        this.text = text;
        this.maxLifeTime = maxLifeTime;
        this.lifeTime = maxLifeTime;
        this.velocityX = 0f;
        this.velocityY = velocityY;
        this.color = new Color(color);
        this.charsPerSecond = charsPerSecond;
        this.elapsed = 0f;
        this.bounce = false;
        this.scale = 1f;
    }

    /**
     * Constructor for bouncing damage numbers.
     */
    public FloatingText(float x, float y, String text, float maxLifeTime, float velocityX, float velocityY,
            Color color, boolean bounce) {
        this.position = new Vector2(x, y);
        this.text = text;
        this.maxLifeTime = maxLifeTime;
        this.lifeTime = maxLifeTime;
        this.velocityX = velocityX;
        this.velocityY = velocityY;
        this.color = new Color(color);
        this.charsPerSecond = 0f;
        this.elapsed = 0f;
        this.bounce = bounce;
        this.scale = 1.5f; // Start bigger for impact
    }

    public boolean update(float delta) {
        lifeTime -= delta;
        elapsed += delta;

        if (bounce) {
            // Apply gravity for bounce effect
            velocityY += GRAVITY * delta;
            position.x += velocityX * delta;
            position.y += velocityY * delta;

            // Scale down over time (pop effect)
            float progress = 1f - (lifeTime / maxLifeTime);
            scale = 1.5f - (0.5f * progress); // 1.5 -> 1.0 over lifetime
        } else {
            position.y += velocityY * delta;
        }

        return lifeTime <= 0;
    }

    public void draw(SpriteBatch batch, BitmapFont font) {
        if (lifeTime > 0) {
            // Fade out
            float alpha = lifeTime / maxLifeTime;
            font.setColor(color.r, color.g, color.b, alpha);

            // Apply scale for bounce effect
            float oldScaleX = font.getData().scaleX;
            float oldScaleY = font.getData().scaleY;
            if (bounce) {
                font.getData().setScale(oldScaleX * scale, oldScaleY * scale);
            }

            String drawText = text;
            if (charsPerSecond > 0f) {
                int count = Math.min(text.length(), (int) (elapsed * charsPerSecond));
                drawText = text.substring(0, count);
            }
            font.draw(batch, drawText, position.x, position.y);

            // Restore scale
            if (bounce) {
                font.getData().setScale(oldScaleX, oldScaleY);
            }
            font.setColor(1, 1, 1, 1); // Reset color
        }
    }
}
