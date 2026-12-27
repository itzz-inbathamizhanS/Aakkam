package portfolio.card;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import portfolio.math.Vec3;

class CurveTest {
    private static void assertNear(Vec3 expected, Vec3 actual) {
        assertEquals(0, expected.distance(actual), 1e-9);
    }

    @Test
    void smoothCurvePassesThroughPointsEvenAfterTheyMove() {
        List<Vec3> points = new ArrayList<>(List.of(new Vec3(0, 5, 0), new Vec3(0, 4, 0), new Vec3(1, 3, 2)));
        Curve curve = Curve.smooth(false, points);
        Vec3 p = new Vec3();
        points.get(1).set(-1, 4, 1);
        for (int i = 0; i < 3; i++) {
            curve.point(i / 2.0, p);
            assertNear(points.get(i), p);
        }
        Curve loop = Curve.smooth(true, points);
        loop.point(1, p);
        assertNear(points.get(0), p);
    }

    @Test
    void pathSharesTimeByLength() {
        Curve path = Curve.path(Curve.line(new Vec3(), new Vec3(1, 0, 0)),
                Curve.line(new Vec3(1, 0, 0), new Vec3(1, 3, 0)));
        Vec3 p = new Vec3();
        path.point(.25, p);
        assertNear(new Vec3(1, 0, 0), p);
        path.point(1, p);
        assertNear(new Vec3(1, 3, 0), p);
        path.tangent(.8, p);
        assertNear(new Vec3(0, 1, 0), p);
    }

    @Test
    void stepsByLengthAreEven() {
        Curve curve = Curve.measured(Curve.bezier(new Vec3(), new Vec3(0, 0, 0), new Vec3(0, 3, 0), new Vec3(4, 3, 0)));
        Vec3 last = new Vec3(), p = new Vec3();
        curve.atLength(0, last);
        double first = 0;
        for (int i = 1; i <= 50; i++) {
            curve.atLength(i / 50.0, p);
            double step = p.distance(last);
            first = i == 1 ? step : first;
            assertEquals(first, step, first * .02);
            last.set(p);
        }
    }
}
