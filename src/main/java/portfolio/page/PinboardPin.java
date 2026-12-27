package portfolio.page;

import org.teavm.jso.browser.Performance;
import org.teavm.jso.browser.Window;

/**
 * Plays the frames of one pin. The frames are stepped here rather than by CSS so that a pin on
 * its way out can turn around from wherever it is.
 */
final class PinboardPin {
    private static final double OUT = 240;
    private static final double IN = 170;

    private final Runnable changed;
    private int frame;
    private boolean clear;
    private int target;
    private int timer;
    private int request;

    PinboardPin(Runnable changed) {
        this.changed = changed;
    }

    int frame() {
        return frame;
    }

    /** Whether the pin rises above its card as it comes out, to stay clear of the lightbox. */
    boolean clear() {
        return clear;
    }

    boolean isUp() {
        return frame == BoardStyle.LIFTED;
    }

    boolean isGoingUp() {
        return target == BoardStyle.LIFTED;
    }

    /** Pulls the pin out a little slower than it goes in. */
    void pull(double delay) {
        go(BoardStyle.LIFTED, delay, OUT, true);
    }

    /** Pulls the pin out at an even pace, above its card. */
    void pullClear(double duration) {
        clear = true;
        go(BoardStyle.LIFTED, 0, duration, false);
    }

    void push(double delay) {
        go(0, delay, IN, true);
    }

    /** Puts the pin in without moving it. */
    void reset() {
        stop();
        target = 0;
        show(0, false);
    }

    private void go(int to, double delay, double fullDuration, boolean eased) {
        stop();
        target = to;
        timer = Window.setTimeout(() -> {
            int from = frame;
            double start = Performance.now();
            double duration = fullDuration * Math.abs(to - from) / BoardStyle.LIFTED;
            request = Window.requestAnimationFrame(now -> step(now, from, to, start, duration, eased));
        }, delay);
    }

    private void step(double now, int from, int to, double start, double duration, boolean eased) {
        double t = duration == 0 ? 1 : Math.min(1, (now - start) / duration);
        boolean done = t == 1;
        int next = (int) Math.round(from + (to - from) * (eased ? easeInOut(t) : t));
        show(next, clear && !(done && to == 0));
        if (!done) {
            request = Window.requestAnimationFrame(later -> step(later, from, to, start, duration, eased));
        }
    }

    private void show(int frame, boolean clear) {
        if (frame != this.frame || clear != this.clear) {
            this.frame = frame;
            this.clear = clear;
            changed.run();
        }
    }

    private void stop() {
        Window.clearTimeout(timer);
        Window.cancelAnimationFrame(request);
    }

    private static double easeInOut(double t) {
        return t < .5 ? 4 * t * t * t : 1 - Math.pow(-2 * t + 2, 3) / 2;
    }
}
