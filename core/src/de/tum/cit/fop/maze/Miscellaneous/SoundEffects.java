package de.tum.cit.fop.maze.Miscellaneous;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import de.tum.cit.fop.maze.GameScreen;

public class SoundEffects {
    private final Sound walkingSound;
    private final Sound clickingSound;
    private final Sound hittingSound;
    private final Sound powerUpSound;
    private final Sound HurtSound;
    private final Sound explosionSound;
    private final Sound coinSound;
    private final Sound doorSound;
    private final Sound trapSound;
    private final Sound keySound;
    private GameScreen gameScreen;
    private boolean isWalkingPlaying = false; // Track if walking sound is playing



    public SoundEffects() {
        // Load all sound effects
        walkingSound = Gdx.audio.newSound(Gdx.files.internal("SoundEffects/Walk.mp3"));
        clickingSound = Gdx.audio.newSound(Gdx.files.internal("SoundEffects/click.mp3"));
        hittingSound = Gdx.audio.newSound(Gdx.files.internal("SoundEffects/Wip.mp3"));
        powerUpSound = Gdx.audio.newSound(Gdx.files.internal("SoundEffects/powerUp.mp3"));
        HurtSound = Gdx.audio.newSound(Gdx.files.internal("SoundEffects/Hurt.mp3"));
        explosionSound = Gdx.audio.newSound(Gdx.files.internal("SoundEffects/explosion.mp3"));
        coinSound = Gdx.audio.newSound(Gdx.files.internal("SoundEffects/coin.mp3"));
        doorSound = Gdx.audio.newSound(Gdx.files.internal("SoundEffects/stone_door.mp3"));
        keySound = Gdx.audio.newSound(Gdx.files.internal("SoundEffects/key.mp3"));
        trapSound = Gdx.audio.newSound(Gdx.files.internal("SoundEffects/spike.mp3"));

    }



    /**
     * Play walking sound effect.
     */

    public void Walking() {
        if (!isWalkingPlaying) {
            walkingSound.loop(0.3f); // Use loop for continuous sound
            isWalkingPlaying = true;
        }
    }

    public void stopWalkingSound() {
        walkingSound.stop();
        isWalkingPlaying = false;
    }


    /**
     * Play hitting sound effect.
     */
    public void handleHittingSound() {

            hittingSound.play(); // Play hitting sound

    }

    public void playKeySound() {
        keySound.play(1f);
    }
    public void playTrapSound() {
        trapSound.play(1f);
    }
    public void playStoneDoorSound() {
        doorSound.play(2f);
    }
    public void playCoinSound() {
        coinSound.play(1f);
    }

    /**
     * Play power-up sound effect.
     */

    public void playPowerUp() {
        powerUpSound.play(1.0f);
    }
    public boolean isWalkingPlaying(){
        return isWalkingPlaying;
    }

    public void setisWalkingPlaying(boolean isPlaying){
        this.isWalkingPlaying = isPlaying;
    }

    public void playHurt() {
        HurtSound.play(1f);
    }

    public void playExplosionSound(){
        explosionSound.play(1f);
    }

    /**
     * Play clicking sound effect.
     */

    public void playClicking() {
        clickingSound.play(1.0f);
    }

    public Sound getWalkingSound() {
        return walkingSound;
    }

    /**
     * Dispose of sound effects to free up resources.
     */
    public void dispose() {
        walkingSound.dispose();
        clickingSound.dispose();
        hittingSound.dispose();
        powerUpSound.dispose();
        HurtSound.dispose();
    }
}
