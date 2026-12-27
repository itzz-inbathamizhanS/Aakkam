package portfolio.glsl;

/** A single number. */
public final class Num extends Numeric<Num> {
    public Num(String name) {
        super(name);
    }

    @Override
    String type() {
        return "float";
    }

    @Override
    Num of(String text) {
        return new Num(text);
    }

    public <V extends Vector<V>> V minus(V other) {
        return other.of(join(this, " - ", other));
    }

    public Bool above(double other) {
        return new Bool(join(this, " > ", Functions.num(other)));
    }

    public Bool below(Num other) {
        return new Bool(join(this, " < ", other));
    }

    public Bool atLeast(double other) {
        return new Bool(join(this, " >= ", Functions.num(other)));
    }

    public Bool atMost(Num other) {
        return new Bool(join(this, " <= ", other));
    }

    public Bool atMost(double other) {
        return atMost(Functions.num(other));
    }
}
