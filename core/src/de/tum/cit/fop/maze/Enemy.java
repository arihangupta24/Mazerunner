package de.tum.cit.fop.maze;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;


/**

 The Enemy class represents an enemy character in the game.
 It follows the player by moving towards their position.
 @author Ansar Ahmad
 @since 1.2
 */
public class Enemy extends Character {
    private Player player;

    public Enemy(Player player, int x, int y) {
        super(x, y, "character.png", 32, 16, 2, 4); // Ensure "character.png" exists in the assets folder
        this.player = player;
        setSpeed(20);
        loadWalkAnimations();
    }

    @Override
    public void move(float delta) {
        // Calculate direction vector towards the player
        Vector2 enemyPosition = new Vector2(getPlayerX(), getPlayerY());
        Vector2 playerPosition = new Vector2(player.getPlayerX(), player.getPlayerY());
        Vector2 direction = playerPosition.sub(enemyPosition).nor(); // Normalize the vector

        // Determine the primary direction to move (based on x and y differences)
        char moveDirection;
        if (Math.abs(direction.x) > Math.abs(direction.y)) {
            moveDirection = direction.x > 0 ? 'r' : 'l'; // Move right or left
        } else {
            moveDirection = direction.y > 0 ? 'u' : 'd'; // Move up or down
        }

        super.move(delta, moveDirection);
    }

    @Override
    public void update(float delta) {
        move(delta);
        super.update(delta);
    }

    @Override
    public void render(SpriteBatch spriteBatch, float delta) {
        super.render(spriteBatch, delta, 64, 120); // Use inherited render logic
    }
}
