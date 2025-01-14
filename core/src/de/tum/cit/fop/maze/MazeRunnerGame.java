package de.tum.cit.fop.maze;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Array;
import games.spooky.gdx.nativefilechooser.NativeFileChooser;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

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
    private Player player;
    private Rectangle bounds;
    private Array<TextureRegion> hearts;
    private TextureRegion fullhearts;
    private TextureRegion emptyhearts;
    private Map<Map.Entry<Integer, Integer>, Integer> mazeLayout;
    private List<Character> characters;
    private List<MazeObjects> objects;
    private ShapeRenderer rectRenderer;
    private Array<AnimatedMazeObj> animatedMazeObjs;
    private List<Collectables> collectables;

    // Character animation downwards
    private Texture jungleWalls;
    private TextureRegion wallRegion;
    private TextureRegion floorRegion;
    private TextureRegion floorRegion2;
    private TextureRegion trapRegion;
    private TextureRegion keyRegion;

    private TextureRegion closedGateRegion;
    private Animation<TextureRegion> doorAnimation;

    private Animation<TextureRegion> trapAnimation;

    private TextureRegion keyIcon;
    private TextureRegion keyBef;
    private TextureRegion lifeIcon;
    private TextureRegion lifeBef;
    private TextureRegion flashIcon;
    private TextureRegion flashBef;

    private Collectables keyItem;  // Declare the key item
    private Collectables lifeItem; // Declare the life item
    private boolean keyCollected = false;  // Track if the key has been collected
    private boolean lifeCollected = false; // Track if the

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
        player = new Player();

        player.loadWalkAnimations();
        player.loadAttackAnimations();
        objects = new ArrayList<>();
        animatedMazeObjs = new Array<>();
        characters = new ArrayList<>();
        collectables = new ArrayList<>();
        rectRenderer = new ShapeRenderer();
        keyRegion = new TextureRegion(new Texture(Gdx.files.internal("key.png")));


//        loadHearts();
        loadWallTextures();
        loadAnimatedTextures();
        loadCollectables();

        // Play some background music
        // Background sound
        Music backgroundMusic = Gdx.audio.newMusic(Gdx.files.internal("background.mp3"));
        backgroundMusic.setLooping(true);


        goToMenu(); // Navigate to the menu screen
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
    }


    /**
     * Switches to the game screen.
     */
    public void goToGame() {
        this.setScreen(new GameScreen(this)); // Set the current screen to GameScreen
        if (menuScreen != null) {
            menuScreen.dispose(); // Dispose the menu screen if it exists
            menuScreen = null;
        }
    }


    //Initialization Methods
    //All of these methods are necesssary for the initial loading of all the textures, assets and the players


    /**
     * Loads the wall animation from the Jungle_Walls.png file.
     */
    private void loadWallTextures() {

        wallRegion = new TextureRegion((jungleWalls), 22 * 4, 44, 22, 22);
        floorRegion = new TextureRegion((jungleWalls), 22 * 5, 0, 22, 22);
        floorRegion2 = new TextureRegion((jungleWalls), 22 * 7, 22, 22, 22);
        closedGateRegion = new TextureRegion((jungleWalls), 0, 22 * 3, 22, 22);
        trapRegion = new TextureRegion(new Texture(Gdx.files.internal("Spike_Traps.png")));
    }

    private void loadAnimatedTextures() {
        Array<TextureRegion> animatedTrapTextures = new Array<>();
        Array<TextureRegion> animatedGateTextures = new Array<>();
        int offset;
        for (int i = 0; i < 8; i++) {
            if (i == 0) offset = 0;
            else offset = 4;
            animatedTrapTextures.add(new TextureRegion(trapRegion, (i * 32) + offset, 0, 32, 32));
            animatedGateTextures.add(new TextureRegion(jungleWalls, i * 22, 3*22, 22, 22));
        }
        trapAnimation = new Animation(0.1f, animatedTrapTextures);
        doorAnimation = new Animation(0.1f, animatedGateTextures);
    }

    private void loadCollectables(){
        //rendering the key on maze
        Texture keyTexture = new Texture("key.png");
        TextureRegion keyRegion = new TextureRegion(keyTexture);

        //rendering the heart on maze
        Texture lifeTexture = new Texture("heart_full.png");
        TextureRegion lifeRegion = new TextureRegion(lifeTexture);
        //rendering key icon on the Bar below
        Texture keyIconTexture = new Texture("key.png");
        keyIcon = new TextureRegion(keyIconTexture);
        Texture keyIconBef = new Texture("key_bef.png");
        keyBef = new TextureRegion(keyIconBef);

        //rendering the heart on Bar below
        Texture lifeIconTexture = new Texture("heart_full.png");
        lifeIcon = new TextureRegion(lifeIconTexture);
        Texture lifeIconBef = new Texture("heart_empty.png");
        lifeBef = new TextureRegion(lifeIconBef);
    }

    public boolean collisionCheck(Character character, Rectangle wall) {

        if (character.getHitbox().overlaps(wall)) {
            return true;
        }
        return false;
    }

    public void loadAllMazeElements() {
        for (Map.Entry<Map.Entry<Integer, Integer>, Integer> entry : mazeLayout.entrySet()) {
            Map.Entry<Integer, Integer> position = entry.getKey();
            int value = (int) entry.getValue();

            int column = position.getKey() * 64;
            int row = position.getValue() * 64;
            switch (value) {
                //Wall
                case 0:
                    objects.add(new MazeObjects(column, row, wallRegion));
                    break;
                //Entry Point
                case 1:
                    player.setPosition(column, row);
                    break;
                //Exit
                case 2:

                    animatedMazeObjs.add(new AnimatedMazeObj(column, row, closedGateRegion, doorAnimation));
                    objects.add(animatedMazeObjs.get(animatedMazeObjs.size-1));

                    break;
                case 3:
                    objects.add(new Trap(column, row, trapRegion, trapAnimation));
                    break;
                case 4:
                    characters.add(new Enemy(player, column, row));
                    break;
                case 5:
                    collectables.add(new Collectables(column, row, keyIcon, true, false));
                    break;
                case 6:
                    collectables.add(new Collectables(column, row, lifeIcon, false, true));
                    break;
                default:
                    objects.add(new MazeObjects(column, row, floorRegion2));
            }
        }
        characters.add(player);
    }





        //Hitbox and Player behaviour related methods

        //applies collisionCheck to every character in the maze
        public void allCollisionCheck ( float delta){
            for (Character character : characters) {
                boolean check = true;
                for (MazeObjects object : objects) {
                    if ((collisionCheck(character, object.getMazeRectangle()))) {
                        if (object instanceof Trap && character instanceof Player) {
                            Trap trap = (Trap) object;

                            // Only activate the trap if it is not already triggered
                            if (!trap.isTriggered()) {
                                trap.activate();
                            }

                            // Check if the attack hitbox overlaps with the player
                            if (collisionCheck(character, trap.getAttackRectangle())) {
                                character.healthChange(-1); // Damage the player
                            }
                        } else check = false;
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
        for(Collectables collectable : collectables){
            collectable.render(batch);
        }
            for (Character character : characters) {
                character.move(delta);
                character.render(spriteBatch,delta);
            }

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

        //checks for the health of the player and displays the corresponding amount of hearts to the UI (not yet implemented)
        public void healthCheck ( int delta){
            player.healthChange(delta);
            hearts.clear();
            for (int i = 0; i < 6; i++) {
                if (i < player.getLives()) hearts.add(fullhearts);
                else hearts.add(emptyhearts);
            }
        }


    public void attackCheck(){
        for(Character enemy : characters){
            if (enemy instanceof Enemy){
                if(collisionCheck(enemy, player.getAttackHitbox())){
                    enemy.healthChange(-1);
                }
                if(collisionCheck(player, enemy.getHitbox())){
                    player.healthChange(-1);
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
            rectRenderer.rect(player.getAttackHitbox().x, player.getAttackHitbox().y, player.getAttackHitbox().width, player.getAttackHitbox().height);

            for (Character character : characters) {
                rectRenderer.rect(character.getHitbox().x, character.getHitbox().y, character.getHitbox().width, character.getHitbox().height);
            }
            rectRenderer.end();
        }

//        //also for testing hitbox stuff
//        private void loadHearts () {
//            fullhearts = new TextureRegion(new Texture(Gdx.files.internal("heart_full.png")));
//            emptyhearts = new TextureRegion(new Texture(Gdx.files.internal("heart_empty.png")));
//            healthCheck(0);
//        }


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

        public Player getPlayer () {
            return player;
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
}
