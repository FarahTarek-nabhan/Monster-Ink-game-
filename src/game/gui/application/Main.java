package game.gui.application;

import game.gui.audio.AudioManager;
import game.gui.views.StartScreenView;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * DoorDasH: Scare vs Laugh Touchdown
 * Cheat keys during gameplay:
 *   W — teleport current monster to cell 99
 *   E — add 500 energy to current monster
 */
public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("DoorDasH: Scare vs Laugh Touchdown");
        primaryStage.setMinWidth(1280);
        primaryStage.setMinHeight(800);
        primaryStage.setResizable(true);
        new StartScreenView(primaryStage).show();
        primaryStage.show();
    }

    @Override
    public void stop() {
        AudioManager.get().dispose();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
