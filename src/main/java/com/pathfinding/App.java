package com.pathfinding;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.SVGPath;
import javafx.scene.text.Font;
import javafx.stage.Stage;

/**
 * JavaFX App
 */
public class App extends Application {

    private static Scene scene;
    private Stage root;
    private BorderPane borderPane;

    private CellType selectedCellType;

    private boolean isStartPlaced = false;
    private boolean isEndPlaced = false;

    private int rowDefault = 10;
    private int colDefault = 10;
    private int rows = rowDefault;
    private int cols = colDefault;
    private int maxRow = 30;
    private int maxCol = 80;

    private static final Font pixelFont = Font.loadFont(App.class.getResourceAsStream("font/LowresPixel-Regular.otf"), 24);
    private static final ColorAdjust dullEffect = new ColorAdjust();

    private static final String unselectedStyle = "-fx-border-color: transparent; -fx-border-width: 2; -fx-padding: 5;";
    private static final String selectedStyle = "-fx-border-color: dodgerblue; -fx-border-width: 2; -fx-padding: 5; -fx-border-radius: 5;";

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
        startButton.setCursor(Cursor.HAND);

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
        root.setFullScreen(true);
        root.show();
    }

    private void selectGridSize() {

        Spinner<Integer> numberRowSpinner = new Spinner<>(rowDefault, maxRow, 1);
        Spinner<Integer> numberColSpinner = new Spinner<>(colDefault, maxCol, 1);

        numberRowSpinner.setEditable(true);
        numberColSpinner.setEditable(true);

        Label rowLabel = new Label("Row Count( " + rowDefault + " to " + maxRow + " ): ");
        Label colLabel = new Label("Col Count( " + colDefault + " to " + maxCol + " ): ");

        rowLabel.setFont(Font.font(pixelFont.getFamily(), 40));
        colLabel.setFont(Font.font(pixelFont.getFamily(), 40));

        HBox row = new HBox(10, rowLabel, numberRowSpinner);
        HBox col = new HBox(10, colLabel, numberColSpinner);

        row.setAlignment(Pos.CENTER);
        col.setAlignment(Pos.CENTER);

        StackPane confirm = new StackPane();
        Label confirmLabel = new Label("Conform!");
        confirmLabel.setFont(Font.font(pixelFont.getFamily(), 30));
        confirm.getChildren().add(confirmLabel);
        confirm.setCursor(Cursor.HAND);

        confirm.setOnMouseClicked(e -> {

            numberRowSpinner.increment(0);
            numberColSpinner.increment(0);

            if (e.getClickCount() == 1) {
                rows = Math.min(numberRowSpinner.getValue(), maxRow);
                cols = Math.min(numberColSpinner.getValue(), maxCol);
                createPathFinding();
            }
        });
        confirm.setOnMouseEntered(e -> {
            confirm.setOpacity(0.5);
        });
        confirm.setOnMouseExited(e -> {
            confirm.setOpacity(1);
        });

        VBox vbox = new VBox(20, row, col, confirm);
        vbox.setAlignment(Pos.CENTER);

        root.setScene(new Scene(vbox, 800, 800));
        root.setFullScreen(true);
        root.show();
    }

    private void createPathFinding() {
        this.borderPane = new BorderPane();

        createCellPicker();
        createTopBar();
        createGrid();
    }

    private void createTopBar(){
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox topBar = new HBox(createGridSizeBlock(), spacer, backToSelectGridSize());
        topBar.setAlignment(Pos.CENTER);
        topBar.setPadding(new Insets(10));

        borderPane.setTop(topBar);
    }

    private HBox createGridSizeBlock() {
        Label rowLabel = new Label("Rows: ");
        Label rowCountLabel = new Label("" + rows);
        rowCountLabel.setTextFill(Color.SKYBLUE);

        Label colLabel = new Label("Cols: ");
        Label colCountLabel = new Label("" + cols);
        colCountLabel.setTextFill(Color.SKYBLUE);

        rowLabel.setFont(pixelFont);
        rowCountLabel.setFont(pixelFont);
        colLabel.setFont(pixelFont);
        colCountLabel.setFont(pixelFont);

        HBox row = new HBox(2, rowLabel, rowCountLabel);
        HBox col = new HBox(2, colLabel, colCountLabel);

        HBox hbox = new HBox(10, row, col);
        hbox.setAlignment(Pos.CENTER_LEFT);
        return hbox;

    }

    private Label backToSelectGridSize() {
        SVGPath arrow = new SVGPath();
        arrow.setContent("M10 0 L0 8 L10 16 L10 11 L24 11 L24 5 L10 5 Z");
        arrow.setFill(Color.RED);

        Label back = new Label("Resize", arrow);
        back.setGraphicTextGap(8);
        back.setFont(pixelFont);
        back.setTextFill(Color.RED);
        back.setCursor(Cursor.HAND);

        back.setOnMouseClicked(e -> selectGridSize());
        back.setOnMouseEntered(e -> back.setOpacity(0.5));
        back.setOnMouseExited(e -> back.setOpacity(1));

        return back;
    }

    private void createCellPicker() {
        GridPane grid = new GridPane();
        grid.setAlignment(Pos.CENTER);

        int col = 0;
        for (CellType type : CellType.values()) {

            Circle chip = new Circle(10, type.getColor());
            Label name = new Label(type.name());
            name.setFont(pixelFont);

            VBox vbox = new VBox(10, chip, name);
            vbox.setAlignment(Pos.CENTER);
            vbox.setStyle(unselectedStyle);
            vbox.setPrefSize(120, 120);
            vbox.setCursor(Cursor.HAND);

            vbox.setOnMouseEntered(e -> vbox.setOpacity(0.5));
            vbox.setOnMouseExited(e -> vbox.setOpacity(1));

            vbox.setOnMouseClicked(e -> {

                for (Node node : grid.getChildren()) {
                    node.setStyle(unselectedStyle);
                }

                if (e.getClickCount() == 1) {
                    selectedCellType = type;
                    vbox.setStyle(selectedStyle);
                } else {
                    selectedCellType = null;
                }
            });

            grid.add(vbox, col++, 0);
        }

        Label clickLabel = new Label("Click Any one of the Chip to Place");
        clickLabel.setFont(pixelFont);
        VBox vbox = new VBox(10, clickLabel, grid);
        vbox.setAlignment(Pos.CENTER);
        vbox.setPadding(new Insets(10));

        borderPane.setBottom(vbox);
    }

    private void createGrid() {

        GridPane grid = new GridPane();
        grid.setAlignment(Pos.CENTER);
        grid.setVgap(2);
        grid.setHgap(2);

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                StackPane cell = new StackPane();
                cell.setStyle(selectedStyle);
                cell.setUserData(CellType.EMPTY);

                cell.setOnMouseClicked(e -> {
                    if (e.getClickCount() == 2) {
                        cell.setUserData(selectedCellType);
                        if (selectedCellType == CellType.START) {
                            isStartPlaced = true;
                        } else if (selectedCellType == CellType.END) {
                            isEndPlaced = true;
                        }
                    } else if (e.getClickCount() == 3) {
                        if (cell.getUserData() == CellType.START) {
                            isStartPlaced = false;
                        } else if (cell.getUserData() == CellType.END) {
                            isEndPlaced = false;
                        }
                        cell.setUserData(null);
                    }
                });

                cell.setPrefSize(15, 15);
                grid.add(cell, col, row);
            }
        }

        borderPane.setCenter(grid);
        BorderPane.setAlignment(grid, Pos.CENTER);

        root.setScene(new Scene(borderPane, 800, 800));
        root.setFullScreen(true);
        root.show();
    }

    public static void main(String[] args) {
        launch();
    }

}
