package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Game;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

/**
 * Represents the player character in the Maze Runner game.
 */
public abstract class Character {

    protected int playerX; // The character's x-coordinate in the maze
    protected int playerY; // The character's y-coordinate in the maze
    protected int speed; // The movement speed of the character


    protected int Animheight;
    protected int Animwidth;
    protected Animation<TextureRegion> downAnimation;
    protected Animation<TextureRegion> upAnimation;
    protected Animation<TextureRegion> leftAnimation;
    protected Animation<TextureRegion> rightAnimation;
    protected Animation<TextureRegion> idleAnimation;

    protected float animationTimer; // Timer for animation state updates
    protected boolean isRunning; // Indicates if the character is running
    protected Texture charsheet;

    protected int lives; // Number of lives the character has

    /**
     * Constructor to initialize the character's animations and position.
     *
     * @param startX The starting x-coordinate.
     * @param startY The starting y-coordinate.
     * @param sheetfile The image Texture where our animation will be contained
     */
    public Character(int startX, int startY, String sheetfile, int animheight, int animwidth, int lives, String charsheet) {

        //Character behaviour variables
        this.playerX = startX * 64;
        this.playerY = startY * 64;
        this.speed = 4;// Default walking speed
        this.lives = lives;

        //Character animation relevant stuff
        this.charsheet = new Texture(Gdx.files.internal(sheetfile));
        this.Animheight = animheight;
        this.Animwidth = animwidth;
        this.animationTimer = 0f;
        this.isRunning = false;

    }

    /**
     * Updates the character's animation timer.
     *
     * @param deltaTime The time elapsed since the last frame.
     */
    public void update(float deltaTime) {
        // Update animation timer
        animationTimer += deltaTime;
    }

    /**
     * Renders the character at its current position.
     *
     *
     */


    /**
     * Moves the character by the specified amount.
     *
     * @param deltaX The change in x-coordinate.
     * @param deltaY The change in y-coordinate.
     * @param isRunning Whether the character is running.
     */
    public void move(int deltaX, int deltaY, boolean isRunning) {
        this.isRunning = isRunning;
        int multiplier = isRunning ? 2 : 1;
        this.playerX += deltaX * speed * multiplier;
        this.playerY += deltaY * speed * multiplier;
    }

    /**
     * Stops the character's movement.
     */
    public void stop() {
        this.isRunning = false;
    }

    /**
     * Decreases the character's lives by 1.
     */
    public void loseLife() {
        if (lives > 0) {
            lives--;
        }
    }

    /**
     * Checks if the character is out of lives.
     *
     * @return True if the character has no lives left, false otherwise.
     */
    public boolean isDead() {
        return lives <= 0;
    }

    // Getters and setters

    public int getPlayerX() {
        return playerX;
    }

    public int getPlayerY() {
        return playerY;
    }

    public int getLives() {
        return lives;
    }

    public void setLives(int lives) {
        this.lives = lives;
    }
}

