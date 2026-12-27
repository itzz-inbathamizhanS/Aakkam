package portfolio.glsl;

/** A picture of everything around a point, on the six sides of a cube. */
public final class CubePicture extends Value<CubePicture> {
    public CubePicture(String name) {
        super(name);
    }

    @Override
    String type() {
        return "samplerCube";
    }

    @Override
    CubePicture of(String text) {
        return new CubePicture(text);
    }

    /** Level 0 is the sharpest copy of the picture, and each next one is half as wide. */
    public V4 at(V3 direction, Num level) {
        return new V4("textureLod(" + text + ", " + direction.text + ", " + level.text + ")");
    }
}
