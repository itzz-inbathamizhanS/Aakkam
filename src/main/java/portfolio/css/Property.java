package portfolio.css;

import org.teavm.jso.dom.css.CSSStyleDeclaration;

/** The properties that are animated, or read back and cleared in the browser. */
public enum Property implements Value {
    BACKGROUND("background"),
    BACKGROUND_COLOR("background-color"),
    BOX_SHADOW("box-shadow"),
    COLOR("color"),
    FILTER("filter"),
    OPACITY("opacity"),
    OVERFLOW("overflow"),
    TRANSFORM("transform"),
    TRANSITION("transition"),
    WIDTH("width");

    private final String css;

    Property(String css) {
        this.css = css;
    }

    /** What an element is showing for it. */
    public Declaration of(CSSStyleDeclaration showing) {
        return new Declaration(css, showing.getPropertyValue(css));
    }

    @Override
    public String toString() {
        return css;
    }
}
