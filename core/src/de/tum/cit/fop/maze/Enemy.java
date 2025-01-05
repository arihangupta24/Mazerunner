//package de.tum.cit.fop.maze;
//
//import com.badlogic.gdx.graphics.g2d.SpriteBatch;
//import com.badlogic.gdx.math.Vector2;
//
//
///**
//
// The Enemy class represents an enemy character in the game.
// It follows the player by moving towards their position.
// @author Ansar Ahmad
// @since 1.2
// */
//public class Enemy extends Character {
//    private Player player;
//
//    public Enemy(Player player) {
//        super(100, 500, "character.png", 32, 16, 2, 4); // Ensure "character.png" exists in the assets folder
//        this.player = player;
//        loadWalkAnimations();
//    }
//
//    @Override
//    public void move(float delta) {
//        // Calculate direction vector towards the player
//        Vector2 enemyPosition = new Vector2(getX(), getY());
//        Vector2 playerPosition = new Vector2(player.getX(), player.getY());
//        Vector2 direction = playerPosition.sub(enemyPosition).nor(); // Normalize the vector
//
//        // Determine the primary direction to move (based on x and y differences)
//        char moveDirection;
//        if (Math.abs(direction.x) > Math.abs(direction.y)) {
//            moveDirection = direction.x > 0 ? 'r' : 'l'; // Move right or left
//        } else {
//            moveDirection = direction.y > 0 ? 'u' : 'd'; // Move up or down
//        }
//
//        super.move(delta, moveDirection);
//    }
//
//    @Override
//    public void update(float delta) {
//        move(delta);
//        super.update(delta);
//    }
//
//    @Override
//    public void render(SpriteBatch spriteBatch, float delta) {
//        super.render(spriteBatch, delta); // Use inherited render logic
//    }
//}


package de.tum.cit.fop.maze;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;

/**
 The Enemy class represents an enemy character in the game.
 It follows the player by moving towards their position if nearby, otherwise moves randomly.
 @author Ansar Ahmad
 @since 1.2
 */
public class Enemy extends Character {
    private Player player;
    private float moveTimer;
    private char currDirect;

    public Enemy(Player player) {
        super(100, 250, "character.png", 32, 16, 2, 4); // Ensure "character.png" exists in the assets folder
        this.player = player;
        loadWalkAnimations();
        moveTimer = 0;
    }

    @Override
    public void move(float delta) {
        moveTimer += delta;

        // Check distance to the player
        Vector2 enemyPosition = new Vector2(getX(), getY());
        Vector2 playerPosition = new Vector2(player.getX(), player.getY());
        float distance = enemyPosition.dst(playerPosition);

        if (distance < 200) { // Follow player if nearby
            Vector2 direction = playerPosition.sub(enemyPosition).nor();
            currDirect = Math.abs(direction.x) > Math.abs(direction.y) ? (direction.x > 0 ? 'r' : 'l') : (direction.y > 0 ? 'u' : 'd');
        }
        else if (moveTimer >= 1.0f) { // Move randomly if player is not nearby
            char[] directions = {'u', 'd', 'l', 'r'};
            currDirect = directions[MathUtils.random(3)];
            moveTimer = 0;
        }
        super.move(delta, currDirect);
    }

    @Override
    public void update(float delta) {
        move(delta);
        super.update(delta);
    }

    @Override
    public void render(SpriteBatch spriteBatch, float delta) {
        super.render(spriteBatch, delta); // Use inherited render logic
    }
}