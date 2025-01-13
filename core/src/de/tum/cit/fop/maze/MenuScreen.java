package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

public class MenuScreen implements Screen {
    private final Stage stage;
    private final MazeRunnerGame game;

    private Texture backgroundTexture;
    private Texture treeTexture; // Tree texture
    private Texture characterSheet; // Character sprite sheet
    private Animation<TextureRegion> characterAnimation; // Walking animation
    private float animationTime; // Time tracker for the animation
    private SpriteBatch batch;

    private float leftTreeAngle = 0f;  // Rotation angle for the left tree
    private float rightTreeAngle = 0f; // Rotation angle for the right tree
    private float backgroundOffsetX = 0f; // Offset for scrolling background

    /**
     * Constructor for MenuScreen. Sets up the camera, viewport, stage, and UI elements.
     *
     * @param game The main game class, used to access global resources and methods.
     */
    public MenuScreen(MazeRunnerGame game) {
        this.game = game;

        stage = new Stage(new ScreenViewport(), game.getSpriteBatch());
        Gdx.input.setInputProcessor(stage);

        // Load textures
        backgroundTexture = new Texture(Gdx.files.internal("menu_background.png")); // Background image
        treeTexture = new Texture(Gdx.files.internal("Tree1.png")); // Tree image
        characterSheet = new Texture(Gdx.files.internal("John.png")); // Character sprite sheet

        // Create the walking animation
        createCharacterAnimation();

        // Set up UI elements
        Table table = new Table();
        table.setFillParent(true);
        stage.addActor(table);

        table.add(new Label("Maze of the Jungle Temple", game.getSkin(), "title")).padBottom(90).row();

        TextButton goToGameButton = new TextButton("Go To Game", game.getSkin());
        table.add(goToGameButton).width(300).row();

        goToGameButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.goToGame();
            }
        });

        // "Level Selector" button
        TextButton levelSelectorButton = new TextButton("Level Selector", game.getSkin());
        table.add(levelSelectorButton).width(300).padBottom(20).row();

        // Add a listener to the "Level Selector" button
        levelSelectorButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.setScreen(new LevelSelector(game)); // Switch to Level Selector Screen
            }
        });

        // "Level Selector" button
//        TextButton settingsButton = new TextButton("Settings", game.getSkin());
//        table.add(settingsButton).width(300).padBottom(20).row();


        batch = game.getSpriteBatch(); // Use the game's sprite batch
    }

    /**
     * Draws the scrolling background by rendering it twice side by side.
     */
    private void drawScrollingBackground(SpriteBatch batch) {
        float screenWidth = Gdx.graphics.getWidth();
        float screenHeight = Gdx.graphics.getHeight();
        float textureWidth = backgroundTexture.getWidth();

        // Draw the background twice (side by side) to create the looping effect
        batch.draw(backgroundTexture, backgroundOffsetX, 0, textureWidth, screenHeight);
        batch.draw(backgroundTexture, backgroundOffsetX + textureWidth, 0, textureWidth, screenHeight);
    }


    /**
     * Creates the character walking animation using the bottom row of the sprite sheet.
     */
    private void createCharacterAnimation() {
        Array<TextureRegion> walkFrames = new Array<>();

        // Extract frames from the bottom row of the sprite sheet
        for (int i = 0; i < 4; i++) { // Assuming 4 frames on the bottom row
            walkFrames.add(new TextureRegion(characterSheet, i * 19, 32, 19, 32)); // Each frame is 19x32
        }

        // Create the animation with 0.15s per frame
        characterAnimation = new Animation<>(0.15f, walkFrames, Animation.PlayMode.LOOP);
        animationTime = 0f; // Initialize the animation time
    }

    //Moves Background
    public void BackgroundLooping(float delta) {
        backgroundOffsetX -= 100 * delta; // Adjust speed by changing 100
        if (backgroundOffsetX <= -backgroundTexture.getWidth()) {
            backgroundOffsetX += backgroundTexture.getWidth(); // Reset offset when texture loops
        }
    }

    @Override
    public void render(float delta) {
        // Update rotation angles
        leftTreeAngle += 20 * delta; // Rotate left tree anticlockwise
        rightTreeAngle -= 20 * delta; // Rotate right tree clockwise

        // Update animation time
        animationTime += delta;

        // Update background offset for scrolling
        BackgroundLooping(delta);

        // Clear the screen
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // Draw background
        batch.begin();
        drawScrollingBackground(batch);



        // Draw the walking character animation
        TextureRegion currentFrame = characterAnimation.getKeyFrame(animationTime); // Get current animation frame
        float x = (Gdx.graphics.getWidth() - currentFrame.getRegionWidth() * 8) / 2; // Center horizontally (scaled 4x)
        float y = Gdx.graphics.getHeight() / 9.4f; // Position in the bottom half
        batch.draw(currentFrame, x, y, currentFrame.getRegionWidth() * 8, currentFrame.getRegionHeight() * 8); // Scale 4x

        // Draw rotating trees
        drawTree(batch, treeTexture, 0, -Gdx.graphics.getHeight(), 340 + leftTreeAngle, true); // Left tree
        drawTree(batch, treeTexture, Gdx.graphics.getWidth(), -Gdx.graphics.getHeight(), 50 + rightTreeAngle, false); // Right tree (mirrored)
        batch.end();

        // Draw stage (UI elements)
        stage.act(delta);
        stage.draw();
    }


    /**
     * Draws a rotating tree on the screen.
     *
     * @param batch   The SpriteBatch to render the tree.
     * @param texture The texture of the tree.
     * @param x       The x position to render the tree.
     * @param y       The y position to render the tree.
     * @param angle   The rotation angle of the tree.
     * @param flipX   Whether the texture should be flipped horizontally.
     */
    private void drawTree(SpriteBatch batch, Texture texture, float x, float y, float angle, boolean flipX) {
        float treeWidth = texture.getWidth();
        float treeHeight = texture.getHeight();

        batch.draw(
                texture,
                x-treeWidth / 2,  // Center the tree horizontally
                y - treeHeight / 2, // Center the tree vertically
                treeWidth / 2,      // Origin x for rotation
                treeHeight / 2,     // Origin y for rotation
                treeWidth * 6,      // Texture width
                treeHeight * 6,     // Texture height
                1.3f,                 // Scale x
                1.3f,                 // Scale y
                angle,              // Rotation angle
                0,                  // Source x
                0,                  // Source y
                texture.getWidth(), // Source width
                texture.getHeight(),// Source height
                flipX,              // Flip x (mirror horizontally)
                false               // Flip y
        );
    }



    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void dispose() {
        stage.dispose();
        backgroundTexture.dispose();
        treeTexture.dispose();
        characterSheet.dispose();
    }

    @Override
    public void show() {}

    @Override
    public void pause() {}

    @Override
    public void resume() {}

    @Override
    public void hide() {}
}