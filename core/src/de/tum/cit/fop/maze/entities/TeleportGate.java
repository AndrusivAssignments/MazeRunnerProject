package de.tum.cit.fop.maze.entities;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

public class TeleportGate extends GameObject {
    private final String gateId;

    public TeleportGate(float x, float y, float width, float height, String gateId) {
        this.position = new Vector2(x, y);
        this.bounds = new Rectangle(x, y, width, height);
        this.gateId = gateId == null ? "" : gateId;
    }

    public String getGateId() {
        return gateId;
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
