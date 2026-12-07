package org.dupaRecords;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public class ShapeGroup implements Shape {
    private final List<Shape> shapes;

    public ShapeGroup (List<Shape> shapes) {
        Objects.requireNonNull(shapes, "Список не может быть null");

        if (shapes.isEmpty()) {
            throw new IllegalArgumentException("Группа фигур не может быть пустой");
        }

        this.shapes = new ArrayList<>();
        for (Shape shape : shapes) {
            Objects.requireNonNull(shape, "Фигура не может быть null");
            if (shape == this) {
                throw new IllegalArgumentException("Нельзя добавить группу саму в себя");
            }
            this.shapes.add(shape.copy());
        }
    }

    public ShapeGroup(Shape... shapes) {
        this(Arrays.asList(shapes));
    }

    public List<Shape> getShapes() {
        List<Shape> copiedShapes = new ArrayList<>();
        for (Shape shape : shapes) {
            copiedShapes.add(shape.copy());
        }
        return copiedShapes;
    }

    public void addShape(Shape shape) {
        Objects.requireNonNull(shape, "Фигура не может быть null");
        if (shape == this) {
            throw new IllegalArgumentException("Нельзя добавить группу саму в себя");
        }
        shapes.add(shape.copy());
    }

    public Shape getShape(int index) {
        return shapes.get(index).copy();
    }

    public int getShapesCount() {
        return shapes.size();
    }

    public void removeShape(int index) {
        if (index < 0 || index >= shapes.size()) {
            throw new IndexOutOfBoundsException("Некорректный индекс фигуры: " + index);
        }
        if (shapes.size() == 1) {
            throw new IllegalStateException("Нельзя удалить последнюю фигуру");
        }
        shapes.remove(index);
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
        if (point == null) {
            return false;
        }
        for (Shape shape : shapes) {
            if (shape.contains(point)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public double getArea() {
        Shape shape = shapes.getFirst();
        for (int i = 1; i < shapes.size(); i++) {
            shape = GeometryCalculator.union(shape, shapes.get(i));
        }
        return shape.getArea();
    }

    @Override
    public void translate(double dx, double dy) {
        for (Shape s : shapes) {
            s.translate(dx, dy);
        }
    }

    @Override
    public void rotate(double angle, Point center) {
        for (Shape s : shapes) {
            s.rotate(angle, center);
        }
    }

    @Override
    public void scale(double factorX, double factorY, Point center) {
        for (Shape s : shapes) {
            s.scale(factorX, factorY, center);
        }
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
    public ShapeGroup copy() {
        List<Shape> newShapes = new ArrayList<>();
        for (Shape shape : shapes) {
            newShapes.add(shape.copy());
        }
        return new ShapeGroup(newShapes);
    }
}
