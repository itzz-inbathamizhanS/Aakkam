package portfolio.glsl;

/** Many values of one kind, to be picked by number. */
public final class Row<T extends Value<T>> {
    private final T name;

    Row(T name) {
        this.name = name;
    }

    public T at(Int number) {
        return name.of(name.text + "[" + number.text + "]");
    }
}
