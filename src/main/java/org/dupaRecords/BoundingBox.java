package org.dupaRecords;

public class BoundingBox {
    private final double minX;
    private final double maxX;
    private final double minY;
    private final double maxY;

    public BoundingBox (double minX, double maxX, double minY, double maxY) {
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

    public boolean intersects(BoundingBox other) {
        return maxX >= other.minX &&
                minX <= other.maxX &&
                maxY >= other.minY &&
                minY <= other.maxY;
    }

    public boolean contains(Point point) {
        return maxX >= point.getX() &&
                this.minX <= point.getX() &&
                this.maxY >= point.getY() &&
                this.minY <= point.getY();
    }
}
