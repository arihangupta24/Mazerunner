package de.tum.cit.fop.maze;

import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;

public class Trap extends AnimatedMazeObj {
    private Rectangle attackRectangle;
    private boolean isTriggered;
    private float triggerClock; // Timer for triggering behavior
    private static final float HITBOX_DELAY = 0.3f; // Delay before hitbox activates
    private static final float RESET_TIME = 1.1f;  // Total time before trap resets

    public Trap(int x, int y, TextureRegion region, Animation<TextureRegion>[] trapAnimation) {
        super(x, y, region, trapAnimation);
        mazeTexture = trapAnimation[0].getKeyFrame(0, false); // Set initial idle frame
        this.attackRectangle = new Rectangle(x, y, 0, 0);

        isTriggered = false;
        triggerClock = 0;
    }

    /**
     * Activates the trap when the player steps on it.
     */
    public void activate() {
        if (!isTriggered) {
            isTriggered = true;
            triggerClock = 0; // Reset the clock
            System.out.println("Trap activated!");
        }
    }

    /**
     * Updates the trap's behavior every frame while it is triggered.
     *
     * @param delta The time elapsed since the last frame.
     */
    public void trigger(float delta) {
        if (isTriggered) {
            triggerClock += delta;


            if (triggerClock >= HITBOX_DELAY && triggerClock < RESET_TIME) {
                // Show active animation during the hitbox phase
                mazeTexture = OptionalAnimations[0].getKeyFrame(triggerClock - HITBOX_DELAY, true);
                attackRectangle.setSize(64, 64); // Activate hitbox
                System.out.println("Hitbox active!");
            } else if (triggerClock >= RESET_TIME) {
                // Reset the trap after the active phase
                isTriggered = false;
                triggerClock = 0;
                mazeTexture = OptionalAnimations[0].getKeyFrame(0, false); // Reset to idle
                attackRectangle.setSize(0, 0); // Deactivate hitbox
                System.out.println("Trap reset!");
            }
        }
    }

    /**
     * Renders the trap's animation and updates its state.
     *
     * @param batch The SpriteBatch used for rendering.
     * @param delta The time elapsed since the last frame.
     */
    public void render(SpriteBatch batch, float delta) {
        super.render(batch); // Draw the current mazeTexture
    }

    public boolean isTriggered() {
        return isTriggered;
    }

    public Rectangle getAttackRectangle() {
        return attackRectangle;
    }
}
