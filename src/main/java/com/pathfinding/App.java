package com.pathfinding;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Queue;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.SVGPath;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.util.Duration;

/**
 * JavaFX App
 */
public class App extends Application {

    private static Scene scene;
    private Stage root;
    private BorderPane borderPane;

    private CellType selectedCellType;

    private GridPane grid;

    private boolean isStartPlaced = false;
    private boolean isEndPlaced = false;

    private Cell start;
    private Cell end;

    private final int[][] dir = { { 1, 0 }, { -1, 0 }, { 0, 1 }, { 0, -1 }, { -1, -1 }, { -1, 1 }, { 1, -1 }, { 1, 1 } };

    private final int rowDefault = 10;
    private final int colDefault = 10;
    private int rows = rowDefault;
    private int cols = colDefault;
    private final int maxRow = 30;
    private final int maxCol = 80;

    private static final Label alertLabel = new Label();
    private static int alertSecondsLeft = 0;
    private static Timeline timeline;

    private boolean isRunning = false;
    private Timeline searchAnimation;

    private static final Font pixelFont = Font.loadFont(App.class.getResourceAsStream("font/LowresPixel-Regular.otf"),
            24);
    private static final ColorAdjust dullEffect = new ColorAdjust();

    private static final String unselectedStyle = "-fx-border-color: transparent; -fx-border-width: 2; -fx-padding: 5;";
    private static final String selectedStyle = "-fx-border-color: dodgerblue; -fx-border-width: 2; -fx-padding: 5; -fx-border-radius: 5;";

    static {
        dullEffect.setBrightness(-0.3);
        dullEffect.setSaturation(-0.5);
        alertLabel.setFont(pixelFont);
        alertLabel.setAlignment(Pos.CENTER);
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
        Label confirmLabel = new Label("Confirm!");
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

        if (searchAnimation != null)
            searchAnimation.stop();
        start = null;
        end = null;
        isStartPlaced = false;
        isEndPlaced = false;
        selectedCellType = null;
        isRunning = false;

        createCellPicker();
        clearAlert();
        createTopBar();
        createUtils();
        createAlgoPicker();
        createGrid();
    }

    private void clearAlert() {
        alertLabel.setText("");
        alertSecondsLeft = 0;
        if (timeline != null) {
            timeline.stop();
        }
        timeline = null;
    }

    private void createTopBar() {

        HBox sizeBlock = createGridSizeBlock();
        Label back = backToSelectGridSize();

        StackPane topBar = new StackPane(sizeBlock, alertLabel, back);
        StackPane.setAlignment(sizeBlock, Pos.CENTER_LEFT);
        StackPane.setAlignment(alertLabel, Pos.CENTER);
        StackPane.setAlignment(back, Pos.CENTER_RIGHT);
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

        back.setOnMouseClicked(e -> {
            if (!isRunning)
                selectGridSize();
        });
        back.setOnMouseEntered(e -> back.setOpacity(0.5));
        back.setOnMouseExited(e -> back.setOpacity(1));

        return back;
    }

    private void createAlgoPicker() {

        HBox hbox = new HBox(15);
        hbox.setAlignment(Pos.CENTER);

        Label pickLabel = new Label("Pick any of the algo");
        pickLabel.setFont(Font.font(pixelFont.getFamily(), 15));
        pickLabel.setRotate(-90);

        VBox layout = new VBox(40);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(10));

        List<Label> labels = new ArrayList<>();

        labels.add(new Label("BFS"));
        labels.add(new Label("DFS"));
        // labels.add(new Label("A*"));
        labels.add(new Label("DJISKTRA"));

        for (Label label : labels) {
            label.setFont(Font.font(pixelFont.getFamily(), 20));
            label.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2) {
                    startAlgo(label.getText());
                }
            });
            label.setOnMouseEntered(e -> label.setOpacity(0.5));
            label.setOnMouseExited(e -> label.setOpacity(1));
            label.setCursor(Cursor.HAND);

            label.setRotate(-90);
            layout.getChildren().add(new Group(label));
        }

        hbox.getChildren().add(new Group(pickLabel));
        hbox.getChildren().add(layout);

        borderPane.setRight(hbox);
    }

    private void createUtils() {

        Label deleteAll = new Label("Clear All");
        Label deletePathVisited = new Label("Clear Path and Visited");
        Label randomWall = new Label("Random Walls");
        Label randomMud = new Label("Random Muds");

        deleteAll.setRotate(90);
        deletePathVisited.setRotate(90);
        randomWall.setRotate(90);
        randomMud.setRotate(90);

        deleteAll.setFont(Font.font(pixelFont.getFamily(), 20));
        deletePathVisited.setFont(Font.font(pixelFont.getFamily(), 20));
        randomWall.setFont(Font.font(pixelFont.getFamily(), 20));
        randomMud.setFont(Font.font(pixelFont.getFamily(), 20));

        deleteAll.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                deleteAllMarkings();
            }
        });

        deleteAll.setOnMouseEntered(e -> deleteAll.setOpacity(0.5));
        deleteAll.setOnMouseExited(e -> deleteAll.setOpacity(1));

        deletePathVisited.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                deletePathAndVisited();
            }
        });

        deletePathVisited.setOnMouseEntered(e -> deletePathVisited.setOpacity(0.5));
        deletePathVisited.setOnMouseExited(e -> deletePathVisited.setOpacity(1));

        randomWall.setOnMouseClicked(e -> {
            if(e.getClickCount() == 2){
                randomWalls();
            }
        });

        randomWall.setOnMouseEntered(e -> randomWall.setOpacity(0.5));
        randomWall.setOnMouseExited(e -> randomWall.setOpacity(1));

        randomMud.setOnMouseClicked(e -> {
            if(e.getClickCount() == 2){
                randomMuds();
            }
        });

        randomMud.setOnMouseEntered(e -> randomMud.setOpacity(0.5));
        randomMud.setOnMouseExited(e -> randomMud.setOpacity(1));

        Group wrapper1 = new Group(deleteAll);
        Group wrapper2 = new Group(deletePathVisited);
        Group wrapper3 = new Group(randomWall);
        Group wrapper4 = new Group(randomMud);

        VBox vbox = new VBox(30, wrapper1, wrapper2, wrapper3, wrapper4);
        vbox.setAlignment(Pos.CENTER);
        vbox.setPadding(new Insets(10));

        borderPane.setLeft(vbox);
    }

    private void randomWalls() {

        if (isRunning)
            return;

        for (Node node : grid.getChildren()) {
            StackPane pane = (StackPane) node;

            if (pane.getUserData() == CellType.START || pane.getUserData() == CellType.END)
                continue;

            colorCell(pane, Math.random() < 0.25 ? CellType.WALL : CellType.EMPTY);
        }
    }

    private void randomMuds() {
        if (isRunning)
            return;

        for (Node node : grid.getChildren()) {
            StackPane pane = (StackPane) node;

            if (pane.getUserData() == CellType.START || pane.getUserData() == CellType.END)
                continue;

            colorCell(pane, Math.random() < 0.35 ? CellType.MUD : CellType.EMPTY);
        }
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
                selectedCellType = null;

                if (e.getClickCount() == 1) {

                    if (type == CellType.PATH) {
                        showAlert("Path Type cannot be picked!", 5);
                        return;
                    } else if (type == CellType.VISITED) {
                        showAlert("Visited Type cannot be picked!", 5);
                        return;
                    }

                    selectedCellType = type;
                    vbox.setStyle(selectedStyle);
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

        grid = new GridPane();
        grid.setAlignment(Pos.CENTER);
        grid.setVgap(2);
        grid.setHgap(2);

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                StackPane cell = new StackPane();
                colorCell(cell, CellType.EMPTY);
                cell.setCursor(Cursor.HAND);

                cell.setOnMouseClicked(e -> {
                    if (e.getClickCount() == 2) {

                        if (isRunning) {
                            return;
                        }

                        if (selectedCellType == null) {
                            showAlert("Select a Cell Type from the Picker", 5);
                            return;
                        }

                        if (cell.getUserData() == selectedCellType) {
                            return;
                        }

                        if (selectedCellType == CellType.START && isStartPlaced) {
                            showAlert("Already the Start is Placed", 5);
                            return;
                        }

                        if (selectedCellType == CellType.END && isEndPlaced) {
                            showAlert("Already the End is Placed", 5);
                            return;
                        }

                        eraseCell(cell);

                        if (selectedCellType == CellType.START) {
                            start = new Cell(cell, GridPane.getRowIndex(cell), GridPane.getColumnIndex(cell));
                            isStartPlaced = true;
                        } else if (selectedCellType == CellType.END) {
                            end = new Cell(cell, GridPane.getRowIndex(cell), GridPane.getColumnIndex(cell));
                            isEndPlaced = true;
                        }
                        colorCell(cell, selectedCellType);
                    } else if (e.getClickCount() == 3) {
                        eraseCell(cell);
                    }
                });

                cell.setOnMouseEntered(e -> cell.setOpacity(0.5));
                cell.setOnMouseExited(e -> cell.setOpacity(1));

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

    private void eraseCell(StackPane cell) {
        if (cell.getUserData() == CellType.START) {
            isStartPlaced = false;
            start = null;
        } else if (cell.getUserData() == CellType.END) {
            isEndPlaced = false;
            end = null;
        }
        colorCell(cell, CellType.EMPTY);

    }

    private void showAlert(String alertText, int seconds) {
        clearAlert();
        alertLabel.setText(alertText);
        alertSecondsLeft = seconds;

        timeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            alertSecondsLeft--;
        }));

        timeline.setCycleCount(seconds);
        timeline.setOnFinished(e -> clearAlert());
        timeline.play();
    }

    private void startAlgo(String algo) {

        if (isRunning) {
            return;
        }

        if (!isValid()) {
            showAlert("Not a Valid Grid", 5);
            return;
        }

        showAlert("Running...");
        if (algo.equalsIgnoreCase("bfs")) {
            bfs();
        } else if (algo.equalsIgnoreCase("dfs")) {
            Map<StackPane, StackPane> parent = new HashMap<>();
            List<StackPane> order = new ArrayList<>();
            boolean found = dfs(start, parent, order, new boolean[rows][cols]);

            animate(order, parent, found);
        } else if (algo.equalsIgnoreCase("a*")) {
            aStar();
        } else if (algo.equalsIgnoreCase("djisktra")) {
            djisktra();
        }
    }

    private void bfs() {
        Queue<Cell> q = new LinkedList<>();
        boolean[][] visited = new boolean[rows][cols];
        Map<StackPane, StackPane> parent = new HashMap<>();
        List<StackPane> order = new ArrayList<>();

        q.offer(start);
        visited[start.row][start.col] = true;
        boolean isFound = false;

        while (!q.isEmpty() && !isFound) {
            Cell cell = q.poll();
            for (int[] d : dir) {

                int newRow = cell.row + d[0];
                int newCol = cell.col + d[1];

                if (!validBound(newRow, newCol) || visited[newRow][newCol]) {
                    continue;
                }

                StackPane stackPane = getGridCell(newRow, newCol);

                if (stackPane.getUserData() == CellType.WALL) {
                    continue;
                }

                Cell newCell = new Cell(stackPane, newRow, newCol);

                visited[newRow][newCol] = true;
                parent.put(stackPane, cell.stackPane);

                if (newCell.stackPane == end.stackPane) {
                    isFound = true;
                    break;
                }

                order.add(stackPane);
                q.offer(newCell);
            }
        }

        animate(order, parent, isFound);

    }

    private boolean dfs(Cell cell, Map<StackPane, StackPane> parent, List<StackPane> order,
            boolean[][] visited) {

        visited[cell.row][cell.col] = true;

        if (cell.stackPane == end.stackPane) {
            return true;
        }

        if (cell.stackPane != start.stackPane) {
            order.add(cell.stackPane);
        }

        for (int[] d : dir) {
            int newRow = cell.row + d[0];
            int newCol = cell.col + d[1];

            if (!validBound(newRow, newCol) || visited[newRow][newCol]) {
                continue;
            }

            StackPane pane = getGridCell(newRow, newCol);

            if (pane.getUserData() == CellType.WALL) {
                continue;
            }

            Cell newCell = new Cell(pane, newRow, newCol);
            parent.put(pane, cell.stackPane);

            if (dfs(newCell, parent, order, visited)) {
                return true;
            }
        }
        return false;
    }

    private void aStar() {

    }

    private record Entry(Cell cell, double dist) {
    }

    private void djisktra() {
        PriorityQueue<Entry> q = new PriorityQueue<>(Comparator.comparingDouble(Entry::dist));
        double[][] dist = new double[rows][cols];
        for (double[] line : dist)
            Arrays.fill(line, Double.MAX_VALUE);

        boolean[][] done = new boolean[rows][cols];
        Map<StackPane, StackPane> parent = new HashMap<>();
        List<StackPane> order = new ArrayList<>();
        boolean found = false;

        dist[start.row][start.col] = 0;
        q.offer(new Entry(start, 0));

        while (!q.isEmpty()) {
            Cell cell = q.poll().cell();

            if (done[cell.row][cell.col])
                continue;
            done[cell.row][cell.col] = true;

            if (cell.stackPane == end.stackPane) {
                found = true;
                break;
            }

            if (cell.stackPane != start.stackPane)
                order.add(cell.stackPane);

            for (int[] d : dir) {
                int nr = cell.row + d[0];
                int nc = cell.col + d[1];

                if (!validBound(nr, nc) || done[nr][nc])
                    continue;

                StackPane pane = getGridCell(nr, nc);
                if (pane.getUserData() == CellType.WALL)
                    continue;

                double stepCost = (d[0] != 0 && d[1] != 0) ? Math.sqrt(2) : 1;
                if (pane.getUserData() == CellType.MUD) {
                    stepCost *= 5;
                }
                double newDist = dist[cell.row][cell.col] + stepCost;

                if (newDist < dist[nr][nc]) {
                    dist[nr][nc] = newDist;
                    parent.put(pane, cell.stackPane);
                    q.offer(new Entry(new Cell(pane, nr, nc), newDist));
                }
            }
        }

        animate(order, parent, found);

    }

    private void animate(List<StackPane> order, Map<StackPane, StackPane> parent, boolean found) {
        searchAnimation = new Timeline();
        double time = 0;

        for (StackPane stackPane : order) {
            time += 15;
            searchAnimation.getKeyFrames()
                    .add(new KeyFrame(Duration.millis(time), e -> colorCell(stackPane, CellType.VISITED)));
        }

        if (found) {
            List<StackPane> path = new ArrayList<>();
            for (StackPane p = parent.get(end.stackPane); p != start.stackPane; p = parent.get(p)) {
                path.add(p);
            }

            for (StackPane p : path) {
                time += 40;
                searchAnimation.getKeyFrames()
                        .add(new KeyFrame(Duration.millis(time), e -> colorCell(p, CellType.PATH)));
            }
        }

        isRunning = true;
        searchAnimation.setOnFinished(e -> {
            isRunning = false;
            if (!found) {
                showAlert("No Path Found", 5);
            } else {
                showAlert("Path Found", 5);
            }
        });

        if (searchAnimation.getKeyFrames().isEmpty()) {
            isRunning = false;
            if (!found) {
                showAlert("No Path Found", 5);
            }
        } else {
            searchAnimation.play();
        }
    }

    private StackPane getGridCell(int r, int c) {
        for (Node node : grid.getChildren()) {
            int nr = GridPane.getRowIndex(node);
            int nc = GridPane.getColumnIndex(node);

            if (nr == r && nc == c) {
                return (StackPane) node;
            }
        }

        return null;
    }

    private boolean validBound(int r, int c) {
        if (r >= rows || c >= cols || r < 0 || c < 0) {
            return false;
        }
        return true;
    }

    private void deleteAllMarkings() {
        if (isRunning)
            return;
        for (Node node : grid.getChildren()) {
            StackPane pane = (StackPane) node;

            eraseCell(pane);
            colorCell(pane, CellType.EMPTY);
        }
    }

    private void deletePathAndVisited() {
        if (isRunning)
            return;
        for (Node node : grid.getChildren()) {
            StackPane pane = (StackPane) node;

            if (pane.getUserData() == CellType.PATH || pane.getUserData() == CellType.VISITED) {
                colorCell(pane, CellType.EMPTY);
            }
        }
    }

    private boolean isValid() {
        if (start == null || end == null) {
            return false;
        }

        return true;
    }

    private void showAlert(String alertText) {
        clearAlert();
        alertLabel.setText(alertText);
    }

    private void colorCell(StackPane cell, CellType type) {
        if (type == null || cell == null) {
            return;
        }

        cell.setUserData(type);
        String hex = "#" + type.getColor().toString().substring(2, 8);
        cell.setStyle("-fx-background-color: " + hex + ";");
    }

    public static void main(String[] args) {
        launch();
    }

}
