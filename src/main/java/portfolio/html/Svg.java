package portfolio.html;

/** The elements and attributes of a drawing. */
public final class Svg {
    private Svg() {
    }

    public static Node svg(Part... parts) {
        return Node.element("svg", parts);
    }

    public static Node path(Attribute... attributes) {
        return Node.element("path", attributes);
    }

    public static Attribute viewBox(int left, int top, int width, int height) {
        return new Attribute("viewBox", left + " " + top + " " + width + " " + height);
    }

    public static Attribute d(PathData line) {
        return new Attribute("d", line.toString());
    }

    public static Attribute fill(String value) {
        return new Attribute("fill", value);
    }

    public static Attribute stroke(String value) {
        return new Attribute("stroke", value);
    }

    public static Attribute strokeWidth(Number value) {
        return new Attribute("stroke-width", String.valueOf(value));
    }

    public static Attribute strokeLinecap(String value) {
        return new Attribute("stroke-linecap", value);
    }

    public static Attribute strokeLinejoin(String value) {
        return new Attribute("stroke-linejoin", value);
    }
}
