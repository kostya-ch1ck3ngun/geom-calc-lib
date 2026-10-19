package org.dupaRecords;

import java.util.List;

public class Polygon implements Shape {
    private List<Point> vertices;

    public Polygon(List<Point> vertices) {
        this.vertices = List.copyOf(vertices);
    }

    @Override
    public void translate(double dx, double dy) {

    }

    @Override
    public void rotate(double angle) {

    }

    @Override
    public void rotate(double angle, Point pivot) {

    }

    @Override
    public void scale(double factorX, double factorY) {

    }
}
