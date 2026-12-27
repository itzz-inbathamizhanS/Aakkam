package portfolio.glsl;

/** A whole number. */
public final class Int extends Value<Int> {
    public Int(String name) {
        super(name);
    }

    @Override
    String type() {
        return "int";
    }

    @Override
    Int of(String text) {
        return new Int(text);
    }

    public Int plus(int other) {
        return new Int("(" + text + " + " + other + ")");
    }

    public Int times(int other) {
        return new Int("(" + text + " * " + other + ")");
    }

    public Bool is(int other) {
        return new Bool("(" + text + " == " + other + ")");
    }

    public Bool above(int other) {
        return new Bool("(" + text + " > " + other + ")");
    }

    public Num num() {
        return new Num("float(" + text + ")");
    }

    public Bits bits() {
        return new Bits("uint(" + text + ")");
    }
}
