package de.tum.cit.fop.maze.Behaviour;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;

import java.util.LinkedList;
import java.util.Queue;

public class Shadow extends Character {
    private static final float DELAY = 1.0f;
    private final Queue<MovementRecord> movementQueue = new LinkedList<>();
    private float timeAccumulator = 0;

    public Shadow(int startX, int startY) {
        super(startX, startY, "MazeElements/shadow.png", 32, 19, 6, 4);
    }

    /**
     * Records the player's movement into the shadow enemy's movement queue.
     *
     * @param playerX         The player's current X position.
     * @param playerY         The player's current Y position.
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
    public void move(float delta) {
        timeAccumulator += delta;


        if (timeAccumulator >= 0f && !movementQueue.isEmpty()) {
            MovementRecord movement = movementQueue.poll();
            super.move(delta, currentDirection);
            super.moveSuccess(true);
            timeAccumulator -= DELAY;

        }
    }

    /**
     * Update the position of the shadow based on a delay between it and the player
     *
     * @param delta The time elapsed since the last frame, in seconds.
     */
    public void update(float delta) {
        timeAccumulator += delta;

        /** Only process movement when delay is met */
        if (timeAccumulator >= DELAY && !movementQueue.isEmpty()) {
            MovementRecord movement = movementQueue.poll();

            this.position.set(movement.x, movement.y);
            this.hitbox.setPosition(position.x, position.y);
            this.currentDirection = movement.direction;

            /** Decrement accumulator by delay to allow consistent intervals */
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


        /**
         * transforms the player's position and direction into a neat package for the shadow to use
         *
         * @param x         x position of player
         * @param y         y position of player
         * @param direction current direction of the player
         */
        public MovementRecord(float x, float y, char direction) {
            this.x = x;
            this.y = y;
            this.direction = direction;
        }
    }
}

