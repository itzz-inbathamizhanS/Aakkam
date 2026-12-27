package portfolio.css;

/** A length or a plain number that can be calculated with. The browser does the sum. */
public class Length implements Value {
    public static final Length ZERO = new Length("0");

    private final String text;
    private final boolean calculated;
    private final boolean sum;

    Length(String text) {
        this(text, false, false);
    }

    private Length(String text, boolean calculated, boolean sum) {
        this.text = text;
        this.calculated = calculated;
        this.sum = sum;
    }

    public Length plus(Length other) {
        return new Length(text + " + " + other.text, true, true);
    }

    public Length minus(Length other) {
        return new Length(text + " - " + other.factor(), true, true);
    }

    public Length times(Length factor) {
        return new Length(factor() + " * " + factor.factor(), true, false);
    }

    public Length times(double factor) {
        return new Length(Text.of(factor) + " * " + factor(), true, false);
    }

    public Length over(double divisor) {
        return new Length(factor() + " / " + Text.of(divisor), true, false);
    }

    private String factor() {
        return sum ? "(" + text + ")" : text;
    }

    /** A function such as min(), which calculates without asking for calc(). */
    static Length function(String name, Length... lengths) {
        StringBuilder all = new StringBuilder();
        for (Length length : lengths) {
            all.append(all.length() == 0 ? "" : ", ").append(length.text);
        }
        return new Length(name + "(" + all + ")");
    }

    @Override
    public String toString() {
        return calculated ? "calc(" + text + ")" : text;
    }
}
