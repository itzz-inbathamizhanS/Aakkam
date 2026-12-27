package portfolio.html;

/** An element, some words, or a few of those in a row. Turned into a string, it is HTML. */
public final class Node implements Part {
    private final String html;

    Node(String html) {
        this.html = html;
    }

    static Node element(String name, Part... parts) {
        StringBuilder inside = new StringBuilder();
        for (Part part : parts) {
            if (part instanceof Node) {
                inside.append(part);
            }
        }
        return new Node(tag(name, parts) + inside + "</" + name + ">");
    }

    /** An element that never has anything inside it, so it has no end tag either. */
    static Node emptyElement(String name, Part... attributes) {
        return new Node(tag(name, attributes));
    }

    private static String tag(String name, Part... parts) {
        StringBuilder tag = new StringBuilder("<").append(name);
        for (Part part : parts) {
            if (part instanceof Attribute) {
                tag.append(' ').append(part);
            }
        }
        return tag.append('>').toString();
    }

    /** Makes plain words safe to put in HTML, inside an element or an attribute. */
    static String escape(String words) {
        return words.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }

    @Override
    public String toString() {
        return html;
    }
}
