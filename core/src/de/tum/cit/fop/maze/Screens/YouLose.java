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
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import de.tum.cit.fop.maze.GameScreen;
import de.tum.cit.fop.maze.Miscellaneous.LevelLoader;
import de.tum.cit.fop.maze.MazeRunnerGame;

/**
 * YouLose Screen for Maze Runner Game
 * <p>
 * This screen is displayed when the player loses the game.
 * It features a "Game Over" message, a monkey flipping animation,
 * and options to retry the level or return to the main menu.
 * <p>
 * Features:
 * - "You Lose" image that animates into position.
 * - Monkey flipping animation after the message is displayed.
 * - Buttons to retry the level or return to the main menu.
 * <p>
 * Author: Arihan Gupta
 */

public class YouLose implements Screen {

    private final MazeRunnerGame game;
    private final SpriteBatch batch;
    private final Texture loseImage;
    private final Stage stage;
    private final Skin skin;

    private Animation<TextureRegion> flipAnimation;
    private float animationTime;

    private float imageY;
    private boolean firstImageCentered;

    private final float scaledWidth;
    private final float scaledHeight;

    private final Array<Texture> flipFramesTextures;

    /**
     * Constructor for YouLose screen.
     *
     * @param game The main game instance.
     */

    public YouLose(MazeRunnerGame game) {
        this.game = game;
        this.batch = game.getSpriteBatch();
        this.stage = new Stage(new ScreenViewport(), game.getSpriteBatch());
        this.skin = game.getSkin();

        Gdx.input.setInputProcessor(stage);


        this.loseImage = new Texture(Gdx.files.internal("Screens/YOULOSE.png"));


        this.flipFramesTextures = new Array<>();
        createMonkeyFlippingAnimation();


        this.scaledWidth = Gdx.graphics.getWidth() * 0.5f;
        this.scaledHeight = scaledWidth * (loseImage.getHeight() / (float) loseImage.getWidth());


        this.imageY = -scaledHeight;
        this.firstImageCentered = false;


        this.animationTime = 0f;

        setupUI();
    }

    /**
     * Sets up the UI elements including buttons to retry or return to the main menu.
     */

    private void setupUI() {
        Table table = new Table();
        table.setFillParent(true);
        table.bottom().padBottom(50);

        TextButton retryButton = new TextButton("Retry", skin);
        retryButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {

                game.resetPlayerState();


                String currentFilename = game.getFilename();
                if (currentFilename == null) {
                    currentFilename = "maps/Level-1.properties";
                    game.setFilename(currentFilename);
                }

                game.setMazeLayout(LevelLoader.loadLevel(currentFilename));
                game.loadAllMazeElements();


                game.setScreen(new GameScreen(game, currentFilename));
                table.clear();


            }
        });


        TextButton mainMenuButton = new TextButton("Main Menu", skin);
        mainMenuButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.goToMenu();
                table.clear();
            }
        });


        table.add(retryButton).width(200).padRight(20);
        table.add(mainMenuButton).width(200);


        stage.addActor(table);
    }

    /**
     * Loads and creates the monkey flipping animation.
     */

    private void createMonkeyFlippingAnimation() {
        Array<TextureRegion> flipFrames = new Array<>();


        for (int i = 1; i <= 20; i++) {
            Texture frameTexture = new Texture(Gdx.files.internal("Screens/Monkeyflip/MonkiFlip" + i + ".png"));
            flipFramesTextures.add(frameTexture);
            flipFrames.add(new TextureRegion(frameTexture));
        }


        flipAnimation = new Animation<>(0.1f, flipFrames, Animation.PlayMode.LOOP);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        batch.begin();


        if (!firstImageCentered) {
            imageY += 700 * delta;
            if (imageY >= (Gdx.graphics.getHeight() - scaledHeight) / 2) {
                imageY = (Gdx.graphics.getHeight() - scaledHeight) / 2;
                firstImageCentered = true;
            }
        }


        batch.draw(
                loseImage,
                (Gdx.graphics.getWidth() - scaledWidth) / 2,
                imageY,
                scaledWidth,
                scaledHeight
        );


        if (firstImageCentered) {
            animationTime += delta;


            TextureRegion currentFrame = flipAnimation.getKeyFrame(animationTime);


            float monkeyWidth = Gdx.graphics.getWidth() * 0.3f;
            float monkeyHeight = monkeyWidth * (currentFrame.getRegionHeight() / (float) currentFrame.getRegionWidth());
            float monkeyX = (Gdx.graphics.getWidth() - monkeyWidth) / 2;
            float monkeyY = (Gdx.graphics.getHeight() - monkeyHeight) / 1.7f;

            batch.draw(currentFrame, monkeyX, monkeyY, monkeyWidth, monkeyHeight);
        }

        batch.end();


        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void show() {
        game.playLoseMusicWithMonkey();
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

    @Override
    public void dispose() {

        loseImage.dispose();


        for (Texture frame : flipFramesTextures) {
            frame.dispose();
        }
    }
}
