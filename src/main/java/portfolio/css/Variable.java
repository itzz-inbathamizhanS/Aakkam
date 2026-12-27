package portfolio.css;

/** A custom property. It is given a value in one place and used as a value in others. */
public final class Variable extends Length {
    private final String name;

    public Variable(String name) {
        super("var(--" + name + ")");
        this.name = name;
    }

    public Declaration is(Value value) {
        return new Declaration("--" + name, value.toString());
    }

    /** Its value, or another where it has none. */
    public Value or(Value other) {
        return new Text("var(--" + name + ", " + other + ")");
    }
}
