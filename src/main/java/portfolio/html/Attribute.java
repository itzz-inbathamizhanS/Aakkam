package portfolio.html;

/** One attribute of an element. */
public final class Attribute implements Part {
    private final String name;
    private final String value;

    Attribute(String name, String value) {
        this.name = name;
        this.value = value;
    }

    @Override
    public String toString() {
        return name + "=\"" + Node.escape(value) + "\"";
    }
}
