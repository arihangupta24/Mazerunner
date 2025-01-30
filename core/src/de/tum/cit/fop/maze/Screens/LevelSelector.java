package de.tum.cit.fop.maze.Screens;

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
import de.tum.cit.fop.maze.MazeRunnerGame;
import de.tum.cit.fop.maze.Miscellaneous.SoundEffects;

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
    private Texture levelSelectorImage;
    private float imageY;
    private boolean animationFinished;
    private float backgroundOffsetX = 0f;
    private Table buttonTable;

    private float imageWidth;
    private float imageHeight;

    /**
     * Constructs the level selector screen.
     *
     * @param game The instance of {@code MazeRunnerGame} managing the game state.
     */
    public LevelSelector(MazeRunnerGame game) {
        this.game = game;
        this.batch = game.getSpriteBatch();
        sound = new SoundEffects();


        levelSelectorImage = new Texture(Gdx.files.internal("Screens/bg.png"));
        backgroundTexture = new Texture(Gdx.files.internal("Screens/menu_background.png"));


        imageWidth = Gdx.graphics.getWidth() * 0.48f;
        imageHeight = imageWidth * (levelSelectorImage.getHeight() / (float) levelSelectorImage.getWidth());


        imageY = -imageHeight;
        animationFinished = false;

        stage = new Stage(new ScreenViewport(), game.getSpriteBatch());
        Gdx.input.setInputProcessor(stage);


        createButtonTable();
    }

    /**
     * Creates the table containing buttons for selecting levels.
     */


    private void createButtonTable() {
        buttonTable = new Table();
        buttonTable.setFillParent(true);
        buttonTable.setVisible(false);


        for (int i = 1; i <= 4; i++) {
            final int level = i;
            TextButton levelButton = new TextButton("Level " + i, game.getSkin());
            /** for each button, construct the appropriate filepath **/
            levelButton.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    String levelFile = "maps/Level-" + level + ".properties";
                    sound.playClicking();
                    game.goToLevel(levelFile);
                    dispose();
                }
            });
            buttonTable.add(levelButton).pad(10).width(250).height(50);
            buttonTable.row();
        }


        stage.addActor(buttonTable);
    }


    private void drawScrollingBackground(SpriteBatch batch) {
        float screenWidth = Gdx.graphics.getWidth();
        float screenHeight = Gdx.graphics.getHeight();
        float textureWidth = backgroundTexture.getWidth();


        batch.draw(backgroundTexture, backgroundOffsetX, 0, textureWidth, screenHeight);
        batch.draw(backgroundTexture, backgroundOffsetX + textureWidth, 0, textureWidth, screenHeight);
    }

    /**
     * Updates the background animation to create a scrolling effect.
     *
     * @param delta The time elapsed since the last frame.
     */

    public void BackgroundLooping(float delta) {
        backgroundOffsetX -= 100 * delta;
        if (backgroundOffsetX <= -backgroundTexture.getWidth()) {
            backgroundOffsetX += backgroundTexture.getWidth();
        }
    }

    @Override
    public void render(float delta) {

        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        BackgroundLooping(delta);


        if (!animationFinished) {
            imageY += 600 * delta;
            if (imageY >= (Gdx.graphics.getHeight() - imageHeight) / 2) {
                imageY = (Gdx.graphics.getHeight() - imageHeight) / 2;
                animationFinished = true;


                buttonTable.setVisible(true);
            }
        }


        batch.begin();
        drawScrollingBackground(batch);


        batch.draw(
                levelSelectorImage,
                (Gdx.graphics.getWidth() - imageWidth) / 2,
                imageY,
                imageWidth,
                imageHeight
        );

        batch.end();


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
    public void show() {
    }

    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }

    @Override
    public void hide() {
        sound.stopWalkingSound();
    }
}
