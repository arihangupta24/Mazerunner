
package de.tum.cit.fop.maze;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

import com.badlogic.gdx.utils.Array;


/**
 * Subclass of MazeObjects specialized for animated static objects.
 * It adds new variables to deal with the animation, and a method to call for the animation
 */
public class AnimatedMazeObj extends MazeObjects{

   float triggerClock;

   /** The constructor assures every Object has both a still region and an animation that can be triggered. **/
    public AnimatedMazeObj(int x, int y, TextureRegion region, Animation<TextureRegion> animation) {
        super(x,y,region);
        OptionalAnimation = animation;
        triggerClock = 0;
    }

    /**
     * Calling this method will trigger the animation of the object.
     * @param delta time elapsed. Is used to update the triggerclock, used for rendering the correct animation.
     */
    public void trigger(float delta) {
        triggerClock += delta;
        mazeTexture = OptionalAnimation.getKeyFrame(triggerClock, false);
    }
    public Animation getAnimation(){
        return OptionalAnimation;
    }
}

