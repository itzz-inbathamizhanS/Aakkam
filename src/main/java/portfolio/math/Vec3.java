package portfolio.math;

/** A point or direction in 3D. Mutable, so the animation loop creates no garbage. */
public final class Vec3 {
    public double x, y, z;

    public Vec3() {
    }

    public Vec3(double x, double y, double z) {
        set(x, y, z);
    }

    public Vec3 set(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
        return this;
    }

    public Vec3 set(Vec3 v) {
        return set(v.x, v.y, v.z);
    }

    public Vec3 copy() {
        return new Vec3(x, y, z);
    }

    public Vec3 add(Vec3 v) {
        return set(x + v.x, y + v.y, z + v.z);
    }

    public Vec3 sub(Vec3 v) {
        return set(x - v.x, y - v.y, z - v.z);
    }

    public Vec3 scale(double s) {
        return set(x * s, y * s, z * s);
    }

    public Vec3 addScaled(Vec3 v, double s) {
        return set(x + v.x * s, y + v.y * s, z + v.z * s);
    }

    public double dot(Vec3 v) {
        return x * v.x + y * v.y + z * v.z;
    }

    /** Sets this to a × b. Either argument may be this vector. */
    public Vec3 cross(Vec3 a, Vec3 b) {
        return set(a.y * b.z - a.z * b.y, a.z * b.x - a.x * b.z, a.x * b.y - a.y * b.x);
    }

    public double lengthSquared() {
        return dot(this);
    }

    public double length() {
        return Math.sqrt(dot(this));
    }

    public double distance(Vec3 v) {
        double dx = x - v.x, dy = y - v.y, dz = z - v.z;
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    public Vec3 normalize() {
        double length = length();
        return length > 0 ? scale(1 / length) : this;
    }

    public Vec3 clampLength(double max) {
        double length = length();
        return length > max ? scale(max / length) : this;
    }

    public Vec3 rotate(Quat q) {
        double tx = 2 * (q.y * z - q.z * y);
        double ty = 2 * (q.z * x - q.x * z);
        double tz = 2 * (q.x * y - q.y * x);
        return set(x + q.w * tx + q.y * tz - q.z * ty,
                y + q.w * ty + q.z * tx - q.x * tz,
                z + q.w * tz + q.x * ty - q.y * tx);
    }

    /** Rotates by the opposite of q. */
    public Vec3 unrotate(Quat q) {
        double tx = 2 * (q.z * y - q.y * z);
        double ty = 2 * (q.x * z - q.z * x);
        double tz = 2 * (q.y * x - q.x * y);
        return set(x + q.w * tx - q.y * tz + q.z * ty,
                y + q.w * ty - q.z * tx + q.x * tz,
                z + q.w * tz - q.x * ty + q.y * tx);
    }

    /** Rotates around a unit axis. */
    public Vec3 rotateAround(Vec3 axis, double angle) {
        double cos = Math.cos(angle), sin = Math.sin(angle), k = dot(axis) * (1 - cos);
        return set(x * cos + (axis.y * z - axis.z * y) * sin + axis.x * k,
                y * cos + (axis.z * x - axis.x * z) * sin + axis.y * k,
                z * cos + (axis.x * y - axis.y * x) * sin + axis.z * k);
    }
}
