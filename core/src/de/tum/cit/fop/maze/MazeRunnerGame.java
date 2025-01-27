package de.tum.cit.fop.maze;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Array;
import games.spooky.gdx.nativefilechooser.NativeFileChooser;

import java.util.*;

/**
 * The MazeRunnerGame class represents the core of the Maze Runner game.
 * It manages the screens and global resources like SpriteBatch and Skin.
 */
public class MazeRunnerGame extends Game {
    // Screens
    private MenuScreen menuScreen;
    private GameScreen gameScreen;

    // Sprite Batch for rendering
    private SpriteBatch spriteBatch;
    private MazeObjects Wall;
    private MazeObjects Floor;
    private Trap trap;

    // UI Skin
    private Skin skin;
    private Player templatePlayer;
    private Player activePlayer;
    private Rectangle bounds;
    private Vector2 exitPosition;
    private Rectangle exitBounds;
    private Array<TextureRegion> hearts;
    private TextureRegion fullhearts;
    private TextureRegion emptyhearts;
    private Map<Map.Entry<Integer, Integer>, Integer> mazeLayout;
    private List<Character> characters;
    private List<MazeObjects> objects;
    private ShapeRenderer rectRenderer;
    private Array<AnimatedMazeObj> animatedMazeObjs;
    private Collectables keyItem;  // Declare the key item
    private float gameTime;

    private int Score = 0;
    private float scoreTimer = 0f; // Tracks time for score increment


    // Character animation downwards
    private Texture jungleWalls;
    private SoundEffects sound;
    private TextureRegion wallRegion;
    private TextureRegion floorRegion;
    private TextureRegion floorRegion2;
    private TextureRegion trapRegion;
    private TextureRegion keyRegion;
    private TextureRegion explosionRegion;

    private TextureRegion closedGateRegion;
    private Animation<TextureRegion> doorAnimation;
    private  Animation<TextureRegion> explosionAnimation;

    private Animation<TextureRegion> trapAnimation;
    private Music backgroundMusic;
    private Music MenuSong;
    private Music LoseMusic;
    private Music WinMusic;
    private Music MonkeySound;

    private Shadow testShadow;
    private String Filename;
    private boolean isMusicMuted = false; // Global mute state
    private boolean isPaused;

    private int health;
    private TextureRegion timeRegion;
    private TextureRegion infiniteFlash;
    private TextureRegion lifeRegion;
    private TextureRegion scItem1;
    private TextureRegion scItem2;
    private TextureRegion scItem3;
    private final char[] powerUpList = {'f', 'h', 'h', 't', 's', 's', 's', 'c', 'c', 'c', 'c', 'd'};


    /**
     * Constructor for MazeRunnerGame.
     *
     * @param fileChooser The file chooser for the game, typically used in desktop environment.
     */
    public MazeRunnerGame(NativeFileChooser fileChooser) {
        super();

    }

    /**
     * Called when the game is created. Initializes the SpriteBatch and Skin.
     */
    @Override
    public void create() {
        spriteBatch = new SpriteBatch(); // Create SpriteBatch
        jungleWalls = new Texture(Gdx.files.internal("Jungle_walls.png"));
        skin = new Skin(Gdx.files.internal("craft/craftacular-ui.json")); // Load UI skin
        hearts = new Array<>();
        templatePlayer = new Player();
        activePlayer = new Player(); // Initialize the active player
        testShadow = new Shadow(0,0);

        testShadow.loadWalkAnimations();
        templatePlayer.loadWalkAnimations();
        templatePlayer.loadAttackAnimations();
        objects = new ArrayList<>();
        animatedMazeObjs = new Array<>();
        characters = new ArrayList<>();
        rectRenderer = new ShapeRenderer();
        keyRegion = new TextureRegion(new Texture(Gdx.files.internal("key.png")));
        exitPosition = new Vector2();
        exitBounds = new Rectangle();
        isPaused = false;


        sound = new SoundEffects();


        loadCollectibleTexture();
        loadWallTextures();
        loadAnimatedTextures();

        // Initialize background music
        backgroundMusic = Gdx.audio.newMusic(Gdx.files.internal("sunshineskirmish.mp3"));
        MenuSong = Gdx.audio.newMusic(Gdx.files.internal("adventuring_song.mp3"));
        MonkeySound = Gdx.audio.newMusic(Gdx.files.internal("Monkey.mp3"));
        LoseMusic = Gdx.audio.newMusic(Gdx.files.internal("Lose.mp3"));
        WinMusic = Gdx.audio.newMusic(Gdx.files.internal("Win.mp3"));
        

        // Set SplashScreen as the initial screen
        this.setScreen(new SplashScreen(this));

    }

    // ...

    /** Stops all music tracks. */
    public void stopAllMusic() {
        if (backgroundMusic.isPlaying()) backgroundMusic.stop();
        if (MenuSong.isPlaying()) MenuSong.stop();
        if (LoseMusic.isPlaying()) LoseMusic.stop();
        if (WinMusic.isPlaying()) WinMusic.stop();
        if (MonkeySound.isPlaying()) MonkeySound.stop();
    }

    /** Plays the game background music. */
    public void playGameMusic() {
        stopAllMusic();
        backgroundMusic.setLooping(true);
        backgroundMusic.setVolume(0.1f);
        backgroundMusic.play();
    }

    /** Plays the menu music. */
    public void playMenuMusic() {
        stopAllMusic();
        MenuSong.setLooping(true);
        MenuSong.setVolume(0.1f);
        MenuSong.play();
    }

    /** Plays the lose music with the monkey laugh. */
    public void playLoseMusicWithMonkey() {
        stopAllMusic();
        MonkeySound.play();
        MonkeySound.setOnCompletionListener(music -> {
            LoseMusic.setLooping(true);
            LoseMusic.setVolume(0.2f);
            LoseMusic.play();
        });
    }

    /** Plays the win music. */
    public void playWinMusic() {
        stopAllMusic();
        WinMusic.setLooping(true);
        WinMusic.setVolume(1f);
        WinMusic.play();
    }


    public void toggleMusic() {
        if (isMusicMuted) {
            backgroundMusic.play();
        } else {
            backgroundMusic.stop();
        }
        isMusicMuted = !isMusicMuted;
    }

    /**
     * Switches to the menu screen.
     */
    public void goToMenu() {
        this.setScreen(new MenuScreen(this)); // Set the current screen to MenuScreen
        if (gameScreen != null) {
            gameScreen.dispose(); // Dispose the game screen if it exists
            gameScreen = null;
        }
        sound.stopWalkingSound(); // Stop walking sound

        // Stop background music and play menu music

        backgroundMusic.stop();
        MenuSong.setLooping(true);
        MenuSong.setVolume(0.1f); // Adjust the volume as needed
        MenuSong.play();
        stopAllMusic();
        playMenuMusic();
    }

    // MazeRunnerGame.java
    public void goToYouLose() {
        stopAllMusic();
        playLoseMusicWithMonkey();
        this.setScreen(new YouLose(this));
    }

    /**
     * Switches to the game screen.
     */
    public void goToGame() {
        if(Filename == null){
            Filename = "maps/Level-1.properties";
            this.setScreen(new Intro(this));

        }
        else this.setScreen(new GameScreen(this,Filename));
         // Set the current screen to GameScreen
        if (menuScreen != null) {
            menuScreen.dispose(); // Dispose the menu screen if it exists
            menuScreen = null;
        }
        sound.stopWalkingSound();

        MenuSong.stop();
        backgroundMusic.setLooping(true);
        backgroundMusic.setVolume(0.1f); // Adjust the volume as needed
        backgroundMusic.play();
    }

    public void goToYouWin() {
        stopAllMusic();
        playWinMusic();
        this.setScreen(new YouWin(this));
    }


    public void goToLevel(String levelFile) {
        // Reset player state only if it's not already at default
        if (activePlayer != null && (activePlayer.getLives() < 6 || !activePlayer.canMove)) {
            resetPlayerState();
        }

        // Set the screen to the selected level
        this.setScreen(new GameScreen(this, levelFile));
        setFilename(levelFile); // Store the selected level's filename
    }


    // Resets the player's attributes to the default state
    public void resetPlayerState() {
        activePlayer.setLives(6); // Reset lives
        activePlayer.setPosition(0, 0); // Reset position
        activePlayer.setIFrames(0); // Clear invincibility frames
        activePlayer.startMovement(); // Enable movement
        testShadow.clearPlayerMovement();
        setScore(0);
    }


    //Initialization Methods
    //All of these methods are necesssary for the initial loading of all the textures, assets and the players


    /**
     * Loads the wall animation from the Jungle_Walls.png file.
     */
    private void loadWallTextures() {

        wallRegion = new TextureRegion((jungleWalls), 22 * 4, 44, 22, 22);
        floorRegion = new TextureRegion((jungleWalls), 22 * 5, 44, 22, 22);
        floorRegion2 = new TextureRegion((jungleWalls), 22 * 7, 22, 22, 22);
        closedGateRegion = new TextureRegion((jungleWalls), 0, 22 * 3, 22, 22);
        trapRegion = new TextureRegion(new Texture(Gdx.files.internal("Spike_Traps.png")));
        explosionRegion = new TextureRegion(new Texture(Gdx.files.internal("explosion.png")));
    }

    private void loadAnimatedTextures() {
        Array<TextureRegion> animatedTrapTextures = new Array<>();
        Array<TextureRegion> animatedGateTextures = new Array<>();
        Array<TextureRegion> animatedExplosionTextures = new Array<>();
        int offset;
        for (int i = 0; i < 8; i++) {
            if (i == 0) offset = 0;
            else offset = 4;
            animatedTrapTextures.add(new TextureRegion(trapRegion, (i * 32) + offset, 0, 32, 32));
            animatedGateTextures.add(new TextureRegion(jungleWalls, i * 22, 3*22, 22, 22));
        }
        for (int i = 0; i < 10; i++) {
            animatedExplosionTextures.add(new TextureRegion(explosionRegion, i * 128, 0, 128, 80));
        }
        trapAnimation = new Animation(0.1f, animatedTrapTextures);
        doorAnimation = new Animation(0.1f, animatedGateTextures);
        explosionAnimation = new Animation<>(0.1f, animatedExplosionTextures);
    }

    private void loadCollectibleTexture() {
        Texture timeTexture = new Texture("time.png");
         timeRegion = new TextureRegion(timeTexture);

        //rendering flash on maze
        Texture flashTexture = new Texture("flash_powerup.png");
        infiniteFlash = new TextureRegion(flashTexture);

        Texture lifeTexture = new Texture("heart_full.png");
        lifeRegion = new TextureRegion(lifeTexture);
        Texture keyTexture = new Texture("key.png");
        TextureRegion keyRegion = new TextureRegion(keyTexture);
        keyItem = new Collectables(64, 640, keyRegion, true);
        Texture fullHeartTexture = new Texture("heart_full.png");
        fullhearts = new TextureRegion(fullHeartTexture);
        Texture scItem1Texture = new Texture("diamond.png");
        scItem1 = new TextureRegion(scItem1Texture);

        Texture scItem2Texture = new Texture("10.png");
        scItem2 = new TextureRegion(scItem2Texture);

        Texture scItem3Texture = new Texture("5.png");
        scItem3 = new TextureRegion(scItem3Texture);
    }

    public boolean collisionCheck(Character character, Rectangle wall) {

        if (character.getHitbox().overlaps(wall)) {
            return true;
        }
        return false;
    }

    public void processQuadrilateralAndAddFloors(Map<Map.Entry<Integer, Integer>, Integer> mazeLayout) {
        // Determine the bounding rectangle of the diagonal
        int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE;

        for (Map.Entry<Map.Entry<Integer, Integer>, Integer> entry : mazeLayout.entrySet()) {
            int x = entry.getKey().getKey();
            int y = entry.getKey().getValue();
            minX = Math.min(minX, x);
            minY = Math.min(minY, y);
            maxX = Math.max(maxX, x);
            maxY = Math.max(maxY, y);
        }

        // Iterate through all cells in the bounding rectangle
        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                Map.Entry<Integer, Integer> currentPoint = new AbstractMap.SimpleEntry<>(x, y);

                // Check if the cell is occupied
                if (!mazeLayout.containsKey(currentPoint) ) {
                    // If unoccupied or marked as wall, add a floor
                    mazeLayout.put(currentPoint, 6); // Example: 6 represents the floor
                }
            }
        }
    }


    public void loadAllMazeElements() {
        activePlayer = templatePlayer;
        objects.clear();
        characters.clear();
        animatedMazeObjs.clear();
        activePlayer.setLives(6);
        gameTime = 90f;

        // Ensure the quadrilateral processing is done
        processQuadrilateralAndAddFloors(mazeLayout);

        for (Map.Entry<Map.Entry<Integer, Integer>, Integer> entry : mazeLayout.entrySet()) {
            Map.Entry<Integer, Integer> position = entry.getKey();
            int value = entry.getValue();

            int column = position.getKey() * 64;
            int row = position.getValue() * 64;

            switch (value) {
                case 0: // Wall
                    objects.add(new MazeObjects(column, row, wallRegion));
                    break;
                case 1: // Entry Point
                    activePlayer.setPosition(column, row);
                    break;
                case 2: // Exit
                    animatedMazeObjs.add(new AnimatedMazeObj(column, row, closedGateRegion, doorAnimation));
                    objects.add(animatedMazeObjs.get(animatedMazeObjs.size - 1));
                    exitPosition.set(column, row);
                    exitBounds.set(exitPosition.x, exitPosition.y, 64, 64);
                    break;
                case 3: // Trap
                    objects.add(new Trap(column, row, trapRegion, trapAnimation));
                    break;
                case 4: // Enemy
                    characters.add(new Enemy(activePlayer, column, row));
                    break;
                case 5: // Collectable
                    keyItem.position.set(column, row);
                    keyItem.setMazeRectangle(column,row);
                    break;
                case 6:
                    char randompower = powerUpList[MathUtils.random(powerUpList.length-1)];
                    if(MathUtils.random(100) > 95) {
                        if (randompower == 'f')
                            objects.add(new Collectables(column, row, infiniteFlash, 'f', false, false));
                        else if (randompower == 'h')
                            objects.add(new Collectables(column, row, fullhearts, 'h', false, false));
                        else if (randompower == 't')
                            objects.add(new Collectables(column, row, timeRegion, 't', false, false));
                        else if (randompower == 's')
                            objects.add(new Collectables(column, row, scItem2, 's', false, false));
                        else if (randompower == 'c')
                            objects.add(new Collectables(column, row, scItem3, 'c', false, false));
                        else if (randompower == 'd')
                            objects.add(new Collectables(column, row, scItem1, 'd', false, false));
                    }
            }
        }

        characters.add(activePlayer);

    }

    public Map<Map.Entry<Integer, Integer>, Integer> getMazeLayout() {
        return mazeLayout;
    }

        //Hitbox and Player behaviour related methods

        //applies collisionCheck to every character in the maze
        public void allCollisionCheck ( float delta){
            for (Character character : characters) {
                boolean check = true;
                for (MazeObjects object : objects) {
                    if ((collisionCheck(character, object.getMazeRectangle()))) {
                        if (character instanceof Player) {
                            if(object instanceof Trap) {
                                Trap trap = (Trap) object;

                                // Only activate the trap if it is not already triggered
                                if (!trap.isTriggered()) {
                                    trap.activate();
                                }

                                // Check if the attack hitbox overlaps with the player
                                if (collisionCheck(character, trap.getAttackRectangle())) {
                                    reduceHealth();
                                    activePlayer.healthChange(-1);
                                }
                            } else if (object instanceof Collectables) {
                                ((Collectables) object).activatePowerup(this);
                            } else check = false;
                        }

                        else{
                            if(!((object instanceof Trap) || (object instanceof Collectables))) check = false;
                        }
                    }
                }
                character.moveSuccess(check);
            }

        }

        public void collectibleCheck(){
        }

    public void renderAllElements(SpriteBatch batch, float delta) {
        for(MazeObjects object : objects){
            if(object instanceof Trap) ((Trap) object).trigger(delta);
            object.render(batch);
        }
            for (Character character : characters) {
                character.move(delta);
                character.render(spriteBatch,delta);
            }

        }

    public void renderPauseMenu(){
        rectRenderer.setProjectionMatrix(spriteBatch.getProjectionMatrix());
        rectRenderer.begin(ShapeRenderer.ShapeType.Filled);
        rectRenderer.setColor(0, 0, 0, 0.5f); // Black with 50% opacity
        rectRenderer.rect(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        rectRenderer.end();
    }



    public void check () {
            boolean collisionDetected;
            for (Map.Entry<Map.Entry<Integer, Integer>, Integer> entry : mazeLayout.entrySet()) {
                Map.Entry<Integer, Integer> position = entry.getKey();
                int value = (int) entry.getValue();

                int column = position.getKey();
                int row = position.getValue();

                MazeObjects wallBounds = new MazeObjects(0, 0, wallRegion);
                if (getPlayer().getHitbox().overlaps(wallBounds.getMazeRectangle())) {
                    collisionDetected = true;
                    break;
                }
            }
        }



    /**
     * Reduces the player's health by half a heart and handles life count and game-over conditions.
     */
    public void reduceHealth() {
        // Decrease health by half a heart (assuming full health is represented as an integer)
        if(!activePlayer.isInvincible())
            setHealth(gethealth() - 1);
        activePlayer.grantInvincibility();

        // If health drops to 0, decrease lives and reset health if lives remain
        if (gethealth() <= 0) {
            activePlayer.healthChange(-1); // Reduce a life
            if (activePlayer.getLives() > 0) {
                // Reset health for the next life (e.g., full health is 6)
                setHealth(6);
            } else {
                // If no lives left, the player is dead
                goToYouLose(); // Switch to the "You Lose" screen
            }
        }
    }


    /**
     * Checks if the player is attacking an enemy or being attacked by one.
     * Handles damage to enemies and the player.
     */
    public void attackCheck() {
        for (Character enemy : characters) {
            if (enemy instanceof Enemy && !enemy.isDead()) {
                // Player attacks enemy
                if (collisionCheck(enemy, activePlayer.getAttackHitbox())) {
                    enemy.healthChange(-1); // Damage the enemy
                    if(enemy.isDead()) {
                        addToScore(20);
//                        gameScreen.setTextTimer(2);
                    }
                }

                // Enemy attacks player
                if (collisionCheck(activePlayer, enemy.getHitbox()) && !enemy.isDead()) {
                    activePlayer.healthChange(-1);
                    reduceHealth(); // Reduce player's health by half a heart
                }
            }
        }
    }


    //Testing-related methods
        //Not important for final code, made to debug some stuff


        //represents hitboxes with red boxes
        public void hitboxTesting (SpriteBatch batch){
            rectRenderer.setProjectionMatrix(batch.getProjectionMatrix());
            rectRenderer.begin(ShapeRenderer.ShapeType.Line);
            rectRenderer.setColor(255f, 0f, 0f, 0.5f);
            rectRenderer.rect(activePlayer.getAttackHitbox().x, activePlayer.getAttackHitbox().y, activePlayer.getAttackHitbox().width, activePlayer.getAttackHitbox().height);

            for (Character character : characters) {
                rectRenderer.rect(character.getHitbox().x, character.getHitbox().y, character.getHitbox().width, character.getHitbox().height);
            }
        }


        /**
         * Cleans up resources when the game is disposed.
         * Useful for switching out levels
         */
        @Override
        public void dispose () {
            getScreen().hide(); // Hide the current screen
            getScreen().dispose(); // Dispose the current screen
            spriteBatch.dispose(); // Dispose the spriteBatch
            skin.dispose(); // Dispose the skin
        }


        // All the getters and setters
        public List<Character> getCharacters() {
            return characters;
        }
    public GameScreen getGameScreen() {
        if (getScreen() instanceof GameScreen) {
            return (GameScreen) getScreen();
        }
        return null; // Return null if the current screen is not a GameScreen
    }



    public Skin getSkin () {
            return skin;
        }


        public MazeObjects getJungleWall () {
            return this.Wall;
        }

        public MazeObjects getJungleFloor () {
            return Floor;
        }

        public SpriteBatch getSpriteBatch () {
            return spriteBatch;
        }

        public Vector2 getExitPosition(){
            return exitPosition;
        }
        public Rectangle getExitBounds(){
            return exitBounds;
        }

        public Player getPlayer () {
            return activePlayer;
        }
        public Rectangle getBounds () {
            return bounds;
        }
        public TextureRegion getHeartRegion ( int index){
            return hearts.get(index);
        }
        public void setMazeLayout (Map < Map.Entry < Integer, Integer >, Integer > mazeLayout){
            this.mazeLayout = mazeLayout;
        }
        public TextureRegion getFloorRegion () {
            return floorRegion;
        }
        public TextureRegion getFloorRegion2 () {
            return floorRegion2;
        }
        public Array<AnimatedMazeObj> getAnimatedMazeObjs(){
            return animatedMazeObjs;
        }
    public void setFilename(String filename) {
        Filename = filename;
    }

    public void setHealth(int health) {
        this.health = health;
    }

    public int gethealth() {
        return health;
    }

    public String getFilename() {
        return Filename;
    }
    public boolean isMusicMuted() {
        return isMusicMuted;
    }

    public boolean isPaused() {
        return isPaused;
    }
    public void setPaused (boolean paused) {
            isPaused = paused;
    }

    public ShapeRenderer getRectRenderer() {
        return rectRenderer;
    }

    public Shadow getTestShadow() {
        return testShadow;
    }
    public TextureRegion getInfiniteFlash(){
            return infiniteFlash;
    }
    public Animation<TextureRegion> getExplosionAnimation(){
            return explosionAnimation;
    }
    public Collectables getKey(){
            return keyItem;
    }
    public float getGameTime(){
            return gameTime;
    }
    public void setGameTime(float gameTime){
            this.gameTime = gameTime;
    }

    public int getScore() {
        return Score;
    }

    public void setScore(int score) {
        Score = score;
    }

    public void addToScore(int score){
            Score += score;
    }

    public Music getBackgroundMusic() {
        return backgroundMusic;
    }

    public Music getMenuMusic() {
        return MenuSong;
    }
}