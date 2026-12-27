package portfolio.web;

import org.teavm.jso.JSClass;
import org.teavm.jso.JSObject;
import org.teavm.jso.JSProperty;
import org.teavm.jso.JSTopLevel;
import org.teavm.jso.browser.Window;
import org.teavm.jso.core.JSArrayReader;
import org.teavm.jso.dom.css.CSSStyleDeclaration;
import org.teavm.jso.json.JSON;

/** Shortcuts to the browser. */
public final class Browser {
    private Browser() {
    }

    public static El find(String selector) {
        return Window.current().getDocument().querySelector(selector).cast();
    }

    public static MediaQuery media(String query) {
        return Globals.matchMedia(query);
    }

    public static boolean matches(String query) {
        return media(query).matches();
    }

    public static boolean phone() {
        return matches("(max-width: 700px)");
    }

    public static boolean reducedMotion() {
        return matches("(prefers-reduced-motion: reduce)");
    }

    /** Whether the page is in a background tab. */
    public static boolean pageHidden() {
        return Window.current().getDocument().<Page>cast().hidden();
    }

    /** Whether the page and all its pictures have arrived. */
    public static boolean pageLoaded() {
        return Window.current().getDocument().<Page>cast().readyState().equals("complete");
    }

    public static CSSStyleDeclaration computedStyle(El element) {
        return Globals.getComputedStyle(element);
    }

    /** Turns a list of name, value pairs into a plain object. */
    public static JSObject object(String json) {
        return JSON.parse(json);
    }

    public static void show(El element, String className, boolean on) {
        if (on) {
            element.classes().add(className);
        } else {
            element.classes().remove(className);
        }
    }

    /** Runs the callback whenever the element enters or leaves the screen. */
    public static void watchVisibility(El element, String margin, VisibilityListener listener) {
        JSObject options = object("{\"rootMargin\":\"" + margin + "\"}");
        new IntersectionObserver(entries ->
                listener.changed(entries.get(entries.getLength() - 1).isIntersecting()), options).observe(element);
    }

    public static void watchSize(El element, Runnable listener) {
        new ResizeObserver(entries -> listener.run()).observe(element);
    }

    public interface VisibilityListener {
        void changed(boolean visible);
    }

    private interface Page extends JSObject {
        @JSProperty("hidden")
        boolean hidden();

        @JSProperty("readyState")
        String readyState();
    }

    @JSClass
    private static final class Globals implements JSObject {
        @JSTopLevel
        static native MediaQuery matchMedia(String query);

        @JSTopLevel
        static native CSSStyleDeclaration getComputedStyle(El element);
    }

    @JSClass
    private static final class IntersectionObserver implements JSObject {
        IntersectionObserver(Listener<JSArrayReader<Entry>> listener, JSObject options) {
        }

        native void observe(El element);
    }

    @JSClass
    private static final class ResizeObserver implements JSObject {
        ResizeObserver(Listener<JSObject> listener) {
        }

        native void observe(El element);
    }

    private interface Entry extends JSObject {
        @JSProperty("isIntersecting")
        boolean isIntersecting();
    }
}
