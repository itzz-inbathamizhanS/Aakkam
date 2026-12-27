package portfolio.glsl;

/** How far a lamp's light gets. */
public final class DepthPicture extends Value<DepthPicture> {
    public DepthPicture(String name) {
        super(name);
    }

    @Override
    String type() {
        return "sampler2DShadow";
    }

    @Override
    DepthPicture of(String text) {
        return new DepthPicture(text);
    }

    /** How much light reaches a place, whose z is its distance from the lamp. */
    public Num light(V3 place) {
        return new Num("texture(" + text + ", " + place.text + ")");
    }
}
