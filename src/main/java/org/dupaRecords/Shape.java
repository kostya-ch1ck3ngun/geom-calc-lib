package org.dupaRecords;

public interface Shape extends Geometry {
    double getArea();
    double getPerimeter();

    @Override
    Shape copy();
}
