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

import java.util.List;
import portfolio.css.Rule;
import portfolio.html.Node;
import portfolio.web.Browser;

/** The first screen: a short introduction, the big name and the ID card. */
public final class Hero {
    /** A picture of one see-through pixel. */
    private static final String BLANK =
            "data:image/gif;base64,R0lGODlhAQABAAAAACH5BAEKAAEALAAAAAABAAEAAAICTAEAOw==";

    private Hero() {
    }

    static List<Rule> styles() {
        return List.of(
                rule(cls("hero"),
                        position(RELATIVE),
                        width(percent(100)),
                        height(vh(100)),
                        background(hex(0xffffff)),
                        overflow(HIDDEN),
                        rule(any(cls("intro"), cls("education")),
                                position(ABSOLUTE),
                                top(px(100)),
                                fontSize(rem(1)),
                                lineHeight(1.25),
                                letterSpacing(em(-.02)),
                                zIndex(3),
                                pointerEvents(NONE)),
                        rule(cls("intro"), left(PAGE_GUTTER)),
                        rule(cls("education"), right(PAGE_GUTTER), textAlign(RIGHT)),
                        rule(cls("more"),
                                pointerEvents(AUTO),
                                padding(ZERO),
                                border(ZERO),
                                background(NONE),
                                color(hex(0x8a8792)),
                                font(INHERIT),
                                textDecoration(UNDERLINE),
                                textDecorationThickness(px(1)),
                                textUnderlineOffset(px(3)),
                                cursor(POINTER),
                                transition(change(COLOR, ms(150), EASE))),
                        rule(cls("more").hover(), color(hex(0x080808))),
                        rule(cls("more").focusVisible(),
                                outline(px(2), SOLID, hex(0x7950ef)),
                                outlineOffset(px(3)),
                                borderRadius(px(2))),
                        rule(tag("h1"),
                                position(ABSOLUTE),
                                left(vw(-.6)),
                                bottom(vw(3)),
                                fontSize(NAME_SIZE),
                                lineHeight(1),
                                letterSpacing(em(-.035)),
                                whiteSpace(NOWRAP),
                                rule(cls("tamil"),
                                        fontFamily(named("Noto Serif Tamil"), SERIF),
                                        fontWeight(600),
                                        letterSpacing(ZERO),
                                        color(hex(0x1400ff)))),
                        // The still sits exactly where the 3D camera frames the card: its size follows the
                        // height of the screen, and it is centred across.
                        rule(cls("badge"), position(ABSOLUTE), inset(ZERO), zIndex(2), containerType(SIZE)),
                        rule(cls("badge").then(tag("canvas")),
                                width(percent(100)),
                                height(percent(100)),
                                display(BLOCK),
                                touchAction(PAN_Y)),
                        rule(cls("badge").then(tag("picture")), display(CONTENTS)),
                        rule(cls("still"),
                                position(ABSOLUTE),
                                top(ZERO),
                                left(percent(50).minus(cqh(15.6))),
                                width(cqh(35.2)),
                                height(cqh(88.4)),
                                pointerEvents(NONE),
                                userSelect(NONE),
                                webkitUserSelect(NONE)),
                        rule(cls("hidden"), visibility(HIDDEN)),
                        rule(any(cls("lanyard"), cls("lanyard-copy")), display(NONE)),
                        media(phone(),
                                // svh: sized to the screen with the browser's toolbars showing, so the copy is never
                                // under them on first load.
                                rule(self(),
                                        display(FLEX),
                                        flexDirection(COLUMN),
                                        height(svh(100)),
                                        minHeight(px(520)),
                                        padding(ZERO, px(24), max(px(36), safeAreaBottom()))),
                                // The card already shows the name, so the heading and the desktop copy step aside;
                                // the heading stays for screen readers.
                                rule(any(cls("intro"), cls("education"), cls("badge")), display(NONE)),
                                rule(tag("h1"),
                                        position(ABSOLUTE),
                                        width(px(1)),
                                        height(px(1)),
                                        overflow(HIDDEN),
                                        clipPath(insetBy(percent(50)))),
                                // The copy takes its height and the card gets what is left above it, so a short
                                // screen has a smaller card, not one hanging into the text.
                                rule(cls("lanyard"),
                                        display(BLOCK),
                                        flex(1, 1, ZERO),
                                        minHeight(ZERO),
                                        alignSelf(CENTER),
                                        width(min(vw(80), px(340))),
                                        marginBottom(px(8))),
                                rule(cls("lanyard").then(tag("picture")), display(CONTENTS)),
                                // Pinned to the top edge, where the strap leaves the screen, and swings from there.
                                rule(cls("lanyard").then(tag("img")),
                                        display(BLOCK),
                                        width(percent(100)),
                                        height(percent(100)),
                                        objectFit(CONTAIN),
                                        objectPosition(percent(50), ZERO),
                                        transformOrigin(percent(50), ZERO),
                                        webkitTapHighlightColor(TRANSPARENT),
                                        userSelect(NONE),
                                        webkitUserSelect(NONE)),
                                rule(cls("lanyard-copy"), display(BLOCK), position(RELATIVE), zIndex(2)),
                                rule(cls("lead"),
                                        fontSize(px(28)),
                                        lineHeight(1.12),
                                        letterSpacing(em(-.03)),
                                        textWrap(BALANCE),
                                        marginBottom(px(12))),
                                rule(cls("meta"),
                                        fontSize(px(16)),
                                        lineHeight(1.3),
                                        letterSpacing(em(-.02)),
                                        color(hex(0x77747f))))));
    }

    /**
     * Phones and larger screens each have their own card, and the styles show one.
     * A hidden picture would still download, so each gets a blank one instead on
     * the screens that don't show it.
     */
    static Node html() {
        return section(className("hero"), ariaLabel("Introduction"),
                p(className("intro"),
                        text("A 3rd-year CSE student venturing"), br(),
                        text("into Cybersecurity. "), more()),
                p(className("education"),
                        text("Currently studying B.Tech CSE"), br(),
                        text("at KARE, Madurai")),
                // The Tamil letter stands for the "zh" sound. Screen readers get the plain spelling.
                h1(ariaLabel("Inbathamizhan S"),
                        text("Inbathami"), span(className("tamil"), text("ழ")), text("an S")),
                div(className("lanyard"),
                        picture(
                                source(media(atLeast(701)), srcset(BLANK)),
                                img(src("assets/badge-lanyard.webp"),
                                        alt("Inbathamizhan S, ID badge on a lanyard"),
                                        width(900), height(1997), fetchPriority("high")))),
                div(className("lanyard-copy"),
                        p(className("lead"), text("A CSE student venturing into Cybersecurity.")),
                        p(className("meta"),
                                text("Currently studying B.Tech CSE, 3rd year, at KARE, Madurai. "), more())),
                div(className("badge"),
                        picture(
                                source(media(phone()), srcset(BLANK)),
                                img(className("still"), src("assets/badge-still.webp"), alt("Inbathamizhan S, ID badge"),
                                        width(704), height(1768), fetchPriority("high"), decoding("async"))),
                        canvas(className("hidden"), data("state", "loading"),
                                ariaLabel("ID badge on a lanyard: Inbathamizhan S, B.Tech CSE, 3rd year at KARE. "
                                        + "Previously at RGreen Technologies and KARE ACM-W. Drag to move it."))));
    }

    /** Opens the About panel. */
    private static Node more() {
        return button(type("button"), className("more"), ariaHasPopup("dialog"), text("[more]"));
    }

    public static void start() {
        new Sway(Browser.find(cls("lanyard").then(tag("img"))));
    }
}
