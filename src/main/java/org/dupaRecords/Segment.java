package org.dupaRecords;

import java.util.List;
import java.util.Objects;

public class Segment implements Shape {
    private final Point start;
    private final Point end;

    public Segment(Point start, Point end) {
        this.start = Objects.requireNonNull(start, "Начальная точка не может быть null").copy();
        this.end = Objects.requireNonNull(end, "Конечная точка не может быть null").copy();
    }

    public Point getStart() {
        return start.copy();
    }

    public Point getEnd() {
        return end.copy();
    }

    public double getLength() {
        return start.distance(end);
    }

    public Point getMidpoint() {
        return new Point((start.getX() + end.getX()) / 2.0, (start.getY() + end.getY()) / 2.0);
    }

    @Override
    public List<Point> getPoints() {
        return List.of(start.copy(), end.copy());
    }

    @Override
    public boolean contains(Point point) {
        if (point == null) {
            return false;
        }
        return Math.abs(start.distance(point) + end.distance(point) - start.distance(end)) < EPSILON;
    }

    @Override
    public double getArea() {
        return 0;
    }

    @Override
    public void translate(double dx, double dy) {
        start.translate(dx, dy);
        end.translate(dx, dy);
    }

    @Override
    public void rotate(double angle, Point center) {
        start.rotate(angle, center);
        end.rotate(angle, center);
    }

    @Override
    public void scale(double factorX, double factorY, Point center) {
        start.scale(factorX, factorY, center);
        end.scale(factorX, factorY, center);
    }

    @Override
    public BoundingBox getBoundingBox() {
        return new BoundingBox(Math.min(start.getX(), end.getX()),
                Math.max(start.getX(), end.getX()),
                Math.min(start.getY(), end.getY()),
                Math.max(start.getY(), end.getY()));
    }

    @Override
    public Segment copy() {
        return new Segment(start.copy(), end.copy());
    }
}
