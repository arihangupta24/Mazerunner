package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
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
    private char prevDirection;
    //Constructor

    public Player() {
        super(500, 100, "John.png", 32, 19, 3, 4);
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
            upaFrames.add(new TextureRegion(charsheet, col * attackWidth+1, 5*animHeight-1, attackWidth+1, animHeight-1));
            rightaFrames.add(new TextureRegion(charsheet, col * attackWidth +7, 6*animHeight, attackWidth, animHeight));
            leftaFrames.add(new TextureRegion(charsheet, col * attackWidth-3, 7*animHeight, attackWidth, animHeight));
        }

        this.downAttack = new Animation<>(0.2f, downaFrames);
        this.rightAttack = new Animation<>(0.2f, rightaFrames);
        this.upAttack = new Animation<>(0.2f, upaFrames);
        this.leftAttack = new Animation<>(0.2f, leftaFrames);
    }




    @Override
    public char move(float delta) {
        char direction;

        // Check for movement keys and set appropriate animation
        if (Gdx.input.isKeyPressed(Input.Keys.UP)) direction = 'u';
        else if (Gdx.input.isKeyPressed(Input.Keys.DOWN)) direction = 'd';
        else if (Gdx.input.isKeyPressed(Input.Keys.LEFT)) direction = 'l';
        else if (Gdx.input.isKeyPressed(Input.Keys.RIGHT)) direction = 'r';
        else direction = 'i';
        super.move(delta, direction);
        return direction;
    }


    private Boolean attackCheck(){
        if(Gdx.input.isKeyJustPressed(Input.Keys.E) && super.attackClock == 20){
            super.attackClock = 0;
            return true;

        } else if (super.attackClock != 20) {
            super.attackClock++;
            return true;
        }
        return false;
    }

    // Updated attack method to handle animation locking
    public void attack(char direction) {
        isAttacking = true; // Enter attack state

        switch (direction) {
            case 'u':
                currentAnimation = upAttack;
                break;
            case 'd':
                currentAnimation = downAttack;
                break;
            case 'l':
                currentAnimation = leftAttack;
                break;
            case 'r':
                currentAnimation = rightAttack;
                break;
        }
    }

    // Update render logic to prioritize attack animations
    @Override
    public void render(SpriteBatch spriteBatch, float delta) {
        int width;
        int height;
        char direction = move(delta);

        // Default to previous direction if idle
        if (direction == 'i') direction = prevDirection;

        // Handle attack state and prioritize attack animations
        if (isAttacking) {
            attack(direction); // Play attack animation
            width = 96;
            height = 128;
            if (currentAnimation.isAnimationFinished(animationTimer)) {
                isAttacking = false; // Exit attack state when animation ends
            }
        } else if (attackCheck()) {
            attack(direction); // Trigger attack
            width = 96;
            height = 128;
        } else {
            // Normal movement logic
            prevDirection = direction != 'i' ? direction : prevDirection;
            width = 64;
            height = 128;
        }

        super.render(spriteBatch, delta, width, height);
    }

}