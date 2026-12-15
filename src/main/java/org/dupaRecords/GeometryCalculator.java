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
            if (countB == 1) {
                return List.of(a.copy());
            }
            if (countB == 2) {
                return diffSegments(toSegment(a), toSegment(b));
            }
            return diffSegmentAndPolygon(toSegment(a), toPolygon(b));
        }
        if (countB < 3) {
            return List.of(a.copy());
        }
        return diffPolygons(toPolygon(a), toPolygon(b));
    }



    private static Segment toSegment(Geometry g) {
        List<Point> pts = g.getPoints();
        return new Segment(pts.get(0), pts.get(1));
    }

    private static Polygon toPolygon(Geometry g) {
        return new Polygon(g.getPoints());
    }



    private static List<Geometry> intersectSegments(Segment s1, Segment s2) {
        Point a = s1.getStart();
        Point b = s1.getEnd();
        Point c = s2.getStart();
        Point d = s2.getEnd();

        double rx = b.getX() - a.getX();
        double ry = b.getY() - a.getY();
        double sx = d.getX() - c.getX();
        double sy = d.getY() - c.getY();

        double qpx = c.getX() - a.getX();
        double qpy = c.getY() - a.getY();

        double rLen = s1.getLength();
        double sLen = s2.getLength();
        double rxs = cross(rx, ry, sx, sy);
        double qpxr = cross(qpx, qpy, rx, ry);

        if (Math.abs(rxs) < Element.EPSILON * rLen * sLen) {
            if (Math.abs(qpxr) >= Element.EPSILON * rLen) {
                return List.of();
            }

            double rDotR = rx * rx + ry * ry;
            double tc = (qpx * rx + qpy * ry) / rDotR;
            double td = ((d.getX() - a.getX()) * rx + (d.getY() - a.getY()) * ry) / rDotR;

            double tMin = Math.min(tc, td);
            double tMax = Math.max(tc, td);
            double tEps = Element.EPSILON / rLen;

            double overlapStart = Math.max(0.0, tMin);
            double overlapEnd = Math.min(1.0, tMax);

            if (overlapStart > overlapEnd + tEps) {
                return List.of();
            }

            Point pStart = pointAt(a, rx, ry, overlapStart);
            Point pEnd = pointAt(a, rx, ry, overlapEnd);

            if (pStart.distance(pEnd) < Element.EPSILON) {
                return List.of(pStart);
            }

            return List.of(new Segment(pStart, pEnd));
        }

        double t = cross(qpx, qpy, sx, sy) / rxs;
        double u = qpxr / rxs;

        double tEps = Element.EPSILON / rLen;
        double uEps = Element.EPSILON / sLen;

        if (t >= -tEps && t <= 1.0 + tEps && u >= -uEps && u <= 1.0 + uEps) {
            double clampedT = Math.max(0.0, Math.min(1.0, t));
            return List.of(pointAt(a, rx, ry, clampedT));
        }

        return List.of();
    }

    private static List<Geometry> unionSegments(Segment s1, Segment s2) {
        Point a = s1.getStart();
        Point b = s1.getEnd();
        Point c = s2.getStart();
        Point d = s2.getEnd();

        double rx = b.getX() - a.getX();
        double ry = b.getY() - a.getY();
        double sx = d.getX() - c.getX();
        double sy = d.getY() - c.getY();

        double rLen = s1.getLength();
        double sLen = s2.getLength();
        double rxs = cross(rx, ry, sx, sy);

        if (Math.abs(rxs) >= Element.EPSILON * rLen * sLen) {
            return List.of(s1.copy(), s2.copy());
        }

        double rDotR = rx * rx + ry * ry;
        double tc = ((c.getX() - a.getX()) * rx + (c.getY() - a.getY()) * ry) / rDotR;
        double td = ((d.getX() - a.getX()) * rx + (d.getY() - a.getY()) * ry) / rDotR;

        double unionStart = Math.min(0.0, Math.min(tc, td));
        double unionEnd = Math.max(1.0, Math.max(tc, td));

        return List.of(new Segment(
                pointAt(a, rx, ry, unionStart),
                pointAt(a, rx, ry, unionEnd)
        ));
    }

    private static List<Geometry> diffSegments(Segment s1, Segment s2) {
        Point a = s1.getStart();
        Point b = s1.getEnd();
        Point c = s2.getStart();
        Point d = s2.getEnd();

        double rx = b.getX() - a.getX();
        double ry = b.getY() - a.getY();
        double sx = d.getX() - c.getX();
        double sy = d.getY() - c.getY();
        double qpx = c.getX() - a.getX();
        double qpy = c.getY() - a.getY();

        double rLen = s1.getLength();
        double sLen = s2.getLength();
        double rxs = cross(rx, ry, sx, sy);
        double qpxr = cross(qpx, qpy, rx, ry);

        if (Math.abs(rxs) >= Element.EPSILON * rLen * sLen || Math.abs(qpxr) >= Element.EPSILON * rLen) {
            return List.of(s1.copy());
        }

        double rDotR = rx * rx + ry * ry;
        double tc = (qpx * rx + qpy * ry) / rDotR;
        double td = ((d.getX() - a.getX()) * rx + (d.getY() - a.getY()) * ry) / rDotR;

        double tMin = Math.min(tc, td);
        double tMax = Math.max(tc, td);
        double tEps = Element.EPSILON / rLen;

        if (tMax <= tEps || tMin >= 1.0 - tEps) {
            return List.of(s1.copy());
        }

        List<Geometry> remainders = new ArrayList<>();

        if (tMin > tEps) {
            remainders.add(new Segment(a.copy(), pointAt(a, rx, ry, tMin)));
        }

        if (1.0 - tMax > tEps) {
            remainders.add(new Segment(pointAt(a, rx, ry, tMax), b.copy()));
        }

        return remainders;
    }

    private static double cross(double ax, double ay, double bx, double by) {
        return ax * by - ay * bx;
    }

    private static Point pointAt(Point start, double rx, double ry, double t) {
        return new Point(start.getX() + t * rx, start.getY() + t * ry);
    }



    private static List<Geometry> intersectSegmentAndPolygon(Segment s, Polygon p) {
        List<Point> rawHits = collectSegmentPolygonHits(s, p);

        List<Point> splitPoints = buildSortedSplitPoints(s, rawHits);

        List<Segment> insideSegments = new ArrayList<>();
        for (int i = 0; i < splitPoints.size() - 1; i++) {
            Segment sub = new Segment(splitPoints.get(i), splitPoints.get(i + 1));
            if (p.contains(sub.getMidpoint())) {
                appendOrMergeSegment(insideSegments, sub);
            }
        }

        List<Geometry> result = new ArrayList<>(insideSegments);

        for (Point hit : rawHits) {
            boolean coveredBySegment = false;
            for (Segment seg : insideSegments) {
                if (seg.contains(hit)) {
                    coveredBySegment = true;
                    break;
                }
            }

            boolean alreadyAdded = false;
            for (Geometry g : result) {
                if (g.contains(hit)) {
                    alreadyAdded = true;
                    break;
                }
            }

            if (!coveredBySegment && !alreadyAdded) {
                result.add(hit.copy());
            }
        }

        return result;
    }

    private static List<Geometry> unionSegmentAndPolygon(Segment s, Polygon p) {
        List<Point> rawHits = collectSegmentPolygonHits(s, p);
        List<Point> splitPoints = buildSortedSplitPoints(s, rawHits);

        for (int i = 0; i < splitPoints.size() - 1; i++) {
            Segment sub = new Segment(splitPoints.get(i), splitPoints.get(i + 1));
            if (!p.contains(sub.getMidpoint())) {
                return List.of(s.copy(), p.copy());
            }
        }

        return List.of(p.copy());
    }

    private static List<Geometry> diffSegmentAndPolygon(Segment s, Polygon p) {
        List<Point> rawHits = collectSegmentPolygonHits(s, p);

        List<Point> splitPoints = buildSortedSplitPoints(s, rawHits);

        List<Segment> outsideSegments = new ArrayList<>();
        for (int i = 0; i < splitPoints.size() - 1; i++) {
            Segment sub = new Segment(splitPoints.get(i), splitPoints.get(i + 1));
            if (!p.contains(sub.getMidpoint())) {
                appendOrMergeSegment(outsideSegments, sub);
            }
        }

        return new ArrayList<>(outsideSegments);
    }

    private static List<Point> collectSegmentPolygonHits(Segment s, Polygon p) {
        List<Point> hits = new ArrayList<>();
        for (Segment edge : p.getSegments()) {
            for (Geometry g : intersectSegments(s, edge)) {
                hits.addAll(g.getPoints());
            }
        }
        return hits;
    }

    private static List<Point> buildSortedSplitPoints(Segment s, List<Point> hits) {
        Point start = s.getStart();
        Point end = s.getEnd();
        double rx = end.getX() - start.getX();
        double ry = end.getY() - start.getY();
        double rDotR = rx * rx + ry * ry;

        List<Point> all = new ArrayList<>();
        all.add(start);
        all.add(end);
        all.addAll(hits);

        all.sort((p1, p2) -> {
            double t1 = ((p1.getX() - start.getX()) * rx + (p1.getY() - start.getY()) * ry) / rDotR;
            double t2 = ((p2.getX() - start.getX()) * rx + (p2.getY() - start.getY()) * ry) / rDotR;
            return Double.compare(t1, t2);
        });

        List<Point> unique = new ArrayList<>();
        for (Point pt : all) {
            if (unique.isEmpty() || unique.getLast().distance(pt) >= Element.EPSILON) {
                unique.add(pt);
            }
        }
        return unique;
    }

    private static void appendOrMergeSegment(List<Segment> list, Segment next) {
        if (!list.isEmpty() && list.getLast().getEnd().distance(next.getStart()) < Element.EPSILON) {
            Segment prev = list.removeLast();
            list.add(new Segment(prev.getStart(), next.getEnd()));
        } else {
            list.add(next);
        }
    }



    private static List<Geometry> intersectPolygons(Polygon p1, Polygon p2) {
        List<Point> ccw1 = toCounterClockwise(p1.getPoints());
        List<Point> ccw2 = toCounterClockwise(p2.getPoints());

        List<Point> canonicalVertices = new ArrayList<>();
        for (Point pt : ccw1) canonicalizePoint(pt, canonicalVertices);
        for (Point pt : ccw2) canonicalizePoint(pt, canonicalVertices);

        List<Geometry> rawEdgeHits = new ArrayList<>();
        List<Point> allSplitCandidates = new ArrayList<>();

        for (Segment e1 : buildRingSegments(ccw1)) {
            for (Segment e2 : buildRingSegments(ccw2)) {
                for (Geometry hit : intersectSegments(e1, e2)) {
                    rawEdgeHits.add(hit);
                    for (Point pt : hit.getPoints()) {
                        allSplitCandidates.add(canonicalizePoint(pt, canonicalVertices));
                    }
                }
            }
        }

        List<DirectedEdge> edges1 = splitPolygonEdges(ccw1, allSplitCandidates, canonicalVertices);
        List<DirectedEdge> edges2 = splitPolygonEdges(ccw2, allSplitCandidates, canonicalVertices);

        List<DirectedEdge> boundaryEdges = new ArrayList<>();

        for (DirectedEdge e : edges1) {
            Point mid = new Segment(e.from(), e.to()).getMidpoint();
            boolean insideP2 = isStrictlyInside(mid, p2);
            boolean sharedSameDirection = containsDirectedEdge(edges2, e.from(), e.to());

            if ((insideP2 || sharedSameDirection) && !containsDirectedEdge(boundaryEdges, e.from(), e.to())) {
                boundaryEdges.add(e);
            }
        }

        for (DirectedEdge e : edges2) {
            Point mid = new Segment(e.from(), e.to()).getMidpoint();
            if (isStrictlyInside(mid, p1) && !containsDirectedEdge(boundaryEdges, e.from(), e.to())) {
                boundaryEdges.add(e);
            }
        }

        List<Polygon> resultPolygons = tracePolygons(boundaryEdges);
        List<Geometry> result = new ArrayList<>(resultPolygons);

        List<Point> resultVertices = new ArrayList<>();
        for (Polygon poly : resultPolygons) {
            resultVertices.addAll(poly.getPoints());
        }

        for (Geometry hit : rawEdgeHits) {
            if (hit.getPoints().size() == 2) {
                Segment seg = toSegment(hit);
                List<Point> parts = buildSortedSplitPoints(seg, resultVertices);
                for (int i = 0; i < parts.size() - 1; i++) {
                    Segment sub = new Segment(parts.get(i), parts.get(i + 1));
                    if (!isCoveredByGeometries(sub.getMidpoint(), result)) {
                        result.add(sub);
                    }
                }
            }
        }

        for (Geometry hit : rawEdgeHits) {
            if (hit.getPoints().size() == 1) {
                Point pt = hit.getPoints().getFirst();
                if (!isCoveredByGeometries(pt, result)) {
                    result.add(pt.copy());
                }
            }
        }

        return result;
    }

    private static List<Geometry> unionPolygons(Polygon p1, Polygon p2) {
        List<Point> ccw1 = toCounterClockwise(p1.getPoints());
        List<Point> ccw2 = toCounterClockwise(p2.getPoints());

        List<Point> canonicalVertices = new ArrayList<>();
        for (Point pt : ccw1) canonicalizePoint(pt, canonicalVertices);
        for (Point pt : ccw2) canonicalizePoint(pt, canonicalVertices);

        List<Point> allSplitCandidates = new ArrayList<>();
        for (Segment e1 : buildRingSegments(ccw1)) {
            for (Segment e2 : buildRingSegments(ccw2)) {
                for (Geometry hit : intersectSegments(e1, e2)) {
                    for (Point pt : hit.getPoints()) {
                        allSplitCandidates.add(canonicalizePoint(pt, canonicalVertices));
                    }
                }
            }
        }

        List<DirectedEdge> edges1 = splitPolygonEdges(ccw1, allSplitCandidates, canonicalVertices);
        List<DirectedEdge> edges2 = splitPolygonEdges(ccw2, allSplitCandidates, canonicalVertices);

        List<DirectedEdge> boundaryEdges = new ArrayList<>();

        for (DirectedEdge e : edges1) {
            Point mid = new Segment(e.from(), e.to()).getMidpoint();
            boolean outsideP2 = !p2.contains(mid);
            boolean sharedSameDirection = containsDirectedEdge(edges2, e.from(), e.to());

            if ((outsideP2 || sharedSameDirection) && !containsDirectedEdge(boundaryEdges, e.from(), e.to())) {
                boundaryEdges.add(e);
            }
        }

        for (DirectedEdge e : edges2) {
            Point mid = new Segment(e.from(), e.to()).getMidpoint();
            if (!p1.contains(mid) && !containsDirectedEdge(boundaryEdges, e.from(), e.to())) {
                boundaryEdges.add(e);
            }
        }

        List<Geometry> result = new ArrayList<>();
        boolean[] used = new boolean[boundaryEdges.size()];

        for (int i = 0; i < boundaryEdges.size(); i++) {
            if (used[i]) continue;

            DirectedEdge startEdge = boundaryEdges.get(i);
            used[i] = true;

            List<Point> cycle = new ArrayList<>();
            cycle.add(startEdge.from());
            DirectedEdge current = startEdge;

            while (true) {
                Point v = current.to();
                if (v.distance(startEdge.from()) < Element.EPSILON) {
                    break;
                }
                cycle.add(v);

                int nextIdx = findNextEdgeIndex(boundaryEdges, used, current);
                if (nextIdx == -1) {
                    break;
                }
                used[nextIdx] = true;
                current = boundaryEdges.get(nextIdx);
            }

            List<Point> simplified = removeCollinearVertices(cycle);
            if (simplified.size() >= 3) {
                double area = signedArea2(simplified) / 2.0;
                if (area <= -Element.EPSILON) {
                    return List.of(p1.copy(), p2.copy());
                }
                if (area >= Element.EPSILON) {
                    result.add(new Polygon(simplified));
                }
            }
        }

        return result.isEmpty() ? List.of(p1.copy(), p2.copy()) : result;
    }

    private static List<Geometry> diffPolygons(Polygon p1, Polygon p2) {
        List<Point> ccw1 = toCounterClockwise(p1.getPoints());
        List<Point> ccw2 = toCounterClockwise(p2.getPoints());

        List<Point> canonicalVertices = new ArrayList<>();
        for (Point pt : ccw1) canonicalizePoint(pt, canonicalVertices);
        for (Point pt : ccw2) canonicalizePoint(pt, canonicalVertices);

        List<Point> allSplitCandidates = new ArrayList<>();
        for (Segment e1 : buildRingSegments(ccw1)) {
            for (Segment e2 : buildRingSegments(ccw2)) {
                for (Geometry hit : intersectSegments(e1, e2)) {
                    for (Point pt : hit.getPoints()) {
                        allSplitCandidates.add(canonicalizePoint(pt, canonicalVertices));
                    }
                }
            }
        }

        List<DirectedEdge> edges1 = splitPolygonEdges(ccw1, allSplitCandidates, canonicalVertices);
        List<DirectedEdge> edges2 = splitPolygonEdges(ccw2, allSplitCandidates, canonicalVertices);

        List<DirectedEdge> boundaryEdges = new ArrayList<>();

        for (DirectedEdge e : edges1) {
            Point mid = new Segment(e.from(), e.to()).getMidpoint();
            boolean strictlyInsideP2 = isStrictlyInside(mid, p2);
            boolean sharedSameDirection = containsDirectedEdge(edges2, e.from(), e.to());

            if (!strictlyInsideP2 && !sharedSameDirection && !containsDirectedEdge(boundaryEdges, e.from(), e.to())) {
                boundaryEdges.add(e);
            }
        }

        for (DirectedEdge e : edges2) {
            Point mid = new Segment(e.from(), e.to()).getMidpoint();
            if (isStrictlyInside(mid, p1)) {
                DirectedEdge reversed = new DirectedEdge(e.to(), e.from());
                if (!containsDirectedEdge(boundaryEdges, reversed.from(), reversed.to())) {
                    boundaryEdges.add(reversed);
                }
            }
        }

        List<Geometry> result = new ArrayList<>();
        boolean[] used = new boolean[boundaryEdges.size()];

        for (int i = 0; i < boundaryEdges.size(); i++) {
            if (used[i]) continue;

            DirectedEdge startEdge = boundaryEdges.get(i);
            used[i] = true;

            List<Point> cycle = new ArrayList<>();
            cycle.add(startEdge.from());
            DirectedEdge current = startEdge;

            while (true) {
                Point v = current.to();
                if (v.distance(startEdge.from()) < Element.EPSILON) {
                    break;
                }
                cycle.add(v);

                int nextIdx = findNextEdgeIndex(boundaryEdges, used, current);
                if (nextIdx == -1) {
                    break;
                }
                used[nextIdx] = true;
                current = boundaryEdges.get(nextIdx);
            }

            List<Point> simplified = removeCollinearVertices(cycle);
            if (simplified.size() >= 3) {
                double area = signedArea2(simplified) / 2.0;

                if (area <= -Element.EPSILON) {
                    return splitHoleDifference(p1, p2);
                }

                if (area >= Element.EPSILON) {
                    result.add(new Polygon(simplified));
                }
            }
        }

        return result;
    }

    private record DirectedEdge(Point from, Point to) {}

    private static List<Point> toCounterClockwise(List<Point> points) {
        List<Point> copy = new ArrayList<>();
        for (Point p : points) {
            copy.add(p.copy());
        }
        if (signedArea2(copy) < 0) {
            java.util.Collections.reverse(copy);
        }
        return copy;
    }

    private static double signedArea2(List<Point> points) {
        double sum = 0.0;
        int n = points.size();
        for (int i = 0; i < n; i++) {
            Point curr = points.get(i);
            Point next = points.get((i + 1) % n);
            sum += curr.getX() * next.getY() - next.getX() * curr.getY();
        }
        return sum;
    }

    private static List<Segment> buildRingSegments(List<Point> ring) {
        List<Segment> segments = new ArrayList<>();
        for (int i = 0; i < ring.size(); i++) {
            segments.add(new Segment(ring.get(i), ring.get((i + 1) % ring.size())));
        }
        return segments;
    }

    private static Point canonicalizePoint(Point pt, List<Point> pool) {
        for (Point existing : pool) {
            if (existing.distance(pt) < Element.EPSILON) {
                return existing;
            }
        }
        Point copy = pt.copy();
        pool.add(copy);
        return copy;
    }

    private static List<DirectedEdge> splitPolygonEdges(List<Point> ring, List<Point> candidates, List<Point> canonicalPool) {
        List<DirectedEdge> result = new ArrayList<>();
        for (int i = 0; i < ring.size(); i++) {
            Point start = canonicalizePoint(ring.get(i), canonicalPool);
            Point end = canonicalizePoint(ring.get((i + 1) % ring.size()), canonicalPool);
            Segment edge = new Segment(start, end);

            List<Point> hitsOnEdge = new ArrayList<>();
            for (Point c : candidates) {
                if (edge.contains(c)) {
                    hitsOnEdge.add(c);
                }
            }

            List<Point> sorted = buildSortedSplitPoints(edge, hitsOnEdge);
            for (int j = 0; j < sorted.size() - 1; j++) {
                Point from = canonicalizePoint(sorted.get(j), canonicalPool);
                Point to = canonicalizePoint(sorted.get(j + 1), canonicalPool);
                if (from.distance(to) >= Element.EPSILON) {
                    result.add(new DirectedEdge(from, to));
                }
            }
        }
        return result;
    }

    private static boolean isStrictlyInside(Point pt, Polygon poly) {
        if (!poly.contains(pt)) {
            return false;
        }
        for (Segment edge : poly.getSegments()) {
            if (edge.contains(pt)) {
                return false;
            }
        }
        return true;
    }

    private static boolean containsDirectedEdge(List<DirectedEdge> edges, Point from, Point to) {
        for (DirectedEdge e : edges) {
            if (e.from().distance(from) < Element.EPSILON && e.to().distance(to) < Element.EPSILON) {
                return true;
            }
        }
        return false;
    }

    private static boolean isCoveredByGeometries(Point pt, List<Geometry> geometries) {
        for (Geometry g : geometries) {
            if (g.contains(pt)) {
                return true;
            }
        }
        return false;
    }

    private static List<Polygon> tracePolygons(List<DirectedEdge> edges) {
        List<Polygon> polygons = new ArrayList<>();
        boolean[] used = new boolean[edges.size()];

        for (int i = 0; i < edges.size(); i++) {
            if (used[i]) continue;

            DirectedEdge startEdge = edges.get(i);
            used[i] = true;

            List<Point> cycle = new ArrayList<>();
            cycle.add(startEdge.from());
            DirectedEdge current = startEdge;

            while (true) {
                Point v = current.to();
                if (v.distance(startEdge.from()) < Element.EPSILON) {
                    break;
                }
                cycle.add(v);

                int nextIdx = findNextEdgeIndex(edges, used, current);
                if (nextIdx == -1) {
                    break;
                }
                used[nextIdx] = true;
                current = edges.get(nextIdx);
            }

            List<Point> simplified = removeCollinearVertices(cycle);
            if (simplified.size() >= 3 && Math.abs(signedArea2(simplified)) / 2.0 >= Element.EPSILON) {
                polygons.add(new Polygon(simplified));
            }
        }

        return polygons;
    }

    private static int findNextEdgeIndex(List<DirectedEdge> edges, boolean[] used, DirectedEdge current) {
        Point v = current.to();
        double backAngle = Math.atan2(current.from().getY() - v.getY(), current.from().getX() - v.getX());

        int bestIdx = -1;
        double minClockwiseSweep = Double.POSITIVE_INFINITY;

        for (int i = 0; i < edges.size(); i++) {
            if (used[i]) continue;
            DirectedEdge candidate = edges.get(i);
            if (candidate.from().distance(v) >= Element.EPSILON) continue;

            double outAngle = Math.atan2(candidate.to().getY() - v.getY(), candidate.to().getX() - v.getX());
            double sweep = backAngle - outAngle;
            while (sweep <= 0) sweep += 2.0 * Math.PI;
            while (sweep > 2.0 * Math.PI) sweep -= 2.0 * Math.PI;

            if (sweep < minClockwiseSweep) {
                minClockwiseSweep = sweep;
                bestIdx = i;
            }
        }
        return bestIdx;
    }

    private static List<Point> removeCollinearVertices(List<Point> vertices) {
        if (vertices.size() < 3) return vertices;
        List<Point> clean = new ArrayList<>();
        int n = vertices.size();
        for (int i = 0; i < n; i++) {
            Point prev = vertices.get((i - 1 + n) % n);
            Point curr = vertices.get(i);
            Point next = vertices.get((i + 1) % n);

            double dist = prev.distance(next);
            if (dist < Element.EPSILON) continue;

            double area2 = Math.abs(cross(
                    curr.getX() - prev.getX(), curr.getY() - prev.getY(),
                    next.getX() - prev.getX(), next.getY() - prev.getY()
            ));
            if (area2 / dist >= Element.EPSILON) {
                clean.add(curr);
            }
        }
        return clean;
    }

    private static List<Geometry> splitHoleDifference(Polygon p1, Polygon p2) {
        BoundingBox box = p1.getBoundingBox();
        double splitX = p2.getBoundingBox().getCenter().getX();
        double minY = box.getMinY() - 1.0;
        double maxY = box.getMaxY() + 1.0;

        Polygon leftHalf = new Polygon(List.of(
                new Point(box.getMinX() - 1.0, minY),
                new Point(splitX, minY),
                new Point(splitX, maxY),
                new Point(box.getMinX() - 1.0, maxY)
        ));

        Polygon rightHalf = new Polygon(List.of(
                new Point(splitX, minY),
                new Point(box.getMaxX() + 1.0, minY),
                new Point(box.getMaxX() + 1.0, maxY),
                new Point(splitX, maxY)
        ));

        List<Geometry> result = new ArrayList<>();
        for (Geometry part : intersectPolygons(p1, leftHalf)) {
            if (part.getPoints().size() >= 3) {
                result.addAll(diffPolygons(toPolygon(part), p2));
            }
        }
        for (Geometry part : intersectPolygons(p1, rightHalf)) {
            if (part.getPoints().size() >= 3) {
                result.addAll(diffPolygons(toPolygon(part), p2));
            }
        }
        return result;
    }
}