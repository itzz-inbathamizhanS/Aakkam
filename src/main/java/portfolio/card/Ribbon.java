package portfolio.card;

import portfolio.math.Quat;
import portfolio.math.Vec3;

/**
 * The surface of a flat strap that follows a curve.
 *
 * Each cross-section is carried on from the one before, so neighbours stay
 * lined up even where the curve points straight at the camera.
 */
public final class Ribbon {
    private static final int SIDES = 12;
    /** Vertices in each ring. The first and last share a place, to close the ring. */
    private static final int RING = SIDES + 1;
    private static final double HALF_DEPTH = .012;

    /** Moves a point that is somewhere it shouldn't be, and says whether it did. */
    public interface Clearance {
        boolean keep(Vec3 point);
    }

    public final float[] positions;
    public final float[] normals;
    public final int[] indices;

    private final int segments;
    private final double halfWidth;
    private final Vec3[] points, tangents, frames;
    private final double[] cos = new double[RING], sin = new double[RING];
    private final Quat bend = new Quat();
    private final Vec3 side = new Vec3(), normal = new Vec3(), cross = new Vec3();
    private double twist;

    public Ribbon(int segments, double halfWidth) {
        this.segments = segments;
        this.halfWidth = halfWidth;
        positions = new float[(segments + 1) * RING * 3];
        normals = new float[positions.length];
        indices = new int[segments * SIDES * 6];
        points = vectors(segments + 1);
        tangents = vectors(segments + 1);
        frames = vectors(segments + 1);
        int next = 0;
        for (int i = 0; i < segments; i++) {
            for (int j = 0; j < SIDES; j++) {
                int n = i * RING + j;
                indices[next++] = n;
                indices[next++] = n + 1;
                indices[next++] = n + RING;
                indices[next++] = n + 1;
                indices[next++] = n + RING + 1;
                indices[next++] = n + RING;
            }
        }
        for (int j = 0; j < RING; j++) {
            double angle = j / (double) SIDES * Math.PI * 2;
            cos[j] = Math.cos(angle);
            sin[j] = Math.sin(angle);
        }
    }

    private static Vec3[] vectors(int count) {
        Vec3[] vectors = new Vec3[count];
        for (int i = 0; i < count; i++) {
            vectors[i] = new Vec3();
        }
        return vectors;
    }

    /** How far the far end is turned against the start, in radians. */
    public double twist() {
        return twist;
    }

    public void reset() {
        twist = 0;
    }

    /**
     * Lays the ribbon along the curve, its far end lying flat along endAxis.
     * The clearance may be null.
     */
    public void update(Curve curve, Vec3 endAxis, double dt, Clearance clearance) {
        for (int i = 0; i <= segments; i++) {
            double t = i / (double) segments;
            curve.point(t, points[i]);
            curve.tangent(t, tangents[i]);
        }
        if (clearance != null) {
            keepClear(clearance);
        }
        carryFrames();
        followTwist(endAxis, dt);
        for (int i = 0; i <= segments; i++) {
            double t = i / (double) segments;
            side.set(frames[i]).rotateAround(tangents[i], twist * t * t * (3 - 2 * t));
            normal.cross(side, tangents[i]).normalize();
            writeRing(i);
        }
    }

    private void keepClear(Clearance clearance) {
        boolean moved = false;
        for (int i = 0; i <= segments; i++) {
            moved |= clearance.keep(points[i]);
        }
        if (moved) {
            for (int i = 0; i <= segments; i++) {
                tangents[i].set(points[Math.min(segments, i + 1)]).sub(points[Math.max(0, i - 1)]).normalize();
            }
        }
    }

    private void carryFrames() {
        frames[0].set(1, 0, 0);
        flatten(frames[0], tangents[0]);
        for (int i = 1; i <= segments; i++) {
            bend.between(tangents[i - 1], tangents[i]);
            frames[i].set(frames[i - 1]).rotate(bend);
            flatten(frames[i], tangents[i]);
        }
    }

    /** Makes v square to the unit vector n. */
    private static void flatten(Vec3 v, Vec3 n) {
        v.addScaled(n, -v.dot(n)).normalize();
    }

    private void followTwist(Vec3 endAxis, double dt) {
        Vec3 frame = frames[segments], tangent = tangents[segments];
        side.set(endAxis);
        flatten(side, tangent);
        double angle = Math.atan2(cross.cross(frame, side).dot(tangent), frame.dot(side));
        // Both faces look the same, so take the smaller turn instead of
        // adding up whole revolutions.
        double target = .5 * Math.atan2(Math.sin(2 * angle), Math.cos(2 * angle));
        twist += (target - twist) * (1 - Math.exp(-14 * dt));
    }

    private void writeRing(int ring) {
        Vec3 center = points[ring];
        int at = ring * RING * 3;
        for (int j = 0; j < RING; j++, at += 3) {
            double across = cos[j] * halfWidth, deep = sin[j] * HALF_DEPTH;
            positions[at] = (float) (center.x + side.x * across + normal.x * deep);
            positions[at + 1] = (float) (center.y + side.y * across + normal.y * deep);
            positions[at + 2] = (float) (center.z + side.z * across + normal.z * deep);
            across = cos[j] / halfWidth;
            deep = sin[j] / HALF_DEPTH;
            cross.set(side).scale(across).addScaled(normal, deep).normalize();
            normals[at] = (float) cross.x;
            normals[at + 1] = (float) cross.y;
            normals[at + 2] = (float) cross.z;
        }
    }
}
