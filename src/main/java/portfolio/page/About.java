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

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import org.teavm.jso.browser.Window;
import org.teavm.jso.core.JSArrayReader;
import org.teavm.jso.dom.events.EventListener;
import portfolio.content.Profile.Job;
import portfolio.content.Profile;
import portfolio.css.Rule;
import portfolio.html.Node;
import portfolio.web.Browser;
import portfolio.web.El;
import portfolio.web.Pointer;

/**
 * The About panel. It slides in from the left, or on phones up from the bottom,
 * where its header can also be dragged down to close it.
 */
public final class About {
    private static final int NO_POINTER = -1;

    private final El dialog = Browser.find(cls("about"));
    private final El panel = dialog.find(cls("panel"));
    private boolean open;
    private int closing;

    private int pointer = NO_POINTER;
    private double startY;
    private double offset;
    private final Deque<Sample> samples = new ArrayDeque<>();

    /** Where the finger was, and when. */
    private record Sample(double y, double time) {
    }

    private About() {
    }

    static List<Rule> styles() {
        return List.of(
                // overflow: clip, not hidden. Opening moves the focus inside, and hidden content can
                // still be scrolled to reach it.
                rule(cls("about"),
                        EASE_DRAWER.is(bezier(.32, .72, 0, 1)),
                        position(FIXED),
                        inset(ZERO),
                        width(vw(100)),
                        height(dvh(100)),
                        maxWidth(NONE),
                        maxHeight(NONE),
                        margin(ZERO),
                        padding(ZERO),
                        border(ZERO),
                        overflow(CLIP),
                        backgroundColor(rgb(0, 0, 0, 0)),
                        transition(change(BACKGROUND_COLOR, ms(400), EASE)),
                        rule(self().and(cls("shown")), backgroundColor(rgb(0, 0, 0, .12))),
                        rule(self().backdrop(), background(NONE)),
                        // The three parts spread over the full height, so the last list sits at the bottom; on
                        // short screens they stack and scroll.
                        rule(cls("panel"),
                                position(ABSOLUTE),
                                top(ZERO),
                                left(ZERO),
                                bottom(ZERO),
                                display(FLEX),
                                flexDirection(COLUMN),
                                width(min(px(520), vw(100))),
                                padding(clamp(px(32), vh(5), px(56)), px(56)),
                                overflowY(AUTO),
                                overscrollBehavior(CONTAIN),
                                background(hex(0xffffff)),
                                fontWeight(400),
                                transform(translateX(percent(-100))),
                                transition(change(TRANSFORM, ms(450), EASE_OUT))),
                        rule(self().and(cls("shown")).then(cls("panel")), transform(NONE)),
                        rule(cls("body"),
                                flex(1),
                                display(FLEX),
                                flexDirection(COLUMN),
                                justifyContent(SPACE_BETWEEN),
                                gap(clamp(px(24), vh(4), px(40)))),
                        rule(cls("grab"), display(NONE)),
                        rule(tag("header"),
                                display(FLEX),
                                alignItems(FLEX_START),
                                justifyContent(SPACE_BETWEEN),
                                marginBottom(px(32))),
                        rule(tag("h2"), fontSize(px(48)), fontWeight(400), lineHeight(1.1), letterSpacing(em(-.02))),
                        rule(cls("close"),
                                display(GRID),
                                placeItems(CENTER),
                                width(px(40)),
                                height(px(40)),
                                margin(px(2), px(-8), ZERO, ZERO),
                                padding(ZERO),
                                border(ZERO),
                                borderRadius(px(999)),
                                background(NONE),
                                color(hex(0x080808)),
                                cursor(POINTER),
                                transition(change(BACKGROUND, ms(150), EASE))),
                        rule(cls("close").hover(), background(hex(0xf2f1f4))),
                        rule(cls("close").focusVisible(), outline(px(2), SOLID, hex(0x7950ef)), outlineOffset(px(2))),
                        rule(cls("bio").then(tag("p")),
                                fontSize(px(16)),
                                lineHeight(1.6),
                                color(hex(0x5b5864)),
                                textWrap(PRETTY)),
                        rule(cls("bio").then(tag("p")).next(tag("p")), marginTop(px(16))),
                        rule(tag("h3"), fontSize(px(16)), fontWeight(500), margin(ZERO, ZERO, px(4))),
                        rule(cls("experience"), listStyle(NONE), margin(ZERO), padding(ZERO)),
                        rule(cls("experience").then(tag("li")),
                                display(GRID),
                                gridTemplateColumns(px(136), fr(1)),
                                gap(px(2), px(16)),
                                padding(px(14), ZERO),
                                borderBottom(px(1), SOLID, hex(0xeceaf0)),
                                fontSize(px(15)),
                                lineHeight(1.4)),
                        rule(cls("years"), gridRow(1, 3), color(hex(0x77747f)), fontVariantNumeric(TABULAR_NUMS)),
                        rule(cls("company"), color(hex(0x080808))),
                        rule(cls("role"), gridColumn(2), color(hex(0x77747f))),
                        rule(cls("certifications").then(tag("li")), display(BLOCK)),
                        // Phones: a bottom sheet with a quick start and a long, soft landing, for opening,
                        // closing and settling after a drag.
                        media(phone(),
                                rule(self(), transition(change(BACKGROUND_COLOR, ms(500), EASE_DRAWER))),
                                rule(self().and(cls("shown")), backgroundColor(rgb(0, 0, 0, .18))),
                                rule(cls("panel"),
                                        top(AUTO),
                                        right(ZERO),
                                        width(AUTO),
                                        maxHeight(dvh(100).minus(px(48))),
                                        padding(ZERO),
                                        overflow(VISIBLE),
                                        borderRadius(px(16), px(16), ZERO, ZERO),
                                        boxShadow(shadow(ZERO, px(-8), px(32), rgb(0, 0, 0, .08))),
                                        transform(translateY(percent(100))),
                                        transition(change(TRANSFORM, ms(500), EASE_DRAWER)),
                                        willChange(TRANSFORM)),
                                // White below the sheet, so pulling it up never shows a gap.
                                rule(cls("panel").after(),
                                        content(""),
                                        position(ABSOLUTE),
                                        top(percent(100)),
                                        left(ZERO),
                                        right(ZERO),
                                        height(px(120)),
                                        background(hex(0xffffff))),
                                rule(self().and(cls("shown")).then(cls("panel")), transform(translateY(ZERO))),
                                rule(cls("drag"), touchAction(NONE), userSelect(NONE), webkitUserSelect(NONE)),
                                rule(cls("grab"), display(GRID), placeItems(CENTER), height(px(28))),
                                rule(cls("grab").then(tag("span")),
                                        width(px(36)),
                                        height(px(5)),
                                        borderRadius(px(999)),
                                        background(hex(0xdcdae0))),
                                rule(tag("header"),
                                        alignItems(CENTER),
                                        marginBottom(ZERO),
                                        padding(ZERO, px(24), px(16))),
                                rule(tag("h2"), fontSize(px(38))),
                                rule(cls("close"), margin(ZERO, px(-8), ZERO, ZERO)),
                                rule(cls("body"),
                                        flex(1, 1, AUTO),
                                        minHeight(ZERO),
                                        justifyContent(FLEX_START),
                                        gap(px(28)),
                                        padding(ZERO, px(24), max(px(32), safeAreaBottom())),
                                        overflowY(AUTO),
                                        overscrollBehavior(CONTAIN)),
                                rule(cls("experience").then(tag("li")),
                                        gridTemplateColumns(px(112), fr(1)),
                                        gap(px(2), px(12)),
                                        fontSize(px(14)))),
                        media(calm(),
                                rule(any(self(), cls("panel")), transition(NONE))),
                        // Reduced motion on phones: the sheet fades in where it is.
                        media(phone().and(calm()),
                                rule(self(), transition(change(BACKGROUND_COLOR, ms(200), EASE))),
                                rule(cls("panel"), opacity(0), transition(change(OPACITY, ms(200), EASE))),
                                rule(any(cls("panel"), self().and(cls("shown")).then(cls("panel"))), transform(NONE)),
                                rule(self().and(cls("shown")).then(cls("panel")), opacity(1)))));
    }

    static Node html() {
        return dialog(className("about"), ariaLabelledBy("about-title"),
                div(className("panel"),
                        div(className("drag"),
                                div(className("grab"), ariaHidden(true), span()),
                                header(
                                        h2(id("about-title"), text("About")),
                                        button(type("button"), className("close"), ariaLabel("Close"),
                                                Icon.cross(24, 1.5)))),
                        div(className("body"),
                                div(className("bio"),
                                        p(text("I am Inbathamizhan S, a 3rd-year B.Tech CSE student at KARE, Madurai. "
                                                + "I build security tools, most of them with my team, Iravora Void."))),
                                section(ariaLabelledBy("experience-title"),
                                        h3(id("experience-title"), text("Experience")),
                                        ol(className("experience"), group(Profile.EXPERIENCE.stream().map(About::job)))),
                                section(ariaLabelledBy("certifications-title"),
                                        h3(id("certifications-title"), text("Certifications")),
                                        ul(className("experience certifications"),
                                                group(Profile.CERTIFICATIONS.stream().map(name -> li(text(name)))))))));
    }

    private static Node job(Job job) {
        return li(
                span(className("years"), text(job.years())),
                span(className("company"), text(job.company())),
                span(className("role"), text(job.role())));
    }

    public static void start() {
        new About().listen();
    }

    private void listen() {
        JSArrayReader<El> buttons = Browser.find(cls("hero")).findAll(cls("more"));
        for (int i = 0; i < buttons.getLength(); i++) {
            buttons.get(i).addEventListener("click", e -> open());
        }
        dialog.addEventListener("cancel", e -> {
            e.preventDefault();
            close();
        });
        dialog.addEventListener("click", e -> {
            if (e.getTarget() == dialog) {
                close();
            }
        });
        panel.addEventListener("transitionend", e -> {
            if (e.getTarget() == panel) {
                finishClosing();
            }
        });

        El closeButton = dialog.find(cls("close"));
        closeButton.addEventListener("click", e -> close());
        // Pressing the button must not start a drag.
        closeButton.addEventListener("pointerdown", e -> e.stopPropagation());

        El handle = dialog.find(cls("drag"));
        handle.addEventListener("pointerdown", (EventListener<Pointer>) e -> grab(handle, e));
        handle.addEventListener("pointermove", (EventListener<Pointer>) this::drag);
        handle.addEventListener("pointerup", (EventListener<Pointer>) this::release);
        handle.addEventListener("pointercancel", (EventListener<Pointer>) this::release);
    }

    private void open() {
        if (open || dialog.isOpen()) {
            return;
        }
        open = true;
        dialog.showModal();
        Browser.style(Browser.find(root()), overflow(HIDDEN));
        // Makes the browser settle the closed position, so there is one to slide from.
        panel.rect();
        Window.requestAnimationFrame(time -> Browser.show(dialog, "shown", open));
    }

    /** Slides the panel out; the dialog itself closes once that has finished. */
    private void close() {
        if (!open) {
            return;
        }
        open = false;
        Browser.show(dialog, "shown", false);
        if (Browser.reducedMotion()) {
            finishClosing();
        } else {
            // In case the slide never runs, for example in a background tab.
            closing = Window.setTimeout(this::finishClosing, 600);
        }
    }

    private void finishClosing() {
        if (open || !dialog.isOpen()) {
            return;
        }
        Window.clearTimeout(closing);
        dialog.close();
        Browser.clear(Browser.find(root()), OVERFLOW);
    }

    private void grab(El handle, Pointer e) {
        if (pointer != NO_POINTER || e.button() > 0 || !Browser.phone()) {
            return;
        }
        pointer = e.id();
        startY = e.y();
        offset = 0;
        samples.clear();
        samples.add(new Sample(e.y(), e.time()));
        handle.setPointerCapture(pointer);
        Browser.style(panel, transition(NONE));
        Browser.style(dialog, transition(NONE));
    }

    /** The sheet follows the finger down, and resists more and more when pulled up. */
    private void drag(Pointer e) {
        if (e.id() != pointer) {
            return;
        }
        samples.add(new Sample(e.y(), e.time()));
        while (samples.size() > 2 && e.time() - samples.getFirst().time() > 100) {
            samples.removeFirst();
        }
        double distance = e.y() - startY;
        offset = distance >= 0 ? distance : -6 * Math.sqrt(-distance);
        double shade = .18 * (1 - Math.max(offset, 0) / panel.offsetHeight());
        Browser.style(panel, transform(translateY(px(offset))));
        Browser.style(dialog, backgroundColor(rgb(0, 0, 0, Math.round(shade * 1000) / 1000.0)));
    }

    /**
     * Past a quarter of its height, or on a flick, the sheet closes; otherwise it
     * settles back. Clearing the inline styles lets the normal transition carry on
     * from wherever the finger let go.
     */
    private void release(Pointer e) {
        if (e.id() != pointer) {
            return;
        }
        pointer = NO_POINTER;
        Browser.clear(panel, TRANSITION, TRANSFORM);
        Browser.clear(dialog, TRANSITION, BACKGROUND_COLOR);
        if (offset > panel.offsetHeight() / 4.0 || (offset > 0 && flickSpeed(e.time()) > .4)) {
            close();
        }
    }

    /** Speed over the last tenth of a second, in px/ms. A drag that has stopped is no flick. */
    private double flickSpeed(double now) {
        Sample first = samples.getFirst();
        Sample last = samples.getLast();
        return now - last.time() > 100 ? 0 : (last.y() - first.y()) / Math.max(last.time() - first.time(), 1);
    }
}
