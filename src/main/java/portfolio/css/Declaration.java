package portfolio.css;

/** One property with its value. */
public record Declaration(String name, String value) implements Part {
    public Declaration important() {
        return new Declaration(name, value + " !important");
    }

    @Override
    public String toString() {
        return name + ": " + value;
    }
}
