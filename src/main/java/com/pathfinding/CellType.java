package com.pathfinding;

import javafx.scene.paint.Color;

public enum CellType {
    EMPTY(Color.GRAY),
    START(Color.GREEN),
    END(Color.RED),
    WALL(Color.SKYBLUE),
    PATH(Color.ORANGE),
    VISITED(Color.BLUEVIOLET),
    MUD(Color.BROWN);

    private final Color color;

    CellType(Color color){
        this.color = color;
    }

    public Color getColor(){
        return color;
    }
}
