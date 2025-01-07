package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;

/**
 * The Player class represents a player character in the Maze Runner game.It handles movement and rendering of the playable character.
 * It is a subclass of the generic Character class, optimized for the utilisation of user input
 *
 * @author Luca Aquilani
 * @since 1.1
 */


public class Player  extends Character{
    private Animation<TextureRegion> upAttack;
    private Animation<TextureRegion> downAttack;
    private Animation<TextureRegion> rightAttack;
    private Animation<TextureRegion> leftAttack;
    private Rectangle attackHitbox;
    private int Lives;
    private int initialLives;

    //Constructor

    public Player() {
        super(1000, 120, "John.png", 32, 19, 6, 4);
        attackHitbox = new Rectangle(0, 0, 32, 32);
        this.lives = initialLives;
    }

    // incresing the amount of lives
    public void totalLives(int amount){
        this.Lives += amount;
    }

    public int getLives(){
        return this.Lives;
    }

    public void loadAttackAnimations(){
        int attackWidth = animWidth+12;
        int attackHeight = animHeight+3;
        Array<TextureRegion> upaFrames = new Array<>();
        Array<TextureRegion> downaFrames = new Array<>();
        Array<TextureRegion> leftaFrames = new Array<>();
        Array<TextureRegion> rightaFrames = new Array<>();

        for (int col = 0; col < animFrames; col++) {
            downaFrames.add(new TextureRegion(charsheet, col * attackWidth, 4*animHeight, attackWidth, animHeight));
            upaFrames.add(new TextureRegion(charsheet, col * attackWidth, 5*animHeight, attackWidth, animHeight));
            rightaFrames.add(new TextureRegion(charsheet, col * attackWidth +7, 6*animHeight, attackWidth, animHeight));
            leftaFrames.add(new TextureRegion(charsheet, col * attackWidth-3, 7*animHeight, attackWidth, animHeight));
        }

        this.downAttack = new Animation<>(0.15f, downaFrames);
        this.rightAttack = new Animation<>(0.15f, rightaFrames);
        this.upAttack = new Animation<>(0.15f, upaFrames);
        this.leftAttack = new Animation<>(0.15f, leftaFrames);
    }




    @Override
    public void move(float delta) {
        char direction;

        // Check for movement keys and set appropriate animation
        if (Gdx.input.isKeyPressed(Input.Keys.UP)) direction = 'u';
        else if (Gdx.input.isKeyPressed(Input.Keys.DOWN)) direction = 'd';
        else if (Gdx.input.isKeyPressed(Input.Keys.LEFT)) direction = 'l';
        else if (Gdx.input.isKeyPressed(Input.Keys.RIGHT)) direction = 'r';
        else direction = 'i';
        currentDirection = direction;
        super.move(delta, direction);
    }


    private boolean attackCheck(){
        if(Gdx.input.isKeyJustPressed(Input.Keys.E) && super.attackClock == 0){
            super.attackClock = 20;
            isAttacking = true;
            return true;

        } else if (super.attackClock != 0) {
            super.attackClock--;
            return true;
        }
        attackHitbox.setPosition(-1000,-1000); //launch that shi to the stratosphere
        isAttacking = false;
        return false;
    }

    // Updated attack method to handle animation locking
    public void attack() {

        if (attackClock == 0) animationTimer = 0;
         // Enter attack state

        switch (currentDirection) {
            case 'u':
                currentAnimation = upAttack;
                attackHitbox.setPosition(getPlayerX(), getPlayerY()+64);

                break;
            case 'd':
                currentAnimation = downAttack;
                attackHitbox.setPosition(getPlayerX(), getPlayerY());
                break;
            case 'l':
                currentAnimation = leftAttack;
                attackHitbox.setPosition(getPlayerX()-32, getPlayerY());

                break;
            case 'r':
                currentAnimation = rightAttack;
                attackHitbox.setPosition(getPlayerX()+32, getPlayerY());
                break;
        }
        update(15);
    }

    // Update render logic to prioritize attack animations
    @Override
    public void render(SpriteBatch spriteBatch, float delta) {
        if(currentDirection == 'i') currentDirection = prevDirection;
        attackCheck();
        int width;
        int height;
        // Default to previous direction if idle
        // Handle attack state and prioritize attack animations

        if (isAttacking){
            attack(); // Trigger attack
            width = 96;
            height = 128;
            if (currentAnimation.isAnimationFinished(delta)) {
                attack();
                isAttacking = false;
            }
        } else {
            // Normal movement logic
            prevDirection = currentDirection != 'i' ? currentDirection : prevDirection;
            width = 64;
            height = 128;
        }
        super.render(spriteBatch, delta, width, height);
    }
    public Rectangle getAttackHitbox(){
        return attackHitbox;
    }
}