package portfolio.css;

/** Units, colours and functions. */
public final class Values {
    private Values() {
    }

    public static Value number(double number) {
        return new Text(Text.of(number));
    }

    public static Length px(double number) {
        return length(number, "px");
    }

    public static Length percent(double number) {
        return length(number, "%");
    }

    public static Length em(double number) {
        return length(number, "em");
    }

    public static Length rem(double number) {
        return length(number, "rem");
    }

    public static Length vw(double number) {
        return length(number, "vw");
    }

    public static Length vh(double number) {
        return length(number, "vh");
    }

    /** Of the height while a phone's toolbars are showing. */
    public static Length svh(double number) {
        return length(number, "svh");
    }

    /** Of the height that is free right now. */
    public static Length dvh(double number) {
        return length(number, "dvh");
    }

    /** Of the height of the container. */
    public static Length cqh(double number) {
        return length(number, "cqh");
    }

    /** A share of the space that is left in a grid. */
    public static Length fr(double number) {
        return length(number, "fr");
    }

    private static Length length(double number, String unit) {
        return new Length(Text.of(number) + unit);
    }

    public static Value ms(double number) {
        return new Text(Text.of(number) + "ms");
    }

    public static Value deg(double number) {
        return new Text(Text.of(number) + "deg");
    }

    /** A colour as 0xRRGGBB. */
    public static Value hex(int color) {
        return new Text("#%06x".formatted(color));
    }

    public static Value rgb(int red, int green, int blue, double opacity) {
        return new Text("rgb(" + red + " " + green + " " + blue + " / " + Text.of(opacity) + ")");
    }

    public static Length min(Length... lengths) {
        return Length.function("min", lengths);
    }

    public static Length max(Length... lengths) {
        return Length.function("max", lengths);
    }

    public static Length clamp(Length least, Length wanted, Length most) {
        return Length.function("clamp", least, wanted, most);
    }

    /** The part of the bottom edge that a phone keeps for itself. */
    public static Length safeAreaBottom() {
        return new Length("env(safe-area-inset-bottom)");
    }

    public static Value translate(Value x, Value y) {
        return function("translate", x, y);
    }

    public static Value translateX(Value x) {
        return function("translateX", x);
    }

    public static Value translateY(Value y) {
        return function("translateY", y);
    }

    public static Value rotate(Value angle) {
        return function("rotate", angle);
    }

    public static Value scale(double scale) {
        return function("scale", number(scale));
    }

    public static Value blur(Length radius) {
        return function("blur", radius);
    }

    public static Value saturate(double amount) {
        return function("saturate", number(amount));
    }

    public static Value contrast(double amount) {
        return function("contrast", number(amount));
    }

    public static Value brightness(double amount) {
        return function("brightness", number(amount));
    }

    /** A pace, as the two handles of a curve from 0, 0 to 1, 1. */
    public static Value bezier(double x1, double y1, double x2, double y2) {
        return function("cubic-bezier", number(x1), number(y1), number(x2), number(y2));
    }

    /** One property of a transition. */
    public static Value change(Property property, Value duration, Value easing) {
        return series(property, duration, easing);
    }

    public static Value shadow(Length x, Length y, Length blur, Value color) {
        return series(x, y, blur, color);
    }

    public static Value shadow(Length x, Length y, Length blur, Length spread, Value color) {
        return series(x, y, blur, spread, color);
    }

    /** A shape cut in from every side. */
    public static Value insetBy(Length edge) {
        return function("inset", edge);
    }

    public static Value repeat(int times, Value size) {
        return new Text("repeat(" + times + ", " + size + ")");
    }

    public static Value minmax(Length least, Length most) {
        return function("minmax", least, most);
    }

    public static Value url(String address) {
        return new Text("url('" + address + "')");
    }

    /** The kind of file a font is in. */
    public static Value format(String name) {
        return new Text("format('" + name + "')");
    }

    /** Characters from one code to another. */
    public static Value range(int from, int to) {
        return new Text("U+%X-%X".formatted(from, to));
    }

    public static Value character(int code) {
        return new Text("U+%X".formatted(code));
    }

    /** The name of a typeface or an animation. */
    public static Value named(String name) {
        return new Text(name);
    }

    /** Values that belong together, one after the other. */
    public static Value series(Value... values) {
        return new Text(Text.join(" ", values));
    }

    /** Values that each stand alone. */
    public static Value list(Value... values) {
        return new Text(Text.join(", ", values));
    }

    private static Value function(String name, Value... values) {
        return new Text(name + "(" + Text.join(", ", values) + ")");
    }
}
