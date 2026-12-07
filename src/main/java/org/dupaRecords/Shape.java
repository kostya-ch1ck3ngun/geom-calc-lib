package org.dupaRecords;

import java.util.List;

public interface Shape {
    double EPSILON = 1e-9;

    default double getX() {
        return getBoundingBox().getCenter().getX();
    }
    default double getY() {
        return getBoundingBox().getCenter().getY();
    }

    List<Point> getPoints();
    boolean contains(Point point);
    double getArea();

    void translate(double dx, double dy);

    default void rotate(double angle) {
        rotate(angle, getBoundingBox().getCenter());
    }
    void rotate(double angle, Point center);

    default void scale(double factor) {
        scale(factor, factor);
    }
    default void scale(double factorX, double factorY) {
        scale(factorX, factorY, getBoundingBox().getCenter());
    }
    void scale(double factorX, double factorY, Point center);

    BoundingBox getBoundingBox();
    Shape copy();
}
