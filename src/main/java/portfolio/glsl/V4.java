package portfolio.glsl;

/** A colour with its coverage, or a place ready for a 4 by 4 matrix. */
public final class V4 extends Vector<V4> {
    public V4(String name) {
        super(name);
    }

    @Override
    String type() {
        return "vec4";
    }

    @Override
    V4 of(String text) {
        return new V4(text);
    }

    public Num w() {
        return new Num(text + ".w");
    }

    public V2 xy() {
        return new V2(text + ".xy");
    }

    public V3 xyz() {
        return new V3(text + ".xyz");
    }
}
