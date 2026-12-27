package portfolio.card;

import java.util.ArrayList;
import java.util.List;
import portfolio.math.Quat;
import portfolio.math.Vec3;

/** Triangles being built up: points, the way the surface faces at each, and picture positions. */
final class Mesh {
    /** Position (3), normal (3) and picture position (2) of one corner. */
    static final int STRIDE = 8;

    private final List<double[]> corners = new ArrayList<>();
    private final List<int[]> triangles = new ArrayList<>();

    int corner(Vec3 p, Vec3 n, double u, double v) {
        corners.add(new double[] {p.x, p.y, p.z, n.x, n.y, n.z, u, v});
        return corners.size() - 1;
    }

    void triangle(int a, int b, int c) {
        triangles.add(new int[] {a, b, c});
    }

    /** A flat triangle with its own corners, facing the side where a, b, c run anticlockwise. */
    void flat(Vec3 a, Vec3 b, Vec3 c) {
        Vec3 n = new Vec3().cross(b.copy().sub(a), c.copy().sub(a)).normalize();
        triangle(corner(a, n, 0, 0), corner(b, n, 0, 0), corner(c, n, 0, 0));
    }

    /** Joins neighbouring rows of a (rows + 1) by (columns + 1) grid of corners. */
    void grid(int first, int rows, int columns) {
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < columns; j++) {
                int a = first + i * (columns + 1) + j, b = a + columns + 1;
                triangle(a, b, a + 1);
                triangle(b, b + 1, a + 1);
            }
        }
    }

    Mesh add(Mesh other) {
        int first = corners.size();
        corners.addAll(other.corners);
        for (int[] t : other.triangles) {
            triangle(t[0] + first, t[1] + first, t[2] + first);
        }
        return this;
    }

    Mesh move(double x, double y, double z) {
        for (double[] c : corners) {
            c[0] += x;
            c[1] += y;
            c[2] += z;
        }
        return this;
    }

    Mesh turn(Quat q) {
        Vec3 v = new Vec3();
        for (double[] c : corners) {
            v.set(c[0], c[1], c[2]).rotate(q);
            c[0] = v.x;
            c[1] = v.y;
            c[2] = v.z;
            v.set(c[3], c[4], c[5]).rotate(q);
            c[3] = v.x;
            c[4] = v.y;
            c[5] = v.z;
        }
        return this;
    }

    Mesh turn(Vec3 axis, double angle) {
        double s = Math.sin(angle / 2);
        return turn(new Quat().set(axis.x * s, axis.y * s, axis.z * s, Math.cos(angle / 2)));
    }

    Mesh stretch(double x, double y, double z) {
        Vec3 n = new Vec3();
        for (double[] c : corners) {
            c[0] *= x;
            c[1] *= y;
            c[2] *= z;
            n.set(c[3] / x, c[4] / y, c[5] / z).normalize();
            c[3] = n.x;
            c[4] = n.y;
            c[5] = n.z;
        }
        return this;
    }

    float[] vertices() {
        float[] all = new float[corners.size() * STRIDE];
        int at = 0;
        for (double[] c : corners) {
            for (double value : c) {
                all[at++] = (float) value;
            }
        }
        return all;
    }

    int[] indices() {
        int[] all = new int[triangles.size() * 3];
        int at = 0;
        for (int[] t : triangles) {
            for (int index : t) {
                all[at++] = index;
            }
        }
        return all;
    }
}
