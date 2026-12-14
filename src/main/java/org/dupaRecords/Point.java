package org.dupaRecords;

import java.util.List;
import java.util.Objects;

public class Point implements Geometry {
    private double x;
    private double y;

    public Point(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public Point(Point other) {
        Objects.requireNonNull(other, "Точка не может быть null");
        this.x = other.x;
        this.y = other.y;
    }

    @Override
    public double getX() {
        return x;
    }

    @Override
    public double getY() {
        return y;
    }

    public double distance(Point other) {
        Objects.requireNonNull(other, "Точка не может быть null");
        return Math.hypot(x - other.getX(), y - other.getY());
    }

    @Override
    public List<Point> getPoints() {
        return List.of(this.copy());
    }

    @Override
    public boolean contains(Point point) {
        if (point == null) {
            return false;
        }
        return Math.abs(x - point.x) < EPSILON && Math.abs(y - point.y) < EPSILON;
    }

    @Override
    public void translate(double dx, double dy) {
        x += dx;
        y += dy;
    }

    @Override
    public void rotate(double angle) {
        return;
    }

    @Override
    public void rotate(double angle, Point center) {
        Objects.requireNonNull(center, "Центр вращения не может быть null");
        double radians = Math.toRadians(angle);
        double cos = Math.cos(radians);
        double sin = Math.sin(radians);

        double dx = this.x - center.getX();
        double dy = this.y - center.getY();

        this.x = center.getX() + (dx * cos - dy * sin);
        this.y = center.getY() + (dx * sin + dy * cos);
    }

    @Override
    public void scale(double factorX, double factorY) {
        if (Math.abs(factorX) < EPSILON || Math.abs(factorY) < EPSILON) {
            throw new IllegalArgumentException("Коэффициент масштабирования не может быть равен нулю");
        }
    }

    @Override
    public void scale(double factorX, double factorY, Point center) {
        Objects.requireNonNull(center, "Центр масштабирования не может быть null");
        if (Math.abs(factorX) < EPSILON || Math.abs(factorY) < EPSILON) {
            throw new IllegalArgumentException("Коэффициент масштабирования не может быть равен нулю");
        }
        double dx = this.x - center.getX();
        double dy = this.y - center.getY();

        this.x = center.getX() + (dx * factorX);
        this.y = center.getY() + (dy * factorY);
    }

    @Override
    public BoundingBox getBoundingBox() {
        return new BoundingBox(x, x, y, y);
    }

    @Override
    public Point copy() {
        return new Point(x, y);
    }
}
