package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import de.tum.cit.fop.maze.Behaviour.AnimatedMazeObj;
import de.tum.cit.fop.maze.Behaviour.Character;
import de.tum.cit.fop.maze.Behaviour.Collectables;
import de.tum.cit.fop.maze.Behaviour.Enemy;
import de.tum.cit.fop.maze.Miscellaneous.Event;
import de.tum.cit.fop.maze.Miscellaneous.LevelLoader;
import de.tum.cit.fop.maze.Miscellaneous.Minimap;
import de.tum.cit.fop.maze.Miscellaneous.SoundEffects;
import de.tum.cit.fop.maze.Screens.MenuScreen;
import de.tum.cit.fop.maze.Screens.YouLose;
import de.tum.cit.fop.maze.Screens.YouWin;

import java.util.Map;

/**
 * <p>
 * This class {@link GameScreen} is used to implement the Rendering of all the elements in the game & GUI.
 * This includes the rendering of Hearts, Key, Coins, diamond, time and many other Collectables.
 *
 * </p>
 */
public class GameScreen implements Screen {

    /**
     * All for the Camera Adjustment.
     */
    private final MazeRunnerGame game;
    private Event currentEvent;
    private final OrthographicCamera camera;
    private final OrthographicCamera guiCamera;
    private CameraState cameraState = CameraState.FOLLOW_PLAYER;
    private float cameraTransitionTimer = 0;
    private static final float TRANSITION_DURATION = 2f;
    private Vector2 targetPosition = new Vector2();
    private boolean transitionTriggered = false;
    private int completeTimer = 0;
    private float cameraX;
    private float cameraY;

    /**
     * Calculate score depending on time
     */
    private float scoreTimer = 0f;
    private float textTimer = 0f;
    private int timeSinceCollection;


    private final BitmapFont font;
    private final Rectangle hitboxTest;

    private Map<Map.Entry<Integer, Integer>, Integer> levelData;

    private Collectables timeItem;

    /**
     * Booleans to check if the items collected or not.
     */
    private boolean Won = false;
    private boolean Lost = false;
    private boolean timeCollected;
    private boolean keyCollected;
    private SoundEffects sound;

    private int keys = 0;
    private SoundEffects soundEffects;

    /**
     * to do Pause/resume in the game
     */
    private Stage pauseStage;
    private boolean pauseInitialized = false;

    /**
     * Textures of the Collectables
     */
    private TextureRegion keyIcon;
    private TextureRegion keyBef;

    private TextureRegion flash100Icon;
    private TextureRegion flash75Icon;
    private TextureRegion flash50Icon;
    private TextureRegion flash25Icon;
    private TextureRegion flash0Icon;

    private Texture arrowTexture;
    private TextureRegion arrowIcon;

    private TextureRegion fullHeartIcon;
    private TextureRegion halfHeartIcon;
    private TextureRegion emptyHeartIcon;


    /**
     * Time for the completion of the level.
     */
    private boolean timeUp = false;
    private float timeUpCounter = 0f;
    private boolean showMainMenuButton = false;
    private boolean eventPause = false;

    /**
     * Object of class {@link Minimap}
     */
    private Minimap minimap;

    /**
     * Constructor to render the items on the maze.
     * Initializing the Camera States for Gui and Game separately.
     * Loading level data from file.
     *
     * @param game      Object of MazeRunnerGame
     * @param levelFile
     */

    public GameScreen(MazeRunnerGame game, String levelFile) {
        this.game = game;

        camera = new OrthographicCamera();
        guiCamera = new OrthographicCamera();
        guiCamera.setToOrtho(false, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());

        camera.setToOrtho(false);
        camera.zoom = 0.5f;


        font = game.getSkin().getFont("font");
        hitboxTest = new Rectangle(300, 100, 64, 64);
        game.setPaused(false);

        sound = new SoundEffects();

        currentEvent = new Event();
        levelData = LevelLoader.loadLevel(levelFile);
        game.setMazeLayout(levelData);
        game.loadAllMazeElements();

        minimap = new Minimap(game.getMazeLayout(), camera);

        Texture timeTexture = new Texture("MazeElements/time.png");
        TextureRegion timeRegion = new TextureRegion(timeTexture);
        timeItem = new Collectables(128, 640, timeRegion, true);
        timeCollected = false;

        arrowTexture = new Texture("arrow.png");
        arrowIcon = new TextureRegion(arrowTexture);


        keyCollected = false;
        soundEffects = new SoundEffects();

        Texture flash100Texture = new Texture("MazeElements/UI/flash_100%.png");
        flash100Icon = new TextureRegion(flash100Texture);

        Texture flash75Texture = new Texture("MazeElements/UI/flash_75%.png");
        flash75Icon = new TextureRegion(flash75Texture);

        Texture flash50Texture = new Texture("MazeElements/UI/flash_50%.png");
        flash50Icon = new TextureRegion(flash50Texture);

        Texture flash25Texture = new Texture("MazeElements/UI/flash_25%.png");
        flash25Icon = new TextureRegion(flash25Texture);

        Texture flash0Texture = new Texture("MazeElements/UI/flash_0%.png");
        flash0Icon = new TextureRegion(flash0Texture);

        /**
         * 2 half-hearts = 1 full heart (adjust according to your health system)
         */
        game.setHealth(4);

        Texture fullHeartTexture = new Texture("MazeElements/UI/heart_full.png");
        fullHeartIcon = new TextureRegion(fullHeartTexture);

        Texture halfHeartTexture = new Texture("MazeElements/UI/heart_half.png");
        halfHeartIcon = new TextureRegion(halfHeartTexture);

        Texture emptyHeartTexture = new Texture("MazeElements/UI/heart_empty.png");
        emptyHeartIcon = new TextureRegion(emptyHeartTexture);


        Texture keyIconTexture = new Texture("MazeElements/key.png");
        keyIcon = new TextureRegion(keyIconTexture);
        Texture keyIconBef = new Texture("MazeElements/key_bef.png");
        keyBef = new TextureRegion(keyIconBef);

        game.setPaused(false);
        game.getPlayer().setCanMove(true);
    }

    /**
     * Checks if all enemies in the level have been defeated.
     *
     * @return true if all enemies are defeated, otherwise false.
     */
    public boolean areAllEnemiesDefeated() {
        for (Character character : game.getCharacters()) {
            if (character instanceof Enemy && !character.isDead()) {
                return false;
            }
        }
        return true;
    }

    /**
     * this function is used for the Pause Menu
     * blurring the background
     */
    private void drawDimOverlay() {
        game.getSpriteBatch().setProjectionMatrix(guiCamera.combined);
        game.getSpriteBatch().begin();

        game.getSpriteBatch().setColor(0, 0, 0, 0.5f);

        game.getSpriteBatch().draw(game.getSkin().getRegion("white"),
                0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());

        game.getSpriteBatch().setColor(1, 1, 1, 1);

        game.getSpriteBatch().end();
    }


    /**
     * Checks if the level was completed on time.
     *
     * @return true if the level was completed within the time limit, otherwise false.
     */
    public boolean isCompletedOnTime() {
        return game.getGameTime() > 0;
    }

    /**
     * initializing pause menu.
     * setting resume button.
     * setting mute music button
     * setting main menu button.
     * setting quit button.
     */
    private void initializePauseMenu() {
        pauseStage = new Stage(new ScreenViewport(), game.getSpriteBatch());
        Gdx.input.setInputProcessor(pauseStage);

        Table table = new Table();
        table.setFillParent(true);
        table.center();

        TextButton resumeButton = new TextButton("Resume", game.getSkin());
        resumeButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.setPaused(false);
                game.getPlayer().setCanMove(true);
                Gdx.input.setInputProcessor(null);
            }
        });

        TextButton muteButton = new TextButton(getMusicButtonText(), game.getSkin());
        muteButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.toggleMusic(game.getBackgroundMusic());
                muteButton.setText(getMusicButtonText());
            }
        });

        TextButton mainMenuButton = new TextButton("Main Menu", game.getSkin());
        mainMenuButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.setPaused(false);
                game.setScreen(new MenuScreen(game));
            }
        });

        TextButton quitButton = new TextButton("Quit", game.getSkin());
        quitButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                Gdx.app.exit();
            }
        });

        table.add(resumeButton).width(250).padBottom(20).row();
        table.add(muteButton).width(250).padBottom(20).row();
        table.add(mainMenuButton).width(250).padBottom(20).row();
        table.add(quitButton).width(250).padBottom(20);

        pauseStage.addActor(table);
        pauseInitialized = true;
    }


    /**
     * Calls all the render Methods of other classes.
     * implementing the logic behind pressing of some keys.
     * implements the key logic, some events after-key-collection and some collectables logic.
     * updating the camera positions.
     * doing some transitions like YouWin and YouLose.
     *
     * @param delta The time in seconds since the last render.
     */
    @Override
    public void render(float delta) {


        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.setPaused(!game.isPaused());
            game.getPlayer().setCanMove(!game.isPaused());

            if (game.isPaused() && !eventPause) {
                if (!pauseInitialized) {
                    initializePauseMenu();
                }
                Gdx.input.setInputProcessor(pauseStage);
            } else {
                Gdx.input.setInputProcessor(null);
            }
        }


        if (keyCollected) {
            for (Map.Entry<Map.Entry<Integer, Integer>, Integer> entry : game.getMazeLayout().entrySet()) {
                if (entry.getValue() == 2) {
                    int exitX = entry.getKey().getKey() * 64;
                    int exitY = entry.getKey().getValue() * 64;
                    targetPosition.set(exitX, exitY);

                    Rectangle exitRectangle = new Rectangle(exitX, exitY, 64, 64);
                    if (game.collisionCheck(game.getPlayer(), exitRectangle)) {
                        game.getPlayer().setCanMove(false);
                        game.setScreen(new YouWin(game));
                        Won = true;
                    }
                }
            }
        }


        if (game.getPlayer().isDead()) {
            game.setScreen(new YouLose(game));
            sound.stopWalkingSound();
            Lost = true;
            return;
        }

        ScreenUtils.clear(0, 0, 0, 1);

        int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE;


        for (Map.Entry<Map.Entry<Integer, Integer>, Integer> entry : game.getMazeLayout().entrySet()) {
            int x = entry.getKey().getKey() * 64;
            int y = entry.getKey().getValue() * 64;
            minX = Math.min(minX, x);
            minY = Math.min(minY, y);
            maxX = Math.max(maxX, x + 64);
            maxY = Math.max(maxY, y + 64);
        }

        if (Gdx.input.isKeyPressed(Input.Keys.Z)) {
            camera.zoom = Math.max(0.5f, camera.zoom - 0.02f);
        }
        if (Gdx.input.isKeyPressed(Input.Keys.X)) {
            camera.zoom = Math.min(2.0f, camera.zoom + 0.02f);
        }


        game.getSpriteBatch().setProjectionMatrix(camera.combined);

        game.getSpriteBatch().begin();

        if (game.getFilename().equals("maps/Level-4.properties")) {
            game.getSpriteBatch().draw(game.getGameBackround(), -1000, -1000, 8549, 8617);
        } else game.getSpriteBatch().draw(game.getGameBackround(), -1000, -1000, 4274, 4356);


        for (Map.Entry<Map.Entry<Integer, Integer>, Integer> entry : game.getMazeLayout().entrySet()) {
            /** case 6 represents the floor */
            if (entry.getValue() == 6 || entry.getValue() == 4 || entry.getValue() == 5 || entry.getValue() == 1 || entry.getValue() == 2) {
                int x = entry.getKey().getKey() * 64;
                int y = entry.getKey().getValue() * 64;
                game.getSpriteBatch().draw(game.getFloorRegion(), x, y, 64, 64);
            }
        }


        if (!game.isPaused()) {
            game.allCollisionCheck();
            game.attackCheck();
            game.renderAllElements(game.getSpriteBatch(), delta);
        } else {
            game.getPlayer().stopMovement();
            game.renderAllElements(game.getSpriteBatch(), 0);
        }

        if (game.getPlayer().isDead()) {
            game.getPlayer().stopMovement();
        }

        if (keyCollected) {
            if (timeSinceCollection == 50) sound.playStoneDoorSound();
            if (timeSinceCollection > 50) {
                for (AnimatedMazeObj animatedMazeObj : game.getAnimatedMazeObjs()) {
                    animatedMazeObj.trigger(delta);
                    animatedMazeObj.deactivateHitbox();
                }
            }
            if (timeSinceCollection > 300) currentEvent.eventHandler(game, delta);

            if (keyCollected) {
                for (Map.Entry<Map.Entry<Integer, Integer>, Integer> entry : game.getMazeLayout().entrySet()) {
                    if (entry.getValue() == 2) {
                        float exitCenterX = entry.getKey().getKey() * 64 + 32;
                        float exitCenterY = entry.getKey().getValue() * 64 + 32;


                        float playerPosX = game.getPlayer().getX() + game.getPlayer().getWidth() / 2;
                        float playerPosY = game.getPlayer().getY() + game.getPlayer().getHeight() / 2 + 100;


                        float dx = exitCenterX - playerPosX;
                        float dy = exitCenterY - playerPosY;


                        float angle = (float) Math.atan2(dy, dx) * MathUtils.radiansToDegrees;

                        angle -= 90;

                        game.getSpriteBatch().draw(
                                arrowIcon,
                                playerPosX - 24, playerPosY,
                                24, 24,
                                48, 48,
                                1f, 1f,
                                angle
                        );

                        break;
                    }
                }
            }
        }


        if (!keyCollected) {
            game.getKey().render(game.getSpriteBatch());
        }


        if (game.collisionCheck(game.getPlayer(), game.getKey().getMazeRectangle()) && !keyCollected) {
            keyCollected = true;
            sound.playKeySound();
            keys++;
        }


        updateCamera(delta);
        game.getSpriteBatch().end();

        if (game.isPaused() && !eventPause) {
            drawDimOverlay();
            pauseStage.act(delta);
            pauseStage.draw();
            return;
        }

        minimap.render(game.getPlayer().getX(), game.getPlayer().getY());

        game.getSpriteBatch().setProjectionMatrix(guiCamera.combined);


        loadGUI(delta);
    }

    /**
     * loading every GUI element on the Game screen.
     *
     * @param delta updates the time every single frame.
     */
    public void loadGUI(float delta) {
        game.getSpriteBatch().begin();


        scoreTimer += delta;
        if (scoreTimer >= 10f) {
            game.addToScore(10);
            scoreTimer = 0f;
            textTimer = 2f;
        }

        if (!timeUp && !game.isPaused()) {
            game.setGameTime(game.getGameTime() - delta);

            if (game.getGameTime() <= 0) {
                timeUp = true;
                game.setGameTime(0);
                timeUpCounter = 5f;
            }
        } else if (timeUp) {
            if (game.getGameTime() > 0) timeUp = false;
            timeUpCounter -= delta;
            if (timeUpCounter <= 0) {
                showMainMenuButton = false;

            }
        }

        if (showMainMenuButton) {
            font.draw(game.getSpriteBatch(), "Time's Up!, lost 1 star!", Gdx.graphics.getWidth() / 2 - 100, Gdx.graphics.getHeight() / 2);
        } else {
            font.draw(game.getSpriteBatch(), "Time: " + (int) game.getGameTime(), 10, Gdx.graphics.getHeight() - 100);
        }

        font.draw(game.getSpriteBatch(), "Score: " + game.getScore(), 10, Gdx.graphics.getHeight() - 140);

        font.draw(game.getSpriteBatch(), "Health: ", 10, Gdx.graphics.getHeight() - 10);

        int fullHearts = game.gethealth() / 2;
        int halfHearts = game.gethealth() % 2;

        for (int i = 0; i < fullHearts; i++) {
            game.getSpriteBatch().draw(fullHeartIcon, 140 + (i * 50), Gdx.graphics.getHeight() - 35, 30, 30);
        }

        if (halfHearts == 1) {
            game.getSpriteBatch().draw(halfHeartIcon, 140 + (fullHearts * 50), Gdx.graphics.getHeight() - 35, 30, 30);
        }

        for (int i = fullHearts + halfHearts; i < 3; i++) {
            game.getSpriteBatch().draw(emptyHeartIcon, 140 + (i * 50), Gdx.graphics.getHeight() - 35, 30, 30);
        }


        if (game.getPlayer().getSprintClock() >= 202) {
            game.getSpriteBatch().draw(game.getInfiniteFlash(), 130, Gdx.graphics.getHeight() - 220, 48, 48);
        } else if (game.getPlayer().getSprintClock() >= 160) {
            game.getSpriteBatch().draw(flash100Icon, 130, Gdx.graphics.getHeight() - 220, 48, 48);
        } else if (game.getPlayer().getSprintClock() > 120) {
            game.getSpriteBatch().draw(flash75Icon, 130, Gdx.graphics.getHeight() - 220, 48, 48);
        } else if (game.getPlayer().getSprintClock() > 80) {
            game.getSpriteBatch().draw(flash50Icon, 130, Gdx.graphics.getHeight() - 220, 48, 48);
        } else if (game.getPlayer().getSprintClock() > 40) {
            game.getSpriteBatch().draw(flash25Icon, 130, Gdx.graphics.getHeight() - 220, 48, 48);
        } else {
            game.getSpriteBatch().draw(flash0Icon, 130, Gdx.graphics.getHeight() - 220, 48, 48);
        }


        font.draw(game.getSpriteBatch(), "Sprint:", 10, Gdx.graphics.getHeight() - 180);

        keys = keyCollected ? 1 : 0;

        font.draw(game.getSpriteBatch(), "Key:", 10, Gdx.graphics.getHeight() - 55);
        for (int i = 0; i < 1; i++) {
            if (i < keys) {
                game.getSpriteBatch().draw(keyIcon, 120 + (i * 50), Gdx.graphics.getHeight() - 90, 48, 48);
            } else {
                game.getSpriteBatch().draw(keyBef, 120 + (i * 50), Gdx.graphics.getHeight() - 90, 48, 48);
            }
        }

        if (keyCollected) {
            timeSinceCollection++;
            if (timeSinceCollection < 150) {
                cameraState = CameraState.SHOW_EXIT;
                game.setPaused(true);
                game.getPlayer().stopMovement();
                eventPause = true;
            } else if (timeSinceCollection == 150) {
                transitionTriggered = false;
            } else if (timeSinceCollection > 150 && timeSinceCollection < 300) {

                cameraState = CameraState.RETURN_TO_PLAYER;
                font.draw(game.getSpriteBatch(), "NEW EVENT", Gdx.graphics.getWidth() / 2 - 100, Gdx.graphics.getHeight() / 2);
                font.draw(game.getSpriteBatch(), currentEvent.EventInfo(), Gdx.graphics.getWidth() / 2 - 100, Gdx.graphics.getHeight() / 2 - 50);
            } else if (timeSinceCollection == 300) {
                cameraState = CameraState.FOLLOW_PLAYER;
                game.setPaused(false);
                game.getPlayer().startMovement();
                eventPause = false;
            }
        }

        if (game.isPaused() && !eventPause) {
            font.draw(game.getSpriteBatch(), "Game Paused", Gdx.graphics.getWidth() / 2 - 100, Gdx.graphics.getHeight() / 2);
            font.draw(game.getSpriteBatch(), "Press ESC to Resume", Gdx.graphics.getWidth() / 2 - 100, Gdx.graphics.getHeight() / 2 - 50);

        }
        if (completeTimer == 1) game.setPaused(true);

        currentEvent.timerBomb(game);

        game.getSpriteBatch().end();
    }


    /**
     * Updating the camera so that it follows player.
     * moving camera after collecting the key.
     *
     * @param delta updates the time every single frame.
     */

    private void updateCamera(float delta) {

        int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE;

        for (Map.Entry<Map.Entry<Integer, Integer>, Integer> entry : game.getMazeLayout().entrySet()) {
            int x = entry.getKey().getKey() * 64;
            int y = entry.getKey().getValue() * 64;
            minX = Math.min(minX, x);
            minY = Math.min(minY, y);
            maxX = Math.max(maxX, x + 64);
            maxY = Math.max(maxY, y + 64);
        }

        float halfViewportWidth = camera.viewportWidth / 4;
        float halfViewportHeight = camera.viewportHeight / 4;
        if (game.getFilename().equals("maps/Level-1.properties")) {
            halfViewportWidth = camera.viewportWidth / 7;
            halfViewportHeight = camera.viewportHeight / 7;
        }

        if (game.getFilename().equals("maps/Level-1.properties")) {
            halfViewportWidth = camera.viewportWidth / 7;
            halfViewportHeight = camera.viewportHeight / 7;
        }

        switch (cameraState) {
            case FOLLOW_PLAYER:
                float playerX = game.getPlayer().getX();
                float playerY = game.getPlayer().getY();

                cameraX = MathUtils.clamp(playerX, minX + halfViewportWidth, maxX - halfViewportWidth);
                cameraY = MathUtils.clamp(playerY, minY + halfViewportHeight, maxY - halfViewportHeight);

                camera.position.set(cameraX, cameraY, 0);
                camera.update();
                break;

            case SHOW_EXIT:
                if (!transitionTriggered) {
                    cameraTransitionTimer = 0;
                    transitionTriggered = true;

                    for (Map.Entry<Map.Entry<Integer, Integer>, Integer> entry : game.getMazeLayout().entrySet()) {
                        if (entry.getValue() == 2) {
                            int exitX = entry.getKey().getKey() * 64;
                            int exitY = entry.getKey().getValue() * 64;
                            targetPosition.set(exitX, exitY);
                            break;
                        }
                    }
                }

                cameraTransitionTimer += delta;
                float progressToExit = MathUtils.clamp(cameraTransitionTimer / TRANSITION_DURATION, 0, 1);

                camera.position.x = MathUtils.lerp(camera.position.x, targetPosition.x, progressToExit);
                camera.position.y = MathUtils.lerp(camera.position.y, targetPosition.y, progressToExit);

                camera.update();

                if (progressToExit >= 1f) {
                    cameraState = CameraState.RETURN_TO_PLAYER;
                    transitionTriggered = false;
                }
                break;

            case RETURN_TO_PLAYER:
                if (!transitionTriggered) {
                    cameraTransitionTimer = 0;
                    transitionTriggered = true;
                }

                cameraTransitionTimer += delta;
                float progressToPlayer = MathUtils.clamp(cameraTransitionTimer / TRANSITION_DURATION, 0, 1);

                float returnX = MathUtils.clamp(game.getPlayer().getX(), minX + halfViewportWidth, maxX - halfViewportWidth);
                float returnY = MathUtils.clamp(game.getPlayer().getY(), minY + halfViewportHeight, maxY - halfViewportHeight);

                camera.position.x = MathUtils.lerp(camera.position.x, returnX, progressToPlayer);
                camera.position.y = MathUtils.lerp(camera.position.y, returnY, progressToPlayer);

                camera.update();

                if (progressToPlayer >= 1f) {
                    cameraState = CameraState.FOLLOW_PLAYER;
                    transitionTriggered = false;
                }
                break;
        }
    }


    @Override
    public void resize(int width, int height) {
        camera.setToOrtho(false);
        guiCamera.setToOrtho(false, width, height);
        minimap.resize(null);
    }

    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }

    @Override
    public void show() {
        if (!game.isMusicMuted()) game.playGameMusic();
    }

    @Override
    public void hide() {
        game.stopAllMusic();
    }

    /**
     * to eliminate the screen.
     */
    @Override
    public void dispose() {
        camera.setToOrtho(false);
        minimap.dispose();
    }


    /**
     * text to mute and unmute the music.
     *
     * @return text.
     */
    private String getMusicButtonText() {
        return game.isMusicMuted() ? "Unmute Music" : "Mute Music";
    }
}


/**
 * enumeration fo rthe camera states, after key collection.
 */
enum CameraState {
    FOLLOW_PLAYER,
    SHOW_EXIT,
    RETURN_TO_PLAYER
}