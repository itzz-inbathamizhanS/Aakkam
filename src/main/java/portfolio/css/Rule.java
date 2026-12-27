package portfolio.css;

/** A block of styles and what it applies to. Rules can stand inside each other. */
public final class Rule implements Part {
    private final String head;
    private final Part[] parts;

    private Rule(String head, Part... parts) {
        this.head = head;
        this.parts = parts;
    }

    public static Rule rule(Selector selector, Part... parts) {
        return new Rule(selector.toString(), parts);
    }

    /** Applies only while the screen matches. */
    public static Rule media(Screen screen, Part... parts) {
        return new Rule("@media " + screen, parts);
    }

    public static Rule fontFace(Part... parts) {
        return new Rule("@font-face", parts);
    }

    /** An animation from an element's own styles to the ones given. */
    public static Rule keyframesTo(String name, Declaration... end) {
        return new Rule("@keyframes " + name, new Rule("to", end));
    }

    @Override
    public String toString() {
        StringBuilder css = new StringBuilder(head).append(" {\n");
        for (Part part : parts) {
            css.append(part).append(part instanceof Declaration ? ";\n" : "\n");
        }
        return css.append('}').toString();
    }
}
