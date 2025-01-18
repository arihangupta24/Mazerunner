package de.tum.cit.fop.maze;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;


/**

 The Enemy class represents an enemy character in the game.
 It follows the player by moving towards their position.
 @author Ansar Ahmad
 @since 1.2
 */
public class Enemy extends Character {
    private Player player;
    private float moveTimer;
    private char currDirect;
    private int banana;
    public Enemy(Player player , int startX, int startY) {
        super(startX, startY, "Monkey_Enemy.png", 165, 160, 2, 4); // Ensure "character.png" exists in the assets folder
        this.player = player;
        loadWalkAnimations();
        moveTimer = 0;
        setSpeed(40);
        banana = 1;
    }

    @Override
    public void loadWalkAnimations() {
        super.loadWalkAnimations();
        hitbox.setPosition(player.getX(), player.getY());
    }

    @Override
    public void move(float delta) {
        moveTimer += delta;

        // Check distance to the player
        Vector2 enemyPosition = new Vector2(getX(), getY());
        Vector2 playerPosition = new Vector2(player.getX(), player.getY());
        float distance = enemyPosition.dst(playerPosition);

        if (distance < 200) { // Follow player if nearby
            setSpeed(80*banana);
            Vector2 direction = playerPosition.sub(enemyPosition).nor();
            currDirect = Math.abs(direction.x) > Math.abs(direction.y) ? (direction.x > 0 ? 'r' : 'l') : (direction.y > 0 ? 'u' : 'd');
        }
        else if (moveTimer >= 1.0f) { // Move randomly if player is not nearby
            setSpeed(40*banana);
            char[] directions = {'u', 'd', 'l', 'r' , 'i'};
            currDirect = directions[MathUtils.random(4)];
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
        super.render(spriteBatch, delta, 64, 64, 0f, 32f); // Use inherited render logic

    }

    @Override
    public void moveSuccess(boolean success) {
        super.moveSuccess(success);
        if (!success) moveTimer += 1f;
    }

    public void setBanana(int banana){
        this.banana = banana;
    }
}