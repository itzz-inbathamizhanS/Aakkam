package portfolio.card;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import portfolio.math.Vec3;

class ShapesTest {
    /** A triangle seen from outside must run anticlockwise, or it isn't drawn. */
    private static void facesOutwards(String name, Mesh mesh) {
        assertEquals(0, facingInwards(mesh), name + ": triangles facing the wrong way");
    }

    private static int facingInwards(Mesh mesh) {
        float[] v = mesh.vertices();
        int[] index = mesh.indices();
        int inside = 0;
        for (int i = 0; i < index.length; i += 3) {
            Vec3[] p = new Vec3[3];
            Vec3 normal = new Vec3();
            for (int j = 0; j < 3; j++) {
                int at = index[i + j] * Mesh.STRIDE;
                p[j] = new Vec3(v[at], v[at + 1], v[at + 2]);
                normal.add(new Vec3(v[at + 3], v[at + 4], v[at + 5]));
            }
            Vec3 face = new Vec3().cross(p[1].copy().sub(p[0]), p[2].copy().sub(p[0]));
            if (face.length() > 1e-9 && face.normalize().dot(normal) <= 0) {
                inside++;
            }
        }
        for (float value : v) {
            assertTrue(Float.isFinite(value));
        }
        return inside;
    }

    /** The volume enclosed by the triangles; negative if the solid is inside out. */
    private static double volume(Mesh mesh) {
        float[] v = mesh.vertices();
        int[] index = mesh.indices();
        double sum = 0;
        for (int i = 0; i < index.length; i += 3) {
            Vec3[] p = new Vec3[3];
            for (int j = 0; j < 3; j++) {
                int at = index[i + j] * Mesh.STRIDE;
                p[j] = new Vec3(v[at], v[at + 1], v[at + 2]);
            }
            sum += p[0].dot(new Vec3().cross(p[1], p[2])) / 6;
        }
        return sum;
    }

    @Test
    void solidsFaceOutwardsAndHaveTheRightVolume() {
        Mesh box = Shapes.box(2, 3, 4);
        facesOutwards("box", box);
        assertEquals(24, volume(box), 1e-4);
        Mesh ball = Shapes.ball(1, 64, 48);
        facesOutwards("ball", ball);
        assertEquals(4 * Math.PI / 3, volume(ball), .02);
        Mesh cylinder = Shapes.cylinder(1, 1, 2, 64);
        facesOutwards("cylinder", cylinder);
        assertEquals(2 * Math.PI, volume(cylinder), .02);
        Mesh ring = Shapes.ring(2, .5, 32, 64);
        facesOutwards("ring", ring);
        assertEquals(Math.PI * Math.PI, volume(ring), .1);
        Mesh wire = Shapes.wire(Curve.line(new Vec3(), new Vec3(0, 3, 0)), 10, .1, 32, false);
        facesOutwards("wire", wire);
        Mesh rod = Shapes.rod(new Vec3(1, 1, 0), new Vec3(-1, 1, 0), .1);
        facesOutwards("rod", rod);
    }

    @Test
    void aPlateKeepsItsHolesOpen() {
        Outline sheet = Outline.rounded(2.72, 4.36, .19, 0, 16);
        List<Outline> holes = List.of(Outline.circle(-.88, 1.89, .104, 32), Outline.circle(.88, 1.89, .104, 32),
                Outline.rounded(.66, .13, .064, 1.88, 16));
        double open = 0;
        for (Outline hole : holes) {
            open += Outline.area(hole.points);
        }
        Mesh plate = Shapes.plate(sheet, holes, .5, 0, 0, 1);
        facesOutwards("plate", plate);
        assertEquals((Outline.area(sheet.points) - open) * .5, volume(plate), 1e-4);
    }

    @Test
    void everyPartOfTheCardFacesOutwards() {
        CardModel model = new CardModel();
        Map<String, Mesh> parts = Map.ofEntries(Map.entry("front", model.front), Map.entry("rear", model.rear),
                Map.entry("bubbles", model.bubbles), Map.entry("wear", model.wear),
                Map.entry("paper", model.paper), Map.entry("print", model.print),
                Map.entry("paper back", model.paperBack), Map.entry("clasp", model.clasp),
                Map.entry("eye", model.eye), Map.entry("stitches", model.stitches));
        parts.forEach((name, mesh) -> facesOutwards(name, mesh));
        // The wavy weld around the slot folds over itself at the four tight corners.
        assertTrue(facingInwards(model.seams) <= 52);
        // Ribbons are drawn from their inner side, which gives the fabric its flat, dark look.
        int[] fold = model.fold.indices();
        assertEquals(fold.length / 3, facingInwards(model.fold));
        assertEquals(CardModel.PAPER_WIDTH * CardModel.PAPER_HEIGHT * CardModel.PAPER_DEPTH, volume(model.paper), .004);
        assertTrue(volume(model.clasp) > 0);
    }
}
