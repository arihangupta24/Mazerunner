package de.tum.cit.fop.maze;

import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;

import java.util.LinkedList;
import java.util.Queue;

public class Shadow extends Character {
    private static final float DELAY = 1.0f; // 1-second delay
    private final Queue<MovementRecord> movementQueue = new LinkedList<>();
    private float timeAccumulator = 0; // Accumulates delta time to control movement delay

    public Shadow(int startX, int startY) {
        super(startX, startY, "shadow.png", 32, 19, 6, 4);
    }

    /**
     * Records the player's movement into the shadow enemy's movement queue.
     *
     * @param playerX      The player's current X position.
     * @param playerY      The player's current Y position.
     * @param playerDirection The player's current direction.
     */
    public void recordPlayerMovement(float playerX, float playerY, char playerDirection) {
        movementQueue.add(new MovementRecord(playerX, playerY, playerDirection));
    }

    /**
     * Updates the shadow enemy's movement based on the delayed player movements.
     *
     * @param delta The time elapsed since the last frame.
     */
    public void update(float delta) {
        timeAccumulator += delta;

        // Execute movement if enough time has passed
        if (timeAccumulator >= DELAY && !movementQueue.isEmpty()) {
            MovementRecord movement = movementQueue.poll();
            this.position.set(movement.x, movement.y);
            this.currentDirection = movement.direction;
            timeAccumulator -= DELAY; // Reset accumulator for the next move
        }
    }

    @Override
    public void render(SpriteBatch spriteBatch, float delta) {
        super.render(spriteBatch, delta);
    }

    /**
     * Inner class to record player movement.
     */
    private static class MovementRecord {
        float x, y;
        char direction;

        public MovementRecord(float x, float y, char direction) {
            this.x = x;
            this.y = y;
            this.direction = direction;
        }
    }
}

