package org.dupaRecords;

public interface Curve extends Geometry {
    double getLength();

    @Override
    Curve copy();
}
