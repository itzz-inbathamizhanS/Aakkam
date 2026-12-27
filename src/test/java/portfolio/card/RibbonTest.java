package portfolio.card;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;
import portfolio.math.Vec3;

class RibbonTest {
    private static Vec3 at(float[] values, int vertex) {
        return new Vec3(values[vertex * 3], values[vertex * 3 + 1], values[vertex * 3 + 2]);
    }

    @Test
    void crossSectionsAndSeamStayContinuousThroughTwisting() {
        Ribbon ribbon = new Ribbon(80, .085);
        Curve curve = Curve.smooth(false, List.of(new Vec3(0, 5, 0), new Vec3(0, 4, 0),
                new Vec3(.05, 3.8, 1.1), new Vec3(.1, 3, 2), new Vec3(.2, 2, 2)));
        for (double angle = 0; angle < 6; angle += .1) {
            ribbon.update(curve, new Vec3(Math.cos(angle), 0, Math.sin(angle)), 1 / 60.0, null);
            Vec3 previous = null;
            for (int i = 0; i <= 80; i++) {
                Vec3 side = at(ribbon.positions, i * 13).sub(at(ribbon.positions, i * 13 + 6)).normalize();
                assertTrue(previous == null || side.dot(previous) > .7, "cross-section flipped");
                previous = side;
                assertTrue(at(ribbon.normals, i * 13).dot(at(ribbon.normals, i * 13 + 12)) > .999, "seam opened");
            }
        }
    }

    @Test
    void fullTurnsNeverWindItUp() {
        Ribbon ribbon = new Ribbon(80, .085);
        Curve curve = Curve.line(new Vec3(0, 5, 0), new Vec3(0, 0, 0));
        for (int i = 0; i < 2000; i++) {
            double a = i * .08;
            ribbon.update(curve, new Vec3(Math.cos(a), 0, Math.sin(a)), 1 / 60.0, null);
            assertTrue(Math.abs(ribbon.twist()) <= Math.PI / 2 + 1e-6);
        }
    }
}
