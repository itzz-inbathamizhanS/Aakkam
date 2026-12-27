package portfolio.card;

import java.util.ArrayList;
import java.util.List;
import portfolio.math.Vec3;

/** The shape of every part, each around the middle of the body that moves it. */
final class CardModel {
    /** Sizes of the printed paper, and how far below the card's middle it sits. */
    static final double PAPER_WIDTH = 2.40, PAPER_HEIGHT = 3.52, PAPER_DEPTH = .025, PAPER_Y = -.30, PAPER_Z = .025;

    private static final double WIDTH = 2.72, HEIGHT = 4.36, CORNER = .19;
    private static final double HOLE_X = .88, HOLE_Y = 1.89;
    private static final double SLOT_WIDTH = .66, SLOT_HEIGHT = .13, SLOT_CORNER = .064, SLOT_Y = 1.88;

    /** The clear holder: its front, its back and its welded seams. */
    final Mesh front;
    final Mesh rear;
    final Mesh seams;
    /** Tiny air bubbles caught in the zip seal. */
    final Mesh bubbles;
    /** Scratches and dust, drawn over the front. */
    final Mesh wear;
    final Mesh paper;
    final Mesh print;
    final Mesh paperBack;
    final Mesh clasp;
    final Mesh eye;
    /** The strap folded around the eye, and the stitches that hold it. */
    final Mesh fold;
    final Mesh stitches;

    CardModel() {
        Outline sleeve = Outline.rounded(WIDTH, HEIGHT, CORNER, 0, 16);
        List<Outline> holes = List.of(Outline.circle(-HOLE_X, HOLE_Y, .104, 32),
                Outline.circle(HOLE_X, HOLE_Y, .104, 32),
                Outline.rounded(SLOT_WIDTH, SLOT_HEIGHT, SLOT_CORNER, SLOT_Y, 16));
        front = Shapes.plate(sleeve, holes, .008, .005, .004, 3).move(0, 0, .045);
        rear = Shapes.sheet(sleeve, holes).turn(new Vec3(0, 1, 0), Math.PI).move(0, 0, .005);
        seams = seams();
        bubbles = bubbles();
        wear = Shapes.rectangle(2.52, 3.87).move(0, -.12, .061);
        double bevel = PAPER_DEPTH / 2;
        paper = Shapes.plate(Outline.rounded(PAPER_WIDTH - 2 * bevel, PAPER_HEIGHT - 2 * bevel, .007, 0, 4),
                List.of(), 0, bevel, bevel, 3).move(0, PAPER_Y, PAPER_Z);
        print = Shapes.rectangle(2.39, 3.505).move(0, PAPER_Y, .04);
        paperBack = Shapes.rectangle(2.39, 3.505).turn(new Vec3(0, 1, 0), Math.PI).move(0, PAPER_Y, .009);
        clasp = clasp();
        eye = eye();
        fold = fold();
        stitches = stitches();
    }

    private static Mesh seams() {
        Mesh mesh = new Mesh();
        mesh.add(edge(WIDTH, HEIGHT, CORNER, 0, .032, .012));
        mesh.add(edge(2.58, 4.2, .15, 0, .05, .007));
        mesh.add(edge(SLOT_WIDTH, SLOT_HEIGHT, SLOT_CORNER, SLOT_Y, .053, .006));
        for (int side = -1; side <= 1; side += 2) {
            mesh.add(Shapes.ring(.109, .013, 8, 40).move(side * HOLE_X, HOLE_Y, .053));
        }
        // Four fine ridges of a zip seal, which catch narrow highlights.
        for (int i = 0; i < 4; i++) {
            List<Vec3> points = new ArrayList<>();
            for (int j = 0; j < 38; j++) {
                points.add(new Vec3(-1.275 + j / 37.0 * 2.55, 1.55 + i * .032 + .002 * Math.sin(j * .81 + i),
                        .056 + .002 * Math.sin(j * .69 + i * 2)));
            }
            mesh.add(Shapes.wire(Curve.smooth(false, points), 90, .010 + i * .0008, 8, false));
        }
        return mesh;
    }

    private static Mesh bubbles() {
        Mesh mesh = new Mesh();
        for (int i = 0; i < 19; i++) {
            double x = Math.sin(i * 47.31) * 1.17, y = 1.565 + (.5 + .5 * Math.sin(i * 29.9)) * .083;
            mesh.add(Shapes.ball(.004 + i % 5 * .0017, 10, 6).stretch(1.8, .65, .4).move(x, y, .065));
        }
        return mesh;
    }

    /** A thin welded edge. It wavers slightly, as a real one does. */
    private static Mesh edge(double width, double height, double corner, double y, double z, double radius) {
        List<Vec3> points = Outline.rounded(width, height, corner, y, 24).points;
        for (int i = 0; i < points.size(); i++) {
            points.get(i).z = z + .002 * Math.sin(i * 1.7) + .0015 * Math.sin(i * .47);
        }
        return Shapes.wire(Curve.smooth(true, points), 220, radius, 10, true);
    }

    /** A cast lobster clasp. Drawn flat, then turned to thread the slot front to back. */
    private static Mesh clasp() {
        Outline housing = new Outline(20).to(-.052, .245).to(.052, .245)
                .curve(.062, .17, .075, .06, .105, -.09)
                .curve(.075, -.08, .04, -.035)
                .curve(-.025, .045, -.11, .018)
                .curve(-.07, .11, -.052, .245).close();
        Mesh mesh = Shapes.plate(housing, List.of(), .047, .012, .012, 4).move(0, 0, -.0235);
        // The gate leaves off in the direction the hook's nose points, without a kink.
        Curve hook = Curve.path(
                Curve.bezier(flat(.075, .015), flat(.14, -.10), flat(.13, -.30), flat(0, -.32)),
                Curve.bezier(flat(0, -.32), flat(-.15, -.34), flat(-.19, -.20), flat(-.15, -.10)));
        mesh.add(Shapes.wire(hook, 80, .025, 16, false));
        Curve gate = Curve.bezier(flat(-.03, .069), flat(-.09, .075), flat(-.13, -.05), flat(-.15, -.10));
        mesh.add(Shapes.wire(gate, 40, .024, 16, false).stretch(1, 1, .75));
        Curve thumb = Curve.smooth(false, List.of(new Vec3(.073, .07, -.01), new Vec3(.178, .015, -.01),
                new Vec3(.182, -.027, -.01), new Vec3(.13, -.047, -.01)));
        mesh.add(Shapes.wire(thumb, 64, .011, 12, false));
        mesh.add(Shapes.cylinder(.028, .028, .075, 24).turn(new Vec3(1, 0, 0), Math.PI / 2).move(-.03, .069, 0));
        for (int side = -1; side <= 1; side += 2) {
            mesh.add(Shapes.ring(.022, .0038, 8, 24).move(-.03, .069, side * .04));
            mesh.add(Shapes.ball(.012, 16, 10).stretch(1, 1, .25).move(-.03, .069, side * .04));
        }
        mesh.turn(new Vec3(0, 1, 0), Math.PI / 2);
        // The spindle that turns inside the eye.
        return mesh.add(Shapes.rod(flat(0, .225), flat(0, .285), .042));
    }

    private static Mesh eye() {
        Mesh mesh = Shapes.cylinder(.069, .058, .085, 32).move(0, -.146, 0);
        mesh.add(Shapes.cylinder(.084, .084, .019, 32).move(0, -.115, 0));
        Curve loop = Curve.smooth(false, List.of(flat(-.115, .13), flat(-.125, .04), flat(-.115, -.07),
                flat(0, -.10), flat(.115, -.07), flat(.125, .04), flat(.115, .13)));
        mesh.add(Shapes.wire(loop, 80, .027, 12, false));
        return mesh.add(Shapes.rod(flat(-.115, .13), flat(.115, .13), .027));
    }

    private static Mesh fold() {
        Ribbon ribbon = new Ribbon(64, .085);
        ribbon.update(Curve.smooth(false, List.of(new Vec3(0, .04, .061), new Vec3(0, -.06, .061),
                new Vec3(0, -.16, .061), new Vec3(0, -.22, 0), new Vec3(0, -.16, -.061),
                new Vec3(0, -.06, -.061), new Vec3(0, .04, -.061))), new Vec3(1, 0, 0), 1, null);
        Mesh mesh = new Mesh();
        float[] p = ribbon.positions, n = ribbon.normals;
        for (int i = 0; i < p.length; i += 3) {
            mesh.corner(new Vec3(p[i], p[i + 1], p[i + 2]), new Vec3(n[i], n[i + 1], n[i + 2]), 0, 0);
        }
        for (int i = 0; i < ribbon.indices.length; i += 3) {
            mesh.triangle(ribbon.indices[i], ribbon.indices[i + 1], ribbon.indices[i + 2]);
        }
        return mesh;
    }

    private static Mesh stitches() {
        Mesh mesh = new Mesh();
        for (int side = -1; side <= 1; side += 2) {
            for (int row = 0; row < 2; row++) {
                for (int i = 0; i < 6; i++) {
                    mesh.add(Shapes.box(.010, .003, .002).move(-.06 + i * .024, -.04 * row, side * .073));
                }
            }
        }
        return mesh;
    }

    private static Vec3 flat(double x, double y) {
        return new Vec3(x, y, 0);
    }
}
