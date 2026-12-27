package portfolio.web;

import static portfolio.css.Values.px;
import static portfolio.css.Values.series;

import org.teavm.jso.JSClass;
import org.teavm.jso.JSObject;
import org.teavm.jso.JSProperty;
import org.teavm.jso.JSTopLevel;
import org.teavm.jso.browser.Window;
import org.teavm.jso.core.JSArrayReader;
import org.teavm.jso.core.JSObjects;
import org.teavm.jso.dom.css.CSSStyleDeclaration;
import portfolio.css.Declaration;
import portfolio.css.Property;
import portfolio.css.Screen;
import portfolio.css.Selector;

/** Shortcuts to the browser. */
public final class Browser {
    private Browser() {
    }

    public static El find(Selector selector) {
        return Window.current().getDocument().querySelector(selector.toString()).cast();
    }

    public static MediaQuery media(Screen screen) {
        return Globals.matchMedia(screen.toString());
    }

    public static boolean matches(Screen screen) {
        return media(screen).matches();
    }

    public static boolean phone() {
        return matches(Screen.phone());
    }

    public static boolean reducedMotion() {
        return matches(Screen.calm());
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

    public static void style(El element, Declaration... styles) {
        for (Declaration style : styles) {
            element.style().setProperty(style.name(), style.value());
        }
    }

    /** Takes styles off again that style() has put on. */
    public static void clear(El element, Property... properties) {
        for (Property property : properties) {
            element.style().removeProperty(property.toString());
        }
    }

    public static void show(El element, String className, boolean on) {
        if (on) {
            element.classes().add(className);
        } else {
            element.classes().remove(className);
        }
    }

    /** Runs the callback whenever the element comes within so many pixels of the screen, or leaves it. */
    public static void watchVisibility(El element, int distance, VisibilityListener listener) {
        WatchOptions options = JSObjects.create();
        options.rootMargin(series(px(distance), px(0)).toString());
        new IntersectionObserver(entries ->
                listener.changed(entries.get(entries.getLength() - 1).isIntersecting()), options).observe(element);
    }

    public static void watchSize(El element, Runnable listener) {
        new ResizeObserver(entries -> listener.run()).observe(element);
    }

    /** What the visitor sees after zooming in with two fingers, or null in a browser that can't tell. */
    public static VisualViewport visualViewport() {
        return Window.current().<Zoomable>cast().visualViewport();
    }

    public interface VisibilityListener {
        void changed(boolean visible);
    }

    private interface Zoomable extends JSObject {
        @JSProperty("visualViewport")
        VisualViewport visualViewport();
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
        IntersectionObserver(Listener<JSArrayReader<Entry>> listener, WatchOptions options) {
        }

        native void observe(El element);
    }

    @JSClass
    private static final class ResizeObserver implements JSObject {
        ResizeObserver(Listener<JSObject> listener) {
        }

        native void observe(El element);
    }

    private interface WatchOptions extends JSObject {
        @JSProperty("rootMargin")
        void rootMargin(String margin);
    }

    private interface Entry extends JSObject {
        @JSProperty("isIntersecting")
        boolean isIntersecting();
    }
}
