package de.tum.cit.fop.maze.Behaviour;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;
import de.tum.cit.fop.maze.Miscellaneous.SoundEffects;


/**
 * The Player class represents the main character controlled by the user in the game.
 * It handles movement, sprinting, attacking, animations, and sound effects.
 * This class extends the {@link Character} class, inheriting its core functionalities.
 *
 * @author
 */

public class Player extends Character {

    /**
     * Animations for attack actions in all directions.
     */
    private Animation<TextureRegion> upAttack;
    private Animation<TextureRegion> downAttack;
    private Animation<TextureRegion> rightAttack;
    private Animation<TextureRegion> leftAttack;

    /**
     * Rectangle defining the player's attack hitbox.
     */
    private Rectangle attackHitbox;

    /**
     * Sprint-related fields.
     */
    private int sprintClock;
    private int sprintdelay;
    private boolean sprintPower;

    /**
     * Positional offsets to render the attack animations.
     */
    private float offsetX;
    private float offsetY;

    /**
     * Player's lives.
     */
    private int lives;
    private int initialLives;
    boolean canMove = true;

    boolean isMoving = false;

    /**
     * Sound effects for movement and actions.
     */
    private SoundEffects sound;

    /**
     * Flags to control player behavior.
     */
    private boolean idle = false;

    /**
     * Constructor to initialize the player.
     * Sets up the position, texture, hitbox, animations, and default stats.
     */
    public Player() {
        super(1000, 120, "MazeElements/player.png", 32, 19, 6, 4);
        attackHitbox = new Rectangle(0, 0, 64, 64);
        lives = 6;
        sprintClock = 120;
        this.lives = initialLives;
        this.initialLives = 6;
        sound = new SoundEffects();
        sprintdelay = 0;
        prevDirection = 'd';
    }

    /**
     * Updates the player's total lives by the specified amount.
     * @param amount The amount to add to the player's total lives.
     */
    public void totalLives(int amount) {
        this.lives += amount;
    }

    /**
     * @return The current number of lives the player has.
     */
    public int getLives() {
        return this.lives;
    }

    /**
     * Resets the player's position, lives, and state.
     */
    public void reset() {
        this.hitbox.setPosition(position.x, position.y);
        this.lives = 6;
        this.currentDirection = 'i';
    }

    /**
     * Loads attack animations for all four directions.
     */
    public void loadAttackAnimations() {
        int attackWidth = animWidth + 12;
        int attackHeight = animHeight + 3;
        Array<TextureRegion> upaFrames = new Array<>();
        Array<TextureRegion> downaFrames = new Array<>();
        Array<TextureRegion> leftaFrames = new Array<>();
        Array<TextureRegion> rightaFrames = new Array<>();

        for (int col = 0; col < animFrames; col++) {
            downaFrames.add(new TextureRegion(charsheet, col * attackWidth, 4 * animHeight, attackWidth, animHeight));
            upaFrames.add(new TextureRegion(charsheet, col * attackWidth, 5 * animHeight, attackWidth, animHeight));
            rightaFrames.add(new TextureRegion(charsheet, col * attackWidth + 7, 6 * animHeight, attackWidth, animHeight));
            leftaFrames.add(new TextureRegion(charsheet, col * attackWidth - 3, 7 * animHeight, attackWidth, animHeight));
        }

        this.downAttack = new Animation<>(0.15f, downaFrames);
        this.rightAttack = new Animation<>(0.15f, rightaFrames);
        this.upAttack = new Animation<>(0.15f, upaFrames);
        this.leftAttack = new Animation<>(0.15f, leftaFrames);
    }

    /**
     * Handles player movement and direction.
     * @param delta The time delta for smooth movement.
     */
    @Override
    public void move(float delta) {
        if (isDead()) canMove = false;
        char direction = 'i'; // Default to idle
        isMoving = false; // Track if the player is moving

        if (canMove) {
            if (Gdx.input.isKeyPressed(Input.Keys.UP) || Gdx.input.isKeyPressed(Input.Keys.W)) {
                direction = 'u';
                isMoving = true;
            } else if (Gdx.input.isKeyPressed(Input.Keys.DOWN) || Gdx.input.isKeyPressed(Input.Keys.S)) {
                direction = 'd';
                isMoving = true;
            } else if (Gdx.input.isKeyPressed(Input.Keys.LEFT) || Gdx.input.isKeyPressed(Input.Keys.A)) {
                direction = 'l';
                isMoving = true;
            } else if (Gdx.input.isKeyPressed(Input.Keys.RIGHT) || Gdx.input.isKeyPressed(Input.Keys.D)) {
                direction = 'r';
                isMoving = true;
            }
        }
        walkSound();

        currentDirection = direction;
        super.move(delta, direction);
        if (sprint()) super.move(delta, direction);
    }

    /**
     * Handles sprinting mechanics.
     * @return True if the player is sprinting, otherwise false.
     */
    public boolean sprint() {
        if (Gdx.input.isKeyPressed(Input.Keys.SHIFT_LEFT) || Gdx.input.isKeyPressed(Input.Keys.SHIFT_RIGHT)) {
            sprintdelay = 0;
            if ((sprintClock > 0 && currentDirection != 'i')) {
                sprintClock--;
                return true;
            }
        } else if (sprintClock > 200) {
            sprintClock--;
        }
        sprintdelay++;
        if (sprintdelay > 50) sprintClock++;
        return false;
    }

    /**
     * Plays walking sound effects while the player is moving.
     */
    public void walkSound() {
        if (isMoving) {
            if (!sound.isWalkingPlaying()) {
                sound.Walking();
            }
        } else {
            if (sound.isWalkingPlaying()) {
                sound.stopWalkingSound();
            }
        }
    }

    /**
     * Disables player movement.
     */
    public void stopMovement() {
        this.canMove = false;
    }

    /**
     * Enables player movement.
     */
    public void startMovement() {
        this.canMove = true;
    }

    /**
     * Checks if the player is attempting to attack.
     * @return True if the attack is triggered, otherwise false.
     */
    private boolean attackCheck() {
        if ((Gdx.input.isKeyJustPressed(Input.Keys.SPACE) || Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) && super.attackClock == 0) {
            super.attackClock = 20;
            sound.handleHittingSound();
            isAttacking = true;
            return true;
        } else if (super.attackClock != 0) {
            super.attackClock--;
            return true;
        }
        attackHitbox.setPosition(-1000, -1000);
        isAttacking = false;
        return false;
    }

    /**
     * Handles the attack logic and hitbox positioning based on the direction.
     */
    public void attack() {
        if (attackClock == 0) animationTimer = 0;

        switch (currentDirection) {
            case 'u':
                currentAnimation = upAttack;
                attackHitbox.setPosition(getX(), getY() + 50);
                offsetX = -15f;
                offsetY = 5f;
                break;
            case 'd':
                currentAnimation = downAttack;
                attackHitbox.setPosition(getX(), getY() - 10);
                offsetX = -30f;
                break;
            case 'l':
                currentAnimation = leftAttack;
                attackHitbox.setPosition(getX() - 40, getY() + 16);
                offsetX = -30f;
                break;
            case 'r':
                currentAnimation = rightAttack;
                attackHitbox.setPosition(getX() + 32, getY() + 16);
                break;
        }
        animationTimer += Gdx.graphics.getDeltaTime();
    }

    /**
     * Renders the player, handling both idle and attack animations.
     * @param spriteBatch The {@link SpriteBatch} used for rendering.
     * @param delta       The time delta for smooth rendering.
     */
    @Override
    public void render(SpriteBatch spriteBatch, float delta) {
        if (currentDirection == 'i') currentDirection = prevDirection;
        if(delta > 0) attackCheck();

        int width;
        int height;

        if (isAttacking) {
            attack();
            width = 96;
            height = 128;
            if (currentAnimation.isAnimationFinished(delta)) {
                attack();
                isAttacking = false;
            }
        } else {
            prevDirection = currentDirection != 'i' ? currentDirection : prevDirection;
            width = 64;
            height = 128;
            offsetX = 0f;
            offsetY = 0f;
        }
        super.render(spriteBatch, delta, width, height, offsetX, offsetY);
    }

    /**
     * @return The player's attack hitbox as a {@link Rectangle}.
     */
    public Rectangle getAttackHitbox() {
        return attackHitbox;
    }

    /**
     * Sets whether the player is currently moving.
     * @param canMove True if the player can move, otherwise false.
     */
    public void isMoving(boolean canMove) {
        this.isMoving = canMove;
    }

    /**
     * @return True if the player is currently invincible, otherwise false.
     */
    public boolean isInvincible() {
        return iFrames > 0;
    }

    /**
     * @return The current sprint clock value.
     */
    public int getSprintClock() {
        return sprintClock;
    }

    /**
     * Sets the sprint clock to a specific value.
     * @param sprintClock The new value for the sprint clock.
     */
    public void setSprintClock(int sprintClock) {
        this.sprintClock = sprintClock;
    }

    /**
     * Enables or disables player movement.
     * @param move True to enable movement, false to disable it.
     */
    public void setCanMove(boolean move) {
        this.canMove = move;
    }

    /**
     * @return True if the player can move, otherwise false.
     */
    public boolean getCanMove() {
        return canMove;
    }

    public float getWidth() {
        return 64f; // Or sprite.getWidth() if using a Sprite
    }

    public float getHeight() {
        return 64f; // Or sprite.getHeight() if using a Sprite
    }

}
