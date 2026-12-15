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
        throw new UnsupportedOperationException("intersection ещё не реализован");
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
        throw new UnsupportedOperationException("union ещё не реализован");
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
        throw new UnsupportedOperationException("difference ещё не реализован");
    }
}