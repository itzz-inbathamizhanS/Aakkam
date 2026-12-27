package portfolio.glsl;

/** Two to four numbers. A single number can be added to, or multiplied with, all of them. */
public abstract class Vector<T extends Vector<T>> extends Numeric<T> {
    Vector(String text) {
        super(text);
    }

    public T plus(Num other) {
        return of(join(this, " + ", other));
    }

    public T times(Num other) {
        return of(join(this, " * ", other));
    }

    public T over(Num other) {
        return of(join(this, " / ", other));
    }

    public Num x() {
        return new Num(text + ".x");
    }

    public Num y() {
        return new Num(text + ".y");
    }
}
