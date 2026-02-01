package de.tum.cit.fop.maze.components;

public class DamageVisualEffect {
    private boolean isActive = false;
    private float timer = 0f;
    private final float duration;

    public DamageVisualEffect(float duration) {
        this.duration = duration;
    }

    public void trigger() {
        isActive = true;
        timer = duration;
    }

    public void update(float delta) {
        if (isActive) {
            timer -= delta;
            if (timer <= 0f) {
                isActive = false;
                timer = 0f;
            }
        }
    }

    public boolean isActive() {
        return isActive;
    }
}
