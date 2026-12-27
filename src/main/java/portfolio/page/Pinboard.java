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
import static portfolio.page.BoardStyle.PIN_LIFT;
import static portfolio.page.Theme.*;

import java.util.List;
import java.util.stream.IntStream;
import org.teavm.jso.browser.Window;
import org.teavm.jso.dom.events.EventListener;
import org.teavm.jso.dom.events.KeyboardEvent;
import portfolio.content.Category;
import portfolio.content.Exploration.Spot;
import portfolio.content.Exploration;
import portfolio.content.Explorations;
import portfolio.css.Rule;
import portfolio.html.Node;
import portfolio.web.Browser;

/** The "Also built" section: cards on a pinboard that can be sorted, moved around and opened. */
public final class Pinboard {

    private Pinboard() {
    }

    static List<Rule> styles() {
        return List.of(
                rule(cls("pinboard"),
                        position(RELATIVE),
                        padding(px(56), PAGE_GUTTER, px(32)),
                        background(hex(0xffffff)),
                        overflow(CLIP),
                        rule(cls("head"),
                                position(RELATIVE),
                                zIndex(30),
                                width(px(440)),
                                maxWidth(percent(100)),
                                pointerEvents(NONE)),
                        rule(tag("h2"),
                                marginBottom(px(16)),
                                fontSize(px(48)),
                                lineHeight(1.2),
                                letterSpacing(em(-.02))),
                        rule(tag("p"), fontSize(px(16)), lineHeight(1.65), letterSpacing(em(-.02))),
                        rule(cls("category"),
                                display(INLINE_BLOCK),
                                position(RELATIVE),
                                pointerEvents(AUTO),
                                padding(px(4), px(3)),
                                margin(px(-4), px(-3)),
                                border(ZERO),
                                borderRadius(px(999)),
                                background(NONE),
                                color(INHERIT),
                                font(INHERIT),
                                lineHeight(1.2),
                                whiteSpace(NOWRAP),
                                cursor(POINTER)),
                        rule(cls("category-pill"),
                                display(INLINE_BLOCK),
                                padding(px(1), px(9), px(2)),
                                borderRadius(px(999)),
                                color(hex(0xffffff)),
                                pointerEvents(NONE),
                                transformOrigin(CENTER),
                                transition(change(TRANSFORM, ms(180), EASE_OUT), change(OPACITY, ms(180), EASE))),
                        rule(cls("category-pill").and(cls("blue")), background(hex(0x1400ff))),
                        rule(cls("category-pill").and(cls("orange")), background(hex(0xf3742b))),
                        rule(cls("category-pill").and(cls("pink")), background(hex(0xec3293))),
                        rule(cls("category").and(cls("off")).then(cls("category-pill")), opacity(.4)),
                        rule(cls("category").focusVisible(),
                                outline(px(2), SOLID, hex(0x7950ef)),
                                outlineOffset(px(3))),
                        media(mouse(),
                                rule(cls("category").hover().then(cls("category-pill")),
                                        transform(scale(.95), rotate(deg(-1)))),
                                rule(cls("category").hover().active().then(cls("category-pill")),
                                        transform(scale(.92), rotate(deg(-1))))),
                        rule(cls("category").active().then(cls("category-pill")), transform(scale(.92))),
                        media(calm(),
                                rule(cls("category-pill"), transition(change(OPACITY, ms(180), EASE))),
                                rule(any(
                                                cls("category").hover().then(cls("category-pill")),
                                                cls("category").active().then(cls("category-pill")),
                                                cls("category").hover().active().then(cls("category-pill"))),
                                        transform(NONE))),
                        // The board starts at the top of the section so the heading sits on it, like a note
                        // pinned among the cards.
                        rule(cls("board"),
                                position(RELATIVE),
                                height(BOARD_HEIGHT),
                                margin(px(-110), ZERO, ZERO),
                                padding(ZERO),
                                listStyle(NONE)),
                        // Turns around the pin, 16px below the top edge.
                        rule(cls("card"),
                                position(ABSOLUTE),
                                width(px(280)),
                                transformOrigin(percent(50), px(16)),
                                webkitUserSelect(NONE),
                                userSelect(NONE),
                                transition(change(FILTER, ms(300), EASE))),
                        rule(cls("card").and(cls("portrait")), width(px(170))),
                        rule(cls("card").and(cls("square")), width(px(200))),
                        // Washed toward the white board rather than made see-through, so cards that overlap at
                        // the edges don't show through each other.
                        rule(cls("card").and(cls("aside")),
                                filter(saturate(.3), contrast(.25), brightness(1.75), blur(px(1)))),
                        rule(cls("media"),
                                position(RELATIVE),
                                display(BLOCK),
                                width(percent(100)),
                                padding(ZERO),
                                border(ZERO),
                                borderRadius(px(3)),
                                overflow(HIDDEN),
                                background(hex(0xf1f0f3)),
                                cursor(POINTER)),
                        // A soft pulse while loading, which holds off a beat so a quick load never shows it.
                        // The poster then fades in, and the video over it once it plays.
                        rule(cls("media").and(cls("loading")).before(),
                                content(""),
                                position(ABSOLUTE),
                                inset(ZERO),
                                background(hex(0xe4e3e8)),
                                opacity(0),
                                animation(named("card-pulse"), ms(900), EASE_IN_OUT, ms(240), INFINITE, ALTERNATE)),
                        rule(any(cls("media").then(cls("poster")), cls("media").then(tag("video"))),
                                width(percent(100)),
                                height(percent(100)),
                                objectFit(COVER),
                                pointerEvents(NONE),
                                opacity(0),
                                transition(change(OPACITY, ms(240), EASE))),
                        rule(cls("media").then(cls("poster")), position(ABSOLUTE), inset(ZERO)),
                        rule(cls("media").then(tag("video")), display(BLOCK), position(RELATIVE)),
                        rule(any(
                                        cls("media").then(cls("poster").and(cls("ready"))),
                                        cls("media").then(tag("video").and(cls("ready")))),
                                opacity(1)),
                        rule(any(cls("held").then(cls("media")), cls("held").then(cls("pin"))), cursor(GRABBING)),
                        rule(cls("viewing").then(cls("media")), visibility(HIDDEN)),
                        rule(cls("media").focusVisible(), outline(px(2), SOLID, hex(0x7950ef)), outlineOffset(px(3))),
                        // The middle of the picture is the hole the needle goes into.
                        rule(cls("pin"),
                                position(ABSOLUTE),
                                left(percent(50)),
                                top(px(16)),
                                width(px(120)),
                                height(px(120)),
                                margin(px(-60), ZERO, ZERO, px(-60)),
                                backgroundSize(percent(400), percent(400)),
                                backgroundRepeat(NO_REPEAT),
                                pointerEvents(NONE),
                                cursor(GRAB)),
                        // The picture includes empty space and shadow. Only the plastic pin and about 4px
                        // around it take input, and that area follows its head as the pin lifts.
                        rule(cls("pin").after(),
                                content(""),
                                position(ABSOLUTE),
                                left(px(41).plus(px(3).times(PIN_LIFT))),
                                top(px(35).minus(px(12).times(PIN_LIFT))),
                                width(px(34)),
                                height(px(36).plus(px(9).times(PIN_LIFT))),
                                borderRadius(percent(45)),
                                pointerEvents(AUTO)),
                        media(atMost(1100),
                                rule(cls("board"), marginTop(px(20))),
                                rule(cls("card"), width(px(220))),
                                rule(cls("card").and(cls("portrait")), width(px(140))),
                                rule(cls("card").and(cls("square")), width(px(160)))),
                        media(calm(),
                                rule(cls("media").and(cls("loading")).before(), animation(NONE))),
                        // A grid rather than columns: a pin sticks out above its card, and a column break would
                        // cut that part off and leave it at the foot of the last column.
                        media(phone(),
                                padding(px(32), px(24), px(56)),
                                rule(tag("h2"), marginBottom(px(12)), fontSize(px(32))),
                                rule(cls("board"),
                                        display(GRID),
                                        gridTemplateColumns(repeat(2, minmax(ZERO, fr(1)))),
                                        gap(px(24), px(14)),
                                        alignItems(CENTER),
                                        height(AUTO),
                                        marginTop(px(36))),
                                rule(any(cls("card"), cls("card").and(cls("portrait")), cls("card").and(cls("square"))),
                                        position(RELATIVE),
                                        left(AUTO).important(),
                                        top(AUTO).important(),
                                        width(percent(100)),
                                        transform(NONE).important()),
                                rule(cls("card").and(cls("hidden")), display(NONE)))),
                keyframesTo("card-pulse", opacity(1)));
    }

    static Node html() {
        List<Exploration> items = Explorations.ALL;
        List<Spot> spots = BoardLayout.spots(items);
        double height = BoardStyle.round(BoardLayout.boardHeight(items, spots));
        return group(
                section(className("pinboard"), ariaLabelledBy("explorations-title"),
                        div(className("head"),
                                h2(id("explorations-title"), text("Also built")),
                                p(text("Outside those four, I have built for "), categories())),
                        ul(className("board"), style(BOARD_HEIGHT.is(px(height))),
                                group(IntStream.range(0, items.size())
                                        .mapToObj(i -> card(items.get(i), spots.get(i), i + 1))))),
                Lightbox.html());
    }

    public static void start() {
        PinboardCards cards = new PinboardCards(Browser.find(cls("pinboard")), Explorations.ALL);
        PinboardCategories categories = new PinboardCategories(cards);
        Lightbox lightbox = new Lightbox(Browser.find(cls("lightbox")), cards, categories::stopLeaving);
        PinboardHand hand = new PinboardHand(cards, categories::picked, lightbox::open);
        for (int index = 0; index < cards.all.size(); index++) {
            cards.all.get(index).loadWhenNear();
            hand.watch(index);
        }
        cards.board.addEventListener("click", event -> {
            if (event.getTarget() == cards.board) {
                categories.clear();
            }
        });
        Window.current().addEventListener("keydown", (EventListener<KeyboardEvent>) event -> {
            if (event.getKey().equals("Escape") && cards.viewing == PinboardCards.NONE) {
                categories.clear();
            }
        });
    }

    /** The categories as a sentence: one, two, and three. */
    private static Node categories() {
        Category[] all = Category.values();
        return group(IntStream.range(0, all.length).mapToObj(i -> group(
                button(type("button"), className("category"), ariaPressed(false),
                        span(className("category-pill " + all[i].pin()), text(all[i].label()))),
                text(i < all.length - 2 ? ", " : i == all.length - 2 ? ", and " : "."))));
    }

    private static Node card(Exploration item, Spot spot, int layer) {
        return li(className("card " + BoardLayout.shape(item)),
                style(left(percent(BoardStyle.round(spot.x()))), top(px(BoardStyle.round(spot.y()))), zIndex(layer),
                        transform(BoardStyle.transform(0, 0, spot.angle(), 1))),
                button(type("button"), className("media"), ariaLabel("View " + item.title()),
                        style(boxShadow(BoardStyle.shadow(0)), aspectRatio(item.width(), item.height()))),
                span(className("pin"), ariaHidden(true),
                        style(transform(BoardStyle.pinTransform(0, false)), PIN_LIFT.is(BoardStyle.pinLift(0)),
                                backgroundPosition(BoardStyle.sprite(0)))));
    }
}
