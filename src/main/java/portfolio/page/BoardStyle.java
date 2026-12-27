package portfolio.page;

import static portfolio.css.Length.ZERO;
import static portfolio.css.Values.*;

import portfolio.css.Length;
import portfolio.css.Value;
import portfolio.css.Values;
import portfolio.css.Variable;

/** Turns the state of a card into styles, for the written page and for the moving one. */
final class BoardStyle {
    // A pin's picture holds 16 frames in a grid of 4 by 4. Frame 0 is pushed into the board
    // and the last one is pulled out. Each is 120px around the hole the needle goes into.
    private static final int COLUMNS = 4;
    static final int LIFTED = COLUMNS * COLUMNS - 1;
    /** How far the pin sits above the card once out, so that the lightbox doesn't cover it. */
    static final double PIN_CLEARANCE = 20;
    /** How far the pin is out, from 0 to 1. */
    static final Variable PIN_LIFT = new Variable("pin-lift");
    private static final double LIFT_SCALE = .03;

    private BoardStyle() {
    }

    /**
     * A card comes off the board with its pin, so how far the pin is out is how far the card
     * is lifted. It grows a little toward the viewer, frame by frame rather than at once.
     */
    static double lift(int frame) {
        return 1 + LIFT_SCALE * frame / LIFTED;
    }

    static Value transform(double x, double y, double angle, double scale) {
        return series(translate(pixels(x), pixels(y)), rotate(deg(round(angle))), scale(round(scale)));
    }

    /** The shadow drops away as the card lifts: larger, softer, lighter, down and to the right. */
    static Value shadow(int frame) {
        double t = (double) frame / LIFTED;
        return list(
                Values.shadow(ZERO, pixels(1 + t), pixels(2 + 2 * t), rgb(0, 0, 0, round(.08 - .04 * t))),
                Values.shadow(pixels(3 + 9 * t), pixels(10 + 22 * t), pixels(22 + 34 * t), pixels(-12 - 6 * t),
                        rgb(0, 0, 0, round(.28 - .06 * t))));
    }

    /** The background position that shows one frame of the pin. */
    static Value sprite(int frame) {
        return series(percent(round(frame % COLUMNS * 100.0 / (COLUMNS - 1))),
                percent(round(frame / COLUMNS * 100.0 / (COLUMNS - 1))));
    }

    static Value pinLift(int frame) {
        return number(round((double) frame / LIFTED));
    }

    static Value pinTransform(int frame, boolean clear) {
        return translateY(pixels(clear ? -PIN_CLEARANCE * frame / LIFTED : 0));
    }

    private static Length pixels(double value) {
        return px(round(value));
    }

    /** Four decimals are finer than any screen. */
    static double round(double value) {
        return Math.rint(value * 10000) / 10000;
    }
}
