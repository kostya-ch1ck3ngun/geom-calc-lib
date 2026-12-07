package org.dupaRecords;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ShapeGroup implements Shape {
    private final List<Shape> shapes;

    public ShapeGroup (List<Shape> shapes) {
        Objects.requireNonNull(shapes, "Список не может быть null");

        if (shapes.isEmpty()) {
            throw new IllegalArgumentException("Группа фигур не может быть пустой");
        }

        this.shapes = new ArrayList<>(shapes);
    }

    public List<Shape> getShapes() {
        return shapes;
    }

    public void addShape(Shape shape) {
        shapes.add(shape);
    }

    public void removeShape(Shape shape) {
        if (shapes.contains(shape)) {
            if (shapes.size() > 1) {
                shapes.remove(shape);
            } else {
                throw new IllegalStateException("Нельзя удалить последнюю фигуру");
            }
        } else {
            throw new IllegalArgumentException("Такой фигуры нет в группе");
        }
    }

    @Override
    public List<Point> getPoints() {
        List<Point> points = new ArrayList<>();
        for (Shape shape : shapes) {
            points.addAll(shape.getPoints());
        }
        return points;
    }

    @Override
    public boolean contains(Point point) {
        for (Shape shape : shapes) {
            if (shape.contains(point)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public double getArea() {
        double total = 0;
        for (Shape s : shapes) {
            total += s.getArea();
        }
        return total;
    }

    @Override
    public BoundingBox getBoundingBox() {
        BoundingBox firstBox = shapes.getFirst().getBoundingBox();
        double minX = firstBox.getMinX();
        double maxX = firstBox.getMaxX();
        double minY = firstBox.getMinY();
        double maxY = firstBox.getMaxY();

        for (int i = 1; i < shapes.size(); i++) {
            BoundingBox box = shapes.get(i).getBoundingBox();

            minX = Math.min(box.getMinX(), minX);
            maxX = Math.max(box.getMaxX(), maxX);
            minY = Math.min(box.getMinY(), minY);
            maxY = Math.max(box.getMaxY(), maxY);
        }

        return new BoundingBox(minX, maxX, minY, maxY);
    }

    @Override
    public Shape copy() {
        List<Shape> newShapes = new ArrayList<>();
        for (Shape shape : shapes) {
            newShapes.add(shape.copy());
        }
        return new ShapeGroup(newShapes);
    }
}
