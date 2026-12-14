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

        List<Point> copiedPoints = new ArrayList<>();
        for (Point point : points) {
            copiedPoints.add(Objects.requireNonNull(point, "Точка не может быть null").copy());
        }
        this.points = List.copyOf(copiedPoints);

        if (getArea() < EPSILON) {
            throw new IllegalArgumentException("Точки полигона не должны лежать на одной прямой");
        }
    }

    public Point getPoint(int index) {
        return points.get(index).copy();
    }

    public int getPointsCount() {
        return points.size();
    }

    public List<Segment> getSegments() {
        List<Segment> segments = new ArrayList<>();
        int size = points.size();

        for (int i = 0; i < size; i++) {
            Point current = points.get(i).copy();
            Point next = points.get((i + 1) % size).copy();

            segments.add(new Segment(current, next));
        }

        return segments;
    }

    @Override
    public List<Point> getPoints() {
        List<Point> copiedPoints = new ArrayList<>();
        for (Point point : points) {
            copiedPoints.add(point.copy());
        }
        return copiedPoints;
    }

    @Override
    public boolean contains(Point point) {
        if (point == null) {
            return false;
        }

        if (!getBoundingBox().contains(point)) {
            return false;
        }

        for (Segment segment : getSegments()) {
            if (segment.contains(point)) {
                return true;
            }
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
    public double getPerimeter() {
        double perimeter = 0;
        int size = points.size();
        for (int i = 0; i < size; i++) {
            perimeter += points.get(i).distance(points.get((i + 1) % size));
        }
        return perimeter;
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

    @Override
    public void translate(double dx, double dy) {
        for (Point p : points) {
            p.translate(dx, dy);
        }
    }

    @Override
    public void rotate(double angle, Point center) {
        Objects.requireNonNull(center, "Центр вращения не может быть null");
        for (Point p : points) {
            p.rotate(angle, center);
        }
    }

    @Override
    public void scale(double factorX, double factorY, Point center) {
        Objects.requireNonNull(center, "Центр масштабирования не может быть null");
        if (Math.abs(factorX) < EPSILON || Math.abs(factorY) < EPSILON) {
            throw new IllegalArgumentException("Коэффициент масштабирования не может быть равен нулю");
        }
        for (Point p : points) {
            p.scale(factorX, factorY, center);
        }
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
    public Polygon copy() {
        List<Point> newPoints = new ArrayList<>();
        for (Point point : points) {
            newPoints.add(point.copy());
        }
        return new Polygon(newPoints);
    }
}
