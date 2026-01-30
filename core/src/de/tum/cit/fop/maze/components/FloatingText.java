package de.tum.cit.fop.maze.components;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.graphics.Color;

public class FloatingText {
    private final Vector2 position;
    private final String text;
    private final float maxLifeTime;
    private float lifeTime;
    private final float velocityY;
    private final Color color;
    private final float charsPerSecond;
    private float elapsed;

    public FloatingText(float x, float y, String text, float maxLifeTime, float velocityY) {
        this.position = new Vector2(x, y);
        this.text = text;
        this.maxLifeTime = maxLifeTime;
        this.lifeTime = maxLifeTime;
        this.velocityY = velocityY;
        this.color = new Color(1, 0, 0, 1);
        this.charsPerSecond = 0f;
        this.elapsed = 0f;
    }

    public FloatingText(float x, float y, String text, float maxLifeTime, float velocityY, Color color,
            float charsPerSecond) {
        this.position = new Vector2(x, y);
        this.text = text;
        this.maxLifeTime = maxLifeTime;
        this.lifeTime = maxLifeTime;
        this.velocityY = velocityY;
        this.color = new Color(color);
        this.charsPerSecond = charsPerSecond;
        this.elapsed = 0f;
    }

    public boolean update(float delta) {
        lifeTime -= delta;
        elapsed += delta;
        position.y += velocityY * delta;
        return lifeTime <= 0;
    }

    public void draw(SpriteBatch batch, BitmapFont font) {
        if (lifeTime > 0) {
            // Fade out
            float alpha = lifeTime / maxLifeTime;
            font.setColor(color.r, color.g, color.b, alpha);
            String drawText = text;
            if (charsPerSecond > 0f) {
                int count = Math.min(text.length(), (int) (elapsed * charsPerSecond));
                drawText = text.substring(0, count);
            }
            font.draw(batch, drawText, position.x, position.y);
            font.setColor(1, 1, 1, 1); // Reset color
        }
    }
}
