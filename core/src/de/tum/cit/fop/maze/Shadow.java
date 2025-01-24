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
       // System.out.println("Recorded: X=" + playerX + ", Y=" + playerY + ", Direction=" + playerDirection);
    }

    /**
     * Updates the shadow enemy's movement based on the delayed player movements.
     *
     * @param delta The time elapsed since the last frame.
     */public void move(float delta) {
        timeAccumulator += delta;

        // Execute movement if enough time has passed
        if (timeAccumulator >= 0f && !movementQueue.isEmpty()) {
            MovementRecord movement = movementQueue.poll();
            super.move(delta, currentDirection);
            super.moveSuccess(true);
            timeAccumulator -= DELAY; // Reset accumulator for the next move

        }
    }

    public void update(float delta) {
        timeAccumulator += delta;

        // Only process movement when delay is met
        if (timeAccumulator >= DELAY && !movementQueue.isEmpty()) {
            MovementRecord movement = movementQueue.poll(); // Dequeue the next movement
           // System.out.println("Processing Movement: X=" + movement.x + ", Y=" + movement.y + ", Direction=" + movement.direction);

            this.position.set(movement.x, movement.y);// Update shadow's position
            this.hitbox.setPosition(position.x, position.y);
            this.currentDirection = movement.direction; // Update shadow's direction

            // Decrement accumulator by delay to allow consistent intervals
            timeAccumulator -= 0.035f;
        }
    }

    public void clearPlayerMovement() {
         movementQueue.clear();
    }



    @Override
    public void render(SpriteBatch spriteBatch, float delta) {
        super.render(spriteBatch, delta, 64, 128, 0, 0);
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

