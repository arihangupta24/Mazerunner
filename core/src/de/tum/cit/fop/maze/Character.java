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
 * Generic class used for representing all characters, whether it is the player or the enemies, in the Maze Runner game.
 *
 * <p>
 *     This class handles position, movement, animations, health, and other core attributes of characters in the game.
 * </p>
 *
 * @author Ansar Ahmad, Luca Aquilani
 * @since Version 1.0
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
     * Constructor to initialize the character's position, animations, and behavior.
     *
     * @param startX     The starting x-coordinate.
     * @param startY     The starting y-coordinate.
     * @param sheetfile  The path to the texture sheet file.
     * @param animHeight The height of each frame of animation.
     * @param animWidth  The width of each frame of animation.
     * @param lives      The number of lives the character starts with.
     * @param animFrames The number of frames in each animation.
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
     * @param deltaTime The time elapsed since the last frame, in seconds.
     */
    public void update(float deltaTime) {
        // Update animation timer
        animationTimer += deltaTime;
    }

    /**
     * Properly loads and defines all types of walking animation for the selected character
     * Definition of animations as seen in the project's sample code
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
     * Moves the character based on the given direction.
     *
     * @param delta     The time elapsed since the last frame, in seconds.
     * @param direction The direction to move ('u', 'd', 'l', 'r').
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

    /**
     * Finalizes the character's movement if it is successful.
     *
     * @param success True if the movement was successful; false otherwise.
     */
    public void moveSuccess(boolean success) {
        if (success) {
            position.add(nextPosition);
        }
        // Always update the hitbox position based on the current position
        hitbox.setPosition(position.x + 10, position.y + 30);
        nextPosition.setZero();
    }


    /**
     * Grants the character temporary invincibility.
     */
    public void grantInvincibility(){
        if(iFrames == 0){
            iFrames = 60;
            sound.playHurt();
        }
    }

    /**
     * Moves the character. This method should be implemented by subclasses.
     *
     * @param delta The time elapsed since the last frame, in seconds.
     */
    public void move(float delta) {
    }


    public void render(SpriteBatch spriteBatch, float delta){}

    /**
     * Renders the character on the screen.
     *
     * @param spriteBatch The SpriteBatch used to render the character.
     * @param delta       The time elapsed since the last frame, in seconds.
     * @param width       The width of the character's sprite.
     * @param height      The height of the character's sprite.
     * @param offsetX     The x-offset for rendering.
     * @param offsetY     The y-offset for rendering.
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
     * Modifies the character's health by the specified delta.
     *
     * @param delta The change in health (positive or negative).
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
     * @return True if the character has no lives left, otherwise false.
     */
    public boolean isDead() {
        return lives <= 0;
    }

    /**
     *  The following are Getters and setters that are used in some classes
     */
    public float getX() {
        return position.x;
    }

    public float getY() {
        return position.y;
    }

    /**
     * Gets the number of lives the character currently has.
     *
     * @return The current number of lives.
     */
    public int getLives() {
        return lives;
    }

    /**
     * Gets the speed of the character.
     *
     * @return The current speed value.
     */
    public int getSpeed() {
        return speed;
    }

    /**
     * Sets the number of lives for the character.
     *
     * @param lives The new number of lives to set.
     */
    public void setLives(int lives) {
        this.lives = lives;
    }

    /**
     * Gets the current position of the character.
     *
     * @return A Vector2 object representing the character's position.
     */
    public Vector2 getPosition() {
        return position;
    }

    /**
     * Gets the next position of the character before confirming movement.
     *
     * @return A Vector2 object representing the character's next position.
     */
    public Vector2 getNextPosition() {
        return nextPosition;
    }

    /**
     * Gets the hitbox of the character for collision detection.
     *
     * @return A Rectangle object representing the character's hitbox.
     */
    public Rectangle getHitbox() {
        return hitbox;
    }

    /**
     * Gets the remaining invincibility frames (iFrames) for the character.
     *
     * @return The current count of iFrames.
     */
    public int getiFrames() {
        return iFrames;
    }

    /**
     * Gets the current animation of the character, updating the animation state.
     *
     * @param delta The time elapsed since the last frame.
     * @return The current Animation<TextureRegion> object.
     */
    public Animation<TextureRegion> getCurrentAnimation(float delta) {
        Animation<TextureRegion> tempAnimation = currentAnimation;
        update(delta);
        return currentAnimation;
    }

    /**
     * Sets the speed of the character.
     *
     * @param speed The new speed value to set.
     */
    public void setSpeed(int speed) {
        this.speed = speed;
    }

    /**
     * Sets the position of the character.
     *
     * @param x The x-coordinate to set.
     * @param y The y-coordinate to set.
     */
    public void setPosition(float x, float y) {
        this.position.set(x, y); // Ensure hitbox aligns with the new position
    }

    /**
     * Sets the invincibility frames (iFrames) for the character.
     *
     * @param iFrames The new value for iFrames.
     */
    public void setIFrames(int iFrames) {
        this.iFrames = iFrames;
    }

    /**
     * Gets the current movement direction of the character.
     *
     * @return A character representing the current direction ('u', 'd', 'l', 'r', or 'i').
     */
    public char getCurrentDirection() {
        return currentDirection;
    }
}