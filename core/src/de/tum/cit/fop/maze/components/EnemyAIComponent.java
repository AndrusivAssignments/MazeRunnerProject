package de.tum.cit.fop.maze.components;

import com.badlogic.gdx.math.Rectangle;
import de.tum.cit.fop.maze.entities.Enemy;
import de.tum.cit.fop.maze.entities.Player;

import java.util.Random;

public class EnemyAIComponent {

    // --- AI States ---
    public enum AIState { PATROL, CHASE, ATTACK, EVADE }
    private AIState state = AIState.PATROL;

    // --- Ranges (tune these) ---
    private static final float AGGRO_RANGE = 90f;       // start chasing if player within this
    private static final float LOSE_RANGE  = 120f;      // stop chasing if player beyond this
    private static final float ATTACK_RANGE = 18f;      // go to ATTACK if within this

    // --- Attack behaviour ---
    private float attackCooldown = 1.8f;
    private float attackTimer = 0f;

    // --- Patrol behaviour ---
    private float patrolTurnTimer = 0f;
    private static final float PATROL_TURN_INTERVAL = 1.2f;

    // --- Decision frequency (prevents constant flip-flop) ---
    private float thinkTimer = 0f;
    private static final float THINK_INTERVAL = 0.15f;  // how often to re-evaluate direction/state

    private final Enemy enemy;

    public EnemyAIComponent(Enemy enemy) {
        this.enemy = enemy;
    }

    public void update(float delta) {
        // timers
        if (attackTimer > 0f) attackTimer -= delta;
        thinkTimer -= delta;
        patrolTurnTimer -= delta;

        // If no player exists, just patrol
        if (enemy.getPlayer() == null) {
            doPatrol(delta);
            return;
        }

        // compute distance to player
        Rectangle pb = enemy.getPlayer().getBounds();
        float px = pb.x + pb.width / 2f;
        float py = pb.y + pb.height / 2f;

        float ex = enemy.getBounds().x + enemy.getBounds().width / 2f;
        float ey = enemy.getBounds().y + enemy.getBounds().height / 2f;

        float dxp = px - ex;
        float dyp = py - ey;
        float dist2 = dxp * dxp + dyp * dyp;

        float aggro2  = AGGRO_RANGE * AGGRO_RANGE;
        float lose2   = LOSE_RANGE * LOSE_RANGE;
        float attack2 = ATTACK_RANGE * ATTACK_RANGE;

        // --- State transitions (only every THINK_INTERVAL) ---
        if (thinkTimer <= 0f) {
            thinkTimer = THINK_INTERVAL;

            // Optional: low HP -> evade instead of chase
            if (enemy.getHp() <= 1 && dist2 < aggro2) {
                state = AIState.EVADE;
            } else {
                switch (state) {
                    case PATROL -> {
                        if (dist2 <= aggro2) state = AIState.CHASE;
                    }
                    case CHASE -> {
                        if (dist2 <= attack2) state = AIState.ATTACK;
                        else if (dist2 >= lose2) state = AIState.PATROL;
                    }
                    case ATTACK -> {
                        if (dist2 > attack2) state = AIState.CHASE;
                    }
                    case EVADE -> {
                        // if far enough away, go back to patrol
                        if (dist2 >= lose2) state = AIState.PATROL;
                    }
                }
            }
        }

        // --- Run behaviour ---
        switch (state) {
            case PATROL -> doPatrol(delta);
            case CHASE  -> doChase(delta);
            case ATTACK -> doAttack(delta);   // IMPORTANT: no shoving jitter
            case EVADE  -> doEvade(delta);
        }
    }

    private void doPatrol(float delta) {
        // choose a random direction occasionally
        if (patrolTurnTimer <= 0f) {
            patrolTurnTimer = PATROL_TURN_INTERVAL * (0.8f + new Random().nextFloat() * 0.6f);
            enemy.getMovementComponent().pickNewDirection();
        }
        enemy.getMovementComponent().moveWithCollisions(delta);
    }

    private void doChase(float delta) {
        float moveAmount = enemy.getSpeed() * delta;
        float probeDist = Math.max(4f, moveAmount);

        // only re-pick when allowed (prevents jitter)
        if (enemy.getTurnCooldown() <= 0f) {
            enemy.getMovementComponent().pickBestChaseDirection(probeDist);
            enemy.setTurnCooldown(enemy.getTurnCooldownTime());
        }

        enemy.getMovementComponent().moveWithCollisions(delta);
    }

    private void doAttack(float delta) {
        // Face the player (so animation looks correct)
        facePlayer();

        // Don't move -> prevents collision jitter on top of player
        enemy.getAnimator().update(delta, false);

        // Example: deal damage with cooldown (you can hook into Player.takeDamage())
        if (attackTimer <= 0f) {
            attackTimer = attackCooldown;

            if (enemy.getPlayer() instanceof Player p) {
                p.takeDamage(); // simple example; or call a method in GameScreen
            }
        }
    }

    private void doEvade(float delta) {
        float moveAmount = enemy.getSpeed() * 1.15f * delta;
        float probeDist = Math.max(4f, moveAmount);

        if (enemy.getTurnCooldown() <= 0f) {
            enemy.getMovementComponent().pickBestEvadeDirection(probeDist);
            enemy.setTurnCooldown(enemy.getTurnCooldownTime());
        }

        enemy.getMovementComponent().moveWithCollisions(delta);
    }

    private void facePlayer() {
        if (enemy.getPlayer() == null) return;
        Rectangle pb = enemy.getPlayer().getBounds();

        float px = pb.x + pb.width / 2f;
        float py = pb.y + pb.height / 2f;

        float ex = enemy.getBounds().x + enemy.getBounds().width / 2f;
        float ey = enemy.getBounds().y + enemy.getBounds().height / 2f;

        float dx = px - ex;
        float dy = py - ey;

        if (Math.abs(dx) > Math.abs(dy)) {
            enemy.getDirection().set(Math.signum(dx), 0);
        } else {
            enemy.getDirection().set(0, Math.signum(dy));
        }
        enemy.updateAnimatorDirection();
    }
}
