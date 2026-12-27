package portfolio.web;

import org.teavm.jso.JSProperty;
import org.teavm.jso.dom.events.EventTarget;

public interface MediaQuery extends EventTarget {
    @JSProperty("matches")
    boolean matches();
}
