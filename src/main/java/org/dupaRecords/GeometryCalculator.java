package org.dupaRecords;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class GeometryCalculator {
    private GeometryCalculator() {}

    public static List<Geometry> intersection(GeometryGroup group, Geometry single) {
        Objects.requireNonNull(group, "Группа не может быть null");
        Objects.requireNonNull(single, "Элемент не может быть null");
        return intersection(group, new GeometryGroup(List.of(single)));
    }

    public static List<Geometry> intersection(Geometry single, GeometryGroup group) {
        Objects.requireNonNull(group, "Группа не может быть null");
        Objects.requireNonNull(single, "Элемент не может быть null");
        return intersection(new GeometryGroup(List.of(single)), group);
    }

    public static List<Geometry> intersection(GeometryGroup a, GeometryGroup b) {
        Objects.requireNonNull(a, "Первая группа не может быть null");
        Objects.requireNonNull(b, "Вторая группа не может быть null");

        if (!a.getBoundingBox().intersects(b.getBoundingBox())) {
            return List.of();
        }

        List<Geometry> result = new ArrayList<>();
        for (Geometry elementA : a.getElements()) {
            for (Geometry elementB : b.getElements()) {
                result.addAll(intersection(elementA, elementB));
            }
        }
        return result;
    }

    public static List<Geometry> intersection(Geometry a, Geometry b) {
        Objects.requireNonNull(a, "Первый элемент не может быть null");
        Objects.requireNonNull(b, "Второй элемент не может быть null");

        if (!a.getBoundingBox().intersects(b.getBoundingBox())) {
            return List.of();
        }

        int countA = a.getPoints().size();
        int countB = b.getPoints().size();

        if (countA > countB) {
            return intersection(b, a);
        }

        if (countA == 1) {
            Point p = a.getPoints().getFirst();
            return b.contains(p) ? List.of(p.copy()) : List.of();
        }
        if (countA == 2 && countB == 2) {
            return intersectSegments(toSegment(a), toSegment(b));
        }
        if (countA == 2) {
            return intersectSegmentAndPolygon(toSegment(a), toPolygon(b));
        }
        return intersectPolygons(toPolygon(a), toPolygon(b));
    }

    private static List<Geometry> intersectSegments(Segment s1, Segment s2) {
        throw new UnsupportedOperationException();
    }

    private static List<Geometry> intersectSegmentAndPolygon(Segment s, Polygon p) {
        throw new UnsupportedOperationException();
    }

    private static List<Geometry> intersectPolygons(Polygon p1, Polygon p2) {
        throw new UnsupportedOperationException();
    }



    public static List<Geometry> union(GeometryGroup group, Geometry single) {
        Objects.requireNonNull(group, "Группа не может быть null");
        Objects.requireNonNull(single, "Элемент не может быть null");
        return union(group, new GeometryGroup(List.of(single)));
    }

    public static List<Geometry> union(Geometry single, GeometryGroup group) {
        Objects.requireNonNull(group, "Группа не может быть null");
        Objects.requireNonNull(single, "Элемент не может быть null");
        return union(new GeometryGroup(List.of(single)), group);
    }

    public static List<Geometry> union(GeometryGroup a, GeometryGroup b) {
        Objects.requireNonNull(a, "Первая группа не может быть null");
        Objects.requireNonNull(b, "Вторая группа не может быть null");

        if (!a.getBoundingBox().intersects(b.getBoundingBox())) {
            List<Geometry> result = new ArrayList<>();
            result.addAll(unionAll(a.getElements()));
            result.addAll(unionAll(b.getElements()));
            return result;
        }

        List<Geometry> pool = new ArrayList<>(a.getElements());
        pool.addAll(b.getElements());
        return unionAll(pool);
    }

    public static List<Geometry> union(Geometry a, Geometry b) {
        Objects.requireNonNull(a, "Первый элемент не может быть null");
        Objects.requireNonNull(b, "Второй элемент не может быть null");

        if (intersection(a, b).isEmpty()) {
            return List.of(a.copy(), b.copy());
        }

        int countA = a.getPoints().size();
        int countB = b.getPoints().size();

        if (countA > countB) {
            return union(b, a);
        }

        if (countA == 1) {
            return List.of(b.copy());
        }
        if (countA == 2 && countB == 2) {
            return unionSegments(toSegment(a), toSegment(b));
        }
        if (countA == 2) {
            return unionSegmentAndPolygon(toSegment(a), toPolygon(b));
        }
        return unionPolygons(toPolygon(a), toPolygon(b));
    }

    private static List<Geometry> unionSegments(Segment s1, Segment s2) {
        throw new UnsupportedOperationException();
    }

    private static List<Geometry> unionSegmentAndPolygon(Segment s, Polygon p) {
        throw new UnsupportedOperationException();
    }

    private static List<Geometry> unionPolygons(Polygon p1, Polygon p2) {
        throw new UnsupportedOperationException();
    }

    private static List<Geometry> unionAll(List<Geometry> elements) {
        List<Geometry> pool = new ArrayList<>(elements);

        int i = 0;
        while (i < pool.size()) {
            boolean merged = false;

            for (int j = i + 1; j < pool.size(); j++) {
                Geometry a = pool.get(i);
                Geometry b = pool.get(j);

                if (!intersection(a, b).isEmpty()) {
                    List<Geometry> united = union(a, b);
                    if (united.size() == 1) {
                        pool.set(i, united.getFirst());
                        pool.remove(j);
                        merged = true;
                        break;
                    }
                }
            }

            if (!merged) {
                i++;
            }
        }

        return pool;
    }



    public static List<Geometry> difference(GeometryGroup group, Geometry single) {
        Objects.requireNonNull(group, "Группа не может быть null");
        Objects.requireNonNull(single, "Элемент не может быть null");
        return difference(group, new GeometryGroup(List.of(single)));
    }

    public static List<Geometry> difference(Geometry single, GeometryGroup group) {
        Objects.requireNonNull(group, "Группа не может быть null");
        Objects.requireNonNull(single, "Элемент не может быть null");
        return difference(new GeometryGroup(List.of(single)), group);
    }

    public static List<Geometry> difference(GeometryGroup a, GeometryGroup b) {
        Objects.requireNonNull(a, "Первая группа не может быть null");
        Objects.requireNonNull(b, "Вторая группа не может быть null");

        if (!a.getBoundingBox().intersects(b.getBoundingBox())) {
            return a.getElements();
        }

        List<Geometry> result = new ArrayList<>();

        for (Geometry elementA : a.getElements()) {
            if (!elementA.getBoundingBox().intersects(b.getBoundingBox())) {
                result.add(elementA);
                continue;
            }

            List<Geometry> remainders = List.of(elementA);

            for (Geometry elementB : b.getElements()) {
                List<Geometry> nextRemainders = new ArrayList<>();

                for (Geometry rem : remainders) {
                    nextRemainders.addAll(difference(rem, elementB));
                }

                remainders = nextRemainders;
                if (remainders.isEmpty()) {
                    break;
                }
            }
            result.addAll(remainders);
        }
        return result;
    }

    public static List<Geometry> difference(Geometry a, Geometry b) {
        Objects.requireNonNull(a, "Первый элемент не может быть null");
        Objects.requireNonNull(b, "Второй элемент не может быть null");

        if (!a.getBoundingBox().intersects(b.getBoundingBox())) {
            return List.of(a.copy());
        }

        int countA = a.getPoints().size();
        int countB = b.getPoints().size();

        if (countA == 1) {
            return b.contains(a.getPoints().getFirst()) ? List.of() : List.of(a.copy());
        }
        if (countA == 2) {
            if (countB == 1) return List.of(a.copy());
            if (countB == 2) return diffSegments(toSegment(a), toSegment(b));
            return diffSegmentAndPolygon(toSegment(a), toPolygon(b));
        }
        if (countB < 3) {
            return List.of(a.copy());
        }
        return diffPolygons(toPolygon(a), toPolygon(b));
    }

    private static List<Geometry> diffSegments(Segment s1, Segment s2) {
        throw new UnsupportedOperationException();
    }

    private static List<Geometry> diffSegmentAndPolygon(Segment s, Polygon p) {
        throw new UnsupportedOperationException();
    }

    private static List<Geometry> diffPolygons(Polygon p1, Polygon p2) {
        throw new UnsupportedOperationException();
    }

    private static Segment toSegment(Geometry g) {
        List<Point> pts = g.getPoints();
        return new Segment(pts.get(0), pts.get(1));
    }

    private static Polygon toPolygon(Geometry g) {
        return new Polygon(g.getPoints());
    }
}