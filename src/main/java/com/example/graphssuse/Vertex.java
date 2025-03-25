package com.example.graphssuse;

import java.io.Serializable;

public class Vertex implements Serializable {
    double xPos, yPos;
    String elem;

    public Vertex(double xPos, double yPos, String elem) {
        this.xPos = xPos;
        this.yPos = yPos;
        this.elem = elem;
    }
}
