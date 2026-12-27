package portfolio.page;

import org.teavm.jso.JSObject;
import org.teavm.jso.core.JSArrayReader;
import org.teavm.jso.dom.css.CSSStyleDeclaration;
import portfolio.web.Browser;
import portfolio.web.El;
import portfolio.web.Motion;

/** Plays, holds and stops the animations of the lightbox. */
final class LightboxMotion {
    private LightboxMotion() {
    }

    /** One keyframe, from pairs of a property name and its value. */
    static String frame(String... pairs) {
        StringBuilder json = new StringBuilder("{");
        for (int i = 0; i < pairs.length; i += 2) {
            json.append(i == 0 ? "" : ",").append('"').append(pairs[i]).append("\":\"")
                    .append(pairs[i + 1]).append('"');
        }
        return json.append('}').toString();
    }

    static Motion play(El element, String from, String to, Timing timing) {
        JSObject frames = Browser.object("[" + from + "," + to + "]");
        return element.animate(frames, Browser.object(timing.json()));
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
    static String[] freeze(El element, CSSStyleDeclaration showing, String... properties) {
        String[] values = new String[properties.length];
        for (int i = 0; i < properties.length; i++) {
            values[i] = showing.getPropertyValue(properties[i]);
        }
        stop(element);
        for (int i = 0; i < properties.length; i++) {
            element.style().setProperty(properties[i], values[i]);
        }
        return values;
    }

    /** How long an animation takes, and which of its ends it holds on to: "backwards" or "forwards". */
    record Timing(int duration, int delay, String easing, String fill, boolean added) {
        static Timing backwards(int duration, int delay, String easing) {
            return new Timing(duration, delay, easing, "backwards", false);
        }

        static Timing forwards(int duration, String easing) {
            return new Timing(duration, 0, easing, "forwards", false);
        }

        /** Plays on top of the element's other animations instead of replacing them. */
        Timing onTop() {
            return new Timing(duration, delay, easing, fill, true);
        }

        String json() {
            return "{\"duration\":" + duration + ",\"delay\":" + delay + ",\"easing\":\"" + easing
                    + "\",\"fill\":\"" + fill + "\",\"composite\":\"" + (added ? "add" : "replace") + "\"}";
        }
    }
}
