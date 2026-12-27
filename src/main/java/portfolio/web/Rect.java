package portfolio.web;

import org.teavm.jso.JSObject;
import org.teavm.jso.JSProperty;

/** Where an element is on the screen. */
public interface Rect extends JSObject {
    @JSProperty("left")
    double left();

    @JSProperty("top")
    double top();

    @JSProperty("width")
    double width();

    @JSProperty("height")
    double height();
}
