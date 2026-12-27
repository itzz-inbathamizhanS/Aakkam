package portfolio.css;

/** What the page can ask about a visitor's screen. */
public final class Screen {
    private final String query;

    private Screen(String query) {
        this.query = query;
    }

    /** Screens up to this width, in pixels. */
    public static Screen atMost(int width) {
        return new Screen("(max-width: " + width + "px)");
    }

    public static Screen atLeast(int width) {
        return new Screen("(min-width: " + width + "px)");
    }

    public static Screen phone() {
        return atMost(700);
    }

    /** Has a mouse, or something like it. */
    public static Screen mouse() {
        return new Screen("(hover: hover) and (pointer: fine)");
    }

    /** The visitor prefers less motion. */
    public static Screen calm() {
        return new Screen("(prefers-reduced-motion: reduce)");
    }

    public Screen and(Screen other) {
        return new Screen(query + " and " + other);
    }

    @Override
    public String toString() {
        return query;
    }
}
