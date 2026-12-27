package portfolio.web;

import org.teavm.jso.JSProperty;
import org.teavm.jso.dom.events.Event;

/** A mouse, pen or finger event. */
public interface Pointer extends Event {
    @JSProperty("clientX")
    double x();

    @JSProperty("clientY")
    double y();

    @JSProperty("pointerId")
    int id();

    @JSProperty("pointerType")
    String type();

    @JSProperty("button")
    int button();

    @JSProperty("timeStamp")
    double time();
}
