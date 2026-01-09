package de.tum.cit.fop.maze.entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion; // Import this
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

public class Wall extends GameObject {
    private static Texture wallSheet;         // The full image file
    private static TextureRegion wallRegion;  // The specific slice we want to draw

    public Wall(float x, float y) {
        this.position = new Vector2(x, y);
        this.bounds = new Rectangle(x, y, 16, 16);

        // Inside Wall.java constructor
        if (wallSheet == null) {
            wallSheet = new Texture(Gdx.files.internal("textures/basictiles.png"));
        }
        TextureRegion[][] tmp = TextureRegion.split(wallSheet, 16, 16);

        wallRegion = tmp[0][4];
    }

    @Override
    public void update(float deltaTime) {}

    @Override
    public void render(SpriteBatch batch) {
        draw(batch);
    }

    @Override
    public void draw(SpriteBatch batch) {
        // Draw the REGION, not the Texture
        batch.draw(wallRegion, position.x, position.y, 16, 16);
    }
}
