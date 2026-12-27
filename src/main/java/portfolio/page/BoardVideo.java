package portfolio.page;

import org.teavm.jso.JSObject;
import org.teavm.jso.JSProperty;
import org.teavm.jso.core.JSPromise;
import portfolio.web.El;

/** The parts of a video element that the board and the lightbox use. */
interface BoardVideo extends El {
    JSPromise<JSObject> play();

    void pause();

    @JSProperty("muted")
    void mute(boolean muted);

    @JSProperty("currentTime")
    double time();

    @JSProperty("currentTime")
    void seek(double time);

    @JSProperty("videoWidth")
    int naturalWidth();

    @JSProperty("videoHeight")
    int naturalHeight();
}
