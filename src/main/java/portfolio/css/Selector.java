package portfolio.css;

import java.util.Arrays;
import java.util.stream.Collectors;

/** Picks elements of the page, for a rule or to find them. */
public final class Selector {
    private final String text;

    private Selector(String text) {
        this.text = text;
    }

    /** Elements with a class. */
    public static Selector cls(String name) {
        return new Selector("." + name);
    }

    public static Selector tag(String name) {
        return new Selector(name);
    }

    public static Selector everything() {
        return new Selector("*");
    }

    public static Selector root() {
        return new Selector(":root");
    }

    /** Text that a visitor has selected. */
    public static Selector selection() {
        return new Selector("::selection");
    }

    /** What the rule around this one applies to. */
    public static Selector self() {
        return new Selector("&");
    }

    /** Whatever any of the selectors picks. */
    public static Selector any(Selector... selectors) {
        return new Selector(join(selectors));
    }

    /** The same as one step of a longer selector. */
    public static Selector either(Selector... selectors) {
        return new Selector(":is(" + join(selectors) + ")");
    }

    /** Elements inside these. */
    public Selector then(Selector inside) {
        return new Selector(text + " " + inside);
    }

    /** Elements that come straight after these. */
    public Selector next(Selector sibling) {
        return new Selector(text + " + " + sibling);
    }

    /** Only the ones that another selector picks too. */
    public Selector and(Selector other) {
        return new Selector(text + other);
    }

    public Selector with(String attribute) {
        return new Selector(text + "[" + attribute + "]");
    }

    public Selector hover() {
        return new Selector(text + ":hover");
    }

    /** While pressed. */
    public Selector active() {
        return new Selector(text + ":active");
    }

    public Selector focus() {
        return new Selector(text + ":focus");
    }

    /** While focused with the keyboard. */
    public Selector focusVisible() {
        return new Selector(text + ":focus-visible");
    }

    public Selector lastChild() {
        return new Selector(text + ":last-child");
    }

    public Selector before() {
        return new Selector(text + "::before");
    }

    public Selector after() {
        return new Selector(text + "::after");
    }

    public Selector backdrop() {
        return new Selector(text + "::backdrop");
    }

    public Selector scrollbar() {
        return new Selector(text + "::-webkit-scrollbar");
    }

    private static String join(Selector... selectors) {
        return Arrays.stream(selectors).map(Selector::toString).collect(Collectors.joining(", "));
    }

    @Override
    public String toString() {
        return text;
    }
}
