package de.tum.cit.fop.maze.entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

public class Exit extends GameObject {
    private static Texture thingsTexture;
    private static TextureRegion exitRegion;

    public Exit(float x, float y) {
        this.position = new Vector2(x, y);
        this.bounds = new Rectangle(x, y, 16, 16);

        if (thingsTexture == null) {
            thingsTexture = new Texture(Gdx.files.internal("textures/things.png"));

            // Split into 16x16 tiles
            TextureRegion[][] tmp = TextureRegion.split(thingsTexture, 16, 16);

            // Row 0, Column 3 is a dark dungeon door/opening in things.png
            exitRegion = tmp[0][3];
        }
    }

    @Override
    public void update(float deltaTime) {}

    @Override
    public void render(SpriteBatch batch) {
        draw(batch);
    }

    @Override
    public void draw(SpriteBatch batch)
    {

        if (exitRegion != null)
        {
            batch.draw(exitRegion, position.x, position.y, 16, 16);
        }

    }
}
