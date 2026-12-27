package portfolio.card;

import portfolio.math.Quat;
import portfolio.math.Vec3;

/** One solid part: a position, a rotation, and how hard each is to change. */
public final class Body {
    public final Vec3 position = new Vec3();
    public final Quat rotation = new Quat();
    public final Vec3 velocity = new Vec3();
    /** Turning speed around the world axes, in radians a second. */
    public final Vec3 spin = new Vec3();

    final Vec3 home;
    final Vec3 half;
    double inverseMass;
    /** Inverse inertia around the part's own axes. Zero for parts that don't turn. */
    final Vec3 inverseInertia = new Vec3();
    double damping;
    double spinDamping;

    final Vec3 lastPosition = new Vec3();
    final Quat lastRotation = new Quat();
    private final Vec3 t = new Vec3(), h = new Vec3();

    private Body(Vec3 home, Vec3 half, double damping) {
        this.home = home.copy();
        this.half = half;
        this.damping = damping;
        position.set(home);
        lastPosition.set(home);
    }

    static Body fixed(Vec3 home) {
        return new Body(home, new Vec3(), 0);
    }

    static Body box(Vec3 home, Vec3 half, double mass, double damping, double spinDamping) {
        Body body = new Body(home, half, damping);
        body.spinDamping = spinDamping;
        body.setMass(mass);
        return body;
    }

    /** A bead of the strap: it moves but doesn't turn. */
    static Body bead(Vec3 home, double mass, double damping) {
        Body body = new Body(home, new Vec3(), damping);
        body.inverseMass = 1 / mass;
        return body;
    }

    void setMass(double mass) {
        inverseMass = 1 / mass;
        double xx = half.x * half.x, yy = half.y * half.y, zz = half.z * half.z;
        inverseInertia.set(3 / (mass * (yy + zz)), 3 / (mass * (xx + zz)), 3 / (mass * (xx + yy)));
    }

    boolean turns() {
        return inverseInertia.x != 0;
    }

    void reset() {
        position.set(home);
        rotation.set(0, 0, 0, 1);
        velocity.set(0, 0, 0);
        spin.set(0, 0, 0);
    }

    /** Turns a point on the part into a point in the world. */
    public Vec3 toWorld(Vec3 local, Vec3 out) {
        return out.set(local).rotate(rotation).add(position);
    }

    public Vec3 toLocal(Vec3 world, Vec3 out) {
        return out.set(world).sub(position).unrotate(rotation);
    }

    /** Multiplies a world vector by the inverse inertia. */
    Vec3 inertiaInverse(Vec3 v) {
        v.unrotate(rotation);
        v.set(v.x * inverseInertia.x, v.y * inverseInertia.y, v.z * inverseInertia.z);
        return v.rotate(rotation);
    }

    /**
     * A part that isn't a ball wobbles as it tumbles. The change over the step
     * is taken at its middle, so fast spins neither gain nor lose energy.
     */
    void tumble(double dt) {
        spin.unrotate(rotation);
        h.set(spin).addScaled(wobble(spin), dt / 2);
        spin.addScaled(wobble(h), dt).rotate(rotation);
    }

    /** How fast a spin given around the part's own axes changes by itself. */
    private Vec3 wobble(Vec3 w) {
        double x = 1 / inverseInertia.x, y = 1 / inverseInertia.y, z = 1 / inverseInertia.z;
        return t.set((y - z) * w.y * w.z * inverseInertia.x,
                (z - x) * w.z * w.x * inverseInertia.y,
                (x - y) * w.x * w.y * inverseInertia.z);
    }

    public void push(Vec3 impulse, Vec3 at) {
        velocity.addScaled(impulse, inverseMass);
        t.set(at).sub(position);
        t.cross(t, impulse);
        spin.add(inertiaInverse(t));
    }

    public void twist(double x, double y, double z) {
        spin.add(inertiaInverse(t.set(x, y, z)));
    }
}
