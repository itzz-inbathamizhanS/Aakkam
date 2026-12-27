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
import java.util.stream.IntStream;
import org.teavm.jso.core.JSArrayReader;
import portfolio.content.Project.Fact;
import portfolio.content.Project.Picture;
import portfolio.content.Project.Preview;
import portfolio.content.Project;
import portfolio.content.Projects;
import portfolio.css.Rule;
import portfolio.html.Node;
import portfolio.web.Browser;
import portfolio.web.El;

/** The large projects: rows with previews on hover, or swipeable strips on phones. */
public final class Work {
    /** Space between two pictures of a strip; the same number is in the styles. */
    private static final int STRIP_GAP = 8;
    private static final int NO_PROJECT = -1;

    private JSArrayReader<El> rows;
    private int hovered = NO_PROJECT;
    private int focused = NO_PROJECT;

    private Work() {
    }

    static List<Rule> styles() {
        return List.of(
                rule(cls("work"),
                        padding(px(104), ZERO, px(136)),
                        overflow(CLIP),
                        scrollMarginTop(px(48)),
                        rule(cls("project"),
                                position(RELATIVE),
                                display(FLEX),
                                alignItems(CENTER),
                                minHeight(px(280)),
                                borderTop(px(1), SOLID, hex(0xeaeaea)),
                                padding(px(40), PAGE_GUTTER),
                                isolation(ISOLATE)),
                        rule(cls("project").before(),
                                content(""),
                                position(ABSOLUTE),
                                inset(ZERO),
                                background(WHITE),
                                opacity(0),
                                zIndex(-1),
                                transition(change(OPACITY, ms(180), EASE))),
                        rule(cls("project").and(cls("active")), zIndex(10)),
                        rule(cls("project").and(cls("active")).before(), opacity(1)),
                        rule(cls("label"), position(RELATIVE), width(px(340)), maxWidth(percent(100))),
                        rule(cls("copy"),
                                padding(px(8), ZERO),
                                transition(change(OPACITY, ms(180), EASE), change(FILTER, ms(180), EASE))),
                        rule(tag("h2"),
                                fontSize(px(48)),
                                lineHeight(1.2),
                                letterSpacing(em(-.02)),
                                marginBottom(px(16))),
                        rule(tag("p"), fontSize(px(16)), lineHeight(1.28), letterSpacing(em(-.02))),
                        rule(tag("p").next(tag("p")), marginTop(px(12))),
                        rule(cls("date"), opacity(.5)),
                        rule(cls("muted").then(cls("copy")), opacity(.35), filter(blur(px(4)))),
                        rule(cls("previews"),
                                position(ABSOLUTE),
                                zIndex(20),
                                left(PAGE_GUTTER.plus(px(376))),
                                right(PAGE_GUTTER),
                                top(percent(50)),
                                height(px(190)),
                                transform(translateY(percent(-50))),
                                pointerEvents(NONE)),
                        rule(cls("preview"),
                                position(ABSOLUTE),
                                width(px(250)),
                                height(px(190)),
                                objectFit(COVER),
                                background(hex(0xffffff)),
                                backgroundClip(PADDING_BOX),
                                border(px(1), SOLID, rgb(0, 0, 0, .1)),
                                borderRadius(px(4)),
                                opacity(0),
                                transform(translateY(px(64)), rotate(ZERO), scale(.95)),
                                transition(change(TRANSFORM, ms(250), EASE_OUT), change(OPACITY, ms(160), EASE))),
                        rule(cls("fact"),
                                display(FLEX),
                                flexDirection(COLUMN),
                                justifyContent(SPACE_BETWEEN),
                                padding(px(18)),
                                background(FACT).important(),
                                color(hex(0xffffff)),
                                textAlign(LEFT),
                                lineHeight(1.25),
                                letterSpacing(em(-.02))),
                        rule(cls("fact").then(tag("b")), fontSize(px(56)), fontWeight(500), lineHeight(1)),
                        rule(cls("preview-0"),
                                right(max(px(0), min(px(225), percent(100).minus(px(250)).over(2))).times(2)),
                                top(ZERO)),
                        rule(cls("preview-1"),
                                right(max(px(0), min(px(225), percent(100).minus(px(250)).over(2)))),
                                top(px(8))),
                        rule(cls("preview-2"), right(ZERO), top(px(8))),
                        rule(cls("active").then(cls("preview")), opacity(1)),
                        rule(cls("active").then(cls("preview-0")), transform(translateY(ZERO), rotate(deg(-8)))),
                        rule(cls("active").then(cls("preview-1")),
                                transform(translateY(ZERO), rotate(deg(10))),
                                transitionDelay(ms(35))),
                        rule(cls("active").then(cls("preview-2")),
                                transform(translateY(ZERO), rotate(deg(-7.2))),
                                transitionDelay(ms(70))),
                        rule(cls("project").focusVisible(), outlineOffset(px(-5))),
                        rule(cls("project").focusVisible().then(cls("preview")), transition(NONE)),
                        media(calm(),
                                rule(cls("preview"),
                                        transition(change(OPACITY, ms(160), EASE)),
                                        transform(NONE).important()),
                                rule(cls("active").then(cls("preview")), transitionDelay(ms(0)))),
                        rule(cls("entry"), display(NONE)),
                        media(phone(),
                                rule(self(), padding(px(24), ZERO, px(40))),
                                rule(cls("project"), display(NONE)),
                                rule(cls("entry"),
                                        display(BLOCK),
                                        padding(px(40), ZERO, px(44)),
                                        borderTop(px(1), SOLID, hex(0xeaeaea))),
                                rule(cls("entry").lastChild(), borderBottom(px(1), SOLID, hex(0xeaeaea))),
                                rule(tag("header"),
                                        display(FLEX),
                                        alignItems(BASELINE),
                                        justifyContent(SPACE_BETWEEN),
                                        gap(px(16)),
                                        padding(ZERO, px(24)),
                                        marginBottom(px(20))),
                                rule(tag("h2"), fontSize(px(32)), marginBottom(ZERO)),
                                rule(cls("date"), whiteSpace(NOWRAP)),
                                rule(cls("strip"),
                                        display(FLEX),
                                        gap(px(8)),
                                        overflowX(AUTO),
                                        scrollSnapType(X, MANDATORY),
                                        scrollPaddingInline(px(24)),
                                        padding(ZERO, px(24)),
                                        overscrollBehaviorX(CONTAIN),
                                        scrollbarWidth(NONE)),
                                rule(cls("strip").scrollbar(), display(NONE)),
                                rule(cls("slide"),
                                        flex(0, 0, percent(100).minus(px(56))),
                                        scrollSnapAlign(START),
                                        webkitTapHighlightColor(TRANSPARENT)),
                                rule(cls("slide").then(either(tag("img"), cls("fact"))),
                                        width(percent(100)),
                                        aspectRatio(890, 676),
                                        borderRadius(px(4))),
                                rule(cls("slide").then(tag("img")),
                                        display(BLOCK),
                                        height(AUTO),
                                        objectFit(COVER),
                                        background(hex(0xffffff)),
                                        backgroundClip(PADDING_BOX),
                                        border(px(1), SOLID, rgb(0, 0, 0, .1))),
                                rule(cls("dots"), display(FLEX), gap(px(6)), padding(px(14), px(24), ZERO)),
                                rule(cls("dots").then(tag("span")),
                                        width(px(6)),
                                        height(px(6)),
                                        borderRadius(px(999)),
                                        background(hex(0x080808)),
                                        opacity(.15),
                                        transition(change(OPACITY, ms(200), EASE), change(WIDTH, ms(250), EASE_OUT))),
                                rule(cls("dots").then(cls("on")), width(px(16)), opacity(.8)),
                                rule(cls("description"), padding(ZERO, px(24)), marginTop(px(20)), lineHeight(1.38)),
                                rule(cls("read"),
                                        display(INLINE_FLEX),
                                        alignItems(CENTER),
                                        gap(px(6)),
                                        margin(px(16), px(24), ZERO),
                                        padding(px(8), px(14), px(9)),
                                        borderRadius(px(999)),
                                        background(hex(0x080808)),
                                        color(hex(0xffffff)),
                                        fontSize(px(15)),
                                        letterSpacing(em(-.01)),
                                        transition(change(TRANSFORM, ms(160), EASE_OUT))),
                                rule(cls("read").active(), transform(scale(.97)))),
                        media(phone().and(calm()),
                                rule(cls("dots").then(tag("span")), transition(NONE)))));
    }

    /** Phones can't hover, so every project is there twice and the styles show one kind. */
    static Node html() {
        return section(className("work"), id("work"), ariaLabel("Selected work"),
                group(Projects.ALL.stream().map(Work::row)),
                group(Projects.ALL.stream().map(Work::entry)));
    }

    private static Node row(Project project) {
        List<Preview> previews = project.previews();
        return a(className("project"), href(project.link()), target("_blank"), rel("noopener"),
                div(className("label"),
                        div(className("copy"),
                                h2(text(project.name())),
                                p(text(project.description())),
                                p(className("date"), text(project.date())))),
                div(className("previews"), ariaHidden(true),
                        group(IntStream.range(0, previews.size())
                                .mapToObj(i -> preview(previews.get(i), "preview preview-" + i, "")))));
    }

    private static Node entry(Project project) {
        String titleId = project.slug() + "-title";
        IntStream indices = IntStream.range(0, project.previews().size());
        return article(className("entry"), ariaLabelledBy(titleId),
                header(
                        h2(id(titleId),
                                a(href(project.link()), target("_blank"), rel("noopener"), text(project.name()))),
                        p(className("date"), text(project.date()))),
                div(className("strip"), group(indices.mapToObj(i -> slide(project, i)))),
                div(className("dots"), ariaHidden(true),
                        span(className("on")), group(project.previews().stream().skip(1).map(other -> span()))),
                p(className("description"), text(project.description())),
                a(className("read"), href(project.link()), target("_blank"), rel("noopener"),
                        text("See the project "), Icon.arrow()));
    }

    /** One picture of a strip. Only the first is announced, since they all lead to the same place. */
    private static Node slide(Project project, int index) {
        String alt = index == 0 ? project.name() + " preview" : "";
        return a(className("slide"), href(project.link()), target("_blank"), rel("noopener"),
                tabIndex(-1), ariaHidden(index > 0),
                preview(project.previews().get(index), "", alt));
    }

    private static Node preview(Preview preview, String className, String alt) {
        if (preview instanceof Fact fact) {
            return div(className(("fact " + className).strip()), style(FACT.is(hex(fact.color()))),
                    b(text(fact.big())), span(text(fact.small())));
        }
        return img(className.isEmpty() ? none() : className(className), src(((Picture) preview).file()), alt(alt),
                width(890), height(676), loading("lazy"), decoding("async"));
    }

    public static void start() {
        new Work().listen();
    }

    private void listen() {
        El work = Browser.find(cls("work"));
        rows = work.findAll(cls("project"));
        for (int i = 0; i < rows.getLength(); i++) {
            int index = i;
            El row = rows.get(i);
            row.addEventListener("pointerenter", e -> {
                if (Browser.matches(mouse())) {
                    hovered = index;
                    highlight();
                }
            });
            row.addEventListener("pointerleave", e -> {
                hovered = NO_PROJECT;
                highlight();
            });
            row.addEventListener("focus", e -> {
                focused = index;
                highlight();
            });
            row.addEventListener("blur", e -> {
                focused = NO_PROJECT;
                highlight();
            });
        }
        JSArrayReader<El> entries = work.findAll(cls("entry"));
        for (int i = 0; i < entries.getLength(); i++) {
            El strip = entries.get(i).find(cls("strip"));
            JSArrayReader<El> dots = entries.get(i).findAll(cls("dots").then(tag("span")));
            strip.addEventListener("scroll", e -> mark(strip, dots));
        }
    }

    /** Shows the previews of one project and softens the others. */
    private void highlight() {
        int active = hovered != NO_PROJECT ? hovered : focused;
        for (int i = 0; i < rows.getLength(); i++) {
            Browser.show(rows.get(i), "active", i == active);
            Browser.show(rows.get(i), "muted", active != NO_PROJECT && i != active);
        }
    }

    /** Marks the dot of the picture that the strip has stopped at. */
    private static void mark(El strip, JSArrayReader<El> dots) {
        long current = Math.round(strip.scrollLeft() / (strip.find(cls("slide")).offsetWidth() + STRIP_GAP));
        for (int i = 0; i < dots.getLength(); i++) {
            Browser.show(dots.get(i), "on", i == current);
        }
    }
}
