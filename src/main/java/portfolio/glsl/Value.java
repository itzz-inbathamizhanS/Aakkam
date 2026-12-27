package portfolio.glsl;

/**
 * Something a shader works with: a variable, or a sum still to be worked out.
 * It only holds the text of it, and is worked out where that text is used. So a
 * long sum that is needed more than once, or after its variables have changed,
 * should be kept with {@link Shader#let}.
 */
public abstract class Value<T extends Value<T>> {
    final String text;

    Value(String text) {
        this.text = text;
    }

    /** The name GLSL has for this kind of value. */
    abstract String type();

    /** Another value of the same kind. */
    abstract T of(String text);
}
