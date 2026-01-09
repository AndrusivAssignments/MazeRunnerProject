package de.tum.cit.fop.maze.entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

public class Trap extends GameObject {
    // Static so we only load it once for ALL trap
    private static Texture trapTexture;

    public Trap(float x, float y) {
        this.position = new Vector2(x, y);
        // Assuming your tiles are 16x16 pixels
        this.bounds = new Rectangle(x, y, 16, 16);

        // Load texture only if it hasn't been loaded yet
        if (trapTexture == null) {
            trapTexture = new Texture(Gdx.files.internal("textures/basictiles.png"));
            // Note: If basictiles.png is a sprite sheet, you need TextureRegion logic here.
            // For now, this draws the whole image.
        }
        this.texture = trapTexture;
    }

    @Override
    public void update(float deltaTime) {
        // Walls do not move, so this remains empty
    }

    @Override
    public void render(SpriteBatch batch) {
        draw(batch);
    }

    @Override
    public void draw(SpriteBatch batch) {
        // Draw the wall at its position with 16x16 size
        batch.draw(texture, position.x, position.y, 16, 16);
    }
}
