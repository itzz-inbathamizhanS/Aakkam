package portfolio.page;

import static portfolio.css.Keyword.*;
import static portfolio.css.Length.ZERO;
import static portfolio.css.PageKeyword.*;
import static portfolio.css.Properties.*;
import static portfolio.css.Property.*;
import static portfolio.css.Rule.*;
import static portfolio.css.Screen.*;
import static portfolio.css.Selector.*;
import static portfolio.css.Values.*;
import static portfolio.html.Attributes.*;
import static portfolio.html.Html.*;
import static portfolio.page.Theme.*;

import java.util.ArrayList;
import java.util.List;
import org.teavm.jso.browser.Performance;
import org.teavm.jso.browser.Window;
import org.teavm.jso.canvas.CanvasImageSource;
import org.teavm.jso.canvas.CanvasRenderingContext2D;
import org.teavm.jso.dom.events.Event;
import org.teavm.jso.dom.html.HTMLCanvasElement;
import portfolio.content.Exploration;
import portfolio.css.Declaration;
import portfolio.css.Rule;
import portfolio.css.Value;
import portfolio.css.Variable;
import portfolio.html.Node;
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
    /** The width of the work divided by its height. */
    private static final Variable RATIO = new Variable("ratio");
    /** The same curve as Theme.EASE_OUT, for the animations that are run from here. */
    private static final Value FAST_OUT = bezier(.23, 1, .32, 1);
    /** For things that have to read as being picked up and set down. */
    private static final Value FAST_IN_OUT = bezier(.77, 0, .175, 1);
    /**
     * Moves from the first frame and slows evenly, so the pin never seems to stop partway.
     * The stronger ease-out spends itself too early.
     */
    private static final Value EASE_OUT_SINE = bezier(.39, .575, .565, 1);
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
    private static final Declaration SMALL_SHADOW = boxShadow(BoardStyle.shadow(0));
    private static final Declaration LARGE_SHADOW =
            boxShadow(shadow(ZERO, px(40), px(90), px(-30), rgb(0, 0, 0, .35)));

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
        backdrop = dialog.find(cls("backdrop"));
        closeButton = dialog.find(cls("close"));
        dialog.addEventListener("cancel", event -> {
            event.preventDefault();
            close();
        });
        dialog.addEventListener("click", event -> close());
    }

    static List<Rule> styles() {
        return List.of(
                rule(cls("lightbox"),
                        position(FIXED),
                        inset(ZERO),
                        maxWidth(NONE),
                        maxHeight(NONE),
                        width(percent(100)),
                        height(percent(100)),
                        margin(ZERO),
                        padding(ZERO),
                        border(ZERO),
                        background(NONE),
                        overflow(HIDDEN),
                        cursor(ZOOM_OUT),
                        rule(self().with("open"),
                                display(GRID),
                                placeItems(CENTER),
                                alignContent(CENTER),
                                gap(px(14))),
                        rule(self().backdrop(), background(NONE)),
                        // Frosted rather than opaque, so the board stays as context.
                        rule(cls("backdrop"),
                                position(ABSOLUTE),
                                inset(ZERO),
                                background(rgb(255, 255, 255, .5)),
                                webkitBackdropFilter(blur(px(12)))),
                        // Fits the screen whichever way round the work is.
                        rule(cls("viewer"),
                                position(RELATIVE),
                                width(min(vw(88), vh(76).times(RATIO), px(1200))),
                                borderRadius(px(6)),
                                overflow(HIDDEN),
                                background(hex(0xf1f0f3), CENTER, COVER, NO_REPEAT),
                                boxShadow(shadow(ZERO, px(40), px(90), px(-30), rgb(0, 0, 0, .35)))),
                        rule(any(cls("viewer").then(tag("canvas")), cls("viewer").then(tag("video"))),
                                display(BLOCK),
                                position(ABSOLUTE),
                                inset(ZERO),
                                width(percent(100)),
                                height(percent(100)),
                                objectFit(COVER)),
                        rule(cls("viewer").then(tag("video")),
                                pointerEvents(NONE),
                                opacity(0),
                                transition(change(OPACITY, ms(200), EASE))),
                        rule(cls("viewer").then(tag("video").and(cls("ready"))), opacity(1)),
                        rule(cls("caption"),
                                position(RELATIVE),
                                display(FLEX),
                                justifyContent(SPACE_BETWEEN),
                                gap(px(20)),
                                width(min(vw(88), vh(76).times(RATIO), px(1200))),
                                padding(px(10), px(14), px(12)),
                                borderRadius(px(6)),
                                background(rgb(255, 255, 255, .92)),
                                fontSize(px(16)),
                                lineHeight(1.4),
                                letterSpacing(em(-.02)),
                                cursor(DEFAULT),
                                rule(tag("b"), fontWeight(500)),
                                rule(tag("a"),
                                        whiteSpace(NOWRAP),
                                        textDecoration(UNDERLINE),
                                        textUnderlineOffset(px(3)))),
                        rule(cls("close"),
                                position(FIXED),
                                top(px(20)),
                                right(px(20)),
                                display(GRID),
                                placeItems(CENTER),
                                width(px(40)),
                                height(px(40)),
                                padding(ZERO),
                                border(ZERO),
                                borderRadius(px(999)),
                                background(hex(0x080808)),
                                color(hex(0xffffff)),
                                cursor(POINTER),
                                transition(change(TRANSFORM, ms(160), EASE_OUT)),
                                rule(self().active(), transform(scale(.94)))),
                        media(phone(),
                                rule(cls("viewer"), borderRadius(px(4))))));
    }

    static Node html() {
        return dialog(className("lightbox"),
                div(className("backdrop")),
                button(type("button"), className("close"), ariaLabel("Close"), Icon.cross(20, 1.8)));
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
        backdrop.addAfter(content(card.item));
        viewer = dialog.find(cls("viewer"));
        caption = dialog.find(cls("caption"));
        // Following the link shouldn't close the lightbox behind it.
        caption.find(tag("a")).addEventListener("click", Event::stopPropagation);
        if (card.item.fullVideo() != null) {
            continueVideo(card.video());
        }
        dialog.showModal();
        for (El element : new El[] {backdrop, closeButton}) {
            LightboxMotion.stop(element);
            Browser.clear(element, OPACITY, TRANSFORM);
        }
    }

    /**
     * Starts on the exact frame the card is showing, then hands over to the large video once
     * it can play from the same moment.
     */
    private void continueVideo(BoardVideo source) {
        BoardVideo full = viewer.find(tag("video")).cast();
        full.mute(true);
        full.addEventListener("playing", event -> full.classes().add("ready"));
        if (source == null) {
            return;
        }
        HTMLCanvasElement still = viewer.find(tag("canvas")).cast();
        still.setWidth(source.naturalWidth());
        still.setHeight(source.naturalHeight());
        CanvasRenderingContext2D context = still.getContext("2d").cast();
        CanvasImageSource picture = source.cast();
        context.drawImage(picture, 0, 0);
        full.seek(source.time());
    }

    private void takeOff(int index) {
        LightboxMotion.play(viewer,
                LightboxMotion.frame(transform(cardTransform(index)), SMALL_SHADOW),
                LightboxMotion.frame(transform(NONE), LARGE_SHADOW),
                Timing.backwards(OPEN_FLIGHT, 0, FAST_IN_OUT));
        LightboxMotion.play(cards.all.get(index).pinElement,
                LightboxMotion.frame(transform(translateY(ZERO))),
                LightboxMotion.frame(transform(translateY(px(-PIN_CARRY)))),
                Timing.forwards(OPEN_FLIGHT, FAST_IN_OUT).onTop());
        LightboxMotion.play(caption, LightboxMotion.frame(opacity(0)), LightboxMotion.frame(opacity(1)),
                Timing.backwards(200, 420, LINEAR));
        // The backdrop holds off a beat so the board's own movement reads first.
        LightboxMotion.play(backdrop, LightboxMotion.frame(opacity(0)), LightboxMotion.frame(opacity(1)),
                Timing.backwards(440, 140, FAST_OUT));
        LightboxMotion.play(closeButton,
                LightboxMotion.frame(opacity(0), transform(scale(.95))),
                LightboxMotion.frame(opacity(1), transform(NONE)),
                Timing.backwards(200, 420, FAST_OUT));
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
            BoardVideo full = viewer.find(tag("video")).cast();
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
        Declaration[] flight = LightboxMotion.freeze(viewer, Browser.computedStyle(viewer), TRANSFORM, BOX_SHADOW);
        Declaration[] frost = LightboxMotion.freeze(backdrop, Browser.computedStyle(backdrop), OPACITY);
        Declaration[] button = LightboxMotion.freeze(closeButton, Browser.computedStyle(closeButton),
                OPACITY, TRANSFORM);
        Declaration text = OPACITY.of(Browser.computedStyle(caption));
        fadeOut(closeButton, button[0], 120, LINEAR);
        fadeOut(caption, text, 120, LINEAR);
        fadeOut(backdrop, frost[0], 520, FAST_IN_OUT);
        // The pin comes back down with the card, ready to go in as it lands.
        movePin(index, -BoardStyle.PIN_CLEARANCE, CLOSE_FLIGHT, FAST_IN_OUT);
        LightboxMotion.play(viewer,
                LightboxMotion.frame(flight),
                LightboxMotion.frame(transform(cardTransform(index)), SMALL_SHADOW),
                Timing.forwards(CLOSE_FLIGHT, FAST_IN_OUT)).onFinish(event -> landed.run());
    }

    private static void fadeOut(El element, Declaration from, int duration, Value easing) {
        LightboxMotion.play(element, LightboxMotion.frame(from), LightboxMotion.frame(opacity(0)),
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
    private void movePin(int index, double y, int duration, Value easing) {
        El pin = cards.all.get(index).pinElement;
        Declaration from = TRANSFORM.of(Browser.computedStyle(pin));
        LightboxMotion.stop(pin);
        // Browsers drop a finished animation once a later one covers the same property, even
        // when that one adds to it, as the carry does.
        LightboxMotion.play(pin, LightboxMotion.frame(from),
                LightboxMotion.frame(transform(translateY(px(y)))),
                Timing.forwards(duration, easing)).persist();
    }

    /** The transform that puts the viewer exactly over its card. */
    private Value cardTransform(int index) {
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

    private static Node content(Exploration item) {
        Declaration ratio = RATIO.is(number((double) item.width() / item.height()));
        // The poster shows through if the card's video hadn't started when it was opened.
        return group(
                div(className("viewer"),
                        style(aspectRatio(item.width(), item.height()), ratio,
                                backgroundImage(url(item.poster()))),
                        item.fullVideo() == null ? none() : group(
                                canvas(ariaHidden(true)),
                                video(src(item.fullVideo()), autoplay(), muted(), loop(), playsInline()))),
                p(className("caption"), style(ratio),
                        span(b(text(item.title())), br(), text(item.note())),
                        a(href(item.link()), target("_blank"), rel("noopener"), text("Open on GitHub"))));
    }

    private record Moved(int index, BoardBody.Plan plan) {
    }
}
