package de.tum.cit.fop.maze.entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

public class Exit extends GameObject {
    // Static so we only load it once for ALL exits
    private static Texture exitTexture;

    public Exit(float x, float y) {
        this.position = new Vector2(x, y);
        // Assuming your tiles are 16x16 pixels
        this.bounds = new Rectangle(x, y, 16, 16);

        // Load texture only if it hasn't been loaded yet
        if (exitTexture == null) {
            exitTexture = new Texture(Gdx.files.internal("textures/basictiles.png"));
            // Note: If basictiles.png is a sprite sheet, you need TextureRegion logic here.
            // For now, this draws the whole image.
        }
        this.texture = exitTexture;
    }

    @Override
    public void update(float deltaTime) {
        // Exits do not move, so this remains empty
    }

    @Override
    public void render(SpriteBatch batch) {
        draw(batch);
    }

    @Override
    public void draw(SpriteBatch batch) {
        // Draw the exit at its position with 16x16 size
        batch.draw(texture, position.x, position.y, 16, 16);
    }
}
