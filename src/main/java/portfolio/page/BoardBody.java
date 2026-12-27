package portfolio.page;

/**
 * The movement of one card. It is a spring toward a target, damped to just under critical so
 * it glides in without wobbling. A card off its pin hangs from it like a pendulum, so sideways
 * speed swings it a little: that makes it look carried rather than slid.
 */
final class BoardBody {
    double x;
    double y;
    double angle;
    double scale = 1;
    /** How far the card's own speed, or the hand holding it, swings it. */
    double swing;
    BoardPose target;
    BoardPose home;
    /** When the card may leave, in milliseconds. */
    double startAt;
    boolean carried;
    boolean dimmed;
    boolean keepUp;
    boolean pinned = true;
    private double speedX;
    private double speedY;
    private double speedAngle;
    private double speedScale;

    BoardBody(double angle) {
        this.angle = angle;
        home = new BoardPose(0, 0, angle, 1);
        target = home;
    }

    /** One small step of a card that is held, waiting to leave, or on its way. */
    void step(double dt, boolean held, boolean started) {
        if (held) {
            swing *= Math.pow(.9, dt);
        } else if (started) {
            double drag = Math.pow(.72, dt);
            speedX = (speedX + (target.x() - x) * .03 * dt) * drag;
            speedY = (speedY + (target.y() - y) * .03 * dt) * drag;
            speedScale = (speedScale + (target.scale() - scale) * .05 * dt) * Math.pow(.7, dt);
            x += speedX * dt;
            y += speedY * dt;
            scale += speedScale * dt;
            swing = clamp(speedX * 1.2, 14);
        }
        // Held, a card hangs straight under the pin. Carried, it eases to its new tilt.
        double hang = swing;
        if (!held) {
            hang += started ? target.angle() : angle;
        }
        speedAngle = (speedAngle + (hang - angle) * .06 * dt) * Math.pow(.72, dt);
        angle += speedAngle * dt;
    }

    /** Close enough for the pin to go in, which is well before the end of the spring's long tail. */
    boolean arrived() {
        return distance() < 3 && Math.abs(speedX) + Math.abs(speedY) < .3;
    }

    boolean settled() {
        return distance() < .4
                && Math.abs(speedX) + Math.abs(speedY) + Math.abs(speedAngle) < .04
                && Math.abs(target.angle() - angle) < .05
                && Math.abs(target.scale() - scale) < .002;
    }

    /** Puts the card exactly on its target, at rest. */
    void land() {
        moveTo(target);
        carried = false;
    }

    /** Skips the movement altogether. */
    void jump() {
        land();
        pinned = true;
        stop();
        speedAngle = 0;
        speedScale = 0;
        swing = 0;
    }

    void lift() {
        swing = 0;
        carried = true;
        dimmed = false;
        pinned = false;
    }

    void hangStraight() {
        swing = 0;
        speedAngle = 0;
        angle = home.angle();
    }

    void drag(double dx, double dy, double milliseconds) {
        x += dx;
        y += dy;
        swing = clamp(dx / milliseconds * 12, 24);
    }

    /**
     * Makes the card's current place its home. Pushing the pin back in fixes it at roughly the
     * angle it was hanging, so a quick swing doesn't leave it sideways.
     */
    void drop() {
        home = new BoardPose(x, y, clamp(angle, 8), 1);
        target = home;
        startAt = 0;
        stop();
    }

    Plan plan() {
        return new Plan(target, dimmed, keepUp);
    }

    private double distance() {
        return Math.abs(target.x() - x) + Math.abs(target.y() - y);
    }

    private void moveTo(BoardPose pose) {
        x = pose.x();
        y = pose.y();
        angle = pose.angle();
        scale = pose.scale();
    }

    private void stop() {
        speedX = 0;
        speedY = 0;
    }

    private static double clamp(double value, double limit) {
        return Math.max(-limit, Math.min(limit, value));
    }

    /** Where a card is meant to be: washed out or not, and whether its pin stays out there. */
    record Plan(BoardPose target, boolean dimmed, boolean keepUp) {
        static Plan to(BoardPose target) {
            return new Plan(target, false, false);
        }

        boolean same(Plan other) {
            return target.same(other.target) && dimmed == other.dimmed && keepUp == other.keepUp;
        }
    }
}
