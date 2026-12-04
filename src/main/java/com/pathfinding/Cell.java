package com.pathfinding;

import javafx.scene.layout.StackPane;

public class Cell {
    public StackPane stackPane;
    public int row;
    public int col;

    Cell(StackPane stackPane, int row, int col){
        this.stackPane = stackPane;
        this.row = row;
        this.col = col;
    }
}
