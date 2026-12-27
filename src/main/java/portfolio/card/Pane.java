package portfolio.card;

/**
 * The piece of the stage that the canvas covers, in pixels of the page from the
 * stage's top left corner. Normally that is all of it. When the visitor zooms in
 * with two fingers it is what they can see and a little around it, so that the
 * card can be drawn as finely as the screen allows without drawing the rest.
 */
record Pane(double left, double top, double width, double height, double sharpness) {
    /** Zooming in less than this changes nothing. */
    static final double ZOOMED = 1.05;
    /** The share of the visible size that is drawn beyond each edge, for moving around. */
    private static final double MARGIN = .15;
    /** Ordinary screens draw finer than they show: otherwise thin edges and small print break up into dots. */
    private static final double LEAST = 2;
    /** More pixels than this are too slow for a modest graphics card. */
    private static final double MOST_PIXELS = 6e6;

    /** All of the stage. */
    static Pane whole(double width, double height, double pixelRatio) {
        return of(0, 0, width, height, pixelRatio, pixelRatio);
    }

    /** What is seen of the stage, or null when that is nothing. The seen box may reach past the stage. */
    static Pane zoomed(double width, double height, double pixelRatio, double scale,
            double seenLeft, double seenTop, double seenWidth, double seenHeight) {
        double left = Math.max(0, seenLeft - seenWidth * MARGIN);
        double top = Math.max(0, seenTop - seenHeight * MARGIN);
        double right = Math.min(width, seenLeft + seenWidth * (1 + MARGIN));
        double bottom = Math.min(height, seenTop + seenHeight * (1 + MARGIN));
        if (right - left < 1 || bottom - top < 1) {
            return null;
        }
        return of(left, top, right - left, bottom - top, pixelRatio, pixelRatio * scale);
    }

    private static Pane of(double left, double top, double width, double height, double pixelRatio, double wanted) {
        // A sharp screen always gets at least two pixels for each one of the page.
        double affordable = Math.max(Math.sqrt(MOST_PIXELS / (width * height)), Math.min(pixelRatio, 2));
        return new Pane(left, top, width, height, Math.min(Math.max(wanted, LEAST), affordable));
    }

    /** Whether everything that is seen of a stage this big lies inside. */
    boolean covers(double stageWidth, double stageHeight,
            double seenLeft, double seenTop, double seenWidth, double seenHeight) {
        return left <= Math.max(0, seenLeft) && top <= Math.max(0, seenTop)
                && left + width >= Math.min(stageWidth, seenLeft + seenWidth)
                && top + height >= Math.min(stageHeight, seenTop + seenHeight);
    }

    int pixelsAcross() {
        return Math.max(1, (int) (width * sharpness));
    }

    int pixelsDown() {
        return Math.max(1, (int) (height * sharpness));
    }
}
