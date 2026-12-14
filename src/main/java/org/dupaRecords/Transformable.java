package org.dupaRecords;

public interface Transformable extends Element {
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

    @Override
    Transformable copy();
}
