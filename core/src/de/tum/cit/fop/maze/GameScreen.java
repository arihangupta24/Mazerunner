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
 *
 */
public class GameScreen implements Screen {

    private final MazeRunnerGame game;
    private Event currentEvent;
    private final OrthographicCamera camera;
    private final OrthographicCamera guiCamera;
    private CameraState cameraState = CameraState.FOLLOW_PLAYER;
    private float cameraTransitionTimer = 0; // Timer for managing transitions
    private static final float TRANSITION_DURATION = 2f; // Duration for transitions
    private Vector2 targetPosition = new Vector2(); // Target for smooth transitions
    private boolean transitionTriggered = false; // Ensures transition happens only once
    private boolean hasShownExit = false; // Tracks whether the exit has been showcased
    private int completeTimer = 0;
    private boolean bugfix = false;

    private float scoreTimer = 0f;
    private float textTimer = 0f;


    private final BitmapFont font;
    private final Rectangle hitboxTest;
    private boolean Won = false;
    private boolean Lost = false;
    private Map<Map.Entry<Integer, Integer>, Integer> levelData;

    private Collectables lifeItem; // Declare the life item
    private Collectables flashItem; // Declare the flash item
    private Collectables timeItem; // Declare the time item
    private boolean timeCollected; // Track if the time has been collected
    private boolean keyCollected;  // Track if the key has been collected
    private boolean lifeCollected = false; // Track if the life has been collected
    private boolean flashCollected = false;
    private SoundEffects sound;

    private int keys = 0;  // Persistent key count
    private int lives = 2; // Persistent life count
    private SoundEffects soundEffects;

    private TextureRegion keyIcon;
    private TextureRegion keyBef;



    private TextureRegion flash100Icon;
    private TextureRegion flash75Icon;
    private TextureRegion flash50Icon;
    private TextureRegion flash25Icon;
    private TextureRegion flash0Icon;
    private Stage pauseStage; // Stage for managing pause menu UI
    private boolean pauseInitialized = false; // Ensure pause UI is only initialized once

    private Texture arrowTexture;
    private TextureRegion arrowIcon;

//    private Vector2 exitPosition = new Vector2(); // Declare exit position



    // Timer for level completion

    private boolean timeUp = false; // Flag to control message display
    private float timeUpCounter = 0f; // Timer for showing the message
    private boolean showMainMenuButton = false; // Flag to control the button visibility
    private boolean eventPause = false;

    //max health of player
    public static int maxHealth = 100;
    private Minimap minimap;

    // Add these variables at the top of your class
    private int timeSinceCollection;

    //    private int health = 4; // 2 full hearts (4 half-heart units)
    private TextureRegion fullHeartIcon;
    private TextureRegion halfHeartIcon;
    private TextureRegion emptyHeartIcon;
    private float cameraX;
    private float cameraY;


    public GameScreen(MazeRunnerGame game, String levelFile) {
        this.game = game;

        camera = new OrthographicCamera();
        guiCamera = new OrthographicCamera();
        guiCamera.setToOrtho(false, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());

        camera.setToOrtho(false);
        camera.zoom = 0.5f;


        // Get the font from the game's skin
        font = game.getSkin().getFont("font");
        hitboxTest = new Rectangle(300, 100, 64, 64);
        game.setPaused(false);

        sound = new SoundEffects();


        currentEvent = new Event();
        // Load level data
        levelData = LevelLoader.loadLevel(levelFile); // Load level from the file
        game.setMazeLayout(levelData);
        game.loadAllMazeElements();

        minimap = new Minimap(game.getMazeLayout(), camera);


        //rendering the time item on maze
        Texture timeTexture = new Texture("MazeElements/time.png");
        TextureRegion timeRegion = new TextureRegion(timeTexture);
        timeItem = new Collectables(128, 640, timeRegion, true);
        timeCollected = false;

        arrowTexture = new Texture("arrow.png"); // Load the arrow texture
        arrowIcon = new TextureRegion(arrowTexture); // Wrap it in a TextureRegion


        //rendering the key on maze
        Texture keyTexture = new Texture("MazeElements/key.png");
        TextureRegion keyRegion = new TextureRegion(keyTexture);

        keyCollected = false;
        soundEffects = new SoundEffects();

        // Initialize the flash textures in the constructor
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

        game.setHealth(4); // 2 half-hearts = 1 full heart (adjust according to your health system)

        // Initialize full heart texture
        Texture fullHeartTexture = new Texture("MazeElements/UI/heart_full.png");
        fullHeartIcon = new TextureRegion(fullHeartTexture);

        // Initialize half heart texture
        Texture halfHeartTexture = new Texture("MazeElements/UI/heart_half.png");
        halfHeartIcon = new TextureRegion(halfHeartTexture);

        // Initialize empty heart texture
        Texture emptyHeartTexture = new Texture("MazeElements/UI/heart_empty.png");
        emptyHeartIcon = new TextureRegion(emptyHeartTexture);


        //rendering key icon on the Bar below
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
     * @return true if all enemies are defeated, false otherwise.
     */
    public boolean areAllEnemiesDefeated() {
        for (Character character : game.getCharacters()) {
            if (character instanceof Enemy && !character.isDead()) {
                return false; // Return false if any enemy is alive.
            }
        }
        return true; // All enemies are defeated.
    }


    public void reset() {
        // Reset player state
        game.getPlayer().setLives(6); // Reset lives to initial value
        game.getPlayer().setPosition(0, 0); // Reset player position to the starting point
        game.getPlayer().setIFrames(0); // Clear invincibility frames
        game.getPlayer().stopMovement(); // Ensure player is stationary



        // Reset timers and level variables
        game.setGameTime(100f); // Reset timer to 2 minutes
        timeUp = false;
        timeUpCounter = 0f;
        showMainMenuButton = false;
        currentEvent = new Event();


        // Reload level data
        levelData = LevelLoader.loadLevel(game.getFilename()); // Reload level from file
        game.setMazeLayout(levelData);
        game.loadAllMazeElements(); // Reload all game elements (e.g., enemies, traps, collectibles)

        // Reinitialize key and life items


    }

    private void drawDimOverlay() {
        game.getSpriteBatch().setProjectionMatrix(guiCamera.combined);
        game.getSpriteBatch().begin();

        // Set a semi-transparent black color
        game.getSpriteBatch().setColor(0, 0, 0, 0.5f); // RGBA (50% transparency)

        // Draw a rectangle over the entire screen
        game.getSpriteBatch().draw(game.getSkin().getRegion("white"), // Use a plain white texture from the skin
                0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());

        // Reset the color to avoid affecting other renders
        game.getSpriteBatch().setColor(1, 1, 1, 1);

        game.getSpriteBatch().end();
    }




    /**
     * Checks if the level was completed on time.
     *
     * @return true if the level was completed within the time limit, false otherwise.
     */
    public boolean isCompletedOnTime() {
        return game.getGameTime() > 0; // Level completed with time remaining.
    }

    private void initializePauseMenu() {
        pauseStage = new Stage(new ScreenViewport(), game.getSpriteBatch());
        Gdx.input.setInputProcessor(pauseStage);

        Table table = new Table();
        table.setFillParent(true);
        table.center();

        // Resume Button
        TextButton resumeButton = new TextButton("Resume", game.getSkin());
        resumeButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.setPaused(false);
                game.getPlayer().setCanMove(true);
                Gdx.input.setInputProcessor(null); // Return input to game logic
            }
        });

        // "Mute Music" button
        TextButton muteButton = new TextButton(getMusicButtonText(), game.getSkin());
        muteButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.toggleMusic(game.getBackgroundMusic());
                muteButton.setText(getMusicButtonText());
            }
        });

        // Main Menu Button
        TextButton mainMenuButton = new TextButton("Main Menu", game.getSkin());
        mainMenuButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.setPaused(false);
                game.setScreen(new MenuScreen(game)); // Navigate to the main menu
            }
        });

        // Quit Button
        TextButton quitButton = new TextButton("Quit", game.getSkin());
        quitButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                Gdx.app.exit(); // Exit the application
            }
        });

        // Add buttons to the table
        table.add(resumeButton).width(250).padBottom(20).row();
        table.add(muteButton).width(250).padBottom(20).row();
        table.add(mainMenuButton).width(250).padBottom(20).row();
        table.add(quitButton).width(250).padBottom(20);

        pauseStage.addActor(table);
        pauseInitialized = true;
    }


    @Override
    public void render(float delta) {

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.setPaused(!game.isPaused());
            game.getPlayer().setCanMove(!game.isPaused());

            // Initialize pause menu if not already done
            if (game.isPaused() && !eventPause) {
                if (!pauseInitialized) {
                    initializePauseMenu(); // Initialize pause menu only once
                }
                Gdx.input.setInputProcessor(pauseStage); // Set input processor for the pause menu
            } else {
                Gdx.input.setInputProcessor(null); // Reset input processor for game logic
            }
        }


        // Check if the player has won

        if (keyCollected) {
            for (Map.Entry<Map.Entry<Integer, Integer>, Integer> entry : game.getMazeLayout().entrySet()) {
                if (entry.getValue() == 2) { // Exit tile
                    int exitX = entry.getKey().getKey() * 64;
                    int exitY = entry.getKey().getValue() * 64;
                    targetPosition.set(exitX, exitY);

                    Rectangle exitRectangle = new Rectangle(exitX, exitY, 64, 64);
                    if (game.collisionCheck(game.getPlayer(), exitRectangle)) {
                        game.getPlayer().setCanMove(false);
                        game.setScreen(new YouWin(game)); // Transition to YouWin screen
                        Won = true;
                    }
                }
            }
        }


        if (game.getPlayer().isDead()) { // Check if the player has no lives left
            game.setScreen(new YouLose(game));  // Transition to the "You Lose" screen
            sound.stopWalkingSound();
            Lost = true;
            return; // Stop further rendering of the game screen
        }

        ScreenUtils.clear(0, 0, 0, 1);

        // Update camera position
        float playerX = game.getPlayer().getX();
        float playerY = game.getPlayer().getY();

        int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE;

        // Calculate the bounding box from the maze layout
        for (Map.Entry<Map.Entry<Integer, Integer>, Integer> entry : game.getMazeLayout().entrySet()) {
            int x = entry.getKey().getKey() * 64;
            int y = entry.getKey().getValue() * 64;
            minX = Math.min(minX, x);
            minY = Math.min(minY, y);
            maxX = Math.max(maxX, x + 64);
            maxY = Math.max(maxY, y + 64);
        }

        if (Gdx.input.isKeyPressed(Input.Keys.Z)) {
            camera.zoom = Math.max(0.5f, camera.zoom - 0.02f); // Zoom in
        }
        if (Gdx.input.isKeyPressed(Input.Keys.X)) {
            camera.zoom = Math.min(2.0f, camera.zoom + 0.02f); // Zoom out
        }

        // Ensure the camera is updated after zoom changes

        // Clamp the camera position within the bounds
        float cameraX = Math.max(minX+64 + Gdx.graphics.getWidth() / 2, Math.min(playerX, maxX-64 - Gdx.graphics.getWidth() / 2));
        float cameraY = Math.max(minY+64 + Gdx.graphics.getHeight() / 2, Math.min(playerY, maxY-64 - Gdx.graphics.getHeight() / 2));


        game.getSpriteBatch().setProjectionMatrix(camera.combined);

        game.getSpriteBatch().begin();

        game.getSpriteBatch().draw(game.getGameBackround(), -1000,-1000, 4274, 4356);


        for (Map.Entry<Map.Entry<Integer, Integer>, Integer> entry : game.getMazeLayout().entrySet()) {
            if (entry.getValue() == 6 ||entry.getValue() == 4||entry.getValue() == 5||entry.getValue() == 1||entry.getValue() == 2) { // 6 represents the floor
                int x = entry.getKey().getKey() * 64;
                int y = entry.getKey().getValue() * 64;
                game.getSpriteBatch().draw(game.getFloorRegion(), x, y, 64, 64);
            }
        }


        if (!game.isPaused()) {
            game.allCollisionCheck();
            game.attackCheck();
            game.renderAllElements(game.getSpriteBatch(), delta);
        }
        else {
            game.getPlayer().stopMovement();
            game.renderAllElements(game.getSpriteBatch(), 0);
        }

        if (game.getPlayer().isDead()){
            game.getPlayer().stopMovement();
        }

        if(keyCollected) {
            if (timeSinceCollection == 50) sound.playStoneDoorSound();
            if (timeSinceCollection > 50) {
                for (AnimatedMazeObj animatedMazeObj : game.getAnimatedMazeObjs()) {
                    animatedMazeObj.trigger(delta);
                    animatedMazeObj.deactivateHitbox();
                }
            }
            if (timeSinceCollection > 300) currentEvent.eventHandler(game, delta);

            if (keyCollected) {
                // Find the exit position
                for (Map.Entry<Map.Entry<Integer, Integer>, Integer> entry : game.getMazeLayout().entrySet()) {
                    if (entry.getValue() == 2) { // Exit tile
                        float exitCenterX = entry.getKey().getKey() * 64 + 32;  // Center of exit tile
                        float exitCenterY = entry.getKey().getValue() * 64 + 32; // Center of exit tile

                        // Get player's center position
                        float playerPosX = game.getPlayer().getX() + game.getPlayer().getWidth() / 2;
                        float playerPosY = game.getPlayer().getY() + game.getPlayer().getHeight() / 2 + 100; // Move arrow above head

                        // Direction vector
                        float dx = exitCenterX - playerPosX;
                        float dy = exitCenterY - playerPosY;

                        // Compute angle for rotation
                        float angle = (float) Math.atan2(dy, dx) * MathUtils.radiansToDegrees;

                        // Adjust rotation to align with the arrow orientation
                        angle -= 90;

                        // Draw the arrow
                        game.getSpriteBatch().draw(
                                arrowIcon,
                                playerPosX - 24, playerPosY,  // Position the arrow
                                24, 24,  // Origin for rotation (center of arrow)
                                48, 48,  // Arrow size
                                1f, 1f,  // Scale
                                angle  // Rotate the arrow towards the exit
                        );

                        break; // Exit loop after finding the exit
                    }
                }
            }
        }

        //game.hitboxTesting(game.getSpriteBatch()); // activate if you want to test out hitboxes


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

        // If paused, draw dim overlay and pause menu
        if (game.isPaused() && !eventPause) {
            drawDimOverlay(); // Draw a semi-transparent dim overlay
            pauseStage.act(delta); // Update the pause stage (UI logic)
            pauseStage.draw();     // Render the pause stage
            return;                // Skip further game rendering when paused
        }

        // Render the minimap
        minimap.render(game.getPlayer().getX(), game.getPlayer().getY());

        game.getSpriteBatch().setProjectionMatrix(guiCamera.combined);


        //******************Start GUI***************

        game.getSpriteBatch().begin();


        // add 10 to score every 10 sec of game play
        scoreTimer += delta;
        if (scoreTimer >= 10f){
            game.addToScore(10);
            scoreTimer = 0f;
            textTimer = 2f;
        }

        //displaying the text on screen for 2 sec
        if (textTimer>=0f){
            textTimer -= delta;
            font.draw(game.getSpriteBatch(), "+10", Gdx.graphics.getWidth() / 2 - 100, Gdx.graphics.getHeight() / 2);
        }

//        if (game.collisionCheck(game.getPlayer(), game.getTime().getMazeRectangle())) {
//            textTimer = 2f;
//            textTimer -= delta;
//            font.draw(game.getSpriteBatch(), "+10s", Gdx.graphics.getWidth() / 2 - 100, Gdx.graphics.getHeight() / 2);
//        }

        //  Total time to complete the Level
        if (!timeUp && !game.isPaused()) {
            game.setGameTime(game.getGameTime() - delta);

            if (game.getGameTime() <= 0) {
                timeUp = true;
                game.setGameTime(0); // Prevent negative time display
                timeUpCounter = 5f; // Start the 5-second counter
            }
        }
        else if (timeUp) {
            timeUpCounter -= delta;
            if (timeUpCounter <= 0) {
                showMainMenuButton = false;
            }
        }

        // Display the "Time Up" message if time has run out
        if (showMainMenuButton) {
            font.draw(game.getSpriteBatch(), "Time's Up!, lost 1 star!", Gdx.graphics.getWidth() / 2 - 100, Gdx.graphics.getHeight() / 2);
        }
        else {
            // Display remaining time
            font.draw(game.getSpriteBatch(), "Time: " + (int) game.getGameTime(), 10, Gdx.graphics.getHeight() - 100);
        }

        // Render Score
        font.draw(game.getSpriteBatch(), "Score: " + game.getScore(), 10, Gdx.graphics.getHeight() - 140);

        // Render health as full, half, and empty hearts
        font.draw(game.getSpriteBatch(), "Health: ", 10, Gdx.graphics.getHeight() - 10);

        int fullHearts = game.gethealth() / 2;  // Number of full hearts
        int halfHearts = game.gethealth() % 2;  // Half a heart if the remainder is 1

        // Render full hearts
        for (int i = 0; i < fullHearts; i++) {
            game.getSpriteBatch().draw(fullHeartIcon, 140 + (i * 50), Gdx.graphics.getHeight() - 35, 30, 30);
        }

        // Render half heart if health is odd
        if (halfHearts == 1) {
            game.getSpriteBatch().draw(halfHeartIcon, 140 + (fullHearts * 50), Gdx.graphics.getHeight() - 35, 30, 30);
        }

        // Render empty hearts
        for (int i = fullHearts + halfHearts; i < 3; i++) {  // Max 3 hearts
            game.getSpriteBatch().draw(emptyHeartIcon, 140 + (i * 50), Gdx.graphics.getHeight() - 35, 30, 30);
        }


        // Display the remaining sprint time using flash images

        if (game.getPlayer().getSprintClock() >= 202) {
            game.getSpriteBatch().draw(game.getInfiniteFlash(), 130, Gdx.graphics.getHeight() - 220, 48, 48);
        }
        else if (game.getPlayer().getSprintClock() >= 160) {
            game.getSpriteBatch().draw(flash100Icon, 130, Gdx.graphics.getHeight() - 220, 48, 48);
        }
        else if (game.getPlayer().getSprintClock() > 120) {
            game.getSpriteBatch().draw(flash75Icon, 130, Gdx.graphics.getHeight() - 220, 48, 48);
        }
        else if (game.getPlayer().getSprintClock() > 80) {
            game.getSpriteBatch().draw(flash50Icon, 130, Gdx.graphics.getHeight() - 220, 48, 48);
        }
        else if (game.getPlayer().getSprintClock() > 40) {
            game.getSpriteBatch().draw(flash25Icon, 130, Gdx.graphics.getHeight() - 220, 48, 48);
        }
        else {
            game.getSpriteBatch().draw(flash0Icon, 130, Gdx.graphics.getHeight() - 220, 48, 48);
        }


        // Add text "Sprint "
        font.draw(game.getSpriteBatch(), "Sprint:", 10, Gdx.graphics.getHeight() - 180);

        // Render the key count text
        keys = keyCollected ? 1 : 0;

        font.draw(game.getSpriteBatch(), "Key:", 10, Gdx.graphics.getHeight() - 55);
        for (int i = 0; i < 1; i++) {
            if (i < keys) {
                game.getSpriteBatch().draw(keyIcon, 120 + (i * 50), Gdx.graphics.getHeight() - 90, 48, 48);
            } else {
                game.getSpriteBatch().draw(keyBef, 120 + (i * 50), Gdx.graphics.getHeight() - 90, 48, 48);
            }
        }

        if(keyCollected) {
            timeSinceCollection++;
            if (timeSinceCollection < 150) {
                cameraState = CameraState.SHOW_EXIT;
                game.setPaused(true);
                game.getPlayer().stopMovement();
                eventPause = true;
            } else if (timeSinceCollection == 150) {
                transitionTriggered = false;
            } else if(timeSinceCollection > 150 && timeSinceCollection < 300) {

                cameraState = CameraState.RETURN_TO_PLAYER;
                font.draw(game.getSpriteBatch(), "NEW EVENT", Gdx.graphics.getWidth() / 2 - 100, Gdx.graphics.getHeight() / 2);
                font.draw(game.getSpriteBatch(), currentEvent.EventInfo(), Gdx.graphics.getWidth() / 2 - 100, Gdx.graphics.getHeight() / 2 - 50);
            }
            else if (timeSinceCollection == 300){
                cameraState = CameraState.FOLLOW_PLAYER;
                game.setPaused(false);
                game.getPlayer().startMovement();
                eventPause = false;
            }
        }

        if(game.isPaused() && !eventPause){
            font.draw(game.getSpriteBatch(), "Game Paused", Gdx.graphics.getWidth() / 2 - 100, Gdx.graphics.getHeight() / 2);
            font.draw(game.getSpriteBatch(), "Press ESC to Resume", Gdx.graphics.getWidth() / 2 - 100, Gdx.graphics.getHeight() / 2 - 50);

        }
        if(completeTimer == 1) game.setPaused(true);

        // Switch back to the game world rendering matrix

        currentEvent.timerBomb(game);

        game.getSpriteBatch().end();
    }

    public boolean Won(){
        return Won;
    }

    public boolean Lost(){
        return Lost;
    }

    private void updateCamera(float delta) {
        // Calculate map bounds (bounding box)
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

        float halfViewportWidth = camera.viewportWidth / 5;
        float halfViewportHeight = camera.viewportHeight / 5;

        switch (cameraState) {
            case FOLLOW_PLAYER:
                // Get player position
                float playerX = game.getPlayer().getX();
                float playerY = game.getPlayer().getY();

                // Clamp camera to stay inside the map bounds
                if((MathUtils.clamp(playerX, minX + halfViewportWidth, maxX - halfViewportWidth) > 0) && (MathUtils.clamp(playerY, minY + halfViewportHeight, maxY - halfViewportHeight) > 0)) {
                    cameraX = MathUtils.clamp(playerX, minX + halfViewportWidth, maxX - halfViewportWidth);
                    cameraY = MathUtils.clamp(playerY, minY + halfViewportHeight, maxY - halfViewportHeight);
                }

                // Update camera position
                camera.position.set(cameraX, cameraY, 0);
                camera.update();
                break;

            case SHOW_EXIT:
                if (!transitionTriggered) {
                    // Set up the transition to the exit
                    cameraTransitionTimer = 0; // Reset the timer
                    transitionTriggered = true;

                    // Find the exit position
                    for (Map.Entry<Map.Entry<Integer, Integer>, Integer> entry : game.getMazeLayout().entrySet()) {
                        if (entry.getValue() == 2) { // 2 represents the exit tile
                            int exitX = entry.getKey().getKey() * 64;
                            int exitY = entry.getKey().getValue() * 64;
                            targetPosition.set(exitX, exitY);
                            break;
                        }
                    }
                }

                // Smoothly move the camera to the exit
                cameraTransitionTimer += delta;
                float progressToExit = MathUtils.clamp(cameraTransitionTimer / TRANSITION_DURATION, 0, 1);

                camera.position.x = MathUtils.lerp(camera.position.x, targetPosition.x, progressToExit);
                camera.position.y = MathUtils.lerp(camera.position.y, targetPosition.y, progressToExit);

                camera.update();

                // Transition complete
                if (progressToExit >= 1f) {
                    cameraState = CameraState.RETURN_TO_PLAYER;
                    transitionTriggered = false; // Prepare for the next transition
                }
                break;

            case RETURN_TO_PLAYER:
                if (!transitionTriggered) {
                    // Set up the transition back to the player
                    cameraTransitionTimer = 0;
                    transitionTriggered = true;
                }

                // Smoothly move the camera back to the player
                cameraTransitionTimer += delta;
                float progressToPlayer = MathUtils.clamp(cameraTransitionTimer / TRANSITION_DURATION, 0, 1);

                float returnX = MathUtils.clamp(game.getPlayer().getX(), minX + halfViewportWidth, maxX - halfViewportWidth);
                float returnY = MathUtils.clamp(game.getPlayer().getY(), minY + halfViewportHeight, maxY - halfViewportHeight);

                camera.position.x = MathUtils.lerp(camera.position.x, returnX, progressToPlayer);
                camera.position.y = MathUtils.lerp(camera.position.y, returnY, progressToPlayer);

                camera.update();

                // Transition complete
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
        minimap.resize(null); // No viewport needed unless explicitly managed

    }

    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }

    @Override
    public void show() {
        if(!game.isMusicMuted()) game.playGameMusic(); // Play game music
    }

    @Override
    public void hide() {
        game.stopAllMusic(); // Stop music when leaving the screen
    }

    @Override
    public void dispose() {

        camera.setToOrtho(false);
        minimap.dispose();

    }

    public float getTextTimer() {
        return textTimer;
    }

    public void setTextTimer(float textTimer) {
        this.textTimer = textTimer;
    }

    private String getMusicButtonText() {
        return game.isMusicMuted() ? "Unmute Music" : "Mute Music";
    }
}




enum CameraState {
    FOLLOW_PLAYER,
    SHOW_EXIT,
    RETURN_TO_PLAYER
}
