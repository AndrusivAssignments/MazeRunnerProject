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
    // --- Ranges (tune these) ---
    private float aggroRange = 90f;       // start chasing if player within this
    private float loseRange  = 120f;      // stop chasing if player beyond this
    private float attackRange = 18f;      // go to ATTACK if within this
    
    public void setRanges(float aggro, float lose, float attack) {
        this.aggroRange = aggro;
        this.loseRange = lose;
        this.attackRange = attack;
    }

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
    private boolean alwaysEvade = false;

    public EnemyAIComponent(Enemy enemy) {
        this.enemy = enemy;
    }

    private boolean evadeOnLose = false;

    public void setEvadeOnLose(boolean evadeOnLose) {
        this.evadeOnLose = evadeOnLose;
    }

    public AIState getState() {
        return state;
    }

    public void setAlwaysEvade(boolean alwaysEvade) {
        this.alwaysEvade = alwaysEvade;
        if (alwaysEvade) {
            state = AIState.EVADE;
        }
    }

    public void update(float delta) {
        // ... (timers same as before)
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

        float aggro2  = aggroRange * aggroRange;
        float lose2   = loseRange * loseRange;
        float attack2 = attackRange * attackRange;

        // --- State transitions (only every THINK_INTERVAL) ---
        if (thinkTimer <= 0f) {
            thinkTimer = THINK_INTERVAL;

            if (alwaysEvade) {
                state = AIState.EVADE;
            } else {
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
                            else if (dist2 >= lose2) {
                                if (evadeOnLose) {
                                    state = AIState.EVADE;
                                } else {
                                    state = AIState.PATROL;
                                }
                            }
                        }
                        case ATTACK -> {
                            if (dist2 > attack2) state = AIState.CHASE;
                        }
                        case EVADE -> {
                            // if far enough away, go back to patrol?
                            // If evadeOnLose is set, we might stick to evade until re-aggroed?
                            // Or just go to patrol if VERY far?
                            // User said: "It would not go back to patrol once the player is far from it, but it will go back to evade."
                            // This implies sticking to Evade if lost.
                            // But usually Evade means "move away". If already far, moving away is moot.
                            // Let's fallback to Patrol only if extremely far or just stay Evade?
                            // I'll stick to EVADE if evadeOnLose is true, effectively blocking Patrol return.
                            if (!evadeOnLose && dist2 >= lose2) state = AIState.PATROL;
                            
                            // Does Evade switch to Chase?
                            // If player gets close again?
                            if (dist2 <= aggro2) state = AIState.CHASE;
                        }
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
