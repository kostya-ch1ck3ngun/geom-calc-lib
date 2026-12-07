package org.dupaRecords;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Polygon implements Shape {
    private final List<Point> points;

    public Polygon(List<Point> points) {
        Objects.requireNonNull(points, "Список не может быть null");

        if (points.size() < 3) {
            throw new IllegalArgumentException("Полигон может содержать 3 и более вершин");
        }

        this.points = List.copyOf(points);
    }

    @Override
    public List<Point> getPoints() {
        return points;
    }

    @Override
    public boolean contains(Point point) {
        if (!getBoundingBox().contains(point)) {
            return false;
        }

        boolean isInside = false;
        double px = point.getX();
        double py = point.getY();
        int size = points.size();

        for (int i = 0; i < size; i++) {
            Point current = points.get(i);
            Point next = points.get((i + 1) % size);

            double cx = current.getX();
            double cy = current.getY();
            double nx = next.getX();
            double ny = next.getY();

            if ((cy > py) != (ny > py)) {
                if (px < ((nx - cx) * (py - cy) / (ny - cy) + cx)) {
                    isInside = !isInside;
                }
            }
        }

        return isInside;
    }

    @Override
    public double getArea() {
        double total = 0;
        int n = points.size();

        for (int i = 0; i < n; i++) {
            Point current = points.get(i);
            Point next = points.get((i + 1) % n);

            total += current.getX() * next.getY() - next.getX() * current.getY();
        }

        return Math.abs(total) / 2;
    }

    public List<Segment> getSegments() {
        List<Segment> segments = new ArrayList<>();
        int size = points.size();

        for (int i = 0; i < size; i++) {
            Point current = points.get(i);
            Point next = points.get((i + 1) % size);

            segments.add(new Segment(current, next));
        }

        return segments;
    }

    @Override
    public BoundingBox getBoundingBox() {
        Point firstPoint = points.getFirst();
        double minX = firstPoint.getX();
        double maxX = firstPoint.getX();
        double minY = firstPoint.getY();
        double maxY = firstPoint.getY();
        for (Point point : points) {
            minX = Math.min(point.getX(), minX);
            maxX = Math.max(point.getX(), maxX);
            minY = Math.min(point.getY(), minY);
            maxY = Math.max(point.getY(), maxY);
        }
        return new BoundingBox(minX, maxX, minY, maxY);
    }

    @Override
    public Shape copy() {
        List<Point> newPoints = new ArrayList<>();
        for (Point point : points) {
            newPoints.add((Point) point.copy());
        }
        return new Polygon(newPoints);
    }
}
