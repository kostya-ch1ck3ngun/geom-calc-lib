package org.dupaRecords;

import java.util.List;

public interface Geometry extends Transformable {
    List<Point> getPoints();
    boolean contains(Point point);

    @Override
    Geometry copy();
}
