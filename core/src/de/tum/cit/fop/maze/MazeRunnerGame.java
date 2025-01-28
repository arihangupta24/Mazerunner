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
import de.tum.cit.fop.maze.Behaviour.*;
import de.tum.cit.fop.maze.Behaviour.Character;
import de.tum.cit.fop.maze.Miscellaneous.SoundEffects;
import de.tum.cit.fop.maze.Screens.*;
import games.spooky.gdx.nativefilechooser.NativeFileChooser;

import java.util.*;

/**
 * The MazeRunnerGame class represents the core of the Maze Runner game.
 * It manages the screens and global resources like SpriteBatch, Skin, and all the Objects in the maze.
 *
 */
public class MazeRunnerGame extends Game {
    /** Screens **/
    private MenuScreen menuScreen;
    private GameScreen gameScreen;

    /** Sprite Batch for rendering **/
    private SpriteBatch spriteBatch;
    private MazeObjects Wall;
    private MazeObjects Floor;
    private Trap trap;

    /** Main Player **/
    private Skin skin;
    private Player templatePlayer;
    private Player activePlayer;
    private Rectangle bounds;
    private Shadow testShadow;

    /** Maze Layout and object lists **/
    private Vector2 exitPosition;
    private Rectangle exitBounds;
    private Array<TextureRegion> hearts;
    private TextureRegion fullhearts;
    private TextureRegion emptyhearts;
    private Map<Map.Entry<Integer, Integer>, Integer> mazeLayout;
    private List<de.tum.cit.fop.maze.Behaviour.Character> characters;
    private List<MazeObjects> objects;
    private ShapeRenderer rectRenderer;
    private Array<AnimatedMazeObj> animatedMazeObjs;
    private Collectables keyItem;
    private float gameTime;

    private int Score = 0;
    private float scoreTimer = 0f;


    /** Animations for the animated maze objects **/
    private Texture jungleWalls;
    private SoundEffects sound;
    private TextureRegion wallRegion;
    private TextureRegion floorRegion;
    private TextureRegion floorRegion2;
    private TextureRegion trapRegion;
    private TextureRegion keyRegion;
    private TextureRegion explosionRegion;
    private Texture gameBackround;

    private TextureRegion closedGateRegion;
    private Animation<TextureRegion> doorAnimation;
    private  Animation<TextureRegion> explosionAnimation;

    private Animation<TextureRegion> trapAnimation;
    private Music backgroundMusic;
    private Music MenuSong;
    private Music LoseMusic;
    private Music WinMusic;
    private Music MonkeySound;

    private String Filename;
    private boolean isMusicMuted = false;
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
     * Also loads all the necessary textures for the objects and characters of the maze.
     */
    @Override
    public void create() {
        spriteBatch = new SpriteBatch();
        jungleWalls = new Texture(Gdx.files.internal("Jungle_walls.png"));
        gameBackround = new Texture(Gdx.files.internal("backround_game.png"));
        skin = new Skin(Gdx.files.internal("craft/craftacular-ui.json"));
        hearts = new Array<>();
        templatePlayer = new Player();
        activePlayer = new Player();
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
        this.setScreen(new MenuScreen(this));
        if (gameScreen != null) {
            gameScreen.dispose();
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

    public void goToYouLose() {
        stopAllMusic();
        playLoseMusicWithMonkey();
        this.setScreen(new YouLose(this));
    }

    /**
     * Switches to the game screen.
     * If you're playing for the first time, also show the instroduction screen
     */
    public void goToGame() {
        if(Filename == null){
            Filename = "maps/Level-1.properties";
            this.setScreen(new Intro(this));

        }
        else this.setScreen(new GameScreen(this,Filename));
        if (menuScreen != null) {
            menuScreen.dispose();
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


    /**
     * Useful method for the LevelSelector. Loads a specific selected level.
     * @param levelFile
     */
    public void goToLevel(String levelFile) {
        if (activePlayer != null && (activePlayer.getLives() < 6 || !activePlayer.getCanMove())) {
            resetPlayerState();
        }

        this.setScreen(new GameScreen(this, levelFile));
        setFilename(levelFile);
    }



    /**
     * Called when the game starts. Assures that the player is properly initialized at every new attempt
     */
    public void resetPlayerState() {
        activePlayer.setLives(6);
        activePlayer.setPosition(0, 0);
        activePlayer.setIFrames(0);
        activePlayer.startMovement();
        testShadow.clearPlayerMovement();
        setScore(0);
    }



    /**
     * The following methods all are necesssary for the initial loading of all the textures, assets and the players.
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

    /**
     * Essential component for understanding the position of the free paths. Checks for every tile of the maze and, if no value exist for that tile, set it as a floor tile.
     * @param mazeLayout the mazemap, converted from the level.properties file using the LevelLoader class.
     */

    public void processQuadrilateralAndAddFloors(Map<Map.Entry<Integer, Integer>, Integer> mazeLayout) {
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

        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                Map.Entry<Integer, Integer> currentPoint = new AbstractMap.SimpleEntry<>(x, y);

                if (!mazeLayout.containsKey(currentPoint) ) {
                    mazeLayout.put(currentPoint, 6);
                }
            }
        }
    }


    /**
     * Loads all the elements of the map depending on the values of each tile as defined by the level.properties file.
     * After a specific Object is created in the corresponding tile, it is also added to a list for later use.
     * Also, for every floor tile, there is a 5% chance for a power up to appear in that tile.
     */
    public void loadAllMazeElements() {
        activePlayer = templatePlayer;
        objects.clear();
        characters.clear();
        animatedMazeObjs.clear();
        activePlayer.setLives(6);
        gameTime = 90f;

        processQuadrilateralAndAddFloors(mazeLayout);

        for (Map.Entry<Map.Entry<Integer, Integer>, Integer> entry : mazeLayout.entrySet()) {
            Map.Entry<Integer, Integer> position = entry.getKey();
            int value = entry.getValue();

            int column = position.getKey() * 64;
            int row = position.getValue() * 64;

            switch (value) {
                case 0:
                    objects.add(new MazeObjects(column, row, wallRegion));
                    break;
                case 1:
                    activePlayer.setPosition(column, row);
                    break;
                case 2:
                    animatedMazeObjs.add(new AnimatedMazeObj(column, row, closedGateRegion, doorAnimation));
                    objects.add(animatedMazeObjs.get(animatedMazeObjs.size - 1));
                    exitPosition.set(column, row);
                    exitBounds.set(exitPosition.x, exitPosition.y, 64, 64);
                    break;
                case 3:
                    objects.add(new Trap(column, row, trapRegion, trapAnimation));
                    break;
                case 4:
                    characters.add(new Enemy(activePlayer, column, row));
                    break;
                case 5:
                    keyItem.position.set(column, row);
                    keyItem.setMazeRectangle(column,row);
                    break;
                case 6:
                    generateNewPowerups(column, row, 95);
            }
        }

        characters.add(activePlayer);

    }

    public void generateNewPowerups(int column, int row, int chance){
        char randompower = powerUpList[MathUtils.random(powerUpList.length-1)];
        if(MathUtils.random(100) > chance) {
            switch (randompower) {
                case 'f':
                    objects.add(new Collectables(column, row, infiniteFlash, 'f', false, false));
                    break;
                case 'h':
                    objects.add(new Collectables(column, row, fullhearts, 'h', false, false));
                    break;
                case 't':
                    objects.add(new Collectables(column, row, timeRegion, 't', false, false));
                    break;
                case 's':
                    objects.add(new Collectables(column, row, scItem2, 's', false, false));
                    break;
                case 'c':
                    objects.add(new Collectables(column, row, scItem3, 'c', false, false));
                    break;
                case 'd':
                    objects.add(new Collectables(column, row, scItem1, 'd', false, false));
                    break;
            }
        }
    }


    /**
     * Checks if the hitbox of the player collides with a wall.
     * @return true if the collision occurs
     */
    public boolean collisionCheck(de.tum.cit.fop.maze.Behaviour.Character character, Rectangle wall) {

        if (character.getHitbox().overlaps(wall)) {
            return true;
        }
        return false;
    }




    /**
     * Applies the collisioncheck to every character of the maze, checking if it has any collision with the objects of the maze.
     * Depending on the type of object it collides with, a different action is performed:
     * Wall: stop the character from moving in that direction, Trap: activate the trap, PowerUP: activate the powerup (exclusive to player)
     * @param delta the functionality depends on the delta of the game.
     */
    public void allCollisionCheck ( float delta){
        for (de.tum.cit.fop.maze.Behaviour.Character character : characters) {
            boolean check = true;
            for (MazeObjects object : objects) {
                if ((collisionCheck(character, object.getMazeRectangle()))) {
                    if (character instanceof Player) {
                        if(object instanceof Trap) {
                            Trap trap = (Trap) object;

                            /** Only activate the trap if it is not already triggered **/
                            if (!trap.isTriggered()) {
                                trap.activate(this);
                            }

                            /** Check if the attack hitbox overlaps with the player and the damaging hitbox has been triggered **/
                            if (collisionCheck(character, trap.getAttackRectangle())) {
                                reduceHealth();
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


    /**
     * Calls for all the render methods of the characters and MazeObjects.
     *
     * @param batch spritebatch onto which the MazeObjects will be drawn
     * @param delta determines which animation sprite will be rendered
     */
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

    /**
     * Renders a black semi-transparent rectangle in order to show the game is paused.
     */
    public void renderPauseMenu(){
        rectRenderer.setProjectionMatrix(spriteBatch.getProjectionMatrix());
        rectRenderer.begin(ShapeRenderer.ShapeType.Filled);
        rectRenderer.setColor(0, 0, 0, 0.5f);
        rectRenderer.rect(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        rectRenderer.end();
    }



   /* public void check() {         //does anyone need this?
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
 */


    /**
     * Reduces the player's health by half a heart and handles life count and game-over conditions.
     */
    public void reduceHealth() {

        if(!activePlayer.isInvincible())
            setHealth(gethealth() - 1);
        activePlayer.grantInvincibility();


        if (gethealth() <= 0) {
            if (activePlayer.getLives() > 0) {

                setHealth(6);
            } else {
                activePlayer.setLives(0);
                goToYouLose();
            }
        }
    }


    /**
     * Checks if the player is attacking an enemy or being attacked by one.
     * Handles damage to enemies and the player.
     */
    public void attackCheck() {
        for (de.tum.cit.fop.maze.Behaviour.Character enemy : characters) {
            if (enemy instanceof Enemy && !enemy.isDead()) {
                /** Player attacks enemy**/
                if (collisionCheck(enemy, activePlayer.getAttackHitbox())) {
                    enemy.healthChange(-1);
                    if(enemy.isDead()) {
                        addToScore(20);
                    }
                }

                /** Enemy attacks player **/
                if (collisionCheck(activePlayer, enemy.getHitbox()) && !enemy.isDead()) {
                    reduceHealth();
                }
            }
        }
    }



        /**
         * Cleans up resources when the game is disposed.
         * Useful for switching out levels
         */
        @Override
        public void dispose () {
            getScreen().hide();
            getScreen().dispose();
            spriteBatch.dispose();
            skin.dispose();
        }


    /**
     * The following methods are all getters and setters for other classes, primarily gamescreen.
     */


        public List<de.tum.cit.fop.maze.Behaviour.Character> getCharacters() {
            return characters;
        }
    public GameScreen getGameScreen() {
        if (getScreen() instanceof GameScreen) {
            return (GameScreen) getScreen();
        }
        return null;
    }



    public Skin getSkin () {
            return skin;
    }

    public SpriteBatch getSpriteBatch () {
        return spriteBatch;
    }

    public Player getPlayer () {
        return activePlayer;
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

    public SoundEffects getSoundEffects() {
            return sound;
    }

    public Map<Map.Entry<Integer, Integer>, Integer> getMazeLayout() {
        return mazeLayout;
    }

    public Texture getGameBackround() {
        return gameBackround;
    }
}
