package portfolio.page;

/** Turns the state of a card into styles, for the written page and for the moving one. */
final class BoardStyle {
    // A pin's picture holds 16 frames in a grid of 4 by 4. Frame 0 is pushed into the board
    // and the last one is pulled out. Each is 120px around the hole the needle goes into.
    private static final int COLUMNS = 4;
    static final int LIFTED = COLUMNS * COLUMNS - 1;
    /** How far the pin sits above the card once out, so that the lightbox doesn't cover it. */
    static final double PIN_CLEARANCE = 20;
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

    static String transform(double x, double y, double angle, double scale) {
        return "translate(" + number(x) + "px, " + number(y) + "px) rotate(" + number(angle)
                + "deg) scale(" + number(scale) + ")";
    }

    /** The shadow drops away as the card lifts: larger, softer, lighter, down and to the right. */
    static String shadow(int frame) {
        double t = (double) frame / LIFTED;
        return "0 " + number(1 + t) + "px " + number(2 + 2 * t) + "px rgb(0 0 0 / " + number(.08 - .04 * t) + "), "
                + number(3 + 9 * t) + "px " + number(10 + 22 * t) + "px " + number(22 + 34 * t) + "px "
                + number(-12 - 6 * t) + "px rgb(0 0 0 / " + number(.28 - .06 * t) + ")";
    }

    /** The background position that shows one frame of the pin. */
    static String sprite(int frame) {
        return number(frame % COLUMNS * 100.0 / (COLUMNS - 1)) + "% "
                + number(frame / COLUMNS * 100.0 / (COLUMNS - 1)) + "%";
    }

    static String pinLift(int frame) {
        return number((double) frame / LIFTED);
    }

    static String pinTransform(int frame, boolean clear) {
        return "translateY(" + number(clear ? -PIN_CLEARANCE * frame / LIFTED : 0) + "px)";
    }

    /** Four decimals are finer than any screen, and whole numbers go without a point. */
    static String number(double value) {
        double rounded = Math.rint(value * 10000) / 10000;
        int whole = (int) rounded;
        return whole == rounded ? String.valueOf(whole) : String.valueOf(rounded);
    }
}
