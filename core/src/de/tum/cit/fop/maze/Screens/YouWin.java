package de.tum.cit.fop.maze.Screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import de.tum.cit.fop.maze.MazeRunnerGame;
import de.tum.cit.fop.maze.Miscellaneous.SoundEffects;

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
        Table table = new Table();
        table.setFillParent(true);
        table.bottom().padBottom(50); // Position the table at the bottom with padding

        // "Next Level" button
        TextButton nextLevelButton = new TextButton("Next Level", skin);
        nextLevelButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                // Extract current level number and increment it
                String currentFilename = game.getFilename();
                if (currentFilename != null && currentFilename.matches(".*Level-(\\d+)\\.properties")) {
                    int currentLevel = Integer.parseInt(currentFilename.replaceAll(".*Level-(\\d+)\\.properties", "$1"));
                    int nextLevel = currentLevel + 1;
                    String nextFilename = "maps/Level-" + nextLevel + ".properties";
                    sound.playClicking();

                    // Reset game state and load the next level
                    resetGameState();
                    game.setFilename(nextFilename);
                    game.goToLevel(nextFilename);
                } else {
                    // Default fallback if filename format is invalid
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
                game.goToMenu(); // Navigate to main menu
            }
        });


        // Add buttons to the table side by side
        table.add(nextLevelButton).width(200).padRight(20);
        table.add(mainMenuButton).width(200);

        stage.addActor(table);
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
