package org.dupaRecords;

import java.util.List;
import java.util.Objects;

public class Segment implements Shape {
    private final Point start;
    private final Point end;

    public Segment (Point start, Point end) {
        this.start = Objects.requireNonNull(start, "Начальная точка не может быть null");
        this.end = Objects.requireNonNull(end, "Конечная точка не может быть null");
    }

    @Override
    public List<Point> getPoints() {
        return List.of(start, end);
    }

    @Override
    public boolean contains(Point point) {
        return start.distance(point) + end.distance(point) == start.distance(end);
    }

    @Override
    public double getArea() {
        return 0;
    }

    @Override
    public BoundingBox getBoundingBox() {
        return new BoundingBox(Math.min(start.getX(), end.getX()),
                Math.max(start.getX(), end.getX()),
                Math.min(start.getY(), end.getY()),
                Math.max(start.getY(), end.getY()));
    }

    @Override
    public Shape copy() {
        return new Segment((Point)start.copy(), (Point)end.copy());
    }
}
