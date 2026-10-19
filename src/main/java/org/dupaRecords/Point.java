package org.dupaRecords;

import java.util.List;

public class Point implements Shape {
    private double x;
    private double y;

    public Point (double x, double y) {
        this.x = x;
        this.y = y;
    }

    @Override
    public double getX () {
        return x;
    }

    @Override
    public double getY () {
        return y;
    }

    @Override
    public List<Point> getPoints() {
        return List.of(this);
    }

    @Override
    public void translate(double dx, double dy) {
        x += dx;
        y += dy;
    }

    @Override
    public void rotate(double angle) {
        return;
    }

    @Override
    public void rotate(double angle, Point center) {
        return;
    }

    @Override
    public void scale(double factorX, double factorY) {
        return;
    }

    @Override
    public BoundingBox getBoundingBox() {
        return new BoundingBox(x, x, y, y);
    }

    @Override
    public Shape copy() {
        return new Point(x, y);
    }
}
