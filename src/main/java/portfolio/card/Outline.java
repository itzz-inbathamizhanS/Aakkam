package portfolio.card;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import portfolio.math.Vec3;

/** A closed flat outline drawn with lines and curves, and a way to fill it with triangles. */
final class Outline {
    /** The corners in order; z is always 0 and the last does not repeat the first. */
    final List<Vec3> points = new ArrayList<>();
    private final int steps;

    /** Each curve is drawn as this many straight steps. */
    Outline(int steps) {
        this.steps = steps;
    }

    Outline to(double x, double y) {
        Vec3 p = new Vec3(x, y, 0);
        if (points.isEmpty() || points.get(points.size() - 1).distance(p) > 1e-9) {
            points.add(p);
        }
        return this;
    }

    Outline curve(double bx, double by, double cx, double cy) {
        Vec3 a = points.get(points.size() - 1);
        for (int i = 1; i <= steps; i++) {
            double t = i / (double) steps, s = 1 - t;
            to(s * s * a.x + 2 * s * t * bx + t * t * cx, s * s * a.y + 2 * s * t * by + t * t * cy);
        }
        return this;
    }

    Outline curve(double bx, double by, double cx, double cy, double dx, double dy) {
        Curve bezier = Curve.bezier(points.get(points.size() - 1), new Vec3(bx, by, 0),
                new Vec3(cx, cy, 0), new Vec3(dx, dy, 0));
        Vec3 p = new Vec3();
        for (int i = 1; i <= steps; i++) {
            bezier.point(i / (double) steps, p);
            to(p.x, p.y);
        }
        return this;
    }

    /** Drops a last corner that repeats the first, and runs the outline anticlockwise. */
    Outline close() {
        if (points.get(0).distance(points.get(points.size() - 1)) < 1e-4) {
            points.remove(points.size() - 1);
        }
        if (area(points) < 0) {
            Collections.reverse(points);
        }
        return this;
    }

    static Outline rounded(double width, double height, double radius, double y, int steps) {
        double r = width / 2, l = -r, t = y + height / 2, b = y - height / 2, c = radius;
        return new Outline(steps).to(l + c, b).to(r - c, b).curve(r, b, r, b + c)
                .to(r, t - c).curve(r, t, r - c, t).to(l + c, t).curve(l, t, l, t - c)
                .to(l, b + c).curve(l, b, l + c, b).close();
    }

    static Outline circle(double x, double y, double radius, int sides) {
        Outline circle = new Outline(1);
        for (int i = 0; i < sides; i++) {
            double angle = i * 2 * Math.PI / sides;
            circle.to(x + radius * Math.cos(angle), y + radius * Math.sin(angle));
        }
        return circle.close();
    }

    static double area(List<Vec3> loop) {
        double sum = 0;
        for (int i = 0; i < loop.size(); i++) {
            Vec3 a = loop.get(i), b = loop.get((i + 1) % loop.size());
            sum += a.x * b.y - b.x * a.y;
        }
        return sum / 2;
    }

    /**
     * The outline moved outwards, by a length for each step along an edge's own
     * normal, so opposite edges stay parallel.
     */
    static List<Vec3> grow(List<Vec3> loop, double amount) {
        List<Vec3> grown = new ArrayList<>();
        int count = loop.size();
        for (int i = 0; i < count; i++) {
            Vec3 p = loop.get(i);
            Vec3 in = p.copy().sub(loop.get((i + count - 1) % count)).normalize();
            Vec3 out = loop.get((i + 1) % count).copy().sub(p).normalize();
            double nx = in.y + out.y, ny = -in.x - out.x;
            // Long spikes at sharp corners are cut short.
            double scale = 2 / Math.max(nx * nx + ny * ny, 1);
            grown.add(new Vec3(p.x + nx * scale * amount, p.y + ny * scale * amount, 0));
        }
        return grown;
    }

    /** Cuts an anticlockwise loop with holes into triangles, three points each. */
    static List<Vec3> fill(List<Vec3> loop, List<List<Vec3>> holes) {
        List<Vec3> ring = new ArrayList<>(loop);
        List<List<Vec3>> waiting = new ArrayList<>(holes);
        // Rightmost hole first, so that a bridge never has to cross another hole.
        waiting.sort((a, b) -> Double.compare(b.get(rightmost(b)).x, a.get(rightmost(a)).x));
        for (List<Vec3> hole : waiting) {
            bridge(ring, hole);
        }
        List<Vec3> triangles = new ArrayList<>();
        while (ring.size() > 3) {
            int ear = findEar(ring);
            int count = ring.size();
            Collections.addAll(triangles, ring.get((ear + count - 1) % count), ring.get(ear),
                    ring.get((ear + 1) % count));
            ring.remove(ear);
        }
        triangles.addAll(ring);
        return triangles;
    }

    private static int findEar(List<Vec3> ring) {
        int count = ring.size(), fallback = 0;
        double best = Double.NEGATIVE_INFINITY;
        for (int i = 0; i < count; i++) {
            Vec3 a = ring.get((i + count - 1) % count), b = ring.get(i), c = ring.get((i + 1) % count);
            double size = turn(a, b, c);
            if (size > best) {
                best = size;
                fallback = i;
            }
            if (size > 0 && isEmpty(ring, a, b, c)) {
                return i;
            }
        }
        // Only slivers are left; the widest does no harm.
        return fallback;
    }

    private static boolean isEmpty(List<Vec3> ring, Vec3 a, Vec3 b, Vec3 c) {
        for (Vec3 p : ring) {
            if (p.distance(a) > 1e-9 && p.distance(b) > 1e-9 && p.distance(c) > 1e-9 && inside(p, a, b, c)) {
                return false;
            }
        }
        return true;
    }

    private static boolean inside(Vec3 p, Vec3 a, Vec3 b, Vec3 c) {
        return turn(a, b, p) >= 0 && turn(b, c, p) >= 0 && turn(c, a, p) >= 0;
    }

    /** Twice the area of a triangle, positive when it runs anticlockwise. */
    private static double turn(Vec3 a, Vec3 b, Vec3 c) {
        return (b.x - a.x) * (c.y - a.y) - (b.y - a.y) * (c.x - a.x);
    }

    private static int rightmost(List<Vec3> loop) {
        int best = 0;
        for (int i = 1; i < loop.size(); i++) {
            if (loop.get(i).x > loop.get(best).x) {
                best = i;
            }
        }
        return best;
    }

    /** Joins a hole to the ring around it with a cut that runs there and back. */
    private static void bridge(List<Vec3> ring, List<Vec3> anticlockwiseHole) {
        List<Vec3> hole = new ArrayList<>(anticlockwiseHole);
        Collections.reverse(hole);
        int start = rightmost(hole), corner = visible(ring, hole.get(start));
        List<Vec3> path = new ArrayList<>();
        for (int i = 0; i <= hole.size(); i++) {
            path.add(hole.get((start + i) % hole.size()));
        }
        path.add(ring.get(corner));
        ring.addAll(corner + 1, path);
    }

    /** A corner of the ring that can be seen from m, looking right. */
    private static int visible(List<Vec3> ring, Vec3 m) {
        int count = ring.size(), corner = 0;
        double nearest = Double.POSITIVE_INFINITY;
        for (int i = 0; i < count; i++) {
            Vec3 a = ring.get(i), b = ring.get((i + 1) % count);
            if (a.y > m.y || b.y < m.y || a.y == b.y) {
                continue;
            }
            double x = a.x + (m.y - a.y) / (b.y - a.y) * (b.x - a.x);
            if (x >= m.x && x < nearest) {
                nearest = x;
                corner = a.x > b.x ? i : (i + 1) % count;
            }
        }
        Vec3 hit = new Vec3(nearest, m.y, 0), p = ring.get(corner);
        double least = Double.POSITIVE_INFINITY;
        int result = corner;
        for (int i = 0; i < count; i++) {
            Vec3 q = ring.get(i);
            boolean blocks = p.y > m.y ? inside(q, m, hit, p) : inside(q, m, p, hit);
            double slope = Math.abs(q.y - m.y) / Math.max(q.x - m.x, 1e-12);
            if (blocks && q.x > m.x && slope < least) {
                least = slope;
                result = i;
            }
        }
        return result;
    }
}
