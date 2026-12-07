package org.dupaRecords;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

public interface Shape {
    default double getX() {
        return getBoundingBox().getCenter().getX();
    }
    default double getY() {
        return getBoundingBox().getCenter().getY();
    }

    List<Point> getPoints();
    boolean contains(Point point);
    double getArea();

    default void translate(double dx, double dy) {
        Set<Point> processed = Collections.newSetFromMap(new IdentityHashMap<>());

        for (Point point : getPoints()) {
            if (processed.add(point)) {
                point.translate(dx, dy);
            }
        }
    }

    default void rotate(double angle) {
        rotate(angle, getBoundingBox().getCenter());
    }
    default void rotate(double angle, Point center) {
        Set<Point> processed = Collections.newSetFromMap(new IdentityHashMap<>());

        for (Point point : getPoints()) {
            if (processed.add(point)) {
                point.rotate(angle, center);
            }
        }
    }

    default void scale(double factorX, double factorY) {
        scale(factorX, factorY, getBoundingBox().getCenter());
    }
    default void scale(double factorX, double factorY, Point center) {
        Set<Point> processed = Collections.newSetFromMap(new IdentityHashMap<>());

        for (Point point : getPoints()) {
            if (processed.add(point)) {
                point.scale(factorX, factorY, center);
            }
        }
    }

    BoundingBox getBoundingBox();
    Shape copy();
}
