package portfolio.glsl;

/** A flat picture to read colours from. */
public final class Picture extends Value<Picture> {
    public Picture(String name) {
        super(name);
    }

    @Override
    String type() {
        return "sampler2D";
    }

    @Override
    Picture of(String text) {
        return new Picture(text);
    }

    public V4 at(V2 place) {
        return new V4("texture(" + text + ", " + place.text + ")");
    }
}
