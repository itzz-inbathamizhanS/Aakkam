package portfolio.web;

import org.teavm.jso.JSProperty;
import org.teavm.jso.dom.events.EventTarget;

/** The part of the page that is left on the screen after zooming in with two fingers. */
public interface VisualViewport extends EventTarget {
    @JSProperty("offsetLeft")
    double left();

    @JSProperty("offsetTop")
    double top();

    @JSProperty("width")
    double width();

    @JSProperty("height")
    double height();

    @JSProperty("scale")
    double scale();
}
