package portfolio.html;

/** The line that a path draws, step by step. */
public final class PathData {
    private final StringBuilder steps = new StringBuilder();

    public PathData moveTo(int x, int y) {
        return step('M', x, y);
    }

    public PathData lineTo(int x, int y) {
        return step('L', x, y);
    }

    /** A line to a place measured from where the last step ended. */
    public PathData lineBy(int x, int y) {
        return step('l', x, y);
    }

    private PathData step(char command, int x, int y) {
        steps.append(command).append(x).append(' ').append(y);
        return this;
    }

    @Override
    public String toString() {
        return steps.toString();
    }
}
