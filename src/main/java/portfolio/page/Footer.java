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

/** The closing words and the contact links. */
public final class Footer {
    private static final String EMAIL = "itzz.inba05@gmail.com";

    private Footer() {
    }

    static List<Rule> styles() {
        return List.of(
                rule(cls("footer"),
                        display(FLEX),
                        flexWrap(WRAP),
                        justifyContent(SPACE_BETWEEN),
                        alignItems(FLEX_START),
                        gap(px(64)),
                        padding(px(88), PAGE_GUTTER, px(96)),
                        background(hex(0xfafafa)),
                        rule(tag("h2"), fontWeight(400), fontSize(px(48)), lineHeight(1.22), letterSpacing(em(-.02))),
                        rule(tag("p"),
                                width(MAX_CONTENT),
                                maxWidth(percent(100)),
                                paddingTop(px(18)),
                                fontWeight(400),
                                fontSize(px(16)),
                                lineHeight(1.55)),
                        rule(cls("contact-line"), display(BLOCK), whiteSpace(NOWRAP)),
                        // The link itself stays still while its pill moves. The padding makes it easier to hit,
                        // and the negative margin keeps the line spacing.
                        rule(cls("social"),
                                display(INLINE_BLOCK),
                                position(RELATIVE),
                                padding(px(4), px(3)),
                                margin(px(-4), px(-3)),
                                lineHeight(1.2),
                                borderRadius(px(999)),
                                whiteSpace(NOWRAP)),
                        rule(cls("social-pill"),
                                display(INLINE_BLOCK),
                                padding(px(1), px(9), px(2)),
                                borderRadius(px(999)),
                                color(hex(0xffffff)),
                                pointerEvents(NONE),
                                transformOrigin(CENTER),
                                transition(change(TRANSFORM, ms(180), EASE_OUT), change(OPACITY, ms(180), EASE))),
                        rule(cls("linkedin"), background(hex(0x1400ff))),
                        rule(cls("github"), background(hex(0x000000))),
                        rule(cls("email"), background(hex(0xf3742b))),
                        rule(cls("social").focusVisible(), outlineOffset(px(3))),
                        media(mouse(),
                                rule(cls("social").hover().then(cls("social-pill")),
                                        transform(scale(.95), rotate(deg(-1))),
                                        opacity(.85))),
                        media(calm(),
                                rule(cls("social-pill"), transition(change(OPACITY, ms(180), EASE))),
                                rule(cls("social").hover().then(cls("social-pill")), transform(NONE))),
                        media(atMost(600),
                                rule(self(), padding(px(56), px(24), px(64)), gap(px(32))),
                                rule(tag("h2"),
                                        fontSize(px(32)),
                                        lineHeight(1.2),
                                        maxWidth(percent(100)),
                                        textWrap(BALANCE)),
                                rule(tag("h2").then(tag("br")), display(NONE)),
                                rule(tag("p"), width(percent(100)), paddingTop(ZERO)),
                                rule(cls("contact-line"), display(INLINE), whiteSpace(NORMAL)))));
    }

    /** On phones the contact lines run on as one paragraph, so there is a space after each. */
    static Node html() {
        return footer(className("footer"),
                h2(text("If it is meant to be, "), br(), text("it will happen 💖✨!!!")),
                p(
                        span(className("contact-line"), text("I build security tools, most of them with my team,")),
                        text(" "),
                        span(className("contact-line"),
                                text("Iravora Void. Find me on "),
                                profile("https://www.linkedin.com/in/inbathamizhans", "linkedin", "LinkedIn"),
                                text(" or "),
                                profile("https://github.com/itzz-inbathamizhanS", "github", "GitHub"),
                                text(",")),
                        text(" "),
                        span(className("contact-line"),
                                text("or send me an email at "),
                                a(className("social"), href("mailto:" + EMAIL), pill("email", EMAIL)),
                                text("."))));
    }

    private static Node profile(String link, String style, String name) {
        return a(className("social"), href(link), target("_blank"), rel("noopener noreferrer"), pill(style, name));
    }

    private static Node pill(String style, String words) {
        return span(className("social-pill " + style), text(words));
    }
}
