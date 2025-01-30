package de.tum.cit.fop.maze.Screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import de.tum.cit.fop.maze.MazeRunnerGame;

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

    /**
     * Duration for fade-in, display, and fade-out effects.
     */
    private static final float FADE_IN_DURATION = 1.5f;
    private static final float DISPLAY_DURATION = 1f;
    private static final float FADE_OUT_DURATION = 1.5f;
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
        splashTexture = new Texture(Gdx.files.internal("Screens/splashscreen.png"));
        viewport = new FitViewport(800, 600);
        viewport.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true);

        game.getBackgroundMusic().stop();
        game.getMenuMusic().setLooping(true);
        game.getMenuMusic().setVolume(0.1f);
        game.getMenuMusic().play();
    }

    @Override
    public void render(float delta) {
        timer += delta;


        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);


        viewport.apply();
        batch.setProjectionMatrix(viewport.getCamera().combined);

        batch.begin();


        float alpha = calculateAlpha(timer);


        batch.setColor(1, 1, 1, alpha);


        float imageWidth = splashTexture.getWidth();
        float imageHeight = splashTexture.getHeight();
        float screenWidth = viewport.getWorldWidth();
        float screenHeight = viewport.getWorldHeight();
        float scale = 0.6f;
        float scaledWidth = imageWidth * scale;
        float scaledHeight = imageHeight * scale;
        float x = (screenWidth - scaledWidth) / 2;
        float y = (screenHeight - scaledHeight) / 2;


        batch.draw(splashTexture, x, y, scaledWidth, scaledHeight);

        batch.end();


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
            return time / FADE_IN_DURATION;
        } else if (time <= FADE_IN_DURATION + DISPLAY_DURATION) {
            return 1f;
        } else if (time <= TOTAL_DURATION) {
            return 1f - (time - FADE_IN_DURATION - DISPLAY_DURATION) / FADE_OUT_DURATION;
        }
        return 0f;
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }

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
