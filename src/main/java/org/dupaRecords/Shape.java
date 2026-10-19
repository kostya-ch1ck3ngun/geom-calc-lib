package org.dupaRecords;

import java.util.List;

public interface Shape {
    default double getX() {
        return getBoundingBox().getCenterX();
    }
    default double getY() {
        return getBoundingBox().getCenterY();
    }
    List<Point> getPoints();
    default void translate(double dx, double dy) {
        for (Point point : getPoints()) {
            point.translate(dx, dy);
        }
    }
    void rotate(double angle);
    void rotate(double angle, Point center);
    void scale(double factorX, double factorY);
    BoundingBox getBoundingBox();
    Shape copy();
}
