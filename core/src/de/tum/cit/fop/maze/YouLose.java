package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

public class YouLose implements Screen {

    private final MazeRunnerGame game;
    private final SpriteBatch batch;
    private final Texture loseImage;
    private final Stage stage;


    private Animation<TextureRegion> flipAnimation; // Monkey flipping animation
    private float animationTime; // Animation timer

    private float imageY;                  // Current y position of the first image
    private boolean firstImageCentered;    // Flag to check if the first image has centered

    private final float scaledWidth;
    private final float scaledHeight;

    private final Array<Texture> flipFramesTextures; // To keep track of textures for disposal

    public YouLose(MazeRunnerGame game) {
        this.game = game;
        this.batch = game.getSpriteBatch();

        this.stage = new Stage(new ScreenViewport(), game.getSpriteBatch());

        // Load the "You Lose" image
        this.loseImage = new Texture(Gdx.files.internal("Lose.png"));

        // Initialize and load the monkey flipping animation
        this.flipFramesTextures = new Array<>();
        createMonkeyFlippingAnimation();

        // Scale the "You Lose" image
        this.scaledWidth = Gdx.graphics.getWidth() * 0.5f; // 50% of the screen width
        this.scaledHeight = scaledWidth * (loseImage.getHeight() / (float) loseImage.getWidth()); // Maintain aspect ratio

        // Start the first image off-screen
        this.imageY = -scaledHeight;
        this.firstImageCentered = false;

        // Initialize the animation timer
        this.animationTime = 0f;
    }

    private void createMonkeyFlippingAnimation() {
        Array<TextureRegion> flipFrames = new Array<>();

        // Load each frame of the monkey flipping animation
        for (int i = 1; i <= 20; i++) { // Assuming 20 frames
            Texture frameTexture = new Texture(Gdx.files.internal("Monkeyflip/MonkiFlip" + i + ".png"));
            flipFramesTextures.add(frameTexture); // Keep track of textures for disposal
            flipFrames.add(new TextureRegion(frameTexture));
        }

        // Create the animation with 0.1s per frame
        flipAnimation = new Animation<>(0.1f, flipFrames, Animation.PlayMode.LOOP);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        batch.begin();

        // Animate the first image moving up
        if (!firstImageCentered) {
            imageY += 700 * delta; // Adjust speed as needed
            if (imageY >= (Gdx.graphics.getHeight() - scaledHeight) / 2) {
                imageY = (Gdx.graphics.getHeight() - scaledHeight) / 2; // Center the image
                firstImageCentered = true;
            }
        }

        // Draw the "You Lose" image
        batch.draw(
                loseImage,
                (Gdx.graphics.getWidth() - scaledWidth) / 2, // Center horizontally
                imageY,                                     // Current vertical position
                scaledWidth,                                // Scaled width
                scaledHeight                                // Scaled height
        );

        // If the first image is centered, draw the monkey flipping animation
        if (firstImageCentered) {
            animationTime += delta; // Update animation time

            // Get the current frame of the animation
            TextureRegion currentFrame = flipAnimation.getKeyFrame(animationTime);

            // Center the animation in the middle of the screen
            float monkeyWidth = Gdx.graphics.getWidth() * 0.3f; // 30% of the screen width
            float monkeyHeight = monkeyWidth * (currentFrame.getRegionHeight() / (float) currentFrame.getRegionWidth()); // Maintain aspect ratio
            float monkeyX = (Gdx.graphics.getWidth() - monkeyWidth) / 2; // Center horizontally
            float monkeyY = (Gdx.graphics.getHeight() - monkeyHeight) / 1.7f; // Center vertically

            batch.draw(currentFrame, monkeyX, monkeyY, monkeyWidth, monkeyHeight);
        }

        batch.end();
    }


    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void show() {}

    @Override
    public void pause() {}

    @Override
    public void resume() {}

    @Override
    public void hide() {}

    @Override
    public void dispose() {
        // Dispose of the "You Lose" image
        loseImage.dispose();

        // Dispose of all textures used in the animation
        for (Texture frame : flipFramesTextures) {
            frame.dispose();
        }
    }
}
