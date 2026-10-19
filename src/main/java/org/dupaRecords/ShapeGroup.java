package org.dupaRecords;

import java.util.List;

public class ShapeGroup implements Shape {
    private List<Shape> shapes;

    public ShapeGroup (List<Shape> shapes) {
        this.shapes = List.copyOf(shapes);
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
