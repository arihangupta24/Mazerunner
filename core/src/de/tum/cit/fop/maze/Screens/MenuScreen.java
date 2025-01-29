package de.tum.cit.fop.maze.Screens;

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
import de.tum.cit.fop.maze.MazeRunnerGame;
import de.tum.cit.fop.maze.Miscellaneous.SoundEffects;


/**
 * The Menuscreen handles the behaviour of the game's main menu
 *
 * @author Arihan Gupta
 */
public class MenuScreen implements Screen {
    private final Stage stage;
    private final MazeRunnerGame game;
    private final Texture titleSheet;

    private Texture backgroundTexture;
    private Texture treeTexture; // Tree texture
    private Texture characterSheet; // Character sprite sheet
    private Animation<TextureRegion> characterAnimation; // Walking animation
    private float animationTime; // Time tracker for the animation
    private SpriteBatch batch;
    private float scale;

    private float leftTreeAngle = 0f;  // Rotation angle for the left tree
    private float rightTreeAngle = 0f; // Rotation angle for the right tree
    private float backgroundOffsetX = 0f; // Offset for scrolling background

    private float stationaryTime = 0f; // Timer for keeping the trees stationary
    private boolean isMusicMuted = false; // State for music mute/unmute
    private SoundEffects sound;
    private boolean isTransitioningToGame = false; // Transition state
    private float characterX; // Character's x position during transition
    private float transitionSpeed; // Speed of the character's horizontal movement
    private final float transitionDuration = 2.5f; // Total transition time in seconds

    /**
     * The constructor initializes all necessary components that will be needed to properly render the menu
     */
    public MenuScreen(MazeRunnerGame game) {
        this.game = game;

        stage = new Stage(new ScreenViewport(), game.getSpriteBatch());
        Gdx.input.setInputProcessor(stage);

        scale = Gdx.graphics.getHeight() / 1080f;


        backgroundTexture = new Texture(Gdx.files.internal("Screens/menu_background.png")); // Background image
        treeTexture = new Texture(Gdx.files.internal("Screens/Tree1.png")); // Tree image
        characterSheet = new Texture(Gdx.files.internal("MazeElements/player.png")); // Character sprite sheet
        titleSheet = new Texture(Gdx.files.internal("Screens/title.png"));
        sound = new SoundEffects(); // Initialize sound effects

        // Create the walking animation
        createCharacterAnimation();

        // Set up UI elements
        Table table = new Table();
        table.setFillParent(true);
        table.top().padTop(titleSheet.getHeight());
        stage.addActor(table);

        // Title Label
        Label titleLabel = new Label("and the mysterious", game.getSkin(), "bold");
        table.add(titleLabel)
                .padTop(50)
                .expandX()
                .row();

        Label subtitleLabel = new Label("MONKEY TEMPLE", game.getSkin(), "title");
        table.add(subtitleLabel)
                .padBottom(20)
                .expandX()
                .row();

        // "Go to Game" button
        TextButton goToGameButton = new TextButton("Start Game", game.getSkin());
        table.add(goToGameButton)
                .width(300)
                .padBottom(10)  // Padding between buttons
                .row();

        goToGameButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                sound.playClicking(); // Play clicking sound
                startTransitionToGame(); // Start the transition
                game.goToGame();
            }
        });

        // "Level Selector" button
        TextButton levelSelectorButton = new TextButton("Level Selector", game.getSkin());
        table.add(levelSelectorButton)
                .width(300)
                .padBottom(10)  // Padding between buttons
                .row();

        levelSelectorButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                sound.playClicking(); // Play clicking sound
                game.setScreen(new LevelSelector(game)); // Switch to Level Selector Screen
            }
        });

        // "Mute Music" button
        TextButton muteButton = new TextButton(getMusicButtonText(), game.getSkin());
        table.add(muteButton).padBottom(10).row();
        muteButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.toggleMusic(game.getMenuMusic());
                muteButton.setText(getMusicButtonText());
            }
        });

        // "Quit" button
        TextButton quitButton = new TextButton("Quit", game.getSkin());
        table.add(quitButton)
                .width(300)  // Match other button widths
                .row();

        quitButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                Gdx.app.exit(); // Exit the application
            }
        });

        batch = game.getSpriteBatch(); // Use the game's sprite batch
    }

    private String getMusicButtonText() {
        return game.isMusicMuted() ? "Unmute Music" : "Mute Music";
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

    /**
     * Defines the funcitonality of the scrolling backround.
     *
     * @param delta time elapsed. Used for understanding when and where the next image should be rendered
     */
    // Moves Background
    public void BackgroundLooping(float delta) {
        backgroundOffsetX -= 100 * delta; // Adjust speed by changing 100
        if (backgroundOffsetX <= -backgroundTexture.getWidth()) {
            backgroundOffsetX += backgroundTexture.getWidth(); // Reset offset when texture loops
        }
    }


    /**
     * Calls all the button and backround renders
     */
    @Override
    public void render(float delta) {
        if (isTransitioningToGame) {
            renderTransition(delta); // Render the transition scene
        } else {
            renderMenu(delta); // Render the main menu
        }
    }

    /**
     * Renders the transition scene with only the walking player and a stationary background.
     */
    private void renderTransition(float delta) {
        // Clear the screen
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        batch.begin();

        // Draw stationary background
        drawScrollingBackground(batch);

        // Move the character to the right
        characterX += transitionSpeed * delta; // Move based on calculated speed

        // Draw the walking character animation
        TextureRegion currentFrame = characterAnimation.getKeyFrame(animationTime);
        float y = Gdx.graphics.getHeight() / 9.4f; // Same vertical position as before
        batch.draw(currentFrame, characterX, y, currentFrame.getRegionWidth() * 8 * scale, currentFrame.getRegionHeight() * 8 * scale);

        batch.end();

        // Check if the character has reached the edge of the screen
        if (characterX > Gdx.graphics.getWidth()) {
            game.goToGame(); // Switch to the game screen
        }
    }

    /**
     * Triggered when the "Go to Game" button is pressed.
     * Hides the UI and starts the transition scene.
     */
    private void startTransitionToGame() {
        isTransitioningToGame = true; // Start the transition
        characterX = -characterSheet.getWidth() * 8; // Start character off-screen

        // Calculate the speed to ensure the transition lasts the specified duration
        float screenWidth = Gdx.graphics.getWidth();
        transitionSpeed = screenWidth / transitionDuration; // Pixels per second

        stage.clear(); // Remove all UI elements
    }


    /**
     * Renders all the necessary components
     *
     * @param delta
     */
    public void renderMenu(float delta) {
        stationaryTime += delta;

        /** Update rotation angles only after 2 seconds **/
        if (stationaryTime > 1.1f && 5 > stationaryTime) {
            leftTreeAngle += 20 * delta; // Rotate left tree anticlockwise
            rightTreeAngle -= 18 * delta; // Rotate right tree clockwise
        }

        animationTime += delta;

        BackgroundLooping(delta);

        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        batch.begin();
        drawScrollingBackground(batch);

        batch.draw(titleSheet, Gdx.graphics.getWidth() / 2 - titleSheet.getWidth() / 2, Gdx.graphics.getHeight() - titleSheet.getHeight() - 20);


        /** Draws the walking character animation **/
        TextureRegion currentFrame = characterAnimation.getKeyFrame(animationTime); // Get current animation frame
        float x = (Gdx.graphics.getWidth() - currentFrame.getRegionWidth() * 8) / 2; // Center horizontally (scaled 4x)
        float y = Gdx.graphics.getHeight() / 9.4f; // Position in the bottom half
        batch.draw(currentFrame, x, y, currentFrame.getRegionWidth() * 8 * scale, currentFrame.getRegionHeight() * 8 * scale); // Scale 4x

        // Draw stationary or rotating trees
        drawTree(batch, treeTexture, 0, -Gdx.graphics.getHeight(), leftTreeAngle - 1, true); // Left tree
        drawTree(batch, treeTexture, Gdx.graphics.getWidth() * 0.5f, -Gdx.graphics.getHeight(), rightTreeAngle + 1, false); // Right tree (mirrored)


        batch.end();

        // Draw stage (UI elements)
        stage.act(delta);
        stage.draw();
    }

    /**
     * Draws a rotating tree on the screen. For the opening of the game
     *
     * @param batch   The SpriteBatch to render the tree.
     * @param texture The texture of the tree.
     * @param x       The x position to render the tree.
     * @param y       The y position to render the tree.
     * @param angle   The rotation angle of the tree.
     * @param flipX   Whether the texture should be flipped horizontally.
     */
    private void drawTree(SpriteBatch batch, Texture texture, float x, float y, float angle, boolean flipX) {
        float screenWidth = Gdx.graphics.getWidth();
        float screenHeight = Gdx.graphics.getHeight();

        // Calculate the scaling factor based on the screen height
        // Assuming 1080p is the baseline for scaling

        float treeWidth = texture.getWidth();
        float treeHeight = texture.getHeight();

        batch.draw(
                texture,
                x - (treeWidth * scale) / 2,  // Center the tree horizontally
                y - (treeHeight * scale) / 2, // Center the tree vertically
                (treeWidth * scale) / 2,      // Origin x for rotation
                (treeHeight * scale) / 2,     // Origin y for rotation
                treeWidth * scale * 8,            // Scaled width
                treeHeight * scale * 8,           // Scaled height
                1.0f,                         // Scale x (already applied to width/height)
                1.0f,                         // Scale y (already applied to width/height)
                angle,                        // Rotation angle
                0,                            // Source x
                0,                            // Source y
                texture.getWidth(),           // Source width
                texture.getHeight(),          // Source height
                flipX,                        // Flip x (mirror horizontally)
                false                         // Flip y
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
    public void show() {
        game.playMenuMusic(); // Play menu music
    }

    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }

    @Override
    public void hide() {
        game.stopAllMusic(); // Stop music when leaving the screen
    }
}