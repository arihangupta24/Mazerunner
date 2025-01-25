package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.viewport.Viewport;

import java.util.Map;

public class Minimap {
    private final ShapeRenderer shapeRenderer;
    private final Map<Map.Entry<Integer, Integer>, Integer> mazeLayout;
    private final float minimapSize = 200; // Minimap dimensions (square)
    private final float tileScale;
    private final float padding = 160; // Spacing from top-left corner
    private final OrthographicCamera minimapCamera;

    public Minimap(Map<Map.Entry<Integer, Integer>, Integer> mazeLayout, OrthographicCamera mainCamera) {
        this.shapeRenderer = new ShapeRenderer();
        this.mazeLayout = mazeLayout;

        // Calculate scaling factor to fit the minimap within defined size
        int maxTilesX = 0;
        int maxTilesY = 0;

        for (Map.Entry<Map.Entry<Integer, Integer>, Integer> entry : mazeLayout.entrySet()) {
            maxTilesX = Math.max(maxTilesX, entry.getKey().getKey());
            maxTilesY = Math.max(maxTilesY, entry.getKey().getValue());
        }

        tileScale = minimapSize / Math.max(maxTilesX, maxTilesY);

        // Separate camera for the minimap
        minimapCamera = new OrthographicCamera();
        minimapCamera.setToOrtho(false, minimapSize, minimapSize);
    }

    public void render(float playerX, float playerY) {
        float minimapX = Gdx.graphics.getWidth() - minimapSize - 10; // Right padding
        float minimapY = Gdx.graphics.getHeight() - minimapSize - 10; // Top padding

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        // Draw maze layout on the minimap
        for (Map.Entry<Map.Entry<Integer, Integer>, Integer> entry : mazeLayout.entrySet()) {
            int tileX = entry.getKey().getKey();
            int tileY = entry.getKey().getValue();
            int tileType = entry.getValue();

            // Map tile type to colors
            Color color = switch (tileType) {
                case 0 -> Color.DARK_GRAY;   // Wall
                case 6 -> Color.LIGHT_GRAY; // Floor
                case 2 -> Color.RED;        // Exit
                case 5 -> Color.YELLOW;     // Key
                default -> Color.BLACK;     // Unknown
            };

            // Draw tile at the calculated screen position
            float screenTileX = minimapX + tileX * tileScale;
            float screenTileY = minimapY + tileY * tileScale;
            shapeRenderer.setColor(color);
            shapeRenderer.rect(screenTileX, screenTileY, tileScale, tileScale);
        }

        // Draw player position as a green square
        Vector2 playerTile = new Vector2(playerX / 64, playerY / 64).scl(tileScale);
        float playerScreenX = minimapX + playerTile.x;
        float playerScreenY = minimapY + playerTile.y;
        shapeRenderer.setColor(Color.GREEN);
        shapeRenderer.rect(playerScreenX, playerScreenY, tileScale, tileScale);

        shapeRenderer.end();
    }


    public void resize(Viewport viewport) {
        minimapCamera.viewportWidth = minimapSize;
        minimapCamera.viewportHeight = minimapSize;
        minimapCamera.position.set(minimapSize / 2, minimapSize / 2, 0);
        minimapCamera.update();
    }

    public void dispose() {
        shapeRenderer.dispose();
    }
}
