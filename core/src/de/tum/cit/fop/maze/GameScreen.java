package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.ScreenUtils;

import java.util.Map;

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





    private final BitmapFont font;
    private final Rectangle hitboxTest;
    private boolean Won = false;
    private boolean Lost = false;
    private Map<Map.Entry<Integer, Integer>, Integer> levelData;

    private int minX;
    private int minY;
    private int maxX;
    private int maxY;

    private Collectables keyItem;  // Declare the key item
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



    private Collectables scoreItem1;  // Declare the first score item
    private Collectables scoreItem2;  // Declare the second score item
    private Collectables scoreItem3;  // Declare the third score item
    private boolean scoreItem1Collected = false;  // Track if the first score item has been collected
    private boolean scoreItem2Collected = false;  // Track if the second score item has been collected
    private boolean scoreItem3Collected = false;  // Track if the third score item has been collected

    private TextureRegion scItem1;
    private TextureRegion scItem2;
    private TextureRegion scItem3;
    private int score = 0;  // Persistent score count


    private TextureRegion infiniteFlash;
    private TextureRegion flash100Icon;
    private TextureRegion flash75Icon;
    private TextureRegion flash50Icon;
    private TextureRegion flash25Icon;
    private TextureRegion flash0Icon;

//    private PauseMenu pauseMenu;

    private float barHeight = 80;  // Height of the floating bar

    public float sinusInput = 0f;

    // Timer for level completion
    private float levelTime = 90f; // 2 minutes in seconds
    private boolean timeUp = false; // Flag to control message display
    private float timeUpCounter = 0f; // Timer for showing the message
    private boolean showMainMenuButton = false; // Flag to control the button visibility
    private boolean eventPause = false;


    //power up initial
    public int initialPower = 0;

    // Add these variables at the top of your class
    private boolean canSprint = false;
    private float sprintTimer = 0f;
    private final float maxSprintDuration = 5f;// Sprint lasts for 10 seconds
    private int timeSinceCollection;

//    private int health = 4; // 2 full hearts (4 half-heart units)
    private TextureRegion fullHeartIcon;
    private TextureRegion halfHeartIcon;
    private TextureRegion emptyHeartIcon;



    public GameScreen(MazeRunnerGame game, String levelFile) {
        this.game = game;

        camera = new OrthographicCamera();
        guiCamera = new OrthographicCamera();
        guiCamera.setToOrtho(false, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());

        camera.setToOrtho(false);
        camera.zoom = 0.3f;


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


        // Create the texture for the score item
        Texture scItem1Texture = new Texture("oval_item.png");
        scItem1 = new TextureRegion(scItem1Texture);
        scoreItem1 = new Collectables(300,500, scItem1,false);

        Texture scItem2Texture = new Texture("circle_item.png");
        scItem2 = new TextureRegion(scItem2Texture);
        scoreItem2 = new Collectables(250,750, scItem2,false);

        Texture scItem3Texture = new Texture("square_item.png");
        scItem3 = new TextureRegion(scItem3Texture);
        scoreItem3 = new Collectables(500,300, scItem3,false);


        //rendering the time item on maze
        Texture timeTexture = new Texture("time.png");
        TextureRegion timeRegion = new TextureRegion(timeTexture);
        timeItem = new Collectables(128, 640, timeRegion, true);
        timeCollected = false;


        //rendering the key on maze
        Texture keyTexture = new Texture("key.png");
        TextureRegion keyRegion = new TextureRegion(keyTexture);
        keyItem = new Collectables(64, 640, keyRegion, true);
        keyCollected = false;
        soundEffects = new SoundEffects();

        //rendering flash on maze
        Texture flashTexture = new Texture("flash_powerup.png");
         infiniteFlash = new TextureRegion(flashTexture);
        flashItem = new Collectables(64, 440, infiniteFlash, false);

        // Initialize the flash textures in the constructor
        Texture flash100Texture = new Texture("flash_100%.png");
        flash100Icon = new TextureRegion(flash100Texture);

        Texture flash75Texture = new Texture("flash_75%.png");
        flash75Icon = new TextureRegion(flash75Texture);

        Texture flash50Texture = new Texture("flash_50%.png");
        flash50Icon = new TextureRegion(flash50Texture);

        Texture flash25Texture = new Texture("flash_25%.png");
        flash25Icon = new TextureRegion(flash25Texture);

        Texture flash0Texture = new Texture("flash_0%.png");
        flash0Icon = new TextureRegion(flash0Texture);

        // Initialize health and lives
//        lives = 3; // Set initial lives to 1
        game.setHealth(4); // 2 half-hearts = 1 full heart (adjust according to your health system)

        // Initialize full heart texture
        Texture fullHeartTexture = new Texture("heart_full.png");
        fullHeartIcon = new TextureRegion(fullHeartTexture);

        // Initialize half heart texture
        Texture halfHeartTexture = new Texture("heart_half.png");
        halfHeartIcon = new TextureRegion(halfHeartTexture);

        // Initialize empty heart texture
        Texture emptyHeartTexture = new Texture("heart_empty.png");
        emptyHeartIcon = new TextureRegion(emptyHeartTexture);


        //rendering the heart on maze
        Texture lifeTexture = new Texture("heart_full.png");
        TextureRegion lifeRegion = new TextureRegion(lifeTexture);
        lifeItem = new Collectables(400, 750, lifeRegion, false, true);

        //rendering

        //rendering key icon on the Bar below
        Texture keyIconTexture = new Texture("key.png");
        keyIcon = new TextureRegion(keyIconTexture);
        Texture keyIconBef = new Texture("key_bef.png");
        keyBef = new TextureRegion(keyIconBef);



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
        levelTime = 100f; // Reset timer to 2 minutes
        timeUp = false;
        timeUpCounter = 0f;
        showMainMenuButton = false;
        currentEvent = new Event();


        // Reload level data
        levelData = LevelLoader.loadLevel(game.getFilename()); // Reload level from file
        game.setMazeLayout(levelData);
        game.loadAllMazeElements(); // Reload all game elements (e.g., enemies, traps, collectibles)

        // Reinitialize key and life items
        Texture keyTexture = new Texture("key.png");
        TextureRegion keyRegion = new TextureRegion(keyTexture);
        keyItem = new Collectables(64, 640, keyRegion, true);

        Texture lifeTexture = new Texture("heart_full.png");
        TextureRegion lifeRegion = new TextureRegion(lifeTexture);
        lifeItem = new Collectables(400, 750, lifeRegion, false, true);
    }

    /**
     * Checks if the level was completed on time.
     *
     * @return true if the level was completed within the time limit, false otherwise.
     */
    public boolean isCompletedOnTime() {
        return levelTime > 0; // Level completed with time remaining.
    }



    @Override
    public void render(float delta) {



        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.setPaused(!game.isPaused());
            game.getPlayer().setCanMove(!game.isPaused());

        }

        // In your game's render method
//        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
//            game.setPaused(!game.isPaused());
//            game.getPlayer().setCanMove(!game.isPaused());
//
//            if (game.isPaused()) {
//                pauseMenu.show();
//            } else {
//                pauseMenu.hide();
//            }
//        }
//
//        if (game.isPaused()) {
//            // Render pause menu
//            pauseMenu.getStage().draw();
//        }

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

       /* if (keyCollected && !hasShownExit && cameraState == CameraState.FOLLOW_PLAYER) {
            cameraState = CameraState.SHOW_EXIT;
            targetPosition.set(game.getExitPosition().x, game.getExitPosition().y);
            hasShownExit = true; // Mark that the exit has been showcased
        }

        // Check if the player reaches the exit and transition to the You Win screen
        if (cameraState == CameraState.FOLLOW_PLAYER &&
                game.collisionCheck(game.getPlayer(), game.getExitBounds())) {
            game.setScreen(new YouWin(game)); // Transition to You Win screen
            return; // Stop further rendering
        }

        if (Gdx.input.isKeyPressed(Input.Keys.Z)) {
            camera.zoom = Math.max(0.5f, camera.zoom - 0.02f); // Zoom in
        }
        if (Gdx.input.isKeyPressed(Input.Keys.X)) {
            camera.zoom = Math.min(2.0f, camera.zoom + 0.02f); // Zoom out
        }

        */
        // Ensure the camera is updated after zoom changes


        // Clamp the camera position within the bounds



        game.getSpriteBatch().begin();


        for (Map.Entry<Map.Entry<Integer, Integer>, Integer> entry : game.getMazeLayout().entrySet()) {
            if (entry.getValue() == 6 ||entry.getValue() == 4||entry.getValue() == 5||entry.getValue() == 1||entry.getValue() == 2) { // 6 represents the floor
                int x = entry.getKey().getKey() * 64;
                int y = entry.getKey().getValue() * 64;
                game.getSpriteBatch().draw(game.getFloorRegion(), x, y, 64, 64);
            }
        }


        if (!game.isPaused()) {
            game.allCollisionCheck(delta);
            game.attackCheck();
            game.renderAllElements(game.getSpriteBatch(), delta);


            // game.getSpriteBatch().draw(new Texture("test.png"), game.getTestShadow().getX(), game.getTestShadow().getY(), 64, 64);


        }
        else {
            game.getPlayer().stopMovement();
            game.renderAllElements(game.getSpriteBatch(), 0);
        }

        if (game.getPlayer().isDead()){
            game.getPlayer().stopMovement();
        }

        if(keyCollected) {
            if (timeSinceCollection > 50) {
                for (AnimatedMazeObj animatedMazeObj : game.getAnimatedMazeObjs()) {
                    animatedMazeObj.trigger(delta);
                    animatedMazeObj.deactivateHitbox();
                }
            }
            if(timeSinceCollection > 300) currentEvent.eventHandler(game, delta);
        }
        game.renderAllElements(game.getSpriteBatch(), delta);
       //game.hitboxTesting(game.getSpriteBatch()); // activate if you want to test out hitboxes


        if (!keyCollected) {
            keyItem.render(game.getSpriteBatch());
        }

        if (!lifeCollected) {
            lifeItem.render(game.getSpriteBatch());
        }

        if (game.collisionCheck(game.getPlayer(), keyItem.getMazeRectangle()) && !keyCollected) {
            keyCollected = true;
            keys++;
        }


        if (game.collisionCheck(game.getPlayer(), lifeItem.getMazeRectangle()) && !lifeCollected) {
            lifeCollected = true;
            lives++;  // Increase lives
            game.setHealth(Math.min(6, game.gethealth()) + 2);  // Increment health by 2 (for full heart)
        }


        // Render the flash item if it has not been collected
        if (!flashCollected) {
            flashItem.render(game.getSpriteBatch());
        }

        // Check if the player collects the flash item
        if (game.collisionCheck(game.getPlayer(), flashItem.getMazeRectangle()) && !flashItem.isCollected()) {
            flashCollected =true; // Mark flash item as collected
            initialPower += 1; // Increase the power-up count
        }

        if (!timeCollected) {
            timeItem.render(game.getSpriteBatch());
        }

        if (game.collisionCheck(game.getPlayer(), timeItem.getMazeRectangle()) && !timeCollected) {
            timeCollected = true;
            levelTime += 10; // Add 10 seconds to the remaining time
        }

        //check collision of score items with player
        if (!scoreItem1Collected){
            scoreItem1.render(game.getSpriteBatch());
        }

        if (game.collisionCheck(game.getPlayer(), scoreItem1.getMazeRectangle()) && !scoreItem1Collected) {
            scoreItem1Collected = true;
            score += 100;
        }

        if (!scoreItem2Collected){
            scoreItem2.render(game.getSpriteBatch());
        }
        if (game.collisionCheck(game.getPlayer(), scoreItem2.getMazeRectangle())) {
            scoreItem2Collected = true;
            score += 100;
        }

        if (!scoreItem3Collected){
            scoreItem3.render(game.getSpriteBatch());
        }
        if (game.collisionCheck(game.getPlayer(), scoreItem3.getMazeRectangle())) {
            scoreItem3Collected = true;
            score += 100;
        }


        // Check if the player collects the flash item
      /*  if (game.collisionCheck(game.getPlayer(), flashItem.getMazeRectangle()) && !flashItem.isCollected()) {
            flashCollected = true; // Mark flash item as collected
            canSprint = true;      // Enable sprinting
            sprintTimer = maxSprintDuration; // Set sprint time, but it won't start decreasing yet
        }

        // Sprinting logic: Timer only decreases when Shift is pressed
        if (Gdx.input.isKeyPressed(Input.Keys.SHIFT_LEFT) && canSprint && sprintTimer > 0) {
            game.getPlayer().move(delta * 1.5f);  // Sprint speed
            sprintTimer -= delta;              // Decrease timer while sprinting
            if (sprintTimer <= 0) {
                canSprint = false;             // Disable sprinting when time runs out
                sprintTimer = 0;               // Prevent negative values
            }
        } else {
            game.getPlayer().move(delta * 0.5f);  // Normal speed
        } */

        updateCamera(delta);
        game.getSpriteBatch().end();
        game.getSpriteBatch().setProjectionMatrix(guiCamera.combined);
        game.getSpriteBatch().begin();


        //  Total time to complete the Level
        if (!timeUp && !game.isPaused()) {
            levelTime -= delta;
            if (levelTime <= 0) {
                timeUp = true;
                levelTime = 0; // Prevent negative time display
                timeUpCounter = 5f; // Start the 5-second counter
            }
        } else {
            // Stop player movement when time is up
            game.getPlayer().stopMovement();
            timeUpCounter -= delta;
            if (timeUpCounter <= 0) {
                showMainMenuButton = true;
            }
        }

        // Display the "Time Up" message if time has run out
        if (timeUp) {
            font.draw(game.getSpriteBatch(), "Time's Up!", Gdx.graphics.getWidth() / 2 - 100, Gdx.graphics.getHeight() / 2);

            if (showMainMenuButton) {
                // Draw a simple button (for demo purposes, a rectangle)
                font.draw(game.getSpriteBatch(), "Main Menu", Gdx.graphics.getWidth() / 2 - 70, Gdx.graphics.getHeight() / 2 - 50);

                // Check if the user clicks the button
                if (Gdx.input.justTouched()) {
                    game.goToMenu();  // Go to main menu if clicked
                }
            }
        }
        else {
            // Display remaining time
            font.draw(game.getSpriteBatch(), "Time: " + (int) levelTime, 10, Gdx.graphics.getHeight() - 100);
        }

        // Render Score
        font.draw(game.getSpriteBatch(), "Score: " + score, 10, Gdx.graphics.getHeight() - 140);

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
        if (flashCollected) {
            sprintTimer+= delta;
            if(sprintTimer < 10f) {
                game.getPlayer().setSprintPower(true);
                game.getSpriteBatch().draw(infiniteFlash, 130, Gdx.graphics.getHeight() - 220, 48, 48);

            }
            else{
                game.getPlayer().setSprintPower(false);
                flashCollected = false;
                sprintTimer = 0;
            }
        }
        else{
            if (game.getPlayer().getSprintClock() >= 160) {
                game.getSpriteBatch().draw(flash100Icon, 130, Gdx.graphics.getHeight() - 220, 48, 48);
            }
            else if (game.getPlayer().getSprintClock() > 120) {
                game.getSpriteBatch().draw(flash75Icon, 130, Gdx.graphics.getHeight() - 220, 48, 48);
            } else if (game.getPlayer().getSprintClock() > 80) {
                game.getSpriteBatch().draw(flash50Icon, 130, Gdx.graphics.getHeight() - 220, 48, 48);
            } else if (game.getPlayer().getSprintClock() > 40) {
                game.getSpriteBatch().draw(flash25Icon, 130, Gdx.graphics.getHeight() - 220, 48, 48);
            } else {
                game.getSpriteBatch().draw(flash0Icon, 130, Gdx.graphics.getHeight() - 220, 48, 48);
            }

        }

        // Add text "Sprint left"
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
            }
            if(timeSinceCollection > 150 && timeSinceCollection < 300) {
                cameraState = CameraState.FOLLOW_PLAYER;
                font.draw(game.getSpriteBatch(), "NEW EVENT", Gdx.graphics.getWidth() / 2 - 100, Gdx.graphics.getHeight() / 2);
                font.draw(game.getSpriteBatch(), currentEvent.EventInfo(), Gdx.graphics.getWidth() / 2 - 100, Gdx.graphics.getHeight() / 2 - 50);
            }
            else if (timeSinceCollection == 300){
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


//        game.renderAllElements(game.getSpriteBatch(), delta);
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

        switch (cameraState) {
            case FOLLOW_PLAYER:
                camera.position.set(game.getPlayer().position.x, game.getPlayer().position.y, 0);
                break;

            case SHOW_EXIT:
                if (!transitionTriggered) {
                    cameraTransitionTimer = 0; // Reset timer when entering this state
                    transitionTriggered = true;
                }

                cameraTransitionTimer += delta/2;
                float progressToExit = (cameraTransitionTimer / TRANSITION_DURATION);
                if(progressToExit > 1f) progressToExit = 1f;

                // Smoothly move camera towards exit door
                camera.position.x = MathUtils.lerp(camera.position.x, targetPosition.x, progressToExit);
                camera.position.y = MathUtils.lerp(camera.position.y, targetPosition.y, progressToExit);

                // Transition complete
                if (progressToExit == 1f) {
                    cameraState = CameraState.FOLLOW_PLAYER;
                    cameraTransitionTimer = 0;
                    targetPosition.set(game.getPlayer().getX(), game.getPlayer().getY()); // Set target back to player
                    transitionTriggered = false;
                }
                break;
        }

        camera.update(); // Apply changes to the camera
    }




    @Override
    public void resize(int width, int height) {
        camera.setToOrtho(false);
    }

    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }

    @Override
    public void show() {
    }

    @Override
    public void hide() {
    }

    @Override
    public void dispose() {
        soundEffects.dispose();
    }
}



enum CameraState {
    FOLLOW_PLAYER,
    SHOW_EXIT,
    RETURN_TO_PLAYER
}



