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

    public static Shape intersection(Shape shapeA, Shape shapeB) {
        if (!shapeA.getBoundingBox().intersects(shapeB.getBoundingBox())) {
            return null;
        }

        if (shapeA instanceof ShapeGroup groupA) {
            return intersectGroupWithShape(groupA, shapeB);
        } else if (shapeB instanceof ShapeGroup groupB) {
            return intersectGroupWithShape(groupB, shapeA);
        }

        if (shapeA instanceof Point pointA) {
            return shapeB.contains(pointA) ? pointA : null;
        } else if (shapeB instanceof Point pointB) {
            return shapeA.contains(pointB) ? pointB : null;
        }

        if (shapeA instanceof Segment segmentA && shapeB instanceof Segment segmentB) {
            return intersectSegments(segmentA, segmentB);
        }

        if (shapeA instanceof Segment segmentA && shapeB instanceof Polygon polygonB) {
            return intersectSegmentWithPolygon(segmentA, polygonB);
        } else if (shapeA instanceof Polygon polygonA && shapeB instanceof Segment segmentB) {
            return intersectSegmentWithPolygon(segmentB, polygonA);
        }

        if (shapeA instanceof Polygon polygonA && shapeB instanceof Polygon polygonB) {
            return intersectPolygons(polygonA, polygonB);
        }

        return null;
    }

    private static Shape intersectGroupWithShape(ShapeGroup group, Shape otherShape) {
        List<Shape> resultGroup = new ArrayList<>();

        for (Shape shape : group.getShapes()) {
            Shape result = intersection(shape, otherShape);
            if (result != null) {
                resultGroup.add(result);
            }
        }

        if (resultGroup.isEmpty()) {
            return null;
        }
        if (resultGroup.size() == 1) {
            return resultGroup.getFirst();
        }

        return new ShapeGroup(resultGroup);
    }

    private static Shape intersectSegments(Segment a, Segment b) {
        double x1 = a.getPoints().getFirst().getX();
        double y1 = a.getPoints().getFirst().getY();
        double x2 = a.getPoints().getLast().getX();
        double y2 = a.getPoints().getLast().getY();

        double x3 = b.getPoints().getFirst().getX();
        double y3 = b.getPoints().getFirst().getY();
        double x4 = b.getPoints().getLast().getX();
        double y4 = b.getPoints().getLast().getY();

        double det = (x1 - x2) * (y3 - y4) - (y1 - y2) * (x3 - x4);

        if (det == 0) {
            double crossProduct = (x2 - x1) * (y3 - y1) - (y2 - y1) * (x3 - x1);

            if (crossProduct == 0) {
                double minX = Math.max(Math.min(x1, x2), Math.min(x3, x4));
                double maxX = Math.min(Math.max(x1, x2), Math.max(x3, x4));
                double minY = Math.max(Math.min(y1, y2), Math.min(y3, y4));
                double maxY = Math.min(Math.max(y1, y2), Math.max(y3, y4));

                if (minX <= maxX && minY <= maxY) {
                    if (minX == maxX && minY == maxY) {
                        return new Point(minX, minY);
                    } else {
                        boolean positiveSlope = (x1 != x2) ? ((x2 - x1) * (y2 - y1) >= 0) : ((x4 - x3) * (y4 - y3) >= 0);

                        if (positiveSlope) {
                            return new Segment(new Point(minX, minY), new Point(maxX, maxY));
                        } else {
                            return new Segment(new Point(minX, maxY), new Point(maxX, minY));
                        }
                    }
                }
            }
            return null;
        }

        double t = ((x1 - x3) * (y3 - y4) - (y1 - y3) * (x3 - x4)) / det;
        double u = -((x1 - x2) * (y1 - y3) - (y1 - y2) * (x1 - x3)) / det;

        if (t >= 0 && t <= 1 && u >= 0 && u <= 1) {
            double intersectX = x1 + t * (x2 - x1);
            double intersectY = y1 + t * (y2 - y1);
            return new Point(intersectX, intersectY);
        }

        return null;
    }

    private static Shape intersectSegmentWithPolygon(Segment segment, Polygon polygon) {
        return null;
    }

    private static Shape intersectPolygons(Polygon polyA, Polygon polyB) {
        return null;
    }

    public static Shape union(Shape shapeA, Shape shapeB) {
        return null;
    }

    public static Shape difference(Shape shapeA, Shape shapeB) {
        if (!shapeA.getBoundingBox().intersects(shapeB.getBoundingBox())) {
            return shapeA;
        }
        return null;
    }
}