package portfolio.web;

import org.teavm.jso.JSFunctor;
import org.teavm.jso.JSObject;

@JSFunctor
public interface Listener<T extends JSObject> extends JSObject {
    void handle(T event);
}
