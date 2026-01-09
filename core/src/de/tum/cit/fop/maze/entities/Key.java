package de.tum.cit.fop.maze.entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

public class Key extends GameObject {
    private static Texture keyTexture;
    private boolean isCollected = false;

    public Key(float x, float y) {
        this.position = new Vector2(x, y);
        this.bounds = new Rectangle(x, y, 16, 16);

        if (keyTexture == null) {
            keyTexture = new Texture(Gdx.files.internal("textures/things.png"));
        }
        this.texture = keyTexture;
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
            batch.draw(texture, position.x, position.y, 16, 16);
        }
    }

}
