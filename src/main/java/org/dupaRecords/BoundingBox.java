package org.dupaRecords;

public class BoundingBox {
    private final double minX;
    private final double maxX;
    private final double minY;
    private final double maxY;

    public BoundingBox (double minX, double maxX, double minY, double maxY) {
        if (minX > maxX || minY > maxY) {
            throw new IllegalArgumentException("Минимальные координаты не могут быть больше максимальных");
        }

        this.minX = minX;
        this.maxX = maxX;
        this.minY = minY;
        this.maxY = maxY;
    }

    public double getMinX() {
        return minX;
    }

    public double getMaxX() {
        return maxX;
    }

    public double getMinY() {
        return minY;
    }

    public double getMaxY() {
        return maxY;
    }

    public Point getCenter() {
        return new Point((minX + maxX) / 2.0, (minY + maxY) / 2.0);
    }

    public double getWidth() {
        return maxX - minX;
    }

    public double getHeight() {
        return maxY - minY;
    }

    public double getArea() {
        return getWidth() * getHeight();
    }

    public boolean intersects(BoundingBox other) {
        if (other == null) return false;
        return maxX >= other.minX - Shape.EPSILON &&
                minX <= other.maxX + Shape.EPSILON &&
                maxY >= other.minY - Shape.EPSILON &&
                minY <= other.maxY + Shape.EPSILON;
    }

    public boolean contains(Point point) {
        if (point == null) return false;
        return maxX >= point.getX() - Shape.EPSILON &&
                minX <= point.getX() + Shape.EPSILON &&
                maxY >= point.getY() - Shape.EPSILON &&
                minY <= point.getY() + Shape.EPSILON;
    }
}
