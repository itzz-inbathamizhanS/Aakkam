package portfolio.card;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import portfolio.math.Vec3;

class PaneTest {
    @Test
    void drawsAnOrdinaryScreenTwiceAsFineAsItShows() {
        assertEquals(new Pane(0, 0, 1280, 720, 2), Pane.whole(1280, 720, 1));
    }

    @Test
    void followsTheScreenWhenThePageIsZoomed() {
        assertEquals(3, Pane.whole(800, 450, 3).sharpness());
    }

    @Test
    void staysWithinWhatAGraphicsCardCanDo() {
        Pane pane = Pane.whole(1920, 1080, 1);
        assertTrue((long) pane.pixelsAcross() * pane.pixelsDown() <= 6_000_000);
        assertEquals(2, Pane.whole(1920, 1080, 2).sharpness());
    }

    @Test
    void drawsOnlyWhatIsSeenAfterZoomingIn() {
        Pane pane = Pane.zoomed(1200, 800, 1, 4, 600, 400, 300, 200);
        assertEquals(new Pane(555, 370, 390, 260, 4), pane);
        assertTrue(pane.covers(1200, 800, 620, 410, 300, 200));
        assertFalse(pane.covers(1200, 800, 700, 400, 300, 200));
        assertNull(Pane.zoomed(1200, 800, 1, 4, 0, 900, 300, 200));
    }

    @Test
    void aPieceShowsTheSamePlacesAsTheWholeView() {
        Camera whole = new Camera(), piece = new Camera();
        whole.resize(1200, 800, Pane.whole(1200, 800, 1));
        piece.resize(1200, 800, new Pane(600, 200, 300, 400, 4));
        // The middle of the piece is at 750, 400 of the view.
        Vec3 expected = whole.ray(.25, 0, new Vec3()), actual = piece.ray(0, 0, new Vec3());
        assertArrayEquals(new double[] {expected.x, expected.y, expected.z},
                new double[] {actual.x, actual.y, actual.z}, 1e-9);
        double x = whole.eye.x + actual.x * 10, y = whole.eye.y + actual.y * 10, z = whole.eye.z + actual.z * 10;
        float[] m = piece.matrix;
        assertEquals(0, m[0] * x + m[4] * y + m[8] * z + m[12], 1e-4);
        assertEquals(0, m[1] * x + m[5] * y + m[9] * z + m[13], 1e-4);
    }
}
