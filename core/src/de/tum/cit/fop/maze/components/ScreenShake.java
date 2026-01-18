package de.tum.cit.fop.maze.components;

import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;

/**
 * Handles the screen shaking effect.
 */
public class ScreenShake {
    private float currentDuration;
    private float totalDuration;
    private float intensity;
    private boolean isActive;

    /**
     * Triggers the screen shake effect.
     *
     * @param intensity The maximum displacement in pixels.
     * @param duration  The duration of the shake in seconds.
     */
    public void shake(float intensity, float duration) {
        this.intensity = intensity;
        this.totalDuration = duration;
        this.currentDuration = duration;
        this.isActive = true;
    }

    /**
     * Updates the shake effect and applies it to the camera.
     * Should be called every frame before rendering the world.
     *
     * @param delta  Time elapsed since last frame.
     * @param camera The camera to shake.
     */
    public void update(float delta, Camera camera) {
        if (!isActive) return;

        if (currentDuration > 0) {
            currentDuration -= delta;

            // Calculate current shake power based on remaining time (linear decay)
            float currentPower = intensity * (currentDuration / totalDuration);

            float xOffset = (MathUtils.random() * 2 - 1) * currentPower;
            float yOffset = (MathUtils.random() * 2 - 1) * currentPower;

            camera.translate(xOffset, yOffset, 0);
            camera.update();
        } else {
            isActive = false;
        }
    }
}
