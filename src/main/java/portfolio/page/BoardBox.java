package portfolio.page;

/** The space a card takes up on the board, before any movement. */
record BoardBox(double left, double top, double width, double height) {
    boolean overlaps(BoardBox other, double gap) {
        return left < other.left + other.width + gap && left + width + gap > other.left
                && top < other.top + other.height + gap && top + height + gap > other.top;
    }

    double bottom() {
        return top + height;
    }

    /** The middle of the card, once it has been moved to its home. */
    double centreX(BoardPose home) {
        return left + home.x() + width / 2;
    }
}
