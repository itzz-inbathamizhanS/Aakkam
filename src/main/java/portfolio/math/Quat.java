package portfolio.math;

/** A rotation. */
public final class Quat {
    public double x, y, z, w = 1;

    public Quat set(double x, double y, double z, double w) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.w = w;
        return this;
    }

    public Quat set(Quat q) {
        return set(q.x, q.y, q.z, q.w);
    }

    public Quat normalize() {
        double s = 1 / Math.sqrt(x * x + y * y + z * z + w * w);
        return set(x * s, y * s, z * s, w * s);
    }

    /** Turns by a small rotation vector given in world space. */
    public Quat turn(double rx, double ry, double rz) {
        double hx = rx / 2, hy = ry / 2, hz = rz / 2;
        return set(x + hx * w + hy * z - hz * y,
                y + hy * w + hz * x - hx * z,
                z + hz * w + hx * y - hy * x,
                w - hx * x - hy * y - hz * z).normalize();
    }

    /** Sets the shortest rotation from one unit vector to another. */
    public Quat between(Vec3 from, Vec3 to) {
        double r = from.dot(to) + 1;
        if (r < 1e-9) {
            return Math.abs(from.x) > Math.abs(from.z)
                    ? set(-from.y, from.x, 0, 0).normalize()
                    : set(0, -from.z, from.y, 0).normalize();
        }
        return set(from.y * to.z - from.z * to.y, from.z * to.x - from.x * to.z,
                from.x * to.y - from.y * to.x, r).normalize();
    }

    /** The turn around the vertical axis, in radians. */
    public double yaw() {
        return Math.atan2(2 * (w * y + x * z), 1 - 2 * (x * x + y * y));
    }
}
