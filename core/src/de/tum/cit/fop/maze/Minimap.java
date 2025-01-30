package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.viewport.Viewport;

import java.util.Map;

/**
 * Minimap class for the Maze Runner game.
 * <p>
 * This class is responsible for rendering a small overview of the maze layout in the top-right corner of the screen.
 * The minimap displays walls, floors, keys, and exits using different colors, and it tracks the player's position.
 * <p>
 * Features:
 * - Draws a scaled-down version of the maze.
 * - Represents different tile types with colors.
 * - Displays the player's current position.
 * - Uses a separate camera for rendering.
 * <p>
 * Author: Arihan Gupta
 */

public class Minimap {
    private final ShapeRenderer shapeRenderer;
    private final Map<Map.Entry<Integer, Integer>, Integer> mazeLayout;
    private final float minimapSize = 200;
    private final float tileScale;
    private final float padding = 160;
    private final OrthographicCamera minimapCamera;

    /**
     * Constructs a minimap based on the given maze layout.
     *
     * @param mazeLayout The layout of the maze, where each tile is mapped to a type.
     * @param mainCamera The main game camera (not used directly but ensures separate views).
     */

    public Minimap(Map<Map.Entry<Integer, Integer>, Integer> mazeLayout, OrthographicCamera mainCamera) {
        this.shapeRenderer = new ShapeRenderer();
        this.mazeLayout = mazeLayout;


        int maxTilesX = 0;
        int maxTilesY = 0;

        for (Map.Entry<Map.Entry<Integer, Integer>, Integer> entry : mazeLayout.entrySet()) {
            maxTilesX = Math.max(maxTilesX, entry.getKey().getKey());
            maxTilesY = Math.max(maxTilesY, entry.getKey().getValue());
        }

        tileScale = minimapSize / Math.max(maxTilesX, maxTilesY);


        minimapCamera = new OrthographicCamera();
        minimapCamera.setToOrtho(false, minimapSize, minimapSize);
    }

    /**
     * Renders the minimap with the maze layout and player's current position.
     *
     * @param playerX The player's current X coordinate in the game world.
     * @param playerY The player's current Y coordinate in the game world.
     */

    public void render(float playerX, float playerY) {
        float minimapX = Gdx.graphics.getWidth() - minimapSize - 10;
        float minimapY = Gdx.graphics.getHeight() - minimapSize - 10;

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        for (Map.Entry<Map.Entry<Integer, Integer>, Integer> entry : mazeLayout.entrySet()) {
            int tileX = entry.getKey().getKey();
            int tileY = entry.getKey().getValue();
            int tileType = entry.getValue();


            Color color = switch (tileType) {
                case 0 -> Color.DARK_GRAY;
                case 6 -> Color.LIGHT_GRAY;
                case 2 -> Color.RED;
                case 5 -> Color.YELLOW;
                default -> Color.BLACK;
            };


            float screenTileX = minimapX + tileX * tileScale;
            float screenTileY = minimapY + tileY * tileScale;
            shapeRenderer.setColor(color);
            shapeRenderer.rect(screenTileX, screenTileY, tileScale, tileScale);
        }


        Vector2 playerTile = new Vector2(playerX / 64, playerY / 64).scl(tileScale);
        float playerScreenX = minimapX + playerTile.x;
        float playerScreenY = minimapY + playerTile.y;
        shapeRenderer.setColor(Color.GREEN);
        shapeRenderer.rect(playerScreenX, playerScreenY, tileScale, tileScale);

        shapeRenderer.end();
    }

    /**
     * Updates the minimap's camera when the game screen is resized.
     *
     * @param viewport The new viewport dimensions.
     */

    public void resize(Viewport viewport) {
        minimapCamera.viewportWidth = minimapSize;
        minimapCamera.viewportHeight = minimapSize;
        minimapCamera.position.set(minimapSize / 2, minimapSize / 2, 0);
        minimapCamera.update();
    }

    /**
     * Disposes of the minimap's rendering resources to free memory.
     */

    public void dispose() {
        shapeRenderer.dispose();
    }
}
