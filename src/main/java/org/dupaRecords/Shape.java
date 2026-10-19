package org.dupaRecords;

import java.util.List;

public interface Shape {
    default double getX() {
        return getBoundingBox().getCenter().getX();
    }
    default double getY() {
        return getBoundingBox().getCenter().getY();
    }

    List<Point> getPoints();

    default void translate(double dx, double dy) {
        for (Point point : getPoints()) {
            point.translate(dx, dy);
        }
    }

    default void rotate(double angle) {
        rotate(angle, getBoundingBox().getCenter());
    }
    default void rotate(double angle, Point center) {
        for (Point point : getPoints()) {
            point.rotate(angle, center);
        }
    }

    default void scale(double factorX, double factorY) {
        scale(factorX, factorY, getBoundingBox().getCenter());
    }
    default void scale(double factorX, double factorY, Point center) {
        for (Point point : getPoints()) {
            point.scale(factorX, factorY, center);
        }
    }

    BoundingBox getBoundingBox();
    Shape copy();
}
