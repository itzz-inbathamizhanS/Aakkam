package portfolio.card;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;
import org.junit.jupiter.api.Test;
import portfolio.math.Quat;
import portfolio.math.Vec3;

class SuspensionTest {
    private static void run(Suspension s, int steps) {
        for (int i = 0; i < steps; i++) {
            s.step(false);
        }
    }

    private static boolean finite(Vec3 v) {
        return Double.isFinite(v.x) && Double.isFinite(v.y) && Double.isFinite(v.z);
    }

    /** Pulls a point of the card towards a target, as the pointer does. */
    private static void pull(Body card, Vec3 grab, Vec3 target) {
        double dt = Suspension.STEP, mass = Suspension.CARD_MASS;
        Vec3 arm = grab.copy().rotate(card.rotation);
        Vec3 at = card.position.copy().add(arm);
        Vec3 speed = new Vec3().cross(card.spin, arm).add(card.velocity);
        double felt = mass / (1 + arm.lengthSquared() / .65), k = 100 * felt, c = 20 * felt;
        Vec3 force = target.copy().sub(at).scale(k).addScaled(speed, -c)
                .scale(1 / (1 + (c * dt + k * dt * dt) / felt)).clampLength(110 * mass);
        card.push(force.scale(dt), at);
    }

    private static void assertSettled(Suspension s, String when) {
        assertTrue(s.card.position.distance(new Vec3(0, Suspension.REST_Y, -.25)) < .3,
                when + ": card stuck at " + s.card.position.x + " " + s.card.position.y + " " + s.card.position.z);
        assertTrue(s.card.velocity.length() < .3, when + ": still moving");
        assertTrue(s.yoke.spin.length() < .5, when + ": tab is chattering");
        assertTrue(Math.abs(s.card.rotation.yaw()) < .1, when + ": facing sideways");
        assertTrue(new Vec3(0, 1, 0).rotate(s.card.rotation).y > .98, when + ": not hanging straight");
    }

    @Test
    void twistResistanceGrowsAndCanBeDisabled() {
        double small = Math.abs(Suspension.restoringTwist(.2, 0, 2.2, 3));
        double large = Math.abs(Suspension.restoringTwist(.8, 0, 2.2, 3));
        assertTrue(large > small * 4);
        assertEquals(0, Suspension.restoringTwist(2, 3, 0, 3));
        assertTrue(Suspension.restoringTwist(.8, 0, 2.2, 3) < 0);
        assertTrue(Suspension.restoringTwist(-.8, 0, 2.2, 3) > 0);
    }

    @Test
    void hookSpinsFreelyInTheEye() {
        Suspension s = new Suspension();
        s.antiTwist = 0;
        s.swivelDamping = 0;
        run(s, 120);
        s.clasp.twist(0, .035, 0);
        run(s, 80);
        assertTrue(Math.abs(s.clasp.rotation.yaw() - s.eye.rotation.yaw()) > .1);
        assertTrue(s.swivel.gap() < .015);
        assertTrue(s.fold.gap() < .015);
    }

    @Test
    void jointsSurviveAHardThrowWhateverTheWeight() {
        for (double mass : new double[] {.2, 2}) {
            Suspension s = new Suspension();
            s.cardMass = mass;
            s.card.velocity.set(9, 11, 3);
            s.card.spin.set(3, 8, 6);
            run(s, 1200);
            Vec3 p = s.card.position;
            assertTrue(finite(p));
            assertTrue(Math.abs(p.x) < 1.8 && p.y > -1);
            for (Suspension.Pin pin : new Suspension.Pin[] {s.cardPin, s.swivel, s.fold}) {
                assertTrue(pin.gap() < .02, "joint gap " + pin.gap());
            }
        }
    }

    @Test
    void wallStopsTheCardAndHardware() {
        Suspension s = new Suspension();
        s.card.velocity.set(2, 5, -28);
        s.card.spin.set(4, 5, 2);
        Vec3 corner = new Vec3();
        for (int i = 0; i < 600; i++) {
            s.step(false);
            for (int c = 0; c < 8; c++) {
                Vec3 local = new Vec3((c & 1) == 0 ? -1.38 : 1.38, (c & 2) == 0 ? -2.2 : 2.2, (c & 4) == 0 ? -.07 : .07);
                assertTrue(s.card.toWorld(local, corner).z >= -1.035, "card passed through the wall");
            }
            for (Body part : new Body[] {s.clasp, s.eye, s.yoke}) {
                assertTrue(part.position.z > -.98, "hardware passed the wall");
            }
        }
    }

    @Test
    void strapsCollideWithALiftedCard() {
        Suspension s = new Suspension();
        s.card.velocity.set(1, 14, -.3);
        int contacts = 0;
        double worst = 0;
        for (int i = 0; i < 600; i++) {
            s.step(false);
            contacts += s.strapContacts;
            worst = Math.max(worst, s.worstStrapOverlap());
        }
        assertTrue(contacts > 0, "the lift never touched a strap");
        // The straps are given .065 more room than what is drawn.
        assertTrue(worst < .05, "strap sank in by " + worst);
    }

    @Test
    void tabFacesForwardAndSettles() {
        Suspension s = new Suspension();
        s.card.push(new Vec3(.4, .2, .1), new Vec3(.8, -.6, .04));
        run(s, 2400);
        assertTrue(Math.abs(s.yoke.rotation.yaw()) < .12, "tab turned edge-on");
        assertTrue(s.yoke.spin.length() < .15, "tab is still chattering");
        assertTrue(s.card.velocity.length() < .15, "card did not settle");
    }

    @Test
    void tumblingKeepsItsEnergyAndMomentum() {
        Body body = Body.box(new Vec3(), new Vec3(1.4, 2.22, .105), .72, 0, 0);
        body.spin.set(1, 4, 2);
        double dt = Suspension.STEP / 16;
        for (int i = 0; i < 1920; i++) {
            body.tumble(dt);
            body.rotation.turn(body.spin.x * dt, body.spin.y * dt, body.spin.z * dt);
        }
        // Worked out separately with steps 200 times finer.
        assertEquals(.919, body.spin.x, .02);
        assertEquals(.489, body.spin.y, .02);
        assertEquals(4.038, body.spin.z, .02);
    }

    @Test
    void comesBackFromEveryCornerItCanBeDraggedTo() {
        for (double x : new double[] {-4.5, 0, 4.5}) {
            for (double y : new double[] {-3.5, 5}) {
                for (Vec3 grab : new Vec3[] {new Vec3(1.3, 2, .1), new Vec3(-1.3, -2, .1), new Vec3(0, 0, .1)}) {
                    Suspension s = new Suspension();
                    for (int i = 0; i < 480; i++) {
                        pull(s.card, grab, new Vec3(x, y, 0));
                        s.step(false);
                        assertTrue(finite(s.card.position) && s.card.velocity.length() < 40, "flew off");
                        assertTrue(s.cardPin.gap() < .02 && s.swivel.gap() < .02 && s.fold.gap() < .02, "came apart");
                    }
                    run(s, 2400);
                    assertSettled(s, "from " + x + " " + y);
                }
            }
        }
    }

    @Test
    void comesBackFromHardSpins() {
        double[][] spins = {{0, 40, 0}, {30, 0, 0}, {0, 0, 30}, {-20, 25, 20}, {15, -35, -15}};
        for (double[] spin : spins) {
            Suspension s = new Suspension();
            s.card.velocity.set(3, 8, 2);
            s.card.spin.set(spin[0], spin[1], spin[2]);
            run(s, 2400);
            assertSettled(s, "spin " + spin[0] + " " + spin[1] + " " + spin[2]);
        }
    }

    @Test
    void survivesWildDragging() {
        Random random = new Random(7);
        Suspension s = new Suspension();
        Vec3 target = new Vec3(), grab = new Vec3();
        for (int round = 0; round < 40; round++) {
            grab.set(random.nextDouble() * 2.6 - 1.3, random.nextDouble() * 4 - 2, .1);
            for (int i = 0; i < 240; i++) {
                if (i % 12 == 0) {
                    target.set(random.nextDouble() * 9 - 4.5, random.nextDouble() * 8.5 - 3.5, 0);
                }
                pull(s.card, grab, target);
                s.step(false);
                assertTrue(finite(s.card.position) && s.card.velocity.length() < 60, "flew off");
                assertTrue(s.cardPin.gap() < .05 && s.swivel.gap() < .05 && s.fold.gap() < .05, "came apart");
            }
            run(s, 120);
        }
        run(s, 2400);
        assertSettled(s, "after wild dragging");
    }

    @Test
    void resetHangsStill() {
        Suspension s = new Suspension();
        s.card.velocity.set(9, 11, 3);
        run(s, 100);
        s.reset();
        assertEquals(0, s.card.position.distance(new Vec3(0, Suspension.REST_Y, 0)));
        assertEquals(0, s.card.velocity.length());
        assertEquals(1, new Quat().set(s.card.rotation).w);
        assertTrue(s.cardPin.gap() < 1e-9);
    }
}
