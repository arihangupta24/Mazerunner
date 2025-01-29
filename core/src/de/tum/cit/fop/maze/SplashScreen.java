package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

/**
 * The {@code SplashScreen} class represents the game's introductory splash screen.
 * It displays an image with a fade-in and fade-out effect before transitioning
 * to the main menu.
 *
 * <p>The screen fades in, remains fully visible for a short duration, and then
 * fades out before automatically switching to the menu. Pressing the space bar
 * allows the player to skip the splash screen.</p>
 *
 * @author Arihan Gupta
 * @version 1.0
 */

public class SplashScreen implements Screen {
    private final MazeRunnerGame game;
    private SpriteBatch batch;
    private Texture splashTexture;
    private Viewport viewport;
    private float timer = 0f;

    /** Duration for fade-in, display, and fade-out effects. */
    private static final float FADE_IN_DURATION = 1.5f;   // 1.5 seconds
    private static final float DISPLAY_DURATION = 1f;    // 1 second (fully visible)
    private static final float FADE_OUT_DURATION = 1.5f; // 1.5 seconds
    private static final float TOTAL_DURATION = FADE_IN_DURATION + DISPLAY_DURATION + FADE_OUT_DURATION;

    /**
     * Constructs a new {@code SplashScreen} instance.
     *
     * @param game The {@code MazeRunnerGame} instance managing the game state.
     */

    public SplashScreen(MazeRunnerGame game) {
        this.game = game;
    }

    @Override
    public void show() {
        batch = new SpriteBatch();
        splashTexture = new Texture(Gdx.files.internal("monkey.jpg")); // Ensure the path is correct
        viewport = new FitViewport(800, 600); // Set a virtual width and height
        viewport.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true);

        game.getBackgroundMusic().stop(); // Stop background music if it's playing
        game.getMenuMusic().setLooping(true);
        game.getMenuMusic().setVolume(0.1f); // Adjust the volume as needed
        game.getMenuMusic().play();
    }

    @Override
    public void render(float delta) {
        timer += delta;

        // Clear the screen
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // Apply viewport
        viewport.apply();
        batch.setProjectionMatrix(viewport.getCamera().combined);

        batch.begin();

        // Calculate alpha based on timer
        float alpha = calculateAlpha(timer);

        // Set the transparency of the SpriteBatch
        batch.setColor(1, 1, 1, alpha);

        // Scale the image down and center it
        float imageWidth = splashTexture.getWidth();
        float imageHeight = splashTexture.getHeight();
        float screenWidth = viewport.getWorldWidth();
        float screenHeight = viewport.getWorldHeight();
        float scale = 0.6f;
        float scaledWidth = imageWidth * scale;
        float scaledHeight = imageHeight * scale;
        float x = (screenWidth - scaledWidth) / 2;
        float y = (screenHeight - scaledHeight) / 2;

        // Draw the scaled and centered image with alpha blending
        batch.draw(splashTexture, x, y, scaledWidth, scaledHeight);

        batch.end();

        // Transition to the menu screen after the total duration
        if (timer >= TOTAL_DURATION || Gdx.input.isKeyPressed(Input.Keys.SPACE)) {
            game.goToMenu();
        }
    }

    /**
     * Calculates the transparency value for fade-in and fade-out effects.
     *
     * @param time The elapsed time since the screen was shown.
     * @return The alpha value (0.0 to 1.0) for rendering transparency.
     */

    private float calculateAlpha(float time) {
        if (time <= FADE_IN_DURATION) {
            return time / FADE_IN_DURATION; // Gradually increase alpha
        } else if (time <= FADE_IN_DURATION + DISPLAY_DURATION) {
            return 1f; // Fully visible
        } else if (time <= TOTAL_DURATION) {
            return 1f - (time - FADE_IN_DURATION - DISPLAY_DURATION) / FADE_OUT_DURATION; // Gradually decrease alpha
        }
        return 0f; // Fully transparent after fade-out
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true); // Update viewport on resize
    }

    @Override
    public void pause() {}

    @Override
    public void resume() {}

    @Override
    public void hide() {
        dispose();
    }

    @Override
    public void dispose() {
        batch.dispose();
        splashTexture.dispose();
    }
}
