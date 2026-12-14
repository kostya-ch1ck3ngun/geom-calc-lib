package org.dupaRecords;

public interface Element {
    double EPSILON = 1e-9;

    default double getX() {
        return getBoundingBox().getCenter().getX();
    }

    default double getY() {
        return getBoundingBox().getCenter().getY();
    }

    BoundingBox getBoundingBox();

    Element copy();
}
