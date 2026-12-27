package portfolio.glsl;

/** A number, or a row of them that are all treated alike. */
public abstract class Numeric<T extends Numeric<T>> extends Value<T> {
    Numeric(String text) {
        super(text);
    }

    /** Always in brackets, so that sums are done in the order they are written in Java. */
    static String join(Value<?> left, String sign, Value<?> right) {
        return "(" + left.text + sign + right.text + ")";
    }

    public T plus(T other) {
        return of(join(this, " + ", other));
    }

    public T plus(double other) {
        return of(join(this, " + ", Functions.num(other)));
    }

    public T minus(T other) {
        return of(join(this, " - ", other));
    }

    public T minus(double other) {
        return of(join(this, " - ", Functions.num(other)));
    }

    public T times(T other) {
        return of(join(this, " * ", other));
    }

    public T times(double other) {
        return of(join(this, " * ", Functions.num(other)));
    }

    public T over(T other) {
        return of(join(this, " / ", other));
    }

    public T over(double other) {
        return of(join(this, " / ", Functions.num(other)));
    }

    public T negative() {
        return of("(-" + text + ")");
    }
}
