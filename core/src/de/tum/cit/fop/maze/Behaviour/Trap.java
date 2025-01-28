package de.tum.cit.fop.maze.Behaviour;

import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import de.tum.cit.fop.maze.MazeRunnerGame;


/**
 * Trap is a subclass of AnimatedMazeObj specialised for traps.
 * Compared to other Animated objects, the trap needs to wait a certain delay after the player has stepped on it before activating.
 */
public class Trap extends AnimatedMazeObj {
    private Rectangle attackRectangle;
    private boolean isTriggered;
    private float triggerClock; // Timer for triggering behavior
    private static final float HITBOX_DELAY = 0.3f; // Delay before hitbox activates
    private static final float RESET_TIME = 1.1f;  // Total time before trap resets

    public Trap(int x, int y, TextureRegion region, Animation<TextureRegion> trapAnimation) {
        super(x, y, region, trapAnimation);
        mazeTexture = trapAnimation.getKeyFrame(0, false); // Set initial idle frame
        this.attackRectangle = new Rectangle(x, y, 0, 0);
        isTriggered = false;
        triggerClock = 0;
    }

    /**
     * starts the countdown before the trap starts damaging the player
     * Is called when the player first steps on the trap
     */
    public void activate(MazeRunnerGame game) {
        if (!isTriggered) {
            game.getSoundEffects().playTrapSound();
            isTriggered = true;
            triggerClock = 0; // Reset the clock

        }
    }

    /**
     * Increases triggerclock until it reaches HITBOX_DELAY. Then activates the traps hitbox and animation.
     * After triggerclock reaches RESET_TIME, the status of the trap is reset to, ready to be activated again.
     *
     * @param delta The time elapsed since the last frame. Used for counting down
     */
    @Override
    public void trigger(float delta) {
        if (isTriggered) {
            triggerClock += delta;


            if (triggerClock >= HITBOX_DELAY && triggerClock < RESET_TIME) {
                // Show active animation during the hitbox phase

                mazeTexture = OptionalAnimation.getKeyFrame(triggerClock - HITBOX_DELAY, true);
                attackRectangle.setSize(64, 64); // Activate hitbox
            } else if (triggerClock >= RESET_TIME) {
                // Reset the trap after the active phase
                isTriggered = false;
                triggerClock = 0;
                mazeTexture = OptionalAnimation.getKeyFrame(0, false); // Reset to idle
                attackRectangle.setSize(0, 0); // Deactivate hitbox
            }
        }
    }

    /**
     * Renders the trap's animation and updates its state.
     *
     * @param batch The SpriteBatch used for rendering.
     */
    @Override
    public void render(SpriteBatch batch) {
        super.render(batch);
    }

    public boolean isTriggered() {
        return isTriggered;
    }

    public Rectangle getAttackRectangle() {
        return attackRectangle;
    }
}
