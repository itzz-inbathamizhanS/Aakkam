package portfolio.web;

import org.teavm.jso.JSObject;
import org.teavm.jso.JSProperty;

/** One running animation of an element. */
public interface Motion extends JSObject {
    void cancel();

    void persist();

    @JSProperty("onfinish")
    void onFinish(Listener<JSObject> listener);
}
