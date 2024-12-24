package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Array;

/**
 * Represents the Player character in the Maze Runner game.
 */
public class Player extends Character {

    /**
     * Constructs a Player object with its initial position, size, and sprite sheet.
     *
     * @param x The initial x-coordinate of the player.
     * @param y The initial y-coordinate of the player.
     * @param width The width of a single animation frame.
     * @param height The height of a single animation frame.
     * @param sheet The sprite sheet containing the animations.
     */
    public Player(int x, int y, int width, int height, String sheet) {
        super(x, y, sheet, width, height, 3, sheet); // Initialize with default 3 lives
        loadAnimations();
    }

    /**
     * Loads the animations for the player character from the sprite sheet.
     */
    private void loadAnimations() {
        Array<TextureRegion> walkFramesd = new Array<>(TextureRegion.class);
        Array<TextureRegion> walkFramesu = new Array<>(TextureRegion.class);
        Array<TextureRegion> walkFramesr = new Array<>(TextureRegion.class);
        Array<TextureRegion> walkFramesl = new Array<>(TextureRegion.class);

        for (int col = 0; col < 4; col++) {
            walkFramesd.add(new TextureRegion(this.charsheet, col * this.Animwidth, 0, this.Animwidth, this.Animheight));
            walkFramesr.add(new TextureRegion(this.charsheet, col * this.Animwidth, this.Animheight, this.Animwidth, this.Animheight));
            walkFramesu.add(new TextureRegion(this.charsheet, col * this.Animwidth, 2 * this.Animheight, this.Animwidth, this.Animheight));
            walkFramesl.add(new TextureRegion(this.charsheet, col * this.Animwidth, 3 * this.Animheight, this.Animwidth, this.Animheight));
        }
        this.downAnimation = new Animation<>(0.1f, walkFramesd);
        this.upAnimation = new Animation<>(0.1f, walkFramesu);
        this.leftAnimation = new Animation<>(0.1f, walkFramesl);
        this.rightAnimation = new Animation<>(0.1f, walkFramesr);
        this.idleAnimation = new Animation<>(0.1f, walkFramesl);
    }

    /**
     * Renders the player character and handles movement based on user input.
     *
     * @param batch The SpriteBatch used for rendering the character.
     */
    public Animation<TextureRegion> render(SpriteBatch batch) {
        Animation<TextureRegion> currentAnimation = idleAnimation;

        // Handle user input for movement and determine the current animation
        if (Gdx.input.isKeyPressed(Input.Keys.DPAD_UP)) {
            currentAnimation = upAnimation;
            playerY += speed;
        } else if (Gdx.input.isKeyPressed(Input.Keys.DPAD_DOWN)) {
            currentAnimation = downAnimation;
            playerY -= speed;
        } else if (Gdx.input.isKeyPressed(Input.Keys.DPAD_RIGHT)) {
            currentAnimation = rightAnimation;
            playerX += speed;
        } else if (Gdx.input.isKeyPressed(Input.Keys.DPAD_LEFT)) {
            currentAnimation = leftAnimation;
            playerX -= speed;
        }

        // Draw the current animation frame
      //  spriteBatch.draw(currentAnimation.getKeyFrame(animationTimer, true),
       //         playerX, playerY, Animwidth, Animheight);
        return currentAnimation;
    }
}
