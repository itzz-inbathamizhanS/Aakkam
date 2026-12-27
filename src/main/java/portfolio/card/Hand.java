package portfolio.card;

import static portfolio.css.Keyword.DEFAULT;
import static portfolio.css.Keyword.GRAB;
import static portfolio.css.Keyword.GRABBING;

import org.teavm.jso.dom.events.EventListener;
import org.teavm.jso.dom.events.EventTarget;
import portfolio.css.Properties;
import portfolio.css.Value;
import portfolio.math.Vec3;
import portfolio.web.Browser;
import portfolio.web.El;
import portfolio.web.Pointer;
import portfolio.web.Rect;

/** Lets the visitor pull the card around, and brush it with the mouse. */
final class Hand {
    private static final double GRIP = 100;
    private static final double GRAB_INERTIA = .65;

    private final El canvas;
    private final Suspension suspension;
    private final Camera camera;
    private final boolean[] reducedMotion;

    private boolean holding;
    private int pointer;
    /** The point on the card that is held, and where in the world it is pulled to. */
    private final Vec3 held = new Vec3(), target = new Vec3();
    /** The pointer moves on a flat pane at this depth. */
    private double paneZ;

    private boolean seenBefore;
    private final Vec3 lastPoint = new Vec3();
    private double lastTime;

    private final Vec3 ray = new Vec3(), point = new Vec3(), hit = new Vec3();
    private final Vec3 from = new Vec3(), along = new Vec3();
    private final Vec3 arm = new Vec3(), grab = new Vec3(), speed = new Vec3(), force = new Vec3();

    /** The one-element array is shared with the scene, which keeps it up to date. */
    Hand(El canvas, Suspension suspension, Camera camera, boolean[] reducedMotion) {
        this.canvas = canvas;
        this.suspension = suspension;
        this.camera = camera;
        this.reducedMotion = reducedMotion;
        listen("pointerdown", this::down);
        listen("pointermove", this::move);
        listen("pointerup", this::up);
        listen("pointercancel", this::up);
        listen("lostpointercapture", this::up);
        listen("pointerleave", event -> {
            seenBefore = false;
            if (!holding) {
                cursor(DEFAULT);
            }
        });
    }

    private void listen(String event, EventListener<Pointer> listener) {
        ((EventTarget) canvas).addEventListener(event, listener);
    }

    private void cursor(Value cursor) {
        Browser.style(canvas, Properties.cursor(cursor));
    }

    private void down(Pointer event) {
        if (event.button() != 0 || holding || !aim(event)) {
            return;
        }
        holding = true;
        pointer = event.id();
        canvas.setPointerCapture(pointer);
        paneZ = hit.z;
        target.set(hit);
        suspension.card.toLocal(hit, held);
        cursor(GRABBING);
        canvas.setAttribute("data-state", "dragging");
    }

    private void move(Pointer event) {
        if (holding && event.id() != pointer) {
            return;
        }
        boolean over = aim(event);
        point.set(camera.eye).addScaled(ray, (paneZ - camera.eye.z) / ray.z);
        if (holding) {
            target.set(clamp(point.x, 4.5), Math.max(-3.5, Math.min(5, point.y)), point.z);
            return;
        }
        cursor(over ? GRAB : DEFAULT);
        if (over && seenBefore && !reducedMotion[0] && !event.type().equals("touch")) {
            double seconds = Math.max((event.time() - lastTime) / 1000, .016);
            force.set(clamp((point.x - lastPoint.x) / seconds, 12) * .008,
                    clamp((point.y - lastPoint.y) / seconds, 8) * .004, 0);
            suspension.card.push(force, hit);
        }
        lastPoint.set(point);
        lastTime = event.time();
        seenBefore = true;
    }

    private static double clamp(double value, double limit) {
        return Math.max(-limit, Math.min(limit, value));
    }

    private void up(Pointer event) {
        if (holding && event.id() == pointer) {
            letGo();
        }
    }

    void letGo() {
        if (!holding) {
            return;
        }
        // Letting go of the capture sends another event, which must find nothing held.
        holding = false;
        if (canvas.hasPointerCapture(pointer)) {
            canvas.releasePointerCapture(pointer);
        }
        cursor(GRAB);
        canvas.setAttribute("data-state", "live");
    }

    /** Points the ray at the pointer, and finds where it meets the paper, if it does. */
    private boolean aim(Pointer event) {
        Rect rect = canvas.rect();
        camera.ray((event.x() - rect.left()) / rect.width() * 2 - 1,
                1 - (event.y() - rect.top()) / rect.height() * 2, ray);
        suspension.card.toLocal(camera.eye, from);
        from.y -= CardModel.PAPER_Y;
        from.z -= CardModel.PAPER_Z;
        along.set(ray).unrotate(suspension.card.rotation);
        double[] a = {from.x, from.y, from.z}, b = {along.x, along.y, along.z};
        double[] half = {CardModel.PAPER_WIDTH / 2, CardModel.PAPER_HEIGHT / 2, CardModel.PAPER_DEPTH / 2};
        double enter = 0, leave = Double.POSITIVE_INFINITY;
        for (int i = 0; i < 3; i++) {
            double one = (-half[i] - a[i]) / b[i], two = (half[i] - a[i]) / b[i];
            enter = Math.max(enter, Math.min(one, two));
            leave = Math.min(leave, Math.max(one, two));
        }
        if (!(enter <= leave)) {
            return false;
        }
        hit.set(camera.eye).addScaled(ray, enter);
        return true;
    }

    /** Pulls the held point towards the pointer like a stiff, damped spring. */
    void pull() {
        if (!holding) {
            return;
        }
        Body card = suspension.card;
        arm.set(held).rotate(card.rotation);
        grab.set(card.position).add(arm);
        speed.cross(card.spin, arm).add(card.velocity);
        // A corner turns easily, so it takes less force than the whole weight.
        double mass = Suspension.CARD_MASS, dt = Suspension.STEP;
        double felt = mass / (1 + arm.lengthSquared() / GRAB_INERTIA);
        double stiffness = GRIP * felt, damping = 2 * Math.sqrt(GRIP) * felt;
        // Looking one step ahead keeps the spring from overshooting back and forth.
        double ahead = 1 + (damping * dt + stiffness * dt * dt) / felt;
        force.set(target).sub(grab).scale(stiffness).addScaled(speed, -damping).scale(1 / ahead)
                .clampLength(110 * mass);
        card.push(force.scale(dt), grab);
    }
}
