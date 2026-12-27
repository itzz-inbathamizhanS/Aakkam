package portfolio.glsl;

/** A place, a direction or a colour. */
public final class V3 extends Vector<V3> {
    public V3(String name) {
        super(name);
    }

    @Override
    String type() {
        return "vec3";
    }

    @Override
    V3 of(String text) {
        return new V3(text);
    }

    public Num z() {
        return new Num(text + ".z");
    }

    public V2 xy() {
        return new V2(text + ".xy");
    }
}
