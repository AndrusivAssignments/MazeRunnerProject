package de.tum.cit.fop.maze.entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

public class Hearts extends GameObject
{
    private static Texture heartTexture;
    private static TextureRegion heartTextureRegion;
    private boolean isCollected = false;

    public Hearts(float x, float y) {

        this.position = new Vector2(x, y);
        // Directly set the bounds field inherited from GameObject
        this.bounds = new Rectangle(x, y, 16, 16);

        if (heartTexture == null)
        {
            heartTexture = new Texture(Gdx.files.internal("textures/heart.png"));
            heartTextureRegion = new TextureRegion(heartTexture);
        }
    }
    public void collect() {
        this.isCollected = true;
    }

    public boolean isCollected() {
        return isCollected;
    }

    @Override
    public void update(float deltaTime)
    {
        if (bounds != null) {
            bounds.setPosition(position.x, position.y);
        }
    }

    @Override
    public void render(SpriteBatch batch)
    {
        draw(batch);
    }

    @Override
    public void draw(SpriteBatch batch)
    {
        if (!isCollected) {
            batch.draw(heartTextureRegion, position.x, position.y, 16, 16);
        }
    }
}
