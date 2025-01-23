//package de.tum.cit.fop.maze;
//
//import com.badlogic.gdx.scenes.scene2d.InputEvent;
//import com.badlogic.gdx.scenes.scene2d.Stage;
//import com.badlogic.gdx.scenes.scene2d.ui.Skin;
//import com.badlogic.gdx.scenes.scene2d.ui.Table;
//import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
//import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
//
//public class PauseMenu {
//
//    private Stage stage;
//    private Table table;
//
//    public PauseMenu(Stage stage, Skin skin) {
//        this.stage = stage;
//        table = new Table();
//        table.setFillParent(true);
//
//        TextButton resumeButton = new TextButton("Resume", skin);
//        TextButton mainMenuButton = new TextButton("Main Menu", skin);
//
//        resumeButton.addListener(new ClickListener() {
//            @Override
//            public void clicked(InputEvent event, float x, float y) {
//                // Logic to resume the game
//                game.setPaused(false);
//                hide();
//            }
//        });
//
//        mainMenuButton.addListener(new ClickListener() {
//            @Override
//            public void clicked(InputEvent event, float x, float y) {
//                // Logic to go to the main menu
//                game.setScreen(new MainMenuScreen(game));
//            }
//        });
//
//        table.add(resumeButton).fillX().uniformX();
//        table.row().pad(10, 0, 10, 0);
//        table.add(mainMenuButton).fillX().uniformX();
//
//        stage.addActor(table);
//        table.setVisible(false);
//    }
//
//    public void show() {
//        table.setVisible(true);
//    }
//
//    public void hide() {
//        table.setVisible(false);
//    }
//}
