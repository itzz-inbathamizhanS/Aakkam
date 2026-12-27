package portfolio.glsl;

/** A turn, as three columns. */
public final class M3 extends Value<M3> {
    public M3(String name) {
        super(name);
    }

    @Override
    String type() {
        return "mat3";
    }

    @Override
    M3 of(String text) {
        return new M3(text);
    }

    public V3 times(V3 other) {
        return new V3(Numeric.join(this, " * ", other));
    }
}
