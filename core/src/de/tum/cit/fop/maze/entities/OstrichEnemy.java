package de.tum.cit.fop.maze.entities;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;


public class OstrichEnemy extends Enemy {
    private static Texture upTex;
    private static Texture downTex;
    private static Texture leftTex;
    private static Texture rightTex;
    private static Animation<TextureRegion> upAnim;
    private static Animation<TextureRegion> downAnim;
    private static Animation<TextureRegion> leftAnim;
    private static Animation<TextureRegion> rightAnim;

    private float stateTime = 0f;

    public OstrichEnemy(float x, float y) {
        super(x, y);
        ensureLoaded();
    }

    private static void ensureLoaded() {
        if (upTex != null)
            return;
        upTex = new Texture("textures/mobs/Ostrich_Up.png");
        downTex = new Texture("textures/mobs/Ostrich_down.png");
        leftTex = new Texture("textures/mobs/Ostrich_left.png");
        rightTex = new Texture("textures/mobs/Ostrich_right.png");
        upTex.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        downTex.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        leftTex.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        rightTex.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);

        upAnim = buildAnim(upTex);
        downAnim = buildAnim(downTex);
        leftAnim = buildAnim(leftTex);
        rightAnim = buildAnim(rightTex);
    }

    private static Animation<TextureRegion> buildAnim(Texture tex) {
        TextureRegion[][] frames = TextureRegion.split(tex, 32, 32);
        Animation<TextureRegion> anim = new Animation<>(0.12f, frames[0]);
        anim.setPlayMode(Animation.PlayMode.LOOP);
        return anim;
    }

    // Dash mechanics
    private boolean isDashing = false;
    private float dashCooldown = 0f;
    private static final float DASH_COOLDOWN_TIME = 5f;
    private static final float DASH_SPEED = 200f;
    private static final float DASH_DURATION = 0.4f;
    private float dashTimer = 0f;
    private Vector2 dashDirection = new Vector2();
    private static final float DASH_RANGE = 180f;

    // Loading mechanics
    private boolean isLoading = false;
    private float loadingTimer = 0f;
    private static final float LOADING_DURATION = 0.5f;

    @Override
    public float getSpeed() {
        return 120f; // 20% faster than Player (100f)
    }

    @Override
    public void update(float delta) {
        // Update dash cooldown
        if (dashCooldown > 0f) {
            dashCooldown -= delta;
            
            // Force evade while cooling down (if not currently dashing)
            if (!isDashing) {
                getAIComponent().setAlwaysEvade(true);
            }
        } else {
            // Cooldown done, allow normal behavior
            getAIComponent().setAlwaysEvade(false);
        }



        // Handle loading state
        if (isLoading) {
            loadingTimer -= delta;
            stateTime += delta;
            if (loadingTimer <= 0) {
                isLoading = false;
                isDashing = true;
                dashTimer = DASH_DURATION;
                dashCooldown = DASH_COOLDOWN_TIME;
            }
            return;
        }

        // Handle dashing state
        if (isDashing) {
            dashTimer -= delta;

            if (dashTimer <= 0f) {
                isDashing = false;
                dashTimer = 0f;
            } else {
                float oldX = getPosition().x;
                float oldY = getPosition().y;

                getPosition().x += dashDirection.x * DASH_SPEED * delta;
                getBounds().setPosition(getPosition().x, getPosition().y);

                if (getMovementComponent().isCollidingWithWalls()) {
                    getPosition().x = oldX;
                    getBounds().setPosition(getPosition().x, getPosition().y);
                    isDashing = false;
                }

                getPosition().y += dashDirection.y * DASH_SPEED * delta;
                getBounds().setPosition(getPosition().x, getPosition().y);

                if (getMovementComponent().isCollidingWithWalls()) {
                    getPosition().y = oldY;
                    getBounds().setPosition(getPosition().x, getPosition().y);
                    isDashing = false;
                }
                
                // Update stateTime for animation even during dash
                stateTime += delta;
                return;
            }
        }

        // Try to initiate dash
        if (dashCooldown <= 0f && getPlayer() != null) {
            if (canDashToPlayer()) {
                startDash();
            }
        }

        super.update(delta);
        Vector2 dir = getDirection();
        if (dir.len2() > 0.001f) {
            stateTime += delta;
        } else {
            stateTime = 0f;
        }
    }

    private boolean canDashToPlayer() {
        if (getPlayer() == null) return false;
        Vector2 playerPos = getPlayer().getPosition();
        Vector2 myPos = getPosition();
        float dx = playerPos.x - myPos.x;
        float dy = playerPos.y - myPos.y;
        float distance = (float) Math.sqrt(dx * dx + dy * dy);

        if (distance > DASH_RANGE || distance < 20f) return false;

        float tolerance = 30f;
        boolean horizontallyAligned = Math.abs(dy) < tolerance;
        boolean verticallyAligned = Math.abs(dx) < tolerance;
        return horizontallyAligned || verticallyAligned;
    }

    private void startDash() {
        if (getPlayer() == null) return;
        Vector2 playerPos = getPlayer().getPosition();
        Vector2 myPos = getPosition();
        dashDirection.set(playerPos.x - myPos.x, playerPos.y - myPos.y);
        dashDirection.nor();
        
        // Face dash direction
        getDirection().set(dashDirection);

        // Start loading (Yellow phase)
        isLoading = true;
        loadingTimer = LOADING_DURATION;
        
        // Don't start dashing yet, wait for load
        isDashing = false;
    }

    @Override
    public void draw(SpriteBatch batch) {
        float drawX = (float) Math.floor(getPosition().x);
        float drawY = (float) Math.floor(getPosition().y);

        Color oldColor = new Color(batch.getColor());
        de.tum.cit.fop.maze.components.EnemyAIComponent.AIState state = getAIComponent().getState();

        if (isHitActive()) {
            batch.setColor(0f, 0f, 1f, getDisappearAlpha());
        } else if (isLoading) {
            // Yellow when Loading
            batch.setColor(1f, 1f, 0f, getDisappearAlpha());
        } else if (isDashing) {
            // RED when Dashing
            batch.setColor(1f, 0.2f, 0.2f, getDisappearAlpha());
        } else if (state == de.tum.cit.fop.maze.components.EnemyAIComponent.AIState.CHASE || 
                   state == de.tum.cit.fop.maze.components.EnemyAIComponent.AIState.ATTACK) {
            // Red when chasing
            batch.setColor(1f, 0.2f, 0.2f, getDisappearAlpha());
        } else {
            batch.setColor(1f, 1f, 1f, getDisappearAlpha());
        }

        Vector2 dir = getDirection();
        Animation<TextureRegion> anim;
        // Use dashDirection if dashing to ensure it faces the right way regardless of movement component update
        Vector2 animDir = isDashing ? dashDirection : dir;
        
        if (Math.abs(animDir.x) > Math.abs(animDir.y)) {
            anim = animDir.x >= 0 ? rightAnim : leftAnim;
        } else {
            anim = animDir.y >= 0 ? upAnim : downAnim;
        }
        TextureRegion frame = anim.getKeyFrame(stateTime, true);
        batch.draw(frame, drawX, drawY, 16, 16);
        batch.setColor(oldColor);
    }
}
