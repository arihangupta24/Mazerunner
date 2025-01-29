package de.tum.cit.fop.maze.Behaviour;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;

/**
 * The Enemy class represents an enemy character in the Maze Runner game.
 * It moves around the maze randomly or by chasing the player
 * when they are within a certain range.
 *
 * @author Ansar Ahmad
 * <p>This class extends the {@link Character} class, inheriting
 * animation and movement-related features, while adding specific behavior
 * for enemy interactions.
 *
 */
public class Enemy extends Character {
    private Player player;
    private float moveTimer;
    private char currDirect;
    private int banana;

    /**
     * Constructor for creating an enemy character.
     *
     * @param player The {@link Player} Character the enemy will follow.
     * @param startX The starting x-coordinate of the enemy.
     * @param startY The starting y-coordinate of the enemy.
     */
    public Enemy(Player player, int startX, int startY) {
        super(startX, startY, "MazeElements/Monkey_Enemy.png", 165, 160, 2, 4);
        this.player = player;
        loadWalkAnimations();
        moveTimer = 0;
        setSpeed(40);
        banana = 1;
    }

    /**
     * Loads all walk animations for the enemy.
     * Overrides the method in the {@link Character} class to
     * customize animations for the enemy(Hitbox).
     */
    @Override
    public void loadWalkAnimations() {
        super.loadWalkAnimations();
        hitbox.setPosition(player.getX(), player.getY());
    }

    /**
     * Updates the enemy's movement based on the player's position or
     * random movement if the player is far away.
     *
     * @param delta Time elapsed since the last frame, used for the calculations of movement.
     */
    @Override
    public void move(float delta) {
        moveTimer += delta;

        Vector2 enemyPosition = new Vector2(getX(), getY());
        Vector2 playerPosition = new Vector2(player.getX(), player.getY());
        float distance = enemyPosition.dst(playerPosition);


        if (distance < 200) {
            setSpeed(80 * banana);
            Vector2 direction = playerPosition.sub(enemyPosition).nor();
            currDirect = Math.abs(direction.x) > Math.abs(direction.y) ?
                    (direction.x > 0 ? 'r' : 'l') : (direction.y > 0 ? 'u' : 'd');
        }

        else if (moveTimer >= 1.0f) {
            setSpeed(40 * banana);
            char[] directions = {'u', 'd', 'l', 'r', 'i'};
            currDirect = directions[MathUtils.random(4)];
            moveTimer = 0;
        }

        // Execute the movement
        super.move(delta, currDirect);
    }

    /**
     * Updates the enemy's state, including movement and animations.
     *
     * @param delta Time elapsed since the last frame, used for updates.
     */
    @Override
    public void update(float delta) {
        move(delta);
        super.update(delta);
    }

    /**
     * Renders the enemy on the screen.
     *
     * @param spriteBatch The SpriteBatch used for rendering.
     * @param delta Time elapsed since the last frame.
     */
    @Override
    public void render(SpriteBatch spriteBatch, float delta) {
        super.render(spriteBatch, delta, 64, 64, 0f, 32f); // Render the enemy
    }

    /**
     * Handles the result of a movement attempt.
     * If the movement was unsuccessful, increases the timer to prevent repeated attempts.
     *
     * @param success True if the movement succeeded, false otherwise.
     */
    @Override
    public void moveSuccess(boolean success) {
        super.moveSuccess(success);
        if (!success) moveTimer += 1f; // Add delay before next random movement
    }

    /**
     * Sets the banana multiplier, which modifies the enemy's speed.
     *
     * @param banana The multiplier to be applied to the enemy's speed.
     */
    public void setBanana(int banana) {
        this.banana = banana;
    }
}