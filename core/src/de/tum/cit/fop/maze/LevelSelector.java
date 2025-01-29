package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

/**
 * The {@code LevelSelector} class represents the level selection screen in the game.
 * It displays an animated background and buttons to select different levels.
 *
 * <p>When the screen is loaded, an animation reveals a background image, and then
 * buttons for selecting levels appear. Clicking a button transitions the player
 * to the chosen level.</p>
 *
 * @author Arihan Gupta
 * @version 1.0
 */

public class LevelSelector implements Screen {

    private final MazeRunnerGame game;
    private Stage stage;
    private SoundEffects sound;
    private SpriteBatch batch;
    private Texture backgroundTexture;
    private Texture levelSelectorImage; // The image to swipe up
    private float imageY;               // The current y position of the image
    private boolean animationFinished;  // Flag to check if animation is done
    private float backgroundOffsetX = 0f; // Offset for scrolling background
    private Table buttonTable;          // Table for buttons

    private float imageWidth;           // Resized width of the image
    private float imageHeight;          // Resized height of the image

    /**
     * Constructs the level selector screen.
     *
     * @param game The instance of {@code MazeRunnerGame} managing the game state.
     */
    public LevelSelector(MazeRunnerGame game) {
        this.game = game;
        this.batch = game.getSpriteBatch();
        sound = new SoundEffects();

        // Load the level selector image
        levelSelectorImage = new Texture(Gdx.files.internal("bg.png"));
        backgroundTexture = new Texture(Gdx.files.internal("menu_background.png")); // Background image

        // Set the desired width and height for the image
        imageWidth = Gdx.graphics.getWidth() * 0.48f;  // 70% of the screen width
        imageHeight = imageWidth * (levelSelectorImage.getHeight() / (float) levelSelectorImage.getWidth()); // Maintain aspect ratio

        // Start the image off-screen (below the screen)
        imageY = -imageHeight;
        animationFinished = false;

        stage = new Stage(new ScreenViewport(), game.getSpriteBatch());
        Gdx.input.setInputProcessor(stage);

        // Create the button table (initially hidden)
        createButtonTable();
    }

    /**
     * Creates the table containing buttons for selecting levels.
     */
    // LevelSelector.java
    // LevelSelector.java
    private void createButtonTable() {
        buttonTable = new Table();
        buttonTable.setFillParent(true); // Table takes up the entire stage
        buttonTable.setVisible(false);  // Initially hidden

        // Create level buttons
        for (int i = 1; i <= 5; i++) { // Example: 5 levels
            final int level = i; // Capture the level number for the listener
            TextButton levelButton = new TextButton("Level " + i, game.getSkin());
            levelButton.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    String levelFile = "maps/Level-" + level + ".properties"; // Construct the file path
                    sound.playClicking();
                    game.goToLevel(levelFile);
                    dispose();// Trigger the level transition and reset logic
                }
            });
            buttonTable.add(levelButton).pad(10).width(250).height(50); // Add the button with padding
            buttonTable.row(); // Move to the next row for the next button
        }

        // Add the table to the stage
        stage.addActor(buttonTable);
    }

    /**
     * Updates the background animation to create a scrolling effect.
     *
     * @param delta The time elapsed since the last frame.
     */

    private void drawScrollingBackground(SpriteBatch batch) {
        float screenWidth = Gdx.graphics.getWidth();
        float screenHeight = Gdx.graphics.getHeight();
        float textureWidth = backgroundTexture.getWidth();

        // Draw the background twice (side by side) to create the looping effect
        batch.draw(backgroundTexture, backgroundOffsetX, 0, textureWidth, screenHeight);
        batch.draw(backgroundTexture, backgroundOffsetX + textureWidth, 0, textureWidth, screenHeight);
    }

    // Moves Background
    public void BackgroundLooping(float delta) {
        backgroundOffsetX -= 100 * delta; // Adjust speed by changing 100
        if (backgroundOffsetX <= -backgroundTexture.getWidth()) {
            backgroundOffsetX += backgroundTexture.getWidth(); // Reset offset when texture loops
        }
    }

    @Override
    public void render(float delta) {
        // Clear the screen
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        BackgroundLooping(delta);

        // Update the animation
        if (!animationFinished) {
            imageY += 600 * delta; // Adjust speed by changing 600
            if (imageY >= (Gdx.graphics.getHeight() - imageHeight) / 2) {
                imageY = (Gdx.graphics.getHeight() - imageHeight) / 2; // Center the image vertically
                animationFinished = true;

                // Show the button table once the animation is finished
                buttonTable.setVisible(true);
            }
        }

        // Draw the image
        batch.begin();
        drawScrollingBackground(batch);

        // Draw the resized image
        batch.draw(
                levelSelectorImage,
                (Gdx.graphics.getWidth() - imageWidth) / 2, // Center horizontally
                imageY,                                    // Vertical position
                imageWidth,                                // Resized width
                imageHeight                                // Resized height
        );

        batch.end();

        // Draw the stage (for buttons)
        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void dispose() {
        sound.stopWalkingSound();
        stage.dispose();
        levelSelectorImage.dispose();
    }

    @Override
    public void show() {}

    @Override
    public void pause() {}

    @Override
    public void resume() {}

    @Override
    public void hide() {
        sound.stopWalkingSound();
    }
}
