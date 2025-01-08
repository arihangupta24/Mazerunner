package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class SplashScreen implements Screen {
    private final MazeRunnerGame game;
    private SpriteBatch batch;
    private Texture splashTexture;
    private float timer = 0f;

    // Duration for fade-in, display, and fade-out
    private static final float FADE_IN_DURATION = 1.5f;   // 1.5 seconds
    private static final float DISPLAY_DURATION = 1f;    // 1 second (fully visible)
    private static final float FADE_OUT_DURATION = 1.5f; // 1.5 seconds
    private static final float TOTAL_DURATION = FADE_IN_DURATION + DISPLAY_DURATION + FADE_OUT_DURATION;

    public SplashScreen(MazeRunnerGame game) {
        this.game = game;
    }

    @Override
    public void show() {
        batch = new SpriteBatch();
        splashTexture = new Texture(Gdx.files.internal("Skibidi Sigma.jpg")); // Ensure the path is correct
    }

    @Override
    public void render(float delta) {
        timer += delta;

        // Clear the screen
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        batch.begin();

        // Calculate alpha based on timer
        float alpha = calculateAlpha(timer);

        // Set the transparency of the SpriteBatch
        batch.setColor(1, 1, 1, alpha);

        // Scale the image down and center it
        float imageWidth = splashTexture.getWidth();
        float imageHeight = splashTexture.getHeight();
        float screenWidth = Gdx.graphics.getWidth();
        float screenHeight = Gdx.graphics.getHeight();
        float scale = 0.8f;
        float scaledWidth = imageWidth * scale;
        float scaledHeight = imageHeight * scale;
        float x = (screenWidth - scaledWidth) / 2;
        float y = (screenHeight - scaledHeight) / 2;

        // Draw the scaled and centered image with alpha blending
        batch.draw(splashTexture, x, y, scaledWidth, scaledHeight);

        batch.end();

        // Transition to the menu screen after the total duration
        if (timer >= TOTAL_DURATION) {
            game.goToMenu();
        }
    }

    //Calculate the alpha value based on the timer for fade-in and fade-out effects.

    private float calculateAlpha(float time) {
        if (time <= FADE_IN_DURATION) {
            // Fade-in phase
            return time / FADE_IN_DURATION; // Gradually increase alpha
        } else if (time <= FADE_IN_DURATION + DISPLAY_DURATION) {
            // Fully visible phase
            return 1f; // Fully visible
        } else if (time <= TOTAL_DURATION) {
            // Fade-out phase
            return 1f - (time - FADE_IN_DURATION - DISPLAY_DURATION) / FADE_OUT_DURATION; // Gradually decrease alpha
        }
        return 0f; // Fully transparent after fade-out
    }

    @Override
    public void resize(int width, int height) {}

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
