package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Matrix3;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;

public class Player extends Character {

    private Animation<TextureRegion> upAttack;
    private boolean idle = false;
    private Animation<TextureRegion> downAttack;
    private Animation<TextureRegion> rightAttack;
    private Animation<TextureRegion> leftAttack;
    private Rectangle attackHitbox;
    private int sprintClock;
    private float offsetX;
    private float offsetY;
    private int sprintdelay;
    private int lives;
    private int initialLives;
    boolean canMove = true;
    private SoundEffects sound;
    boolean isMoving = false;
    boolean sprintPower = false;

    public Player() {
        super(1000, 120, "player.png", 32, 19, 6, 4);
        attackHitbox = new Rectangle(0, 0, 64, 64);
        lives = 6;
        sprintClock = 120;
        this.lives = initialLives;
        sound = new SoundEffects();
        sprintdelay = 0;
    }

    public void totalLives(int amount) {
        this.lives += amount;
    }

    public int getLives() {
        return this.lives;
    }
    public void reset(){
        this.hitbox.setPosition(position.x, position.y);
        this.lives = 6;
        this.currentDirection = 'i';
    }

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



    @Override
    public void move(float delta) {
        if(isDead()) canMove = false;
        char direction = 'i'; // Default to idle
        isMoving = false; // Track if the player is moving

        if(canMove) {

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

    public boolean sprint() {
        if (Gdx.input.isKeyPressed(Input.Keys.SHIFT_LEFT) || Gdx.input.isKeyPressed(Input.Keys.SHIFT_RIGHT)) {
            if(sprintPower) return true;
            sprintdelay = 0;
            if(sprintClock > 0 && currentDirection != 'i'){
                sprintClock--;
                return true;
            }
        }
        sprintdelay++;
        if(sprintdelay > 50) sprintClock++;
        if (sprintClock > 200) sprintClock = 200;
        return false;
    }

    public void walkSound(){
        if (isMoving) {
            if (!sound.isWalkingPlaying()) { // Start the sound if it's not already playing
                sound.Walking();
            }
        } else {
            if (sound.isWalkingPlaying()) { // Stop the sound if the player stops moving
                sound.stopWalkingSound();
            }
        }
    }
    public void stopMovement() {
        this.canMove = false;
    }

    public void startMovement() {
        this.canMove = true;
    }

    private boolean attackCheck() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.E) && super.attackClock == 0) {
            super.attackClock = 20;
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

    public void attack() {

        if (attackClock == 0) animationTimer = 0;
        // Enter attack state

        switch (currentDirection) {
            case 'u':
                currentAnimation = upAttack;
                attackHitbox.setPosition(getX(), getY()+50);
                offsetX = -15f;
                offsetY = 5f;

                break;
            case 'd':
                currentAnimation = downAttack;
                attackHitbox.setPosition(getX(), getY()-10);
                offsetX = -30f;
                break;
            case 'l':
                currentAnimation = leftAttack;
                attackHitbox.setPosition(getX()-40, getY()+16);
                offsetX = -30f;
                break;
            case 'r':
                currentAnimation = rightAttack;
                attackHitbox.setPosition(getX()+32, getY()+16);
                break;
        }
        animationTimer += Gdx.graphics.getDeltaTime();
    }

    @Override
    public void render(SpriteBatch spriteBatch, float delta) {
        if (currentDirection == 'i') currentDirection = prevDirection;
        attackCheck();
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



    public Rectangle getAttackHitbox() {
        return attackHitbox;
    }

    public void isMoving(boolean canMove) {
        this.isMoving = canMove;
    }

    public boolean isInvincible(){
        return iFrames > 0;
    }

    public int getSprintClock() {
        return sprintClock;
    }
    public void setCanMove(boolean move){
        this.canMove = move;
    }
    public boolean getCanMove(){
        return canMove;
    }
    public void setSprintPower(boolean sprintPower) {
        this.sprintPower = sprintPower;
    }
}
