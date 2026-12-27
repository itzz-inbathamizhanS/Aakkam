package portfolio.card;

import java.util.ArrayList;
import java.util.List;
import portfolio.math.Quat;
import portfolio.math.Vec3;

/**
 * The card, its metal hook, eye and fabric tab, and two straps of twelve beads.
 *
 * Each 1/120 s step is cut into small slices. In every slice the parts move
 * freely, then the joints pull them back into place, and the speed is read off
 * from where they ended up (extended position-based dynamics).
 */
public final class Suspension {
    public static final double STEP = 1.0 / 120;
    public static final double WALL_Z = -1;
    public static final double REST_Y = .15;
    public static final double CARD_MASS = .72;

    static final double STRAP_RADIUS = .11;
    private static final double TAB_RADIUS = .09;
    private static final int SLICES = 16;
    private static final double SLICE = STEP / SLICES;
    private static final int BEADS = 12;
    private static final double BEAD_MASS = .0125;
    private static final double GRAVITY = 9.81;
    private static final double STRAP_STIFFNESS = 90;
    private static final double FRICTION = .42;
    private static final double CARD_FRICTION = .45;
    private static final double FOLD_LIMIT = 1.15;

    /** What the tests may vary; the site uses the defaults. */
    public double cardMass = CARD_MASS;
    public double damping = .45;
    public double antiTwist = 2.2;
    public double twistProgression = 3;
    public double swivelDamping = .15;

    public final Body card;
    public final Body clasp;
    public final Body eye;
    public final Body yoke;
    public final List<Strap> straps = new ArrayList<>();

    /** The hook holds the plastic above the slot, not the slot's edge. */
    final Pin cardPin;
    final Pin swivel;
    final Pin fold;

    private final List<Pin> pins = new ArrayList<>();
    private final List<Body> bodies = new ArrayList<>();
    private final List<Body> solids = new ArrayList<>();
    int strapContacts;

    public static final class Strap {
        public final Vec3 anchor;
        /** Where the strap is sewn on, on the fabric tab. */
        public final Vec3 attachment;
        /** The fixed anchor, then the beads from the top down. */
        public final Body[] beads = new Body[BEADS + 1];
        final double segment;

        Strap(int side) {
            anchor = new Vec3(side * 2.6, 9.5, -.25);
            attachment = new Vec3(0, .04, side * .061);
            Vec3 end = new Vec3(side * .015, REST_Y + 2.97, .03);
            segment = anchor.distance(end) / BEADS;
            beads[0] = Body.fixed(anchor);
            for (int i = 1; i <= BEADS; i++) {
                Vec3 home = anchor.copy().scale(1 - i / (double) BEADS).addScaled(end, i / (double) BEADS);
                beads[i] = Body.bead(home, BEAD_MASS, 1.6);
            }
        }
    }

    /** Two parts sharing one point. */
    static final class Pin {
        final Body a, b;
        final Vec3 onA, onB;
        private final Vec3 worldA = new Vec3(), worldB = new Vec3();

        Pin(Body a, Vec3 onA, Body b, Vec3 onB) {
            this.a = a;
            this.b = b;
            this.onA = onA;
            this.onB = onB;
        }

        double gap() {
            return a.toWorld(onA, worldA).distance(b.toWorld(onB, worldB));
        }
    }

    public Suspension() {
        card = solid(new Vec3(0, REST_Y, 0), new Vec3(1.40, 2.22, .105), CARD_MASS);
        clasp = solid(new Vec3(0, REST_Y + 2.20, .03), new Vec3(.21, .33, .13), .09);
        eye = solid(new Vec3(0, REST_Y + 2.64, .03), new Vec3(.22, .21, .09), .055);
        yoke = solid(new Vec3(0, REST_Y + 2.93, .03), new Vec3(.10, .22, .08), .045);
        for (int side = -1; side <= 1; side += 2) {
            Strap strap = new Strap(side);
            straps.add(strap);
            for (int i = 1; i <= BEADS; i++) {
                bodies.add(strap.beads[i]);
            }
            // Both layers pull on their shared seam, so the tab isn't twisted.
            pins.add(new Pin(strap.beads[BEADS], new Vec3(), yoke, new Vec3(side * .015, .04, 0)));
        }
        fold = pin(eye, new Vec3(0, .13, 0), yoke, new Vec3(0, -.16, 0));
        swivel = pin(clasp, new Vec3(0, .26, 0), eye, new Vec3(0, -.18, 0));
        cardPin = pin(card, new Vec3(0, 2.025, .03), clasp, new Vec3(0, -.175, 0));
    }

    private Body solid(Vec3 home, Vec3 half, double mass) {
        Body body = Body.box(home, half, mass, .5, .6);
        bodies.add(body);
        solids.add(body);
        return body;
    }

    private Pin pin(Body a, Vec3 onA, Body b, Vec3 onB) {
        Pin pin = new Pin(a, onA, b, onB);
        pins.add(pin);
        return pin;
    }

    public void reset() {
        for (Body body : bodies) {
            body.reset();
        }
    }

    /** Turning the card away from the front gets harder the further it goes. */
    static double restoringTwist(double yaw, double speed, double strength, double progression) {
        if (strength == 0) {
            return 0;
        }
        double turn = Math.abs(yaw) / Math.PI;
        double spring = -strength * yaw * (1 + progression * turn * turn);
        return Math.max(-18, Math.min(18, spring - .65 * Math.sqrt(strength) * speed));
    }

    public void step(boolean reducedMotion) {
        double calm = reducedMotion ? 2 : 0;
        card.setMass(cardMass);
        card.damping = damping + calm;
        card.spinDamping = damping + .2 + calm;
        bearingFriction(clasp, eye, v1.set(0, 1, 0), swivelDamping, .000369);
        bearingFriction(eye, yoke, v1.set(1, 0, 0), .08 + swivelDamping * .4, .000199);
        // Webbing resists twisting along its length.
        double inertia = .001, k = 2, c = .12;
        yoke.twist(0, -(k * yoke.rotation.yaw() + c * yoke.spin.y) * STEP
                / (1 + c * STEP / inertia + k * STEP * STEP / inertia), 0);
        card.twist(0, STEP * restoringTwist(card.rotation.yaw(), card.spin.y, antiTwist, twistProgression), 0);
        for (Body body : bodies) {
            body.velocity.scale(1 / (1 + STEP * body.damping));
            body.spin.scale(1 / (1 + STEP * body.spinDamping));
        }
        strapContacts = 0;
        for (int i = 0; i < SLICES; i++) {
            slice();
        }
    }

    private void bearingFriction(Body a, Body b, Vec3 axis, double damping, double inertia) {
        Vec3 n = axis.rotate(b.rotation);
        double speed = (a.spin.x - b.spin.x) * n.x + (a.spin.y - b.spin.y) * n.y + (a.spin.z - b.spin.z) * n.z;
        double impulse = -speed * inertia * (1 - Math.exp(-damping * 10 * STEP));
        a.twist(n.x * impulse, n.y * impulse, n.z * impulse);
        b.twist(-n.x * impulse, -n.y * impulse, -n.z * impulse);
    }

    private void slice() {
        for (Strap strap : straps) {
            for (int span = 1; span <= 3; span++) {
                double k = STRAP_STIFFNESS * (span == 1 ? .6 : span == 2 ? 1 : .45);
                double c = 1.4 * Math.sqrt(k * BEAD_MASS);
                for (int i = span; i <= BEADS; i++) {
                    spring(strap.beads[i - span], strap.beads[i], strap.segment * span, k, c);
                }
            }
        }
        for (Body body : bodies) {
            body.lastPosition.set(body.position);
            body.velocity.y -= GRAVITY * SLICE;
            body.position.addScaled(body.velocity, SLICE);
            if (body.turns()) {
                body.lastRotation.set(body.rotation);
                body.tumble(SLICE);
                body.rotation.turn(body.spin.x * SLICE, body.spin.y * SLICE, body.spin.z * SLICE);
            }
        }
        // Twice over: the light beads carry a card sixty times their weight.
        for (int pass = 0; pass < 2; pass++) {
            for (Strap strap : straps) {
                for (int i = 1; i <= BEADS; i++) {
                    rope(strap.beads[i - 1], strap.beads[i], strap.segment);
                }
            }
            for (Pin pin : pins) {
                hold(pin);
            }
            align(clasp, eye, 0, 1);
            align(eye, yoke, 1, 0);
            limitFold();
        }
        for (Body body : solids) {
            wall(body);
        }
        tabAgainstCard();
        for (Strap strap : straps) {
            for (int i = 1; i <= BEADS; i++) {
                strapAgainstCard(strap.beads[i - 1], strap.beads[i]);
                Body bead = strap.beads[i];
                double depth = WALL_Z + STRAP_RADIUS - bead.position.z;
                if (depth > 0) {
                    bead.position.z += depth;
                }
            }
        }
        for (Body body : bodies) {
            body.velocity.set(body.position).sub(body.lastPosition).scale(1 / SLICE);
            if (body.turns()) {
                Quat q = body.rotation, p = body.lastRotation;
                double x = -q.w * p.x + q.x * p.w - q.y * p.z + q.z * p.y;
                double y = -q.w * p.y + q.x * p.z + q.y * p.w - q.z * p.x;
                double z = -q.w * p.z - q.x * p.y + q.y * p.x + q.z * p.w;
                double w = q.w * p.w + q.x * p.x + q.y * p.y + q.z * p.z;
                double s = (w < 0 ? -2 : 2) / SLICE;
                body.spin.set(x * s, y * s, z * s);
            }
        }
    }

    private final Vec3 v1 = new Vec3(), v2 = new Vec3(), v3 = new Vec3();
    private final Vec3 armA = new Vec3(), armB = new Vec3(), turn = new Vec3(), n = new Vec3();

    private void spring(Body a, Body b, double length, double k, double c) {
        n.set(b.position).sub(a.position);
        double distance = n.length();
        if (distance < 1e-9) {
            return;
        }
        n.scale(1 / distance);
        double speed = (b.velocity.x - a.velocity.x) * n.x + (b.velocity.y - a.velocity.y) * n.y
                + (b.velocity.z - a.velocity.z) * n.z;
        double impulse = -(k * (distance - length) + c * speed) * SLICE;
        a.velocity.addScaled(n, -impulse * a.inverseMass);
        b.velocity.addScaled(n, impulse * b.inverseMass);
    }

    /** Beads can come closer together but never further apart. */
    private void rope(Body a, Body b, double length) {
        n.set(b.position).sub(a.position);
        double distance = n.length();
        if (distance <= length) {
            return;
        }
        n.scale((distance - length) / distance / (a.inverseMass + b.inverseMass));
        a.position.addScaled(n, a.inverseMass);
        b.position.addScaled(n, -b.inverseMass);
    }

    /** How easily a point on a part moves along n. */
    private double ease(Body body, Vec3 arm, Vec3 n) {
        if (!body.turns()) {
            return body.inverseMass;
        }
        turn.cross(arm, n).unrotate(body.rotation);
        return body.inverseMass + turn.x * turn.x * body.inverseInertia.x
                + turn.y * turn.y * body.inverseInertia.y + turn.z * turn.z * body.inverseInertia.z;
    }

    private void shift(Body body, Vec3 arm, Vec3 n, double amount) {
        body.position.addScaled(n, amount * body.inverseMass);
        if (body.turns()) {
            body.inertiaInverse(turn.cross(arm, n));
            body.rotation.turn(turn.x * amount, turn.y * amount, turn.z * amount);
        }
    }

    private void hold(Pin pin) {
        armA.set(pin.onA).rotate(pin.a.rotation);
        armB.set(pin.onB).rotate(pin.b.rotation);
        n.set(pin.b.position).add(armB).sub(pin.a.position).sub(armA);
        double gap = n.length();
        if (gap < 1e-12) {
            return;
        }
        n.scale(1 / gap);
        double amount = gap / (ease(pin.a, armA, n) + ease(pin.b, armB, n));
        shift(pin.a, armA, n, amount);
        shift(pin.b, armB, n, -amount);
    }

    /** Keeps the same local axis of two hinged parts parallel. */
    private void align(Body a, Body b, double x, double y) {
        v1.set(x, y, 0).rotate(a.rotation);
        v2.set(x, y, 0).rotate(b.rotation);
        v3.cross(v1, v2);
        turnApart(a, b, v3);
    }

    private void limitFold() {
        v1.set(0, 1, 0).rotate(eye.rotation);
        v2.set(0, 1, 0).rotate(yoke.rotation);
        v3.set(1, 0, 0).rotate(eye.rotation);
        turn.cross(v1, v2);
        double angle = Math.atan2(turn.dot(v3), v1.dot(v2));
        double over = angle - Math.max(-FOLD_LIMIT, Math.min(FOLD_LIMIT, angle));
        if (over != 0) {
            turnApart(eye, yoke, v3.scale(over));
        }
    }

    /** Removes the rotation r of b relative to a. */
    private void turnApart(Body a, Body b, Vec3 r) {
        double angle = r.length();
        if (angle < 1e-12) {
            return;
        }
        n.set(r).scale(1 / angle);
        double wa = a.inertiaInverse(armA.set(n)).dot(n);
        double wb = b.inertiaInverse(armB.set(n)).dot(n);
        double amount = angle / (wa + wb);
        a.rotation.turn(armA.x * amount, armA.y * amount, armA.z * amount);
        b.rotation.turn(-armB.x * amount, -armB.y * amount, -armB.z * amount);
    }

    private void wall(Body body) {
        if (body.position.z - body.half.length() > WALL_Z) {
            return;
        }
        for (int corner = 0; corner < 8; corner++) {
            armA.set((corner & 1) == 0 ? -body.half.x : body.half.x,
                    (corner & 2) == 0 ? -body.half.y : body.half.y,
                    (corner & 4) == 0 ? -body.half.z : body.half.z);
            v2.set(armA).rotate(body.lastRotation).add(body.lastPosition);
            armA.rotate(body.rotation);
            double depth = WALL_Z - body.position.z - armA.z;
            if (depth <= 0) {
                continue;
            }
            n.set(0, 0, 1);
            double amount = depth / ease(body, armA, n);
            shift(body, armA, n, amount);
            // Friction undoes sideways sliding, up to a share of the push.
            n.set(v2.x - body.position.x - armA.x, v2.y - body.position.y - armA.y, 0);
            double slide = n.length();
            if (slide > 1e-12) {
                n.scale(1 / slide);
                shift(body, armA, n, Math.min(slide / ease(body, armA, n), FRICTION * amount));
            }
        }
    }

    private void strapAgainstCard(Body a, Body b) {
        if (b.position.distance(card.position) > 3.4) {
            return;
        }
        for (int i = 0; i <= 4; i++) {
            double t = i / 4.0;
            v1.set(a.position).scale(1 - t).addScaled(b.position, t);
            double depth = STRAP_RADIUS - distanceToCard(v1);
            if (depth <= 0) {
                continue;
            }
            strapContacts++;
            armA.set(v1).addScaled(n, depth - STRAP_RADIUS).sub(card.position);
            double wa = a.inverseMass * (1 - t) * (1 - t), wb = b.inverseMass * t * t;
            double amount = depth / (wa + wb + ease(card, armA, n));
            a.position.addScaled(n, amount * (1 - t) * a.inverseMass);
            b.position.addScaled(n, amount * t * b.inverseMass);
            shift(card, armA, n, -amount);
        }
    }

    /** The fabric tab counts as a short rounded bar, tested at three points along it. */
    private void tabAgainstCard() {
        if (yoke.position.distance(card.position) > 2.9) {
            return;
        }
        for (int i = -1; i <= 1; i++) {
            yoke.toWorld(v2.set(0, i * (yoke.half.y - TAB_RADIUS), 0), v1);
            double depth = TAB_RADIUS - distanceToCard(v1);
            if (depth <= 0) {
                continue;
            }
            armA.set(v1).addScaled(n, depth - TAB_RADIUS);
            armB.set(armA).sub(yoke.position);
            armA.sub(card.position);
            double amount = depth / (ease(card, armA, n) + ease(yoke, armB, n));
            shift(card, armA, n, -amount);
            shift(yoke, armB, n, amount);
            rub(card, armA, yoke, armB, amount);
        }
    }

    /**
     * Friction between two touching parts: undoes their sliding along the
     * surface since the last slice, up to a share of the push along n.
     */
    private void rub(Body a, Vec3 armA, Body b, Vec3 armB, double push) {
        moved(b, armB, v3);
        v3.sub(moved(a, armA, v1));
        v3.addScaled(n, -v3.dot(n));
        double slide = v3.length();
        if (slide < 1e-12) {
            return;
        }
        n.set(v3).scale(1 / slide);
        double amount = Math.min(slide / (ease(a, armA, n) + ease(b, armB, n)), CARD_FRICTION * push);
        shift(a, armA, n, amount);
        shift(b, armB, n, -amount);
    }

    /** How far a point on a part has travelled in this slice. */
    private Vec3 moved(Body body, Vec3 arm, Vec3 out) {
        v2.set(arm).unrotate(body.rotation).rotate(body.lastRotation);
        return out.set(body.position).add(arm).sub(body.lastPosition).sub(v2);
    }

    /** Distance from a point to the card's surface, negative inside. Points n away from the card. */
    private double distanceToCard(Vec3 point) {
        card.toLocal(point, v2);
        double sx = v2.x < 0 ? -1 : 1, sy = v2.y < 0 ? -1 : 1, sz = v2.z < 0 ? -1 : 1;
        double x = v2.x * sx - card.half.x, y = v2.y * sy - card.half.y, z = v2.z * sz - card.half.z;
        double distance = Math.max(x, Math.max(y, z));
        if (distance <= 0) {
            // Inside, the way out is through the nearest face.
            n.set(distance == x ? sx : 0, distance != x && distance == y ? sy : 0,
                    distance != x && distance != y ? sz : 0);
        } else {
            n.set(Math.max(x, 0) * sx, Math.max(y, 0) * sy, Math.max(z, 0) * sz);
            distance = n.length();
            n.scale(1 / distance);
        }
        n.rotate(card.rotation);
        return distance;
    }

    /** How deep any strap sits inside its clearance around the card. For tests. */
    double worstStrapOverlap() {
        double worst = 0;
        for (Strap strap : straps) {
            for (int i = 1; i <= BEADS; i++) {
                for (int j = 0; j <= 8; j++) {
                    v1.set(strap.beads[i - 1].position).scale(1 - j / 8.0).addScaled(strap.beads[i].position, j / 8.0);
                    worst = Math.max(worst, STRAP_RADIUS - distanceToCard(v1));
                }
            }
        }
        return worst;
    }
}
