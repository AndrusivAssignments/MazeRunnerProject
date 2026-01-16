package de.tum.cit.fop.maze.components;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;

public class FloatingText {
    private final Vector2 position;
    private final String text;
    private final float maxLifeTime;
    private float lifeTime;
    private final float velocityY;

    public FloatingText(float x, float y, String text, float maxLifeTime, float velocityY) {
        this.position = new Vector2(x, y);
        this.text = text;
        this.maxLifeTime = maxLifeTime;
        this.lifeTime = maxLifeTime;
        this.velocityY = velocityY;
    }

    public boolean update(float delta) {
        lifeTime -= delta;
        position.y += velocityY * delta;
        return lifeTime <= 0;
    }

    public void draw(SpriteBatch batch, BitmapFont font) {
        if (lifeTime > 0) {
            // Fade out
            float alpha = lifeTime / maxLifeTime;
            font.setColor(1, 0, 0, alpha); // Red color
            font.draw(batch, text, position.x, position.y);
            font.setColor(1, 1, 1, 1); // Reset color
        }
    }
}
