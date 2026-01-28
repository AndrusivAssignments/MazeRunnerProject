package de.tum.cit.fop.maze.components;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import de.tum.cit.fop.maze.entities.Enemy;
import de.tum.cit.fop.maze.entities.GameObject;

import java.util.Random;

public class EnemyMovementComponent {

    private final Enemy enemy;

    public EnemyMovementComponent(Enemy enemy) {
        this.enemy = enemy;
    }

    public void moveWithCollisions(float delta) {
        float moveAmount = enemy.getSpeed() * delta;

        float oldX = enemy.getPosition().x;
        float oldY = enemy.getPosition().y;

        boolean movedX = false;
        boolean movedY = false;

        // X
        if (enemy.getDirection().x != 0) {
            enemy.getPosition().x += enemy.getDirection().x * moveAmount;
            enemy.getBounds().setPosition(enemy.getPosition().x, enemy.getPosition().y);
            if (isCollidingWithWalls() || isCollidingWithEnemies()) {
                enemy.getPosition().x = oldX;
                enemy.getBounds().setPosition(enemy.getPosition().x, enemy.getPosition().y);
            } else
                movedX = true;
        }

        // Y
        if (enemy.getDirection().y != 0) {
            enemy.getPosition().y += enemy.getDirection().y * moveAmount;
            enemy.getBounds().setPosition(enemy.getPosition().x, enemy.getPosition().y);
            if (isCollidingWithWalls() || isCollidingWithEnemies()) {
                enemy.getPosition().y = oldY;
                enemy.getBounds().setPosition(enemy.getPosition().x, enemy.getPosition().y);
            } else
                movedY = true;
        }

        boolean moved = movedX || movedY;

        // If blocked, pick a different direction (prevents wall jitter)
        if (!moved && enemy.getTurnCooldown() <= 0f) {
            pickNewDirection();
            enemy.setTurnCooldown(enemy.getTurnCooldownTime());
        }

        enemy.getAnimator().update(delta, moved);
    }

    public boolean isCollidingWithWalls() {
        if (enemy.getWalls() == null)
            return false;
        for (GameObject wall : enemy.getWalls()) {
            if (enemy.getBounds().overlaps(wall.getBounds()))
                return true;
        }
        return false;
    }

    public boolean isCollidingWithEnemies() {
        if (enemy.getEnemies() == null)
            return false;
        for (Enemy e : enemy.getEnemies()) {
            if (e == enemy)
                continue;
            if (enemy.getBounds().overlaps(e.getBounds()))
                return true;
        }
        return false;
    }

    private boolean wouldCollide(Vector2 dir, float moveDist) {
        Rectangle next = new Rectangle(enemy.getBounds());
        next.setPosition(enemy.getPosition().x + dir.x * moveDist, enemy.getPosition().y + dir.y * moveDist);

        if (enemy.getWalls() != null) {
            for (GameObject wall : enemy.getWalls()) {
                if (next.overlaps(wall.getBounds()))
                    return true;
            }
        }

        if (enemy.getEnemies() != null) {
            for (Enemy e : enemy.getEnemies()) {
                if (e == enemy)
                    continue;
                if (next.overlaps(e.getBounds()))
                    return true;
            }
        }

        return false;
    }

    public void pickBestChaseDirection(float moveDist) {
        if (enemy.getPlayer() == null)
            return;

        Rectangle pb = enemy.getPlayer().getBounds();
        float targetX = pb.x + pb.width / 2f;
        float targetY = pb.y + pb.height / 2f;

        Vector2[] candidates = new Vector2[] {
                new Vector2(1, 0),
                new Vector2(-1, 0),
                new Vector2(0, 1),
                new Vector2(0, -1)
        };

        Vector2 best = null;
        float bestScore = Float.MAX_VALUE;

        for (Vector2 cand : candidates) {
            if (wouldCollide(cand, moveDist))
                continue;

            float nx = enemy.getPosition().x + cand.x * moveDist;
            float ny = enemy.getPosition().y + cand.y * moveDist;

            float dx = targetX - nx;
            float dy = targetY - ny;
            float dist2 = dx * dx + dy * dy;

            // discourage reversing to reduce jitter
            float reversePenalty = (cand.dot(enemy.getDirection()) < -0.5f) ? 5000f : 0f;

            float score = dist2 + reversePenalty;
            if (score < bestScore) {
                bestScore = score;
                best = cand;
            }
        }

        if (best != null) {
            enemy.getDirection().set(best);
            enemy.updateAnimatorDirection();
        }
    }

    public void pickBestEvadeDirection(float moveDist) {
        if (enemy.getPlayer() == null)
            return;

        Rectangle pb = enemy.getPlayer().getBounds();
        float targetX = pb.x + pb.width / 2f;
        float targetY = pb.y + pb.height / 2f;

        Vector2[] candidates = new Vector2[] {
                new Vector2(1, 0),
                new Vector2(-1, 0),
                new Vector2(0, 1),
                new Vector2(0, -1)
        };

        Vector2 best = null;
        float bestScore = -Float.MAX_VALUE; // maximize

        for (Vector2 cand : candidates) {
            if (wouldCollide(cand, moveDist))
                continue;

            float nx = enemy.getPosition().x + cand.x * moveDist;
            float ny = enemy.getPosition().y + cand.y * moveDist;

            float dx = targetX - nx;
            float dy = targetY - ny;
            float dist2 = dx * dx + dy * dy;

            // discourage reversing a little (optional)
            float reversePenalty = (cand.dot(enemy.getDirection()) < -0.5f) ? 5000f : 0f;

            float score = dist2 - reversePenalty;
            if (score > bestScore) {
                bestScore = score;
                best = cand;
            }
        }

        if (best != null) {
            enemy.getDirection().set(best);
            enemy.updateAnimatorDirection();
        } else {
            pickNewDirection();
        }
    }

    public void pickNewDirection() {
        Random random = new Random();
        int i = random.nextInt(4);
        switch (i) {
            case 0:
                enemy.getDirection().set(1, 0);
                break; // Right
            case 1:
                enemy.getDirection().set(-1, 0);
                break; // Left
            case 2:
                enemy.getDirection().set(0, 1);
                break; // Up
            case 3:
                enemy.getDirection().set(0, -1);
                break; // Down
        }
        // Update the animation to match the new vector
        enemy.updateAnimatorDirection();
    }

    public void applyKnockbackFrom(Rectangle sourceBounds) {
        if (sourceBounds == null)
            return;

        float sx = sourceBounds.x + sourceBounds.width / 2f;
        float sy = sourceBounds.y + sourceBounds.height / 2f;

        float ex = enemy.getBounds().x + enemy.getBounds().width / 2f;
        float ey = enemy.getBounds().y + enemy.getBounds().height / 2f;

        float dx = ex - sx;
        float dy = ey - sy;

        // Push away from source; pick a fallback if exactly centered
        if (dx == 0 && dy == 0)
            dx = 1f;

        // Prefer axis push like your movement style
        if (Math.abs(dx) > Math.abs(dy)) {
            enemy.getKnockbackVel().set(Math.signum(dx) * enemy.getKnockbackSpeed(), 0f);
        } else {
            enemy.getKnockbackVel().set(0f, Math.signum(dy) * enemy.getKnockbackSpeed());
        }

        enemy.setKnockbackTimer(enemy.getKnockbackDuration());
    }
}
