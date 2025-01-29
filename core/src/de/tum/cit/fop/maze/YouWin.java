package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;

/**
 * The YouWin screen is displayed when the player successfully completes a level.
 * It shows a congratulatory message, an animated character, and buttons to
 * proceed to the next level or return to the main menu.
 *
 * @author Arihan Gupta
 */

import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

public class YouWin implements Screen {
    private final MazeRunnerGame game;
    private final Texture winImage;
    private final Stage stage;
    private final Skin skin;
    private SoundEffects sound;

    // Animation-related fields
    private Animation<TextureRegion> walkAnimation;
    private float animationTime;
    private Texture characterTexture;

    private final float scaledWidth;
    private final float scaledHeight;

    /**
     * Constructs the YouWin screen.
     *
     * @param game The game instance.
     */

    public YouWin(MazeRunnerGame game) {
        this.game = game;
        this.winImage = determineWinImage(); // "You Win" image
        this.stage = new Stage(new ScreenViewport(), game.getSpriteBatch());
        this.skin = game.getSkin(); // Use the skin provided by the game

        sound = new SoundEffects();

        Gdx.input.setInputProcessor(stage);

        this.scaledWidth = Gdx.graphics.getWidth() * 0.45f; // 50% of the screen width
        this.scaledHeight = scaledWidth * (winImage.getHeight() / (float) winImage.getWidth()); // Maintain aspect ratio

        setupCharacterAnimation();
        setupUI();
    }

    /**
     * Determines the appropriate "You Win" image based on game conditions.
     *
     * @return The texture for the winning image.
     */

    private Texture determineWinImage() {
        boolean completedOnTime = game.getGameScreen().isCompletedOnTime();
        boolean killedAllEnemies = game.getGameScreen().areAllEnemiesDefeated();

        if (completedOnTime && killedAllEnemies) {
            return new Texture(Gdx.files.internal("YouWin/YOUWIN2.png"));
        } else if (completedOnTime || killedAllEnemies) {
            return new Texture(Gdx.files.internal("YouWin/YOUWIN1.png"));
        } else {
            return new Texture(Gdx.files.internal("YouWin/YOUWIN0.png"));
        }
    }


    /**
     * Sets up the character walking animation.
     */
    private void setupCharacterAnimation() {
        characterTexture = new Texture(Gdx.files.internal("John.png"));
        Array<TextureRegion> walkFrames = new Array<>();

        // Assuming the sprite sheet has 4 frames of animation
        for (int i = 0; i < 4; i++) {
            walkFrames.add(new TextureRegion(characterTexture, i * 19, 32, 19, 32));
        }

        walkAnimation = new Animation<>(0.1f, walkFrames, Animation.PlayMode.LOOP);
        animationTime = 0f;
    }

    /**
     * Sets up the UI with "Next Level" and "Main Menu" buttons.
     */
    private void setupUI() {
        Table rootTable = new Table();
        rootTable.setFillParent(true);

        // Add the score label to the top half of the screen
        Label scoreLabel = new Label("Score: " + game.getScore(), skin, "title");
        rootTable.add(scoreLabel)
                .expandX()       // Center horizontally
                .padTop(120)     // Add padding from the top of the screen
                .top();          // Align to the top
        rootTable.row();          // Move to the next row for the buttons

        // Create a row for the buttons
        Table buttonTable = new Table();
        buttonTable.bottom().padBottom(50); // Align buttons to the bottom with padding

        // "Next Level" button
        TextButton nextLevelButton = new TextButton("Next Level", skin);
        nextLevelButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                String currentFilename = game.getFilename();
                if (currentFilename != null && currentFilename.matches(".*Level-(\\d+)\\.properties")) {
                    int currentLevel = Integer.parseInt(currentFilename.replaceAll(".*Level-(\\d+)\\.properties", "$1"));
                    int nextLevel = currentLevel + 1;
                    String nextFilename = "maps/Level-" + nextLevel + ".properties";
                    sound.playClicking();

                    resetGameState();
                    game.setFilename(nextFilename);
                    game.goToLevel(nextFilename);
                } else {
                    resetGameState();
                    game.setFilename("maps/Level-1.properties");
                    game.goToGame();
                }
            }
        });

        // "Main Menu" button
        TextButton mainMenuButton = new TextButton("Main Menu", skin);
        mainMenuButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                sound.playClicking();
                game.goToMenu();
            }
        });

        // Add buttons side by side
        buttonTable.add(nextLevelButton).width(200).padRight(20);
        buttonTable.add(mainMenuButton).width(200);

        // Add buttonTable to the rootTable
        rootTable.add(buttonTable).expand().bottom().padBottom(50);

        // Add rootTable to the stage
        stage.addActor(rootTable);
    }


    /**
     * Resets the game state to its initial values.
     */
    private void resetGameState() {
        // Reset player state
        game.getPlayer().setLives(6);
        game.getPlayer().setPosition(0, 0);
        game.getPlayer().setIFrames(0);
        game.getPlayer().startMovement();

        // Clear and reload game elements
        game.loadAllMazeElements();
    }

    @Override
    public void render(float delta) {

        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        animationTime += delta; // Update animation time
        game.getSpriteBatch().begin();

        // Draw the "You Win" image
        game.getSpriteBatch().draw(
                winImage,
                (Gdx.graphics.getWidth() - scaledWidth) / 2,  // Center horizontally using scaledWidth
                (Gdx.graphics.getHeight() - scaledHeight) / 2, // Center vertically using scaledHeight
                scaledWidth,                                  // Scaled width
                scaledHeight                                  // Scaled height
        );

        // Draw the character animation
        TextureRegion currentFrame = walkAnimation.getKeyFrame(animationTime);
        float characterWidth = Gdx.graphics.getWidth() * 0.1f;
        float characterHeight = characterWidth * (currentFrame.getRegionHeight() / (float) currentFrame.getRegionWidth());
        float characterX = (Gdx.graphics.getWidth() - characterWidth) / 2;
        float characterY = (Gdx.graphics.getHeight() - characterHeight) / 3.5f;
        game.getSpriteBatch().draw(currentFrame, characterX, characterY, characterWidth, characterHeight);

        game.getSpriteBatch().end();

        // Draw the UI
        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void pause() {}

    @Override
    public void resume() {}

    @Override
    public void show() {
        game.playWinMusic(); // Play win music
    }

    @Override
    public void hide() {
        sound.stopWalkingSound();
        game.stopAllMusic();
    }

    @Override
    public void dispose() {
        sound.stopWalkingSound();
        winImage.dispose();
        stage.dispose();
        characterTexture.dispose();
    }
}
