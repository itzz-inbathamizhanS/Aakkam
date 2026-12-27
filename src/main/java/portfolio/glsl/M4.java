package portfolio.glsl;

/** A turn and a move, or a camera. */
public final class M4 extends Value<M4> {
    public M4(String name) {
        super(name);
    }

    @Override
    String type() {
        return "mat4";
    }

    @Override
    M4 of(String text) {
        return new M4(text);
    }

    public V4 times(V4 other) {
        return new V4(Numeric.join(this, " * ", other));
    }

    /** Only the turn. */
    public M3 m3() {
        return new M3("mat3(" + text + ")");
    }
}
