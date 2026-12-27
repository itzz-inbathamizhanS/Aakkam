package portfolio.page;

import org.teavm.jso.JSObject;
import org.teavm.jso.JSProperty;
import org.teavm.jso.core.JSArray;
import org.teavm.jso.core.JSArrayReader;
import org.teavm.jso.core.JSMapLike;
import org.teavm.jso.core.JSObjects;
import org.teavm.jso.core.JSString;
import org.teavm.jso.dom.css.CSSStyleDeclaration;
import portfolio.css.Declaration;
import portfolio.css.Property;
import portfolio.css.Value;
import portfolio.web.Browser;
import portfolio.web.El;
import portfolio.web.Motion;

/** Plays, holds and stops the animations of the lightbox. */
final class LightboxMotion {
    private LightboxMotion() {
    }

    /** One keyframe. */
    static JSObject frame(Declaration... styles) {
        JSMapLike<JSString> frame = JSObjects.create();
        for (Declaration style : styles) {
            frame.set(scriptName(style.name()), JSString.valueOf(style.value()));
        }
        return frame;
    }

    /** Animations take the names as scripts write them: a capital instead of a dash. */
    private static String scriptName(String name) {
        int dash = name.indexOf('-');
        return dash < 0 ? name
                : name.substring(0, dash) + (char) (name.charAt(dash + 1) - 'a' + 'A') + name.substring(dash + 2);
    }

    static Motion play(El element, JSObject from, JSObject to, Timing timing) {
        JSArray<JSObject> frames = new JSArray<>();
        frames.push(from, to);
        return element.animate(frames, timing.options());
    }

    static void stop(El element) {
        JSArrayReader<Motion> motions = element.getAnimations();
        for (int i = 0; i < motions.getLength(); i++) {
            motions.get(i).cancel();
        }
    }

    /**
     * Stops an element exactly where it is showing, until the next animation takes over. Every
     * property is read before anything stops, because stopping makes it jump back.
     */
    static Declaration[] freeze(El element, CSSStyleDeclaration showing, Property... properties) {
        Declaration[] held = new Declaration[properties.length];
        for (int i = 0; i < properties.length; i++) {
            held[i] = properties[i].of(showing);
        }
        stop(element);
        Browser.style(element, held);
        return held;
    }

    /** How long an animation takes, and which of its ends it holds on to: "backwards" or "forwards". */
    record Timing(int duration, int delay, Value easing, String fill, boolean added) {
        static Timing backwards(int duration, int delay, Value easing) {
            return new Timing(duration, delay, easing, "backwards", false);
        }

        static Timing forwards(int duration, Value easing) {
            return new Timing(duration, 0, easing, "forwards", false);
        }

        /** Plays on top of the element's other animations instead of replacing them. */
        Timing onTop() {
            return new Timing(duration, delay, easing, fill, true);
        }

        JSObject options() {
            Options options = JSObjects.create();
            options.duration(duration);
            options.delay(delay);
            options.easing(easing.toString());
            options.fill(fill);
            options.composite(added ? "add" : "replace");
            return options;
        }
    }

    /** The same, the way the browser takes it. */
    private interface Options extends JSObject {
        @JSProperty("duration")
        void duration(int milliseconds);

        @JSProperty("delay")
        void delay(int milliseconds);

        @JSProperty("easing")
        void easing(String easing);

        @JSProperty("fill")
        void fill(String fill);

        @JSProperty("composite")
        void composite(String composite);
    }
}
