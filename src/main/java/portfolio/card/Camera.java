package portfolio.card;

import portfolio.math.Mat4;
import portfolio.math.Vec3;

/** Where the scene is seen from. The still picture on the page matches this view. */
final class Camera {
    final Vec3 eye = new Vec3(0, .8, 13.8);
    final float[] matrix = new float[16];
    private double tangent;
    private double aspect;

    void resize(double width, double height) {
        aspect = width / height;
        double angle = Math.toRadians(width < 700 ? 43 : 36);
        // A narrow window steps back until the straps fit.
        eye.z = width < 700 ? Math.max(13.8, 6.4 / aspect) : 13.8;
        tangent = Math.tan(angle / 2);
        Mat4.camera(matrix, eye, angle, aspect, .1, 60);
    }

    /** The direction from the eye through a place on the screen, both axes from -1 to 1. */
    Vec3 ray(double x, double y, Vec3 out) {
        return out.set(x * tangent * aspect, y * tangent, -1).normalize();
    }
}
