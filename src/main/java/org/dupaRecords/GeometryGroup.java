package org.dupaRecords;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class GeometryGroup implements Transformable {
    private final List<Geometry> elements;

    public GeometryGroup (List<? extends Geometry> elements) {
        Objects.requireNonNull(elements, "Список не может быть null");

        if (elements.isEmpty()) {
            throw new IllegalArgumentException("Группа элементов не может быть пустой");
        }

        this.elements = new ArrayList<>();
        for (Geometry element : elements) {
            Objects.requireNonNull(element, "Элемент не может быть null");
            this.elements.add(element.copy());
        }
    }

    public List<Geometry> getElements() {
        List<Geometry> copiedElements = new ArrayList<>();
        for (Geometry element : elements) {
            copiedElements.add(element.copy());
        }
        return copiedElements;
    }

    public void add(Geometry element) {
        Objects.requireNonNull(element, "Элемент не может быть null");
        elements.add(element.copy());
    }

    public Geometry get(int index) {
        return elements.get(index).copy();
    }

    public int size() {
        return elements.size();
    }

    public void remove(int index) {
        if (index < 0 || index >= elements.size()) {
            throw new IndexOutOfBoundsException("Некорректный индекс элемента: " + index);
        }
        if (elements.size() == 1) {
            throw new IllegalStateException("Нельзя удалить последний элемент");
        }
        elements.remove(index);
    }

    @Override
    public void translate(double dx, double dy) {
        for (Geometry e : elements) {
            e.translate(dx, dy);
        }
    }

    @Override
    public void rotate(double angle, Point center) {
        Objects.requireNonNull(center, "Центр вращения не может быть null");
        for (Geometry e : elements) {
            e.rotate(angle, center);
        }
    }

    @Override
    public void scale(double factorX, double factorY, Point center) {
        Objects.requireNonNull(center, "Центр масштабирования не может быть null");
        if (Math.abs(factorX) < EPSILON || Math.abs(factorY) < EPSILON) {
            throw new IllegalArgumentException("Коэффициент масштабирования не может быть равен нулю");
        }
        for (Geometry e : elements) {
            e.scale(factorX, factorY, center);
        }
    }

    @Override
    public BoundingBox getBoundingBox() {
        BoundingBox firstBox = elements.getFirst().getBoundingBox();
        double minX = firstBox.getMinX();
        double maxX = firstBox.getMaxX();
        double minY = firstBox.getMinY();
        double maxY = firstBox.getMaxY();

        for (int i = 1; i < elements.size(); i++) {
            BoundingBox box = elements.get(i).getBoundingBox();

            minX = Math.min(box.getMinX(), minX);
            maxX = Math.max(box.getMaxX(), maxX);
            minY = Math.min(box.getMinY(), minY);
            maxY = Math.max(box.getMaxY(), maxY);
        }

        return new BoundingBox(minX, maxX, minY, maxY);
    }

    @Override
    public GeometryGroup copy() {
        return new GeometryGroup(elements);
    }
}
