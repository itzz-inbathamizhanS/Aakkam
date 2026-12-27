package portfolio.card;

import java.util.List;
import portfolio.math.Vec3;

/** A line through space, followed by t from 0 to 1. */
public interface Curve {
    void point(double t, Vec3 out);

    /** The direction of travel at t, one unit long. */
    default void tangent(double t, Vec3 out) {
        double delta = .0001;
        point(Math.min(1, t + delta), out);
        double x = out.x, y = out.y, z = out.z;
        point(Math.max(0, t - delta), out);
        out.set(x - out.x, y - out.y, z - out.z).normalize();
    }

    /**
     * Like point, but u is a share of the length, so even steps of u are evenly
     * spaced. Measures the whole curve each time; to ask more than once, ask a
     * {@link #measured} curve.
     */
    default void atLength(double u, Vec3 out) {
        measured(this).atLength(u, out);
    }

    default void tangentAtLength(double u, Vec3 out) {
        measured(this).tangentAtLength(u, out);
    }

    /** A smooth curve through all the points. They may be moved between calls. */
    static Curve smooth(boolean closed, List<Vec3> points) {
        return new SmoothCurve(closed, points);
    }

    static Curve bezier(Vec3 a, Vec3 b, Vec3 c, Vec3 d) {
        return (t, out) -> {
            double s = 1 - t;
            double wa = s * s * s, wb = 3 * s * s * t, wc = 3 * s * t * t, wd = t * t * t;
            out.set(wa * a.x + wb * b.x + wc * c.x + wd * d.x,
                    wa * a.y + wb * b.y + wc * c.y + wd * d.y,
                    wa * a.z + wb * b.z + wc * c.z + wd * d.z);
        };
    }

    static Curve line(Vec3 a, Vec3 b) {
        return new StraightLine(a, b);
    }

    /** Several curves end to end, each taking a share of t that matches its length. */
    static Curve path(Curve... curves) {
        return new CurvePath(curves);
    }

    /** The same curve with its length measured once. The curve must not move afterwards. */
    static Curve measured(Curve curve) {
        return curve instanceof MeasuredCurve || curve instanceof StraightLine ? curve : new MeasuredCurve(curve);
    }
}

/** A Catmull-Rom spline with centripetal spacing, which doesn't loop at tight bends. */
final class SmoothCurve implements Curve {
    private final boolean closed;
    private final List<Vec3> points;
    private final Vec3 before = new Vec3(), after = new Vec3();

    SmoothCurve(boolean closed, List<Vec3> points) {
        this.closed = closed;
        this.points = points;
    }

    @Override
    public void point(double t, Vec3 out) {
        int count = points.size();
        double p = (closed ? count : count - 1) * t;
        int i = (int) Math.floor(p);
        double s = p - i;
        if (!closed && i >= count - 1) {
            i = count - 2;
            s = 1;
        }
        Vec3 p1 = points.get(i % count), p2 = points.get((i + 1) % count);
        // An open curve carries straight on past its two ends.
        Vec3 p0 = closed || i > 0
                ? points.get((i + count - 1) % count)
                : before.set(p1).scale(2).sub(p2);
        Vec3 p3 = closed || i + 2 < count
                ? points.get((i + 2) % count)
                : after.set(p2).scale(2).sub(p1);
        double d0 = spacing(p0, p1), d1 = spacing(p1, p2), d2 = spacing(p2, p3);
        // Two points in the same place would divide by zero.
        if (d1 < 1e-4) {
            d1 = 1;
        }
        if (d0 < 1e-4) {
            d0 = d1;
        }
        if (d2 < 1e-4) {
            d2 = d1;
        }
        out.set(blend(p0.x, p1.x, p2.x, p3.x, d0, d1, d2, s),
                blend(p0.y, p1.y, p2.y, p3.y, d0, d1, d2, s),
                blend(p0.z, p1.z, p2.z, p3.z, d0, d1, d2, s));
    }

    private static double spacing(Vec3 a, Vec3 b) {
        return Math.sqrt(a.distance(b));
    }

    private static double blend(double x0, double x1, double x2, double x3,
            double d0, double d1, double d2, double s) {
        double start = ((x1 - x0) / d0 - (x2 - x0) / (d0 + d1) + (x2 - x1) / d1) * d1;
        double end = ((x2 - x1) / d1 - (x3 - x1) / (d1 + d2) + (x3 - x2) / d2) * d1;
        double c2 = 3 * (x2 - x1) - 2 * start - end;
        double c3 = 2 * (x1 - x2) + start + end;
        return x1 + s * (start + s * (c2 + s * c3));
    }
}

final class StraightLine implements Curve {
    private final Vec3 a, b;

    StraightLine(Vec3 a, Vec3 b) {
        this.a = a;
        this.b = b;
    }

    @Override
    public void point(double t, Vec3 out) {
        out.set(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t, a.z + (b.z - a.z) * t);
    }

    @Override
    public void tangent(double t, Vec3 out) {
        out.set(b.x - a.x, b.y - a.y, b.z - a.z).normalize();
    }

    @Override
    public void atLength(double u, Vec3 out) {
        point(u, out);
    }

    @Override
    public void tangentAtLength(double u, Vec3 out) {
        tangent(u, out);
    }
}

final class CurvePath implements Curve {
    private final Curve[] curves;
    /** How far along the path each curve ends. */
    private final double[] ends;

    CurvePath(Curve... curves) {
        this.curves = new Curve[curves.length];
        ends = new double[curves.length];
        double sum = 0;
        for (int i = 0; i < curves.length; i++) {
            MeasuredCurve curve = new MeasuredCurve(curves[i]);
            this.curves[i] = curve;
            sum += curve.length();
            ends[i] = sum;
        }
    }

    @Override
    public void point(double t, Vec3 out) {
        int last = curves.length - 1;
        double distance = t * ends[last];
        int i = 0;
        while (i < last && ends[i] < distance) {
            i++;
        }
        double length = ends[i] - (i == 0 ? 0 : ends[i - 1]);
        curves[i].atLength(length == 0 ? 0 : 1 - (ends[i] - distance) / length, out);
    }
}

final class MeasuredCurve implements Curve {
    private static final int DIVISIONS = 200;

    private final Curve curve;
    /** The distance travelled at each of the evenly spaced t. */
    private final double[] lengths = new double[DIVISIONS + 1];

    MeasuredCurve(Curve curve) {
        this.curve = curve;
        Vec3 from = new Vec3(), to = new Vec3();
        curve.point(0, from);
        for (int i = 1; i <= DIVISIONS; i++) {
            curve.point(i / (double) DIVISIONS, to);
            lengths[i] = lengths[i - 1] + to.distance(from);
            from.set(to);
        }
    }

    double length() {
        return lengths[DIVISIONS];
    }

    @Override
    public void point(double t, Vec3 out) {
        curve.point(t, out);
    }

    @Override
    public void tangent(double t, Vec3 out) {
        curve.tangent(t, out);
    }

    @Override
    public void atLength(double u, Vec3 out) {
        curve.point(toT(u), out);
    }

    @Override
    public void tangentAtLength(double u, Vec3 out) {
        curve.tangent(toT(u), out);
    }

    private double toT(double u) {
        double distance = u * length();
        int low = 0, high = DIVISIONS;
        while (high - low > 1) {
            int middle = (low + high) / 2;
            if (lengths[middle] <= distance) {
                low = middle;
            } else {
                high = middle;
            }
        }
        double step = lengths[high] - lengths[low];
        double part = step == 0 ? 0 : (distance - lengths[low]) / step;
        return (low + part) / DIVISIONS;
    }
}
