package org.dupaRecords;

import java.util.ArrayList;
import java.util.List;

public class GeometryCalculator {
    public static double getArea(Shape shape) {
        if (shape instanceof ShapeGroup) {
            double total = 0;
            for (Shape s : ((ShapeGroup) shape).getShapes()) {
                total += getArea(s);
            }
            return total;
        }

        List<Point> points = shape.getPoints();
        if (points.size() < 3) {
            return 0;
        }

        double total = 0;
        int n = points.size();

        for (int i = 0; i < n; i++) {
            Point current = points.get(i);
            Point next = points.get((i + 1) % n);

            total += current.getX() * next.getY() - next.getX() * current.getY();
        }

        return Math.abs(total) / 2;
    }
}