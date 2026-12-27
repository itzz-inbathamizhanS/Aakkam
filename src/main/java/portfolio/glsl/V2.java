package portfolio.glsl;

/** A place on a flat picture, or any two numbers. */
public final class V2 extends Vector<V2> {
    public V2(String name) {
        super(name);
    }

    @Override
    String type() {
        return "vec2";
    }

    @Override
    V2 of(String text) {
        return new V2(text);
    }
}
