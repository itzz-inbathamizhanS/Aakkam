package portfolio.html;

import portfolio.css.Declaration;
import portfolio.css.Screen;

/** The attributes of the page's elements. Values are escaped when they are written. */
public final class Attributes {
    private Attributes() {
    }

    /** The class attribute, with the name it has in scripts, since "class" is a Java word. */
    public static Attribute className(String names) {
        return new Attribute("class", names);
    }

    public static Attribute style(Declaration... declarations) {
        StringBuilder value = new StringBuilder();
        for (Declaration declaration : declarations) {
            value.append(value.length() == 0 ? "" : "; ").append(declaration);
        }
        return new Attribute("style", value.toString());
    }

    public static Attribute data(String name, String value) {
        return new Attribute("data-" + name, value);
    }

    /** Calls a function of the script once it has arrived. */
    public static Attribute onLoad(String function) {
        return new Attribute("onload", function + "()");
    }

    public static Attribute id(String value) {
        return new Attribute("id", value);
    }

    public static Attribute lang(String value) {
        return new Attribute("lang", value);
    }

    public static Attribute type(String value) {
        return new Attribute("type", value);
    }

    public static Attribute href(String value) {
        return new Attribute("href", value);
    }

    public static Attribute target(String value) {
        return new Attribute("target", value);
    }

    public static Attribute rel(String value) {
        return new Attribute("rel", value);
    }

    public static Attribute as(String value) {
        return new Attribute("as", value);
    }

    public static Attribute media(Screen screen) {
        return new Attribute("media", screen.toString());
    }

    public static Attribute crossOrigin() {
        return new Attribute("crossorigin", "");
    }

    public static Attribute src(String value) {
        return new Attribute("src", value);
    }

    public static Attribute srcset(String value) {
        return new Attribute("srcset", value);
    }

    public static Attribute alt(String value) {
        return new Attribute("alt", value);
    }

    public static Attribute width(int value) {
        return new Attribute("width", String.valueOf(value));
    }

    public static Attribute height(int value) {
        return new Attribute("height", String.valueOf(value));
    }

    public static Attribute loading(String value) {
        return new Attribute("loading", value);
    }

    public static Attribute decoding(String value) {
        return new Attribute("decoding", value);
    }

    public static Attribute fetchPriority(String value) {
        return new Attribute("fetchpriority", value);
    }

    public static Attribute defer() {
        return new Attribute("defer", "");
    }

    public static Attribute autoplay() {
        return new Attribute("autoplay", "");
    }

    public static Attribute muted() {
        return new Attribute("muted", "");
    }

    public static Attribute loop() {
        return new Attribute("loop", "");
    }

    public static Attribute playsInline() {
        return new Attribute("playsinline", "");
    }

    public static Attribute tabIndex(int value) {
        return new Attribute("tabindex", String.valueOf(value));
    }

    public static Attribute ariaLabel(String value) {
        return new Attribute("aria-label", value);
    }

    public static Attribute ariaLabelledBy(String value) {
        return new Attribute("aria-labelledby", value);
    }

    public static Attribute ariaHidden(boolean value) {
        return new Attribute("aria-hidden", String.valueOf(value));
    }

    public static Attribute ariaPressed(boolean value) {
        return new Attribute("aria-pressed", String.valueOf(value));
    }

    public static Attribute ariaHasPopup(String value) {
        return new Attribute("aria-haspopup", value);
    }
}
