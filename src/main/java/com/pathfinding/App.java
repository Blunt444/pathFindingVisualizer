package com.pathfinding;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;

/**
 * JavaFX App
 */
public class App extends Application {

    private static Scene scene;
    private Stage root;

    @Override
    public void start(Stage stage) {
        root = stage;
        scene = new Scene(new Label(), 640, 480);
        stage.setScene(scene);
        stage.show();
    }

    

    private void createGrid(){

    }

    public static void main(String[] args) {
        launch();
    }

}
