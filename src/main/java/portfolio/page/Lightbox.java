package portfolio.page;

import java.util.ArrayList;
import java.util.List;
import org.teavm.jso.browser.Performance;
import org.teavm.jso.browser.Window;
import org.teavm.jso.canvas.CanvasImageSource;
import org.teavm.jso.canvas.CanvasRenderingContext2D;
import org.teavm.jso.dom.events.Event;
import org.teavm.jso.dom.html.HTMLCanvasElement;
import portfolio.content.Exploration;
import portfolio.page.LightboxMotion.Timing;
import portfolio.web.Browser;
import portfolio.web.El;
import portfolio.web.Rect;

/**
 * Shows one card large. It has three beats. The pin comes out and the card lifts slightly off
 * the board. Then it is carried to the middle of the screen, straightening as it comes, while
 * the board blurs behind it. Closing reverses that, and the pin goes back in once the card has
 * landed on top of the pile. The pin rises in one unbroken move across the first two beats.
 */
final class Lightbox {
    static final String CSS = """
            .lightbox {
                position: fixed;
                inset: 0;
                max-width: none;
                max-height: none;
                width: 100%;
                height: 100%;
                margin: 0;
                padding: 0;
                border: 0;
                background: none;
                overflow: hidden;
                cursor: zoom-out;
                &[open] {
                    display: grid;
                    place-items: center;
                    align-content: center;
                    gap: 14px;
                }
                &::backdrop {
                    background: none;
                }
                /* Frosted rather than opaque, so the board stays as context. */
                .backdrop {
                    position: absolute;
                    inset: 0;
                    background: rgb(255 255 255 / .5);
                    -webkit-backdrop-filter: blur(12px);
                }
                /* Fits the screen whichever way round the work is. */
                .viewer {
                    position: relative;
                    width: min(88vw, calc(76vh * var(--ratio)), 1200px);
                    border-radius: 6px;
                    overflow: hidden;
                    background: #f1f0f3 center / cover no-repeat;
                    box-shadow: 0 40px 90px -30px rgb(0 0 0 / .35);
                }
                .viewer canvas, .viewer video {
                    display: block;
                    position: absolute;
                    inset: 0;
                    width: 100%;
                    height: 100%;
                    object-fit: cover;
                }
                .viewer video {
                    pointer-events: none;
                    opacity: 0;
                    transition: opacity 200ms ease;
                }
                .viewer video.ready {
                    opacity: 1;
                }
                .caption {
                    position: relative;
                    display: flex;
                    justify-content: space-between;
                    gap: 20px;
                    width: min(88vw, calc(76vh * var(--ratio)), 1200px);
                    padding: 10px 14px 12px;
                    border-radius: 6px;
                    background: rgb(255 255 255 / .92);
                    font-size: 16px;
                    line-height: 1.4;
                    letter-spacing: -.02em;
                    cursor: default;
                    b {
                        font-weight: 500;
                    }
                    a {
                        white-space: nowrap;
                        text-decoration: underline;
                        text-underline-offset: 3px;
                    }
                }
                .close {
                    position: fixed;
                    top: 20px;
                    right: 20px;
                    display: grid;
                    place-items: center;
                    width: 40px;
                    height: 40px;
                    padding: 0;
                    border: 0;
                    border-radius: 999px;
                    background: #080808;
                    color: #fff;
                    cursor: pointer;
                    transition: transform 160ms var(--ease-out);
                    &:active {
                        transform: scale(.94);
                    }
                }
                @media (max-width: 700px) {
                    .viewer {
                        border-radius: 4px;
                    }
                }
            }
            """;

    private static final String EASE_OUT = "cubic-bezier(.23,1,.32,1)";
    /** For things that have to read as being picked up and set down. */
    private static final String EASE_IN_OUT = "cubic-bezier(.77,0,.175,1)";
    /**
     * Moves from the first frame and slows evenly, so the pin never seems to stop partway.
     * The stronger ease-out spends itself too early.
     */
    private static final String EASE_OUT_SINE = "cubic-bezier(.39,.575,.565,1)";
    /** Opening: the pause while the pin comes out, then the flight. */
    private static final int OPEN_LIFT = 200;
    private static final int OPEN_FLIGHT = 520;
    private static final int CLOSE_FLIGHT = 460;
    // Opening, the pin rises by the drift on its own, enough to clear the viewer by take-off,
    // plus the carry on the viewer's curve, so that the two move as one.
    private static final double PIN_DRIFT = 50;
    private static final double PIN_CARRY = 18;
    /**
     * Opening, the needle comes out evenly across take-off. Its usual quick pull would add a
     * burst of speed of its own ahead of the viewer's.
     */
    private static final int OPEN_PULL = 460;
    /** How long to wait for the other cards before the open card's pin goes in regardless. */
    private static final double HOME_LIMIT = 500;
    private static final String SMALL_SHADOW = BoardStyle.shadow(0);
    private static final String LARGE_SHADOW = "0 40px 90px -30px rgb(0 0 0 / .35)";

    private final El dialog;
    private final PinboardCards cards;
    private final Runnable opening;
    private final El backdrop;
    private final El closeButton;
    private El viewer;
    private El caption;
    /** What the other cards were doing before they were pushed aside. */
    private List<Moved> moved = new ArrayList<>();

    Lightbox(El dialog, PinboardCards cards, Runnable opening) {
        this.dialog = dialog;
        this.cards = cards;
        this.opening = opening;
        backdrop = dialog.find(".backdrop");
        closeButton = dialog.find(".close");
        dialog.addEventListener("cancel", event -> {
            event.preventDefault();
            close();
        });
        dialog.addEventListener("click", event -> close());
    }

    static String html() {
        return """
                <dialog class="lightbox">
                <div class="backdrop"></div>
                <button type="button" class="close" aria-label="Close"><svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" aria-hidden="true"><path d="M6 6l12 12M18 6L6 18"/></svg></button>
                </dialog>
                """;
    }

    void open(int index) {
        if (cards.viewing != PinboardCards.NONE || cards.dragging != PinboardCards.NONE) {
            return;
        }
        opening.run();
        cards.raise(index);
        cards.viewing = index;
        dialog.setAttribute("aria-label", cards.all.get(index).item.title());
        if (cards.reducedMotion()) {
            show(index);
            return;
        }
        cards.all.get(index).pin.pullClear(OPEN_PULL);
        movePin(index, -PIN_DRIFT, OPEN_LIFT + OPEN_FLIGHT, EASE_OUT_SINE);
        pushOthers(index);
        Window.setTimeout(() -> {
            show(index);
            takeOff(index);
        }, OPEN_LIFT);
    }

    private void show(int index) {
        PinboardCard card = cards.all.get(index);
        cards.shown = true;
        Browser.show(card.element, "viewing", true);
        backdrop.insertHtml("afterend", content(card.item));
        viewer = dialog.find(".viewer");
        caption = dialog.find(".caption");
        // Following the link shouldn't close the lightbox behind it.
        caption.find("a").addEventListener("click", Event::stopPropagation);
        if (card.item.fullVideo() != null) {
            continueVideo(card.video());
        }
        dialog.showModal();
        for (El element : new El[] {backdrop, closeButton}) {
            LightboxMotion.stop(element);
            element.style().removeProperty("opacity");
            element.style().removeProperty("transform");
        }
    }

    /**
     * Starts on the exact frame the card is showing, then hands over to the large video once
     * it can play from the same moment.
     */
    private void continueVideo(BoardVideo source) {
        BoardVideo full = viewer.find("video").cast();
        full.mute(true);
        full.addEventListener("playing", event -> full.classes().add("ready"));
        if (source == null) {
            return;
        }
        HTMLCanvasElement still = viewer.find("canvas").cast();
        still.setWidth(source.naturalWidth());
        still.setHeight(source.naturalHeight());
        CanvasRenderingContext2D context = still.getContext("2d").cast();
        CanvasImageSource picture = source.cast();
        context.drawImage(picture, 0, 0);
        full.seek(source.time());
    }

    private void takeOff(int index) {
        LightboxMotion.play(viewer,
                LightboxMotion.frame("transform", cardTransform(index), "boxShadow", SMALL_SHADOW),
                LightboxMotion.frame("transform", "none", "boxShadow", LARGE_SHADOW),
                Timing.backwards(OPEN_FLIGHT, 0, EASE_IN_OUT));
        LightboxMotion.play(cards.all.get(index).pinElement,
                LightboxMotion.frame("transform", "translateY(0)"),
                LightboxMotion.frame("transform", "translateY(" + -PIN_CARRY + "px)"),
                Timing.forwards(OPEN_FLIGHT, EASE_IN_OUT).onTop());
        LightboxMotion.play(caption, LightboxMotion.frame("opacity", "0"), LightboxMotion.frame("opacity", "1"),
                Timing.backwards(200, 420, "linear"));
        // The backdrop holds off a beat so the board's own movement reads first.
        LightboxMotion.play(backdrop, LightboxMotion.frame("opacity", "0"), LightboxMotion.frame("opacity", "1"),
                Timing.backwards(440, 140, EASE_OUT));
        LightboxMotion.play(closeButton,
                LightboxMotion.frame("opacity", "0", "transform", "scale(.95)"),
                LightboxMotion.frame("opacity", "1", "transform", "none"),
                Timing.backwards(200, 420, EASE_OUT));
    }

    private void close() {
        if (cards.viewing == PinboardCards.NONE || cards.closing || !cards.shown) {
            return;
        }
        int index = cards.viewing;
        cards.closing = true;
        PinboardCard card = cards.all.get(index);
        BoardVideo source = card.video();
        if (source != null && card.item.fullVideo() != null) {
            BoardVideo full = viewer.find("video").cast();
            source.seek(full.time());
        }
        List<Integer> returning = returnOthers();
        if (cards.reducedMotion()) {
            finishClosing(index, returning);
        } else {
            flyBack(index, () -> {
                // The pin goes back to following its own frames.
                LightboxMotion.stop(card.pinElement);
                finishClosing(index, returning);
            });
        }
    }

    private void flyBack(int index, Runnable landed) {
        // Reverses from what is on screen, even if opening hasn't finished.
        String[] flight = LightboxMotion.freeze(viewer, Browser.computedStyle(viewer), "transform", "box-shadow");
        String[] frost = LightboxMotion.freeze(backdrop, Browser.computedStyle(backdrop), "opacity");
        String[] button = LightboxMotion.freeze(closeButton, Browser.computedStyle(closeButton),
                "opacity", "transform");
        String text = Browser.computedStyle(caption).getPropertyValue("opacity");
        fadeOut(closeButton, button[0], 120, "linear");
        fadeOut(caption, text, 120, "linear");
        fadeOut(backdrop, frost[0], 520, EASE_IN_OUT);
        // The pin comes back down with the card, ready to go in as it lands.
        movePin(index, -BoardStyle.PIN_CLEARANCE, CLOSE_FLIGHT, EASE_IN_OUT);
        LightboxMotion.play(viewer,
                LightboxMotion.frame("transform", flight[0], "boxShadow", flight[1]),
                LightboxMotion.frame("transform", cardTransform(index), "boxShadow", SMALL_SHADOW),
                Timing.forwards(CLOSE_FLIGHT, EASE_IN_OUT)).onFinish(event -> landed.run());
    }

    private static void fadeOut(El element, String from, int duration, String easing) {
        LightboxMotion.play(element, LightboxMotion.frame("opacity", from), LightboxMotion.frame("opacity", "0"),
                Timing.forwards(duration, easing));
    }

    private void finishClosing(int index, List<Integer> returning) {
        dialog.close();
        dialog.removeAttribute("aria-label");
        viewer.remove();
        caption.remove();
        Browser.show(cards.all.get(index).element, "viewing", false);
        cards.shown = false;
        cards.viewing = PinboardCards.NONE;
        cards.closing = false;
        cards.wake();
        // Whatever landed while the card was open is still unpinned.
        for (int i = 0; i < cards.all.size(); i++) {
            BoardBody body = cards.body(i);
            if (i != index && !body.carried && cards.dragging != i && !body.keepUp) {
                cards.pushPin(i, 0);
            }
        }
        // The open card's own pin goes in last.
        double limit = Performance.now() + HOME_LIMIT;
        Window.requestAnimationFrame(now -> pinWhenHome(now, limit, index, returning));
    }

    private void pinWhenHome(double now, double limit, int index, List<Integer> returning) {
        if (now > limit || returning.stream().allMatch(i -> cards.body(i).pinned)) {
            cards.pushPin(index, 60);
        } else {
            Window.requestAnimationFrame(later -> pinWhenHome(later, limit, index, returning));
        }
    }

    /** The nearer a card is, the further it gets pushed, like a ripple from the one picked up. */
    private void pushOthers(int index) {
        if (cards.phone()) {
            return;
        }
        BoardGroups groups = cards.measure();
        Rect board = cards.board.rect();
        // Where the cards show now, moved by a category or by hand, rather than where they rest.
        int count = cards.all.size();
        double[] x = new double[count];
        double[] y = new double[count];
        for (int i = 0; i < count; i++) {
            Rect rect = cards.all.get(i).element.rect();
            x[i] = rect.left() - board.left() + rect.width() / 2;
            y[i] = rect.top() - board.top() + rect.height() / 2;
        }
        moved = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            if (i != index) {
                BoardBody.Plan plan = cards.body(i).plan();
                moved.add(new Moved(i, plan));
                BoardPose target = groups.shove(i, plan.target(), x[index], y[index], .7);
                double delay = Math.round(Math.hypot(x[i] - x[index], y[i] - y[index]) / 12);
                cards.carry(i, BoardBody.Plan.to(target), delay);
            }
        }
    }

    private List<Integer> returnOthers() {
        List<Integer> returning = moved.stream().map(Moved::index).toList();
        for (Moved each : moved) {
            cards.carry(each.index(), each.plan(), 0);
        }
        moved = new ArrayList<>();
        return returning;
    }

    /** Moves a pin from wherever it is showing, and holds it there. */
    private void movePin(int index, double y, int duration, String easing) {
        El pin = cards.all.get(index).pinElement;
        String from = Browser.computedStyle(pin).getPropertyValue("transform");
        LightboxMotion.stop(pin);
        // Browsers drop a finished animation once a later one covers the same property, even
        // when that one adds to it, as the carry does.
        LightboxMotion.play(pin, LightboxMotion.frame("transform", from),
                LightboxMotion.frame("transform", "translateY(" + y + "px)"),
                Timing.forwards(duration, easing)).persist();
    }

    /** The transform that puts the viewer exactly over its card. */
    private String cardTransform(int index) {
        PinboardCard card = cards.all.get(index);
        Rect from = card.media.rect();
        Rect to = viewer.rect();
        boolean flat = cards.phone();
        double lifted = flat ? 1 : card.body.scale * BoardStyle.lift(card.pin.frame());
        return BoardStyle.transform(
                from.left() + from.width() / 2 - (to.left() + to.width() / 2),
                from.top() + from.height() / 2 - (to.top() + to.height() / 2),
                flat ? 0 : card.body.angle,
                card.media.offsetWidth() * lifted / to.width());
    }

    private static String content(Exploration item) {
        String ratio = "--ratio: " + (double) item.width() / item.height();
        String video = item.fullVideo() == null ? "" : """
                <canvas aria-hidden="true"></canvas>
                <video src="%s" autoplay muted loop playsinline></video>""".replace("%s", item.fullVideo());
        // The poster shows through if the card's video hadn't started when it was opened.
        return "<div class=\"viewer\" style=\"aspect-ratio: " + item.width() + " / " + item.height() + "; " + ratio
                + "; background-image: url(" + item.poster() + ")\">" + video + "</div>"
                + "<p class=\"caption\" style=\"" + ratio + "\"><span><b>" + Page.text(item.title())
                + "</b><br>" + Page.text(item.note()) + "</span> <a href=\"" + item.link()
                + "\" target=\"_blank\" rel=\"noopener\">Open on GitHub</a></p>";
    }

    private record Moved(int index, BoardBody.Plan plan) {
    }
}
