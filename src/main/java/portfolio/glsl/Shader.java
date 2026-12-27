package portfolio.glsl;

import java.util.function.Consumer;

/**
 * A small program for the graphics card, written in Java. WebGL only accepts
 * such programs as text in its own language, GLSL. So {@link #main} runs once,
 * not to calculate anything but to write down every step it takes, and
 * {@link #text} gives those steps in GLSL.
 */
public abstract class Shader {
    private final StringBuilder text = new StringBuilder("#version 300 es\n");
    private int names;

    protected Shader() {
        // Without these, some phones and tablets calculate too coarsely for the reflections.
        for (String type : new String[] {"float", "int", "sampler2D", "samplerCube", "sampler2DShadow"}) {
            line("precision highp " + type);
        }
    }

    /** What the program does, for one corner of a triangle or for one pixel. */
    protected abstract void main();

    /** The whole program. To be asked for only once. */
    public final String text() {
        text.append("void main() {\n");
        main();
        return text.append("}\n").toString();
    }

    private void line(String line) {
        text.append(line).append(";\n");
    }

    private <T extends Value<T>> T declare(String use, T value) {
        line(use + value.type() + " " + value.text);
        return value;
    }

    /** A value that is different for each corner or pixel, from the step before this one. */
    protected final <T extends Value<T>> T in(T value) {
        return declare("in ", value);
    }

    /** One of the numbers sent along with each corner of a mesh. */
    protected final <T extends Value<T>> T in(int location, T value) {
        return declare("layout(location = " + location + ") in ", value);
    }

    protected final <T extends Value<T>> T out(T value) {
        return declare("out ", value);
    }

    /** A value set from outside, the same for everything that is drawn at once. */
    protected final <T extends Value<T>> T uniform(T value) {
        return declare("uniform ", value);
    }

    protected final <T extends Value<T>> Row<T> uniforms(int count, T value) {
        line("uniform " + value.type() + " " + value.text + "[" + count + "]");
        return new Row<>(value);
    }

    /** Works something out now and keeps it in a new variable. */
    protected final <T extends Value<T>> T let(T value) {
        T variable = value.of("v" + names++);
        line(value.type() + " " + variable.text + " = " + value.text);
        return variable;
    }

    protected final <T extends Value<T>> void set(T variable, T value) {
        line(variable.text + " = " + value.text);
    }

    protected final <T extends Numeric<T>> void add(T variable, T value) {
        line(variable.text + " += " + value.text);
    }

    protected final <T extends Numeric<T>> void subtract(T variable, T value) {
        line(variable.text + " -= " + value.text);
    }

    protected final void when(Bool condition, Runnable steps) {
        block("if (" + condition.text + ")", steps);
    }

    protected final void repeat(int count, Consumer<Int> steps) {
        Int i = new Int("i" + names++);
        block("for (int " + i.text + " = 0; " + i.text + " < " + count + "; " + i.text + "++)", () -> steps.accept(i));
    }

    private void block(String start, Runnable steps) {
        text.append(start).append(" {\n");
        steps.run();
        text.append("}\n");
    }

    /** The number of the corner being placed. */
    protected final Int corner() {
        return new Int("gl_VertexID");
    }

    /** Where the corner ends up in the picture. */
    protected final void place(V4 position) {
        line("gl_Position = " + position.text);
    }

    /** Which pixel of the picture is being coloured. */
    protected final V2 pixel() {
        return new V2("gl_FragCoord.xy");
    }
}
