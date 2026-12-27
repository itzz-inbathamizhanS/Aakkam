package portfolio.glsl;

/** Whether something is so. */
public final class Bool extends Value<Bool> {
    public Bool(String name) {
        super(name);
    }

    @Override
    String type() {
        return "bool";
    }

    @Override
    Bool of(String text) {
        return new Bool(text);
    }

    public Bool and(Bool other) {
        return new Bool(Numeric.join(this, " && ", other));
    }
}
