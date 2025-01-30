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
 * Main Menu Screen for Maze Runner Game
 * <p>
 * This screen acts as the central hub of the game, allowing players to:
 * - Start a new game
 * - Access the level selector
 * - Toggle background music on/off
 * - Exit the game
 * <p>
 * The screen features a background animation, interactive buttons,
 * and a character animation for added visual appeal.
 * <p>
 * Author: Arihan Gupta
 */

public class MenuScreen implements Screen {
    private final Stage stage;
    private final MazeRunnerGame game;
    private final Texture titleSheet;

    private Texture backgroundTexture;
    private Texture treeTexture;
    private Texture characterSheet;
    private Animation<TextureRegion> characterAnimation;
    private float animationTime;
    private SpriteBatch batch;
    private float scale;

    private float leftTreeAngle = 0f;
    private float rightTreeAngle = 0f;
    private float backgroundOffsetX = 0f;

    private float stationaryTime = 0f;
    private boolean isMusicMuted = false;
    private float stationaryTime = 0f; 
    private SoundEffects sound;
    private boolean isTransitioningToGame = false;
    private float characterX;
    private float transitionSpeed;
    private final float transitionDuration = 2.5f;

    /**
     * The constructor initializes all necessary components that will be needed to properly render the menu
     */
    public MenuScreen(MazeRunnerGame game) {
        this.game = game;

        stage = new Stage(new ScreenViewport(), game.getSpriteBatch());
        Gdx.input.setInputProcessor(stage);

        scale = Gdx.graphics.getHeight() / 1080f;


        backgroundTexture = new Texture(Gdx.files.internal("Screens/menu_background.png")); 
        treeTexture = new Texture(Gdx.files.internal("Screens/Tree1.png")); 
        characterSheet = new Texture(Gdx.files.internal("MazeElements/player.png")); 
        titleSheet = new Texture(Gdx.files.internal("Screens/title.png"));
        sound = new SoundEffects(); 


        createCharacterAnimation();
        setupUI();

        batch = game.getSpriteBatch();
    }

    /**
     * Sets up the user interface, including buttons for navigating the game.
     */

    private void setupUI() {

        Table table = new Table();
        table.setFillParent(true);
        table.top().padTop(titleSheet.getHeight());
        stage.addActor(table);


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


        TextButton goToGameButton = new TextButton("Start Game", game.getSkin());
        table.add(goToGameButton)
                .width(300)
                .padBottom(10)
                .row();

        goToGameButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                sound.playClicking();
                game.goToGame();
            }
        });


        TextButton levelSelectorButton = new TextButton("Level Selector", game.getSkin());
        table.add(levelSelectorButton)
                .width(300)
                .padBottom(10)
                .row();

        levelSelectorButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                sound.playClicking();
                game.setScreen(new LevelSelector(game));
                game.playMenuMusic();
            }
        });


        TextButton muteButton = new TextButton(getMusicButtonText(), game.getSkin());
        table.add(muteButton)
                .width(300)
                .padBottom(10)
                .row();

        muteButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.toggleMusic(game.getMenuMusic());
                muteButton.setText(getMusicButtonText());
            }
        });


        TextButton quitButton = new TextButton("Quit", game.getSkin());
        table.add(quitButton)
                .width(300)
                .row();

        quitButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                Gdx.app.exit();
            }
        });
    }

    /**
     * Returns the appropriate label for the mute/unmute music button.
     */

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


        batch.draw(backgroundTexture, backgroundOffsetX, 0, textureWidth, screenHeight);
        batch.draw(backgroundTexture, backgroundOffsetX + textureWidth, 0, textureWidth, screenHeight);
    }

    /**
     * Creates the character walking animation using the bottom row of the sprite sheet.
     */
    private void createCharacterAnimation() {
        Array<TextureRegion> walkFrames = new Array<>();


        for (int i = 0; i < 4; i++) {
            walkFrames.add(new TextureRegion(characterSheet, i * 19, 32, 19, 32));
        }


        characterAnimation = new Animation<>(0.15f, walkFrames, Animation.PlayMode.LOOP);
        animationTime = 0f;
    }

    /**
     * Defines the funcitonality of the scrolling backround.
     *
     * @param delta time elapsed. Used for understanding when and where the next image should be rendered
     */

    public void BackgroundLooping(float delta) {
        backgroundOffsetX -= 100 * delta;
        if (backgroundOffsetX <= -backgroundTexture.getWidth()) {
            backgroundOffsetX += backgroundTexture.getWidth();
        }
    }


    /**
     * Calls all the button and backround renders
     */
    @Override
    public void render(float delta) {

        stationaryTime += delta;


        /** Update rotation angles only after 2 seconds **/
        if (stationaryTime > 1.1f && 5 > stationaryTime) {
            leftTreeAngle += 20 * delta;
            rightTreeAngle -= 18 * delta;
        }


        animationTime += delta;


        BackgroundLooping(delta);


        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);


        batch.begin();
        drawScrollingBackground(batch);


        TextureRegion currentFrame = characterAnimation.getKeyFrame(animationTime);
        float x = (Gdx.graphics.getWidth() - currentFrame.getRegionWidth() * 8) / 2;
        float y = Gdx.graphics.getHeight() / 9.4f;
        batch.draw(currentFrame, x, y, currentFrame.getRegionWidth() * 8 * scale, currentFrame.getRegionHeight() * 8 * scale);
        batch.draw(titleSheet, Gdx.graphics.getWidth() / 2 - titleSheet.getWidth() / 2, Gdx.graphics.getHeight() - titleSheet.getHeight() - 20);


        /** Draws the walking character animation **/
        TextureRegion currentFrame = characterAnimation.getKeyFrame(animationTime); // Get current animation frame
        float x = (Gdx.graphics.getWidth() - currentFrame.getRegionWidth() * 8) / 2; // Center horizontally (scaled 4x)
        float y = Gdx.graphics.getHeight() / 9.4f; // Position in the bottom half
        batch.draw(currentFrame, x, y, currentFrame.getRegionWidth() * 8 * scale, currentFrame.getRegionHeight() * 8 * scale); // Scale 4x


        drawTree(batch, treeTexture, 0, -Gdx.graphics.getHeight(), leftTreeAngle - 1, true);
        drawTree(batch, treeTexture, Gdx.graphics.getWidth() * 0.5f, -Gdx.graphics.getHeight(), rightTreeAngle + 1, false);
        batch.end();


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


        float treeWidth = texture.getWidth();
        float treeHeight = texture.getHeight();

        batch.draw(
                texture,
                x - (treeWidth * scale) / 2,
                y - (treeHeight * scale) / 2,
                (treeWidth * scale) / 2,
                (treeHeight * scale) / 2,
                treeWidth * scale * 8,
                treeHeight * scale * 8,
                1.0f,
                1.0f,
                angle,
                0,
                0,
                texture.getWidth(),
                texture.getHeight(),
                flipX,
                false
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
        game.playMenuMusic();
    }

    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }

    @Override
    public void hide() {
        game.stopAllMusic();
    }
}