package org.dupaRecords;

public interface Shape {
    void translate(double dx, double dy);
    void rotate(double angle);
    void rotate(double angle, Point pivot);
    void scale(double factorX, double factorY);
}
