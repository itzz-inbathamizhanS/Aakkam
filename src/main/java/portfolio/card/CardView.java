package portfolio.card;

import static portfolio.css.Selector.cls;
import static portfolio.css.Selector.tag;

import org.teavm.jso.browser.Window;
import org.teavm.jso.dom.events.EventTarget;
import org.teavm.jso.dom.html.HTMLImageElement;
import portfolio.css.Screen;
import portfolio.web.Browser;
import portfolio.web.El;
import portfolio.web.MediaQuery;

/** Swaps the still picture of the card for the 3D one, once the page has settled. */
public final class CardView {
    private final El canvas = Browser.find(cls("badge").then(tag("canvas")));
    private final El still = Browser.find(cls("still"));
    private CardScene scene;
    private boolean started;

    private CardView() {
    }

    public static void start() {
        CardView view = new CardView();
        // Phones have a card of their own, so nothing is loaded for this one there.
        MediaQuery large = Browser.media(Screen.atLeast(701));
        large.addEventListener("change", event -> view.startIf(large));
        if (Browser.pageLoaded()) {
            view.startIf(large);
        } else {
            Window.current().addEventListener("load", event -> view.startIf(large));
        }
    }

    private void startIf(MediaQuery large) {
        if (!large.matches() || started || !Browser.pageLoaded()) {
            return;
        }
        started = true;
        HTMLImageElement artwork = Window.current().getDocument().createElement("img").cast();
        EventTarget events = artwork;
        events.addEventListener("load", event -> Window.setTimeout(() -> build(artwork), 1));
        events.addEventListener("error", event -> fail("The print on the card could not be loaded"));
        artwork.setSrc("assets/badge-artwork.png");
    }

    private void build(HTMLImageElement artwork) {
        try {
            scene = new CardScene(canvas, artwork);
        } catch (RuntimeException error) {
            fail(error.getMessage());
            return;
        }
        canvas.addEventListener("webglcontextlost", event -> {
            event.preventDefault();
            scene.lose();
            show(false);
        });
        canvas.addEventListener("webglcontextrestored", event -> {
            scene.build();
            show(true);
        });
        canvas.setAttribute("data-state", "live");
        // Two frames later, the first one is on the screen.
        Window.requestAnimationFrame(a -> Window.requestAnimationFrame(b -> show(true)));
    }

    private void show(boolean ready) {
        Browser.show(canvas, "hidden", !ready);
        Browser.show(still, "hidden", ready);
        // Whichever is showing describes the card to screen readers.
        still.setAttribute("alt", ready ? "" : "Inbathamizhan S, ID badge");
    }

    /** The still picture simply stays. */
    private void fail(String reason) {
        canvas.setAttribute("data-state", "error");
        System.err.println("The 3D card could not start: " + reason);
    }
}
