package com.pathfinding;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextField;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;

/**
 * JavaFX App
 */
public class App extends Application {

    private static Scene scene;
    private Stage root;

    private static final Font pixelFont = Font.loadFont(App.class.getResourceAsStream("font/LowresPixel-Regular.otf"), 24);
    private static final ColorAdjust dullEffect = new ColorAdjust();

    static {
        dullEffect.setBrightness(-0.3);
        dullEffect.setSaturation(-0.5);
    }

    @Override
    public void start(Stage stage) {
        root = stage;
        startPage();
    }

    private void startPage() {

        Label title = new Label("Path Finding Visualizer");
        title.setFont(Font.font(pixelFont.getFamily(), 76));
        title.setAlignment(Pos.CENTER);
        title.setMouseTransparent(true);

        StackPane startButton = new StackPane();
        Label startLabel = new Label("Start!");
        startLabel.setFont(Font.font(pixelFont.getFamily(), 30));
        startButton.getChildren().add(startLabel);
        startButton.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        // startButton.setAlignment(Pos.CENTER);

        startButton.setOnMouseClicked(e -> {
            if (e.getClickCount() == 1) {
                selectGridSize();
            }
        });
        startButton.setOnMouseEntered(e -> {
            startButton.setOpacity(0.5);
        });
        startButton.setOnMouseExited(e -> {
            startButton.setOpacity(1);
        });

        VBox vbox = new VBox(20, title, startButton);
        vbox.setAlignment(Pos.CENTER);
        VBox.setMargin(title, new Insets(0, 0, 0, 0));

        root.setScene(new Scene(vbox, 800, 800));
        root.show();
    }

    private void selectGridSize() {
        TextField numberRowField = new TextField();
        // TextField numberColField = new TextField();

        // int row = 10;
        // int col = 10;
        // UnaryOperator<TextFormatter.Change> integerFilter = (change) -> {
        //     String newText = change.getControlNewText();
        //     if (newText.matches("\\d*")) {
        //         return change;
        //     }
        //     return null;
        // };
        // numberRowField.setTextFormatter(new TextFormatter<>(integerFilter));
        // numberColField.setTextFormatter(new TextFormatter<>(integerFilter));
        // VBox vbox = new VBox(10, numberRowField, numberColField);
        // vbox.setAlignment(Pos.CENTER);
        // root.setScene(new Scene(vbox, 800, 800));
        // root.show();
        Spinner<Integer> numberRowSpinner = new Spinner<>(10, 100, 1);
        Spinner<Integer> numberColSpinner = new Spinner<>(10,100,1);

        VBox vbox = new VBox(10, numberRowSpinner, numberColSpinner);
        vbox.setAlignment(Pos.CENTER);

        root.setScene(new Scene(vbox, 800, 800));
        root.show();
    }

    private void createGrid() {

    }

    public static void main(String[] args) {
        launch();
    }

}
