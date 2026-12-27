package portfolio.math;

/** 4 by 4 matrices, column by column as the graphics card expects them. */
public final class Mat4 {
    private Mat4() {
    }

    /** Places something in the world. */
    public static float[] place(float[] out, Vec3 p, Quat q) {
        double x = q.x, y = q.y, z = q.z, w = q.w;
        return set(out, 1 - 2 * (y * y + z * z), 2 * (x * y + w * z), 2 * (x * z - w * y), 0,
                2 * (x * y - w * z), 1 - 2 * (x * x + z * z), 2 * (y * z + w * x), 0,
                2 * (x * z + w * y), 2 * (y * z - w * x), 1 - 2 * (x * x + y * y), 0,
                p.x, p.y, p.z, 1);
    }

    /** A camera at eye that looks straight ahead, along -z. The angle is its height of view. */
    public static float[] camera(float[] out, Vec3 eye, double angle, double aspect, double near, double far) {
        double f = 1 / Math.tan(angle / 2), a = (far + near) / (near - far), b = 2 * far * near / (near - far);
        return set(out, f / aspect, 0, 0, 0, 0, f, 0, 0, 0, 0, a, -1,
                -eye.x * f / aspect, -eye.y * f, -eye.z * a + b, eye.z);
    }

    /** Makes a piece of a camera's picture fill all of it. The piece is given by its middle and half its size. */
    public static float[] crop(float[] out, double x, double y, double halfWidth, double halfHeight) {
        for (int i = 0; i < 16; i += 4) {
            out[i] = (float) ((out[i] - x * out[i + 3]) / halfWidth);
            out[i + 1] = (float) ((out[i + 1] - y * out[i + 3]) / halfHeight);
        }
        return out;
    }

    /** What a far-away lamp at eye sees when it is turned to the origin: a box without perspective. */
    public static float[] lamp(float[] out, Vec3 eye, double left, double right, double bottom, double top,
            double near, double far) {
        Vec3 back = eye.copy().normalize();
        Vec3 side = new Vec3().cross(new Vec3(0, 1, 0), back).normalize();
        Vec3 up = new Vec3().cross(back, side);
        double sx = 2 / (right - left), sy = 2 / (top - bottom), sz = -2 / (far - near);
        return set(out, side.x * sx, up.x * sy, back.x * sz, 0,
                side.y * sx, up.y * sy, back.y * sz, 0,
                side.z * sx, up.z * sy, back.z * sz, 0,
                -side.dot(eye) * sx - (right + left) / (right - left),
                -up.dot(eye) * sy - (top + bottom) / (top - bottom),
                -back.dot(eye) * sz - (far + near) / (far - near), 1);
    }

    private static float[] set(float[] out, double... values) {
        for (int i = 0; i < 16; i++) {
            out[i] = (float) values[i];
        }
        return out;
    }
}
