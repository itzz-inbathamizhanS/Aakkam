package portfolio.page;

import static portfolio.css.Keyword.*;
import static portfolio.css.Length.ZERO;
import static portfolio.css.PageKeyword.*;
import static portfolio.css.Properties.*;
import static portfolio.css.Rule.*;
import static portfolio.css.Screen.atLeast;
import static portfolio.css.Selector.*;
import static portfolio.css.Values.*;
import static portfolio.html.Attributes.*;
import static portfolio.html.Html.*;
import static portfolio.page.Theme.*;

import java.util.List;
import java.util.stream.Stream;
import portfolio.css.Rule;
import portfolio.html.Html;
import portfolio.html.Node;

/** The whole page: the head, the shared styles and every section in order. */
public final class Page {
    private static final String TITLE = "Inbathamizhan S";
    private static final String DESCRIPTION =
            "A 3rd-year CSE student venturing into Cybersecurity with a growing technisoul.";

    private Page() {
    }

    // Kyoto is used only when its files are present; Besley is the free typeface.
    static List<Rule> styles() {
        return List.of(
                rule(root(),
                        fontFamily(named("Kyoto"), named("Besley"), named("Georgia"), SERIF),
                        fontWeight(500),
                        color(hex(0x080808)),
                        background(hex(0xfafafa)),
                        fontSynthesis(NONE),
                        EASE_OUT.is(bezier(.23, 1, .32, 1)),
                        PAGE_GUTTER.is(clamp(px(32), vw(8), px(128))),
                        NAME_SIZE.is(vw(13.75))),
                rule(everything(), boxSizing(BORDER_BOX)),
                rule(tag("body"), margin(ZERO)),
                rule(any(tag("h1"), tag("h2"), tag("p")), margin(ZERO), fontWeight(500)),
                rule(tag("a"), color(INHERIT), textDecoration(NONE)),
                rule(tag("button"), font(INHERIT)),
                rule(selection(), background(SELECTION.or(hex(0xdcd1ff)))),
                rule(tag("a").focusVisible(), outline(px(2), SOLID, hex(0x7950ef)), outlineOffset(px(8))),
                rule(tag("html"), scrollBehavior(AUTO)),
                rule(cls("skip"),
                        position(FIXED),
                        top(px(16)),
                        left(px(16)),
                        zIndex(10),
                        padding(px(12)),
                        background(WHITE),
                        transform(translateY(percent(-200)))),
                rule(cls("skip").focus(), transform(NONE)));
    }

    /**
     * @param fontLinks  links that ask for the first fonts early
     * @param fontStyles font faces, and anything that depends on which fonts there are
     */
    public static String document(Node fontLinks, List<Rule> fontStyles) {
        return Html.document(html(lang("en"), data("theme", "light"),
                head(
                        charset("utf-8"),
                        viewport(),
                        meta("text-scale", "scale"),
                        title(text(TITLE)),
                        meta("description", DESCRIPTION),
                        openGraph("type", "website"),
                        openGraph("title", TITLE),
                        openGraph("description", DESCRIPTION),
                        link(rel("icon"), href("data:,")),
                        fontLinks,
                        link(rel("preload"), as("image"), href("assets/badge-still.webp"),
                                media(atLeast(701)), fetchPriority("high")),
                        styleSheet(styles(fontStyles)),
                        script(src("portfolio.js"), defer(), onLoad("main"))),
                body(
                        a(className("skip"), href("#work"), text("Skip to work")),
                        main(Hero.html(), Work.html(), Pinboard.html()),
                        Footer.html(),
                        About.html())));
    }

    private static Stream<Rule> styles(List<Rule> fontStyles) {
        return Stream.of(styles(), fontStyles, Hero.styles(), Work.styles(), Pinboard.styles(), Lightbox.styles(),
                        Footer.styles(), About.styles())
                .flatMap(List::stream);
    }
}
