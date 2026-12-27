package portfolio.card;

import portfolio.math.Mat4;
import portfolio.math.Vec3;

/** Where the scene is seen from. The still picture on the page matches this view. */
final class Camera {
    final Vec3 eye = new Vec3(0, .8, 13.8);
    final float[] matrix = new float[16];
    private double tangent;
    private double aspect;
    /** The middle and half the size of the drawn piece of the view, both axes from -1 to 1. */
    private double middleX, middleY, halfWidth = 1, halfHeight = 1;

    /** Takes the size of the whole view and the piece of it that is drawn. */
    void resize(double width, double height, Pane pane) {
        aspect = width / height;
        double angle = Math.toRadians(width < 700 ? 43 : 36);
        // A narrow window steps back until the straps fit.
        eye.z = width < 700 ? Math.max(13.8, 6.4 / aspect) : 13.8;
        tangent = Math.tan(angle / 2);
        halfWidth = pane.width() / width;
        halfHeight = pane.height() / height;
        middleX = 2 * pane.left() / width + halfWidth - 1;
        middleY = 1 - 2 * pane.top() / height - halfHeight;
        Mat4.crop(Mat4.camera(matrix, eye, angle, aspect, .1, 60), middleX, middleY, halfWidth, halfHeight);
    }

    /** The direction from the eye through a place in the drawn piece, both axes from -1 to 1. */
    Vec3 ray(double x, double y, Vec3 out) {
        return out.set((middleX + x * halfWidth) * tangent * aspect, (middleY + y * halfHeight) * tangent, -1).normalize();
    }
}
