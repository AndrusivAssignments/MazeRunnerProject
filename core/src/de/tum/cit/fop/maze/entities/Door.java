package de.tum.cit.fop.maze.entities;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

public class Door extends GameObject {
    private final String doorId;

    public Door(float x, float y, float width, float height, String doorId) {
        this.position = new Vector2(x, y);
        this.bounds = new Rectangle(x, y, width, height);
        this.doorId = doorId == null ? "" : doorId;
    }

    public String getDoorId() {
        return doorId;
    }

    @Override
    public void update(float deltaTime) {
        // Static.
    }

    @Override
    public void render(SpriteBatch batch) {
        draw(batch);
    }

    @Override
    public void draw(SpriteBatch batch) {
        // Visuals are handled by the TMX layer.
    }
}
