package portfolio.card;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import portfolio.math.Quat;
import portfolio.math.Vec3;

/** The simple solids the card and its hardware are made from. */
final class Shapes {
    private static final Vec3 UP = new Vec3(0, 1, 0);

    private Shapes() {
    }

    /** A flat rectangle facing the viewer, showing the whole picture. */
    static Mesh rectangle(double width, double height) {
        Mesh mesh = new Mesh();
        Vec3 n = new Vec3(0, 0, 1);
        int first = mesh.corner(new Vec3(-width / 2, -height / 2, 0), n, 0, 0);
        mesh.corner(new Vec3(width / 2, -height / 2, 0), n, 1, 0);
        mesh.corner(new Vec3(width / 2, height / 2, 0), n, 1, 1);
        mesh.corner(new Vec3(-width / 2, height / 2, 0), n, 0, 1);
        mesh.triangle(first, first + 1, first + 2);
        mesh.triangle(first, first + 2, first + 3);
        return mesh;
    }

    static Mesh sheet(Outline outline, List<Outline> holes) {
        Mesh mesh = new Mesh();
        List<Vec3> flat = Outline.fill(outline.points, loops(holes));
        for (int i = 0; i < flat.size(); i += 3) {
            mesh.flat(flat.get(i), flat.get(i + 1), flat.get(i + 2));
        }
        return mesh;
    }

    /** A plate from z = 0 to z = depth, with a rounded edge added all around it. */
    static Mesh plate(Outline outline, List<Outline> holes, double depth,
            double edgeWidth, double edgeDepth, int edgeSteps) {
        Mesh mesh = new Mesh();
        List<Vec3> face = Outline.fill(outline.points, loops(holes));
        for (int i = 0; i < face.size(); i += 3) {
            Vec3 a = face.get(i), b = face.get(i + 1), c = face.get(i + 2);
            double front = depth + edgeDepth;
            mesh.flat(at(a, front), at(b, front), at(c, front));
            mesh.flat(at(a, -edgeDepth), at(c, -edgeDepth), at(b, -edgeDepth));
        }
        List<List<Vec3>> walls = new ArrayList<>();
        walls.add(outline.points);
        for (List<Vec3> hole : loops(holes)) {
            // Run the other way, a hole's wall faces its middle.
            List<Vec3> loop = new ArrayList<>(hole);
            Collections.reverse(loop);
            walls.add(loop);
        }
        for (List<Vec3> wall : walls) {
            List<Vec3> below = null;
            for (int i = 0; i <= 2 * edgeSteps + 1; i++) {
                boolean back = i <= edgeSteps;
                double t = (back ? i : 2 * edgeSteps + 1 - i) / (double) edgeSteps * Math.PI / 2;
                double z = back ? -edgeDepth * Math.cos(t) : depth + edgeDepth * Math.cos(t);
                List<Vec3> layer = new ArrayList<>();
                for (Vec3 p : Outline.grow(wall, edgeWidth * Math.sin(t))) {
                    layer.add(at(p, z));
                }
                if (below != null) {
                    for (int j = 0; j < layer.size(); j++) {
                        int next = (j + 1) % layer.size();
                        mesh.flat(below.get(j), below.get(next), layer.get(next));
                        mesh.flat(below.get(j), layer.get(next), layer.get(j));
                    }
                }
                below = layer;
            }
        }
        return mesh;
    }

    private static Vec3 at(Vec3 p, double z) {
        return new Vec3(p.x, p.y, z);
    }

    private static List<List<Vec3>> loops(List<Outline> outlines) {
        List<List<Vec3>> loops = new ArrayList<>();
        for (Outline outline : outlines) {
            loops.add(outline.points);
        }
        return loops;
    }

    static Mesh box(double width, double height, double depth) {
        double x = width / 2, y = height / 2;
        Outline outline = new Outline(1).to(-x, -y).to(x, -y).to(x, y).to(-x, y);
        return plate(outline, List.of(), depth, 0, 0, 1).move(0, 0, -depth / 2);
    }

    static Mesh ball(double radius, int around, int down) {
        Mesh mesh = new Mesh();
        for (int i = 0; i <= down; i++) {
            double v = i * Math.PI / down;
            for (int j = 0; j <= around; j++) {
                double u = j * 2 * Math.PI / around;
                Vec3 n = new Vec3(Math.sin(v) * Math.sin(u), Math.cos(v), Math.sin(v) * Math.cos(u));
                mesh.corner(n.copy().scale(radius), n, 0, 0);
            }
        }
        mesh.grid(0, down, around);
        return mesh;
    }

    /** A cylinder or cone standing on the vertical axis, closed at both ends. */
    static Mesh cylinder(double top, double bottom, double height, int sides) {
        Mesh mesh = new Mesh();
        double slope = (bottom - top) / height;
        for (int i = 0; i <= 1; i++) {
            double radius = i == 0 ? top : bottom, y = i == 0 ? height / 2 : -height / 2;
            for (int j = 0; j <= sides; j++) {
                double u = j * 2 * Math.PI / sides, x = Math.sin(u), z = Math.cos(u);
                mesh.corner(new Vec3(x * radius, y, z * radius), new Vec3(x, slope, z).normalize(), 0, 0);
            }
        }
        mesh.grid(0, 1, sides);
        Vec3 middleTop = new Vec3(0, height / 2, 0), middleBottom = new Vec3(0, -height / 2, 0);
        for (int j = 0; j < sides; j++) {
            double a = j * 2 * Math.PI / sides, b = (j + 1) * 2 * Math.PI / sides;
            mesh.flat(middleTop, new Vec3(top * Math.sin(a), height / 2, top * Math.cos(a)),
                    new Vec3(top * Math.sin(b), height / 2, top * Math.cos(b)));
            mesh.flat(middleBottom, new Vec3(bottom * Math.sin(b), -height / 2, bottom * Math.cos(b)),
                    new Vec3(bottom * Math.sin(a), -height / 2, bottom * Math.cos(a)));
        }
        return mesh;
    }

    /** A straight round bar between two points. */
    static Mesh rod(Vec3 from, Vec3 to, double radius) {
        Vec3 along = to.copy().sub(from);
        double length = along.length();
        return cylinder(radius, radius, length, 20).turn(new Quat().between(UP, along.normalize()))
                .move((from.x + to.x) / 2, (from.y + to.y) / 2, (from.z + to.z) / 2);
    }

    static Mesh ring(double radius, double thickness, int sides, int steps) {
        Mesh mesh = new Mesh();
        for (int i = 0; i <= steps; i++) {
            double u = i * 2 * Math.PI / steps;
            for (int j = 0; j <= sides; j++) {
                double v = j * 2 * Math.PI / sides;
                Vec3 n = new Vec3(Math.cos(v) * Math.cos(u), Math.cos(v) * Math.sin(u), Math.sin(v));
                mesh.corner(new Vec3(radius * Math.cos(u), radius * Math.sin(u), 0).addScaled(n, thickness), n, 0, 0);
            }
        }
        mesh.grid(0, steps, sides);
        return mesh;
    }

    /** A round wire that follows a curve. */
    static Mesh wire(Curve path, int steps, double radius, int sides, boolean closed) {
        Curve curve = Curve.measured(path);
        Vec3[] tangents = new Vec3[steps + 1], normals = new Vec3[steps + 1];
        for (int i = 0; i <= steps; i++) {
            curve.tangentAtLength(i / (double) steps, tangents[i] = new Vec3());
        }
        // Start with any direction square to the curve, then carry it along.
        Vec3 t = tangents[0];
        double x = Math.abs(t.x), y = Math.abs(t.y), z = Math.abs(t.z);
        Vec3 least = z <= x && z <= y ? new Vec3(0, 0, 1) : y <= x ? new Vec3(0, 1, 0) : new Vec3(1, 0, 0);
        normals[0] = new Vec3().cross(t, new Vec3().cross(t, least).normalize());
        Quat bend = new Quat();
        for (int i = 1; i <= steps; i++) {
            normals[i] = normals[i - 1].copy().rotate(bend.between(tangents[i - 1], tangents[i]));
        }
        if (closed) {
            // Spread the leftover twist along the wire so that its ends meet.
            Vec3 cross = new Vec3().cross(normals[0], normals[steps]);
            double twist = Math.atan2(cross.dot(tangents[0]), normals[0].dot(normals[steps]));
            for (int i = 1; i <= steps; i++) {
                normals[i].rotateAround(tangents[i], -twist * i / steps);
            }
        }
        Mesh mesh = new Mesh();
        Vec3 center = new Vec3(), side = new Vec3();
        for (int i = 0; i <= steps; i++) {
            curve.atLength(i / (double) steps, center);
            side.cross(tangents[i], normals[i]);
            for (int j = 0; j <= sides; j++) {
                double angle = -j * 2 * Math.PI / sides;
                Vec3 n = new Vec3().addScaled(normals[i], Math.cos(angle)).addScaled(side, Math.sin(angle)).normalize();
                mesh.corner(center.copy().addScaled(n, radius), n, 0, 0);
            }
        }
        mesh.grid(0, steps, sides);
        return mesh;
    }
}
