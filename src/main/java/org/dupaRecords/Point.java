package org.dupaRecords;

public class Point implements Shape {
    private double x;
    private double y;

    public Point (double x, double y) {
        this.x = x;
        this.y = y;
    }

    public double getX () {
        return x;
    }

    public double getY () {
        return y;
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
