package portfolio.css;

import static portfolio.css.Values.list;
import static portfolio.css.Values.number;
import static portfolio.css.Values.series;

/** One method for each property that the site uses. */
public final class Properties {
    private Properties() {
    }

    public static Declaration alignContent(Value value) {
        return one("align-content", value);
    }

    public static Declaration alignItems(Value value) {
        return one("align-items", value);
    }

    public static Declaration alignSelf(Value value) {
        return one("align-self", value);
    }

    public static Declaration animation(Value... values) {
        return one("animation", series(values));
    }

    public static Declaration aspectRatio(int width, int height) {
        return new Declaration("aspect-ratio", width + " / " + height);
    }

    public static Declaration background(Value value) {
        return one("background", value);
    }

    public static Declaration background(Value color, Value position, Value size, Value repeat) {
        return new Declaration("background", color + " " + position + " / " + size + " " + repeat);
    }

    public static Declaration backgroundClip(Value value) {
        return one("background-clip", value);
    }

    public static Declaration backgroundColor(Value value) {
        return one("background-color", value);
    }

    public static Declaration backgroundImage(Value value) {
        return one("background-image", value);
    }

    public static Declaration backgroundPosition(Value value) {
        return one("background-position", value);
    }

    public static Declaration backgroundRepeat(Value value) {
        return one("background-repeat", value);
    }

    public static Declaration backgroundSize(Value... values) {
        return one("background-size", series(values));
    }

    public static Declaration border(Value... values) {
        return one("border", series(values));
    }

    public static Declaration borderBottom(Value... values) {
        return one("border-bottom", series(values));
    }

    public static Declaration borderRadius(Value... values) {
        return one("border-radius", series(values));
    }

    public static Declaration borderTop(Value... values) {
        return one("border-top", series(values));
    }

    public static Declaration bottom(Value value) {
        return one("bottom", value);
    }

    public static Declaration boxShadow(Value... values) {
        return one("box-shadow", list(values));
    }

    public static Declaration boxSizing(Value value) {
        return one("box-sizing", value);
    }

    public static Declaration clipPath(Value value) {
        return one("clip-path", value);
    }

    public static Declaration color(Value value) {
        return one("color", value);
    }

    public static Declaration containerType(Value value) {
        return one("container-type", value);
    }

    public static Declaration content(String text) {
        return new Declaration("content", "'" + text + "'");
    }

    public static Declaration cursor(Value value) {
        return one("cursor", value);
    }

    public static Declaration display(Value value) {
        return one("display", value);
    }

    public static Declaration filter(Value... values) {
        return one("filter", series(values));
    }

    public static Declaration flex(int grow) {
        return one("flex", number(grow));
    }

    public static Declaration flex(int grow, int shrink, Value basis) {
        return one("flex", series(number(grow), number(shrink), basis));
    }

    public static Declaration flexDirection(Value value) {
        return one("flex-direction", value);
    }

    public static Declaration flexWrap(Value value) {
        return one("flex-wrap", value);
    }

    public static Declaration font(Value... values) {
        return one("font", series(values));
    }

    public static Declaration font(int weight, Value size, Value... families) {
        return one("font", series(number(weight), size, list(families)));
    }

    public static Declaration fontDisplay(Value value) {
        return one("font-display", value);
    }

    public static Declaration fontFamily(Value... values) {
        return one("font-family", list(values));
    }

    public static Declaration fontSize(Value value) {
        return one("font-size", value);
    }

    public static Declaration fontStyle(Value value) {
        return one("font-style", value);
    }

    public static Declaration fontSynthesis(Value value) {
        return one("font-synthesis", value);
    }

    public static Declaration fontVariantNumeric(Value value) {
        return one("font-variant-numeric", value);
    }

    public static Declaration fontWeight(int value) {
        return one("font-weight", number(value));
    }

    public static Declaration gap(Value... values) {
        return one("gap", series(values));
    }

    public static Declaration gridColumn(int value) {
        return one("grid-column", number(value));
    }

    public static Declaration gridRow(int start, int end) {
        return new Declaration("grid-row", start + " / " + end);
    }

    public static Declaration gridTemplateColumns(Value... values) {
        return one("grid-template-columns", series(values));
    }

    public static Declaration height(Value value) {
        return one("height", value);
    }

    public static Declaration inset(Value value) {
        return one("inset", value);
    }

    public static Declaration isolation(Value value) {
        return one("isolation", value);
    }

    public static Declaration justifyContent(Value value) {
        return one("justify-content", value);
    }

    public static Declaration left(Value value) {
        return one("left", value);
    }

    public static Declaration letterSpacing(Value value) {
        return one("letter-spacing", value);
    }

    public static Declaration lineHeight(double value) {
        return one("line-height", number(value));
    }

    public static Declaration listStyle(Value value) {
        return one("list-style", value);
    }

    public static Declaration margin(Value... values) {
        return one("margin", series(values));
    }

    public static Declaration marginBottom(Value value) {
        return one("margin-bottom", value);
    }

    public static Declaration marginTop(Value value) {
        return one("margin-top", value);
    }

    public static Declaration maxHeight(Value value) {
        return one("max-height", value);
    }

    public static Declaration maxWidth(Value value) {
        return one("max-width", value);
    }

    public static Declaration minHeight(Value value) {
        return one("min-height", value);
    }

    public static Declaration objectFit(Value value) {
        return one("object-fit", value);
    }

    public static Declaration objectPosition(Value... values) {
        return one("object-position", series(values));
    }

    public static Declaration opacity(double value) {
        return one("opacity", number(value));
    }

    public static Declaration outline(Value... values) {
        return one("outline", series(values));
    }

    public static Declaration outlineOffset(Value value) {
        return one("outline-offset", value);
    }

    public static Declaration overflow(Value value) {
        return one("overflow", value);
    }

    public static Declaration overflowX(Value value) {
        return one("overflow-x", value);
    }

    public static Declaration overflowY(Value value) {
        return one("overflow-y", value);
    }

    public static Declaration overscrollBehavior(Value value) {
        return one("overscroll-behavior", value);
    }

    public static Declaration overscrollBehaviorX(Value value) {
        return one("overscroll-behavior-x", value);
    }

    public static Declaration padding(Value... values) {
        return one("padding", series(values));
    }

    public static Declaration paddingTop(Value value) {
        return one("padding-top", value);
    }

    public static Declaration placeItems(Value value) {
        return one("place-items", value);
    }

    public static Declaration pointerEvents(Value value) {
        return one("pointer-events", value);
    }

    public static Declaration position(Value value) {
        return one("position", value);
    }

    public static Declaration right(Value value) {
        return one("right", value);
    }

    public static Declaration scrollBehavior(Value value) {
        return one("scroll-behavior", value);
    }

    public static Declaration scrollMarginTop(Value value) {
        return one("scroll-margin-top", value);
    }

    public static Declaration scrollPaddingInline(Value value) {
        return one("scroll-padding-inline", value);
    }

    public static Declaration scrollSnapAlign(Value value) {
        return one("scroll-snap-align", value);
    }

    public static Declaration scrollSnapType(Value... values) {
        return one("scroll-snap-type", series(values));
    }

    public static Declaration scrollbarWidth(Value value) {
        return one("scrollbar-width", value);
    }

    public static Declaration src(Value... values) {
        return one("src", series(values));
    }

    public static Declaration textAlign(Value value) {
        return one("text-align", value);
    }

    public static Declaration textDecoration(Value value) {
        return one("text-decoration", value);
    }

    public static Declaration textDecorationThickness(Value value) {
        return one("text-decoration-thickness", value);
    }

    public static Declaration textUnderlineOffset(Value value) {
        return one("text-underline-offset", value);
    }

    public static Declaration textWrap(Value value) {
        return one("text-wrap", value);
    }

    public static Declaration top(Value value) {
        return one("top", value);
    }

    public static Declaration touchAction(Value value) {
        return one("touch-action", value);
    }

    public static Declaration transform(Value... values) {
        return one("transform", series(values));
    }

    public static Declaration transformOrigin(Value... values) {
        return one("transform-origin", series(values));
    }

    public static Declaration transition(Value... values) {
        return one("transition", list(values));
    }

    public static Declaration transitionDelay(Value value) {
        return one("transition-delay", value);
    }

    public static Declaration unicodeRange(Value... values) {
        return one("unicode-range", list(values));
    }

    public static Declaration userSelect(Value value) {
        return one("user-select", value);
    }

    public static Declaration visibility(Value value) {
        return one("visibility", value);
    }

    public static Declaration webkitBackdropFilter(Value value) {
        return one("-webkit-backdrop-filter", value);
    }

    public static Declaration webkitTapHighlightColor(Value value) {
        return one("-webkit-tap-highlight-color", value);
    }

    public static Declaration webkitUserSelect(Value value) {
        return one("-webkit-user-select", value);
    }

    public static Declaration whiteSpace(Value value) {
        return one("white-space", value);
    }

    public static Declaration width(Value value) {
        return one("width", value);
    }

    public static Declaration willChange(Value value) {
        return one("will-change", value);
    }

    public static Declaration zIndex(int value) {
        return one("z-index", number(value));
    }

    private static Declaration one(String name, Value value) {
        return new Declaration(name, value.toString());
    }
}
