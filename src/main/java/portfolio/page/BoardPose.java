package portfolio.page;

/** Where a card is, measured from its resting spot, with its tilt in degrees and its size. */
record BoardPose(double x, double y, double angle, double scale) {
    boolean same(BoardPose other) {
        return close(x, other.x) && close(y, other.y) && close(angle, other.angle) && close(scale, other.scale);
    }

    BoardPose movedBy(double dx, double dy) {
        return new BoardPose(x + dx, y + dy, angle, scale);
    }

    private static boolean close(double a, double b) {
        return Math.abs(a - b) < .001;
    }
}
