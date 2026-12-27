package portfolio.glsl;

/** Ways to make values, and the calculations that GLSL has built in. */
public final class Functions {
    private Functions() {
    }

    private static String call(String name, Value<?>... values) {
        StringBuilder text = new StringBuilder(name).append('(');
        for (int i = 0; i < values.length; i++) {
            text.append(i == 0 ? "" : ", ").append(values[i].text);
        }
        return text.append(')').toString();
    }

    public static Num num(double value) {
        return new Num(value < 0 ? "(" + value + ")" : Double.toString(value));
    }

    public static V2 v2(Num x, Num y) {
        return new V2(call("vec2", x, y));
    }

    public static V2 v2(double x, double y) {
        return v2(num(x), num(y));
    }

    public static V3 v3(Num x, Num y, Num z) {
        return new V3(call("vec3", x, y, z));
    }

    public static V3 v3(double x, double y, double z) {
        return v3(num(x), num(y), num(z));
    }

    public static V3 v3(V2 xy, Num z) {
        return new V3(call("vec3", xy, z));
    }

    /** The same number three times. */
    public static V3 v3(Num all) {
        return new V3(call("vec3", all));
    }

    public static V3 v3(double all) {
        return v3(num(all));
    }

    public static V4 v4(V2 xy, double z, double w) {
        return new V4(call("vec4", xy, num(z), num(w)));
    }

    public static V4 v4(V3 xyz, Num w) {
        return new V4(call("vec4", xyz, w));
    }

    public static V4 v4(V3 xyz, double w) {
        return v4(xyz, num(w));
    }

    /** A matrix from its columns. */
    public static M3 m3(V3 first, V3 second, V3 third) {
        return new M3(call("mat3", first, second, third));
    }

    public static M3 transpose(M3 value) {
        return new M3(call("transpose", value));
    }

    public static <T extends Value<T>> T pick(Bool condition, T yes, T no) {
        return yes.of("(" + condition.text + " ? " + yes.text + " : " + no.text + ")");
    }

    public static Num pick(Bool condition, double yes, double no) {
        return pick(condition, num(yes), num(no));
    }

    public static <T extends Numeric<T>> T abs(T value) {
        return value.of(call("abs", value));
    }

    /** -1, 0 or 1. */
    public static <T extends Numeric<T>> T sign(T value) {
        return value.of(call("sign", value));
    }

    public static <T extends Numeric<T>> T min(T a, T b) {
        return a.of(call("min", a, b));
    }

    public static Num min(Num a, double b) {
        return min(a, num(b));
    }

    public static <T extends Numeric<T>> T max(T a, T b) {
        return a.of(call("max", a, b));
    }

    public static Num max(Num a, double b) {
        return max(a, num(b));
    }

    public static Num smallest(V3 value) {
        return min(value.x(), min(value.y(), value.z()));
    }

    public static Num largest(V3 value) {
        return max(value.x(), max(value.y(), value.z()));
    }

    public static <T extends Numeric<T>> T clamp(T value, double least, double most) {
        return value.of(call("clamp", value, num(least), num(most)));
    }

    public static V3 mix(V3 from, V3 to, Num share) {
        return new V3(call("mix", from, to, share));
    }

    public static V3 mix(V3 from, V3 to, V3 shares) {
        return new V3(call("mix", from, to, shares));
    }

    /** 1 where the value has reached the edge, else 0. */
    public static V3 step(V3 edge, V3 value) {
        return new V3(call("step", edge, value));
    }

    public static Num smoothstep(double from, double to, Num value) {
        return new Num(call("smoothstep", num(from), num(to), value));
    }

    public static Num fract(Num value) {
        return new Num(call("fract", value));
    }

    public static Num sqrt(Num value) {
        return new Num(call("sqrt", value));
    }

    public static Num pow(Num value, double power) {
        return new Num(call("pow", value, num(power)));
    }

    public static V3 pow(V3 value, V3 powers) {
        return new V3(call("pow", value, powers));
    }

    public static Num exp(Num value) {
        return new Num(call("exp", value));
    }

    public static Num exp2(Num value) {
        return new Num(call("exp2", value));
    }

    public static Num log2(Num value) {
        return new Num(call("log2", value));
    }

    public static Num sin(Num angle) {
        return new Num(call("sin", angle));
    }

    public static Num cos(Num angle) {
        return new Num(call("cos", angle));
    }

    public static Num length(V3 value) {
        return new Num(call("length", value));
    }

    public static V3 normalize(V3 value) {
        return new V3(call("normalize", value));
    }

    public static <T extends Vector<T>> Num dot(T a, T b) {
        return new Num(call("dot", a, b));
    }

    public static V3 cross(V3 a, V3 b) {
        return new V3(call("cross", a, b));
    }

    public static V3 reflect(V3 ray, V3 normal) {
        return new V3(call("reflect", ray, normal));
    }

    /** How much a value differs between this pixel and the one beside it. */
    public static V3 changeAcross(V3 value) {
        return new V3(call("dFdx", value));
    }

    /** How much a value differs between this pixel and the one above it. */
    public static V3 changeUp(V3 value) {
        return new V3(call("dFdy", value));
    }
}
