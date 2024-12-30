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
        int attackWidth = animWidth+7;
        Array<TextureRegion> upaFrames = new Array<>();
        Array<TextureRegion> downaFrames = new Array<>();
        Array<TextureRegion> leftaFrames = new Array<>();
        Array<TextureRegion> rightaFrames = new Array<>();

        for (int col = 0; col < animFrames; col++) {
            downaFrames.add(new TextureRegion(charsheet, col * attackWidth, 4*animHeight, animWidth, animHeight));
            upaFrames.add(new TextureRegion(charsheet, col * attackWidth, 5*animHeight, animWidth, animHeight));
            rightaFrames.add(new TextureRegion(charsheet, col * attackWidth, 6*animHeight, animWidth, animHeight));
            leftaFrames.add(new TextureRegion(charsheet, col * attackWidth, 7*animHeight, animWidth, animHeight));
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
        if(Gdx.input.isKeyJustPressed(Input.Keys.E) && super.attackClock == 30){
            super.attackClock = 0;
            return true;

        } else if (super.attackClock != 30) {
            super.attackClock++;
            return true;
        }
        return false;
    }

    public void attack(float delta, char direction) {
        if(direction == 'u'){
            currentAnimation = upAttack;
            prevDirection = direction;
        }
        else if(direction == 'd'){
            currentAnimation = downAttack;
            prevDirection = direction;
        }
        else if(direction == 'l'){
            currentAnimation = leftAttack;
            prevDirection = direction;
        }
        else if(direction == 'r'){
            currentAnimation = rightAttack;
            prevDirection = direction;
        }
    }

    @Override
    public void render(SpriteBatch spriteBatch, float delta) {
        char direction = move(delta);
        if(direction == 'i') direction = prevDirection;
        if(attackCheck()) attack(delta, direction);
        super.render(spriteBatch, delta);
    }
}