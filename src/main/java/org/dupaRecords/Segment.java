package org.dupaRecords;

public class Segment implements Shape {
    private Point start;
    private Point end;

    public Segment (Point start, Point end) {
        this.start = start;
        this.end = end;
    }

    @Override
    public void translate(double dx, double dy) {

    }

    @Override
    public void rotate(double angle) {

    }

    @Override
    public void rotate(double angle, Point pivot) {

    }

    @Override
    public void scale(double factorX, double factorY) {

    }
}
