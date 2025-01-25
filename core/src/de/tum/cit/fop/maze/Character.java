package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

/**
 * Generic class used for representing all characters, whether it is the player or the enemies, into the Maze Runner game.
 * @author Ansar Ahmad, Luca Aquilani
 * @since Version 1.0
 * All 1.x versions cover the development of the character class and its subclasses
 */
public class Character {

    /**
     * Player position and initial behaviour
     */
    protected Vector2 position; //x and y position handled using the libGDX Vector2 variable
    protected int speed; // The movement speed of the character
    protected int lives; // Number of lives the character has
    protected boolean isAttacking = false;
    protected Rectangle hitbox;
    protected int iFrames;
    protected char prevDirection;
    protected Vector2 nextPosition;
    protected char currentDirection;

    /**
     * Animation features
     */
    protected int animHeight;
    protected int animWidth;
    protected int animFrames;
    protected Animation<TextureRegion> moveDownAnimation;
    protected Animation<TextureRegion> moveUpAnimation;
    protected Animation<TextureRegion> moveLeftAnimation;
    protected Animation<TextureRegion> moveRightAnimation;
    protected Animation[] idleAnimations;
    protected Animation<TextureRegion> currentAnimation;
    protected Animation<TextureRegion> nextAnimation;
    protected int attackClock;
    protected Texture charsheet;
    protected SoundEffects sound;

    protected float animationTimer;   // Timer for animation state updates

    /**
     * Constructor to initialize the character's position, animations and behaviour.
     *
     * @param startX The starting x-coordinate.
     * @param lives the amount of lives for the character
     * @param startY The starting y-coordinate.
     * @param sheetfile The image Texture where our animation will be contained --> charsheet contains the texture of said file
     * @param animHeight The height of each frame of animation
     * @param animWidth The width of each frame of animation
     * @param animFrames The amount of frames each animation has
     */
    public Character(int startX, int startY, String sheetfile, int animHeight, int animWidth, int lives, int animFrames) {

        //Character behaviour variables
        this.position = new Vector2(startX, startY);
        this.nextPosition = new Vector2();
        this.hitbox = new Rectangle(startX+50, startY+30, 32, 32);
        this.speed = 3*64;// Default walking speed
        this.lives = lives;
        currentDirection = 'i';

        sound = new SoundEffects();

        //Character animation relevant stuff
        this.charsheet = new Texture(Gdx.files.internal(sheetfile));
        this.animHeight = animHeight;
        this.animWidth = animWidth;
        this.animFrames = animFrames;
        this.idleAnimations = new Animation[4];
        this.animationTimer = 0f;
        this.attackClock = 0;
        this.iFrames = 0;

    }

    /**
     * Updates the character's animation timer.
     *
     */


    public void update(float deltaTime) {
        // Update animation timer
        animationTimer += deltaTime;
    }

    /**
     * Properly loads and defines all types of walking animation for the selected character
     * Definition of animations as seen in the project's sample code
     *
     *
     */

    protected void loadWalkAnimations() {

        Array<TextureRegion> upFrames = new Array<>();
        Array<TextureRegion> downFrames = new Array<>();
        Array<TextureRegion> leftFrames = new Array<>();
        Array<TextureRegion> rightFrames = new Array<>();
        Array<TextureRegion> idleFrames = new Array<>();

        for (int col = 0; col < animFrames; col++) {
            downFrames.add(new TextureRegion(charsheet, col * animWidth, 0, animWidth, animHeight));
            rightFrames.add(new TextureRegion(charsheet, col * animWidth, animHeight, animWidth, animHeight));
            upFrames.add(new TextureRegion(charsheet, col * animWidth, 2*animHeight, animWidth, animHeight));
            leftFrames.add(new TextureRegion(charsheet, col * animWidth, 3*animHeight, animWidth, animHeight));
            idleFrames.add(new TextureRegion(charsheet, 0, col*animHeight, animWidth, animHeight));
        }
        if(animFrames < 4) idleFrames.add(new TextureRegion(charsheet, 0, 3*animHeight, animWidth, animHeight));
        this.moveDownAnimation = new Animation<>(0.1f, downFrames);
        this.moveRightAnimation = new Animation<>(0.1f, rightFrames);
        this.moveUpAnimation = new Animation<>(0.1f, upFrames);
        this.moveLeftAnimation = new Animation<>(0.1f, leftFrames);
        this.idleAnimations[0] = new Animation<>(0.1f, idleFrames.get(0));
        this.idleAnimations[1] = new Animation<>(0.1f, idleFrames.get(1));
        this.idleAnimations[2] = new Animation<>(0.1f, idleFrames.get(2));
        this.idleAnimations[3] = new Animation<>(0.1f, idleFrames.get(3));

        currentAnimation = idleAnimations[0];

    }

    /**
     *
     * @param delta
     * @param direction selects which direction the player needs to go
     */
    public void move(float delta, char direction) {
        if(isDead()){
            hitbox.setPosition(-100,-100);
            currentDirection = 'i';
            return;
        }
        float deltaX = 0;
        float deltaY = 0;

        // Check for movement keys and set appropriate animation
            if (direction == 'u') {
                deltaY += speed * delta;
                currentAnimation = moveUpAnimation; // upward animation
                prevDirection = direction;
            } else if (direction == 'd') {
                deltaY -= speed * delta;
                currentAnimation = moveDownAnimation; // downward animation
                prevDirection = direction;
            } else if (direction == 'l') {
                deltaX -= speed * delta;
                currentAnimation = moveLeftAnimation; // leftward animation
                prevDirection = direction;
            } else if (direction == 'r') {
                deltaX += speed * delta;
                currentAnimation = moveRightAnimation; // rightward animation
                prevDirection = direction;
            }
            else{
                if(prevDirection == 'd') {
                    currentAnimation= idleAnimations[0];

                }
                else if(prevDirection == 'r') {
                    currentAnimation = idleAnimations[1];
                }
                else if(prevDirection == 'u') {
                    currentAnimation = idleAnimations[2];
                }
                else if(prevDirection == 'l') {
                    currentAnimation = idleAnimations[3];
                }

        }
        // Update the character's position
        nextPosition.add(deltaX, deltaY);

         hitbox.setPosition(position.x+nextPosition.x+10, position.y+nextPosition.y+30);

    }

    public void moveSuccess(boolean success) {
        if (success) {
            position.add(nextPosition);
        }
        // Always update the hitbox position based on the current position
        hitbox.setPosition(position.x + 10, position.y + 30);
        nextPosition.setZero();
    }


    public void grantInvincibility(){
        if(iFrames == 0){
            iFrames = 60;
            sound.playHurt();
        }
    }

    /**
     * Important definition for subclasses of character
     * Each subclass  has a move(float: delta) method that defines how the direction of moevement is determined
     * @param delta same as before
     */

    public void move(float delta) {
    }


    public void render(SpriteBatch spriteBatch, float delta){}
    /**
     *
     * @param spriteBatch the window in which our character will be drawn
     */
    public void render(SpriteBatch spriteBatch, float delta, int width, int height, float offsetX, float offsetY) {
        if(iFrames > 0) iFrames--;
        if(!isDead() && iFrames % 3 == 0) {
            if (currentDirection != 'i') {
                prevDirection = currentDirection;
            }
            update(delta);
            TextureRegion currentFrame = currentAnimation.getKeyFrame(animationTimer, true);
            spriteBatch.draw(currentFrame, position.x + offsetX, position.y + offsetY, width, height);
        }
    }
    /**
     * Moves the character by the specified amount.
     *
     * @param deltaX The change in x-coordinate.
     * @param deltaY The change in y-coordinate.
     */

    /**
     * Decreases the character's lives by the defined delta.
     */
    public void healthChange(int delta) {
        if (delta < 0 && iFrames == 0){
            grantInvincibility();
            sound.playHurt();
        } else if (delta < 0 && iFrames > 0) {
            return;
        }
        this.lives = this.lives + delta;
        if (lives > 3) lives = 3;
    }



    /**
     * Checks if the character is out of lives.
     *
     * @return True if the character has no lives left, false otherwise.
     */
    public boolean isDead() {
        return lives <= 0;
    }

    /**
     *  The following are Getters and setters that may or may not be of use
      */

    public float getX() {
        return position.x;
    }

    public float getY() {
        return position.y;
    }

    public int getLives() {
        return lives;
    }

    public int getSpeed(){
        return speed;
    }

    public void setLives(int lives) {
        this.lives = lives;
    }
    public Vector2 getPosition() {
        return position;
    }
    public Vector2 getNextPosition(){
        return nextPosition;
    }
    public Rectangle getHitbox() {
        return hitbox;
    }
    public int getiFrames(){
        return iFrames;
    }
    public Animation<TextureRegion> getCurrentAnimation(float delta) {
        Animation<TextureRegion> tempAnimation = currentAnimation;
        update(delta);
        return currentAnimation;
    }
    public void setSpeed(int speed) {
        this.speed = speed;
    }
    public void setPosition(float x, float y){
        this.position.set(x,y);// Ensure hitbox aligns with the new position
    }

    public void setIFrames(int iFrames) {
        this.iFrames = iFrames;
    }

    public char getCurrentDirection() {
        return currentDirection;
    }
}

