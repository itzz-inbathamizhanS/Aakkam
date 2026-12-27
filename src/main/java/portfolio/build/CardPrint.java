package portfolio.build;

import static portfolio.css.Length.ZERO;
import static portfolio.css.PageKeyword.*;
import static portfolio.css.Properties.*;
import static portfolio.css.Rule.*;
import static portfolio.css.Selector.*;
import static portfolio.css.Values.*;
import static portfolio.html.Attributes.*;
import static portfolio.html.Html.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import portfolio.css.Rule;
import portfolio.html.Node;

/**
 * Writes card-print.html, the design printed on the ID card. A picture of that
 * page, 900 x 1320 at twice the size, is static/assets/badge-artwork.png.
 */
public final class CardPrint {
    private CardPrint() {
    }

    private static List<Rule> styles(String fonts) {
        return List.of(
                fontFace(fontFamily(named("K")), src(url(fonts + "/PPKyoto-Regular.woff")), fontWeight(400)),
                fontFace(fontFamily(named("K")), src(url(fonts + "/PPKyoto-RegularItalic.woff")), fontStyle(ITALIC)),
                fontFace(fontFamily(named("K")), src(url(fonts + "/PPKyoto-Medium.woff")), fontWeight(500)),
                fontFace(fontFamily(named("Besley")), src(url(fonts + "/besley-latin-400-normal.woff2")),
                        fontWeight(400)),
                fontFace(fontFamily(named("Besley")), src(url(fonts + "/besley-latin-400-italic.woff2")),
                        fontStyle(ITALIC)),
                fontFace(fontFamily(named("Besley")), src(url(fonts + "/besley-latin-500-normal.woff2")),
                        fontWeight(500)),
                fontFace(fontFamily(named("Tamil")), src(url(fonts + "/noto-serif-tamil-name-600.woff2")),
                        fontWeight(600)),
                rule(tag("body"),
                        margin(ZERO),
                        position(RELATIVE),
                        width(px(900)),
                        height(px(1320)),
                        background(hex(0xfcfcfc)),
                        font(400, px(42.3), named("K"), named("Besley"), named("Georgia"), SERIF),
                        color(hex(0x111111)),
                        letterSpacing(em(-.02))),
                rule(tag("div"), position(ABSOLUTE), left(px(268)), lineHeight(1), whiteSpace(NOWRAP)),
                rule(cls("name"),
                        top(px(1252)),
                        left(px(20)),
                        transform(rotate(deg(-90))),
                        transformOrigin(ZERO, ZERO),
                        fontWeight(500),
                        fontSize(px(150)),
                        letterSpacing(em(-.035)),
                        color(hex(0x0a0a0a))),
                rule(cls("initial"), color(hex(0x1400ff))),
                rule(cls("tamil"),
                        left(px(262)),
                        fontFamily(named("Tamil")),
                        fontWeight(600),
                        fontSize(px(128)),
                        lineHeight(1.3),
                        letterSpacing(em(-.035)),
                        color(hex(0x1400ff))),
                rule(cls("italic"), fontStyle(ITALIC)),
                rule(cls("pill"),
                        left(px(266)),
                        boxSizing(BORDER_BOX),
                        height(px(78)),
                        padding(px(14), px(32), ZERO),
                        borderRadius(px(99)),
                        color(hex(0xffffff)),
                        fontWeight(500),
                        fontSize(px(41.4))));
    }

    /** Takes the folder with the pictures and fonts, and the folder to write into. */
    public static void main(String[] args) throws IOException {
        Path fonts = Path.of(args[0], "fonts").toAbsolutePath().normalize();
        Path folder = Path.of(args[1]).toAbsolutePath().normalize();
        Files.createDirectories(folder);
        Path page = folder.resolve("card-print.html");
        Files.writeString(page, design(styles(fonts.toUri().toString().replaceAll("/$", ""))));
        System.out.println("Wrote " + page);
    }

    private static String design(List<Rule> rules) {
        return document(html(
                head(
                        charset("utf-8"),
                        title(text("ID card print")),
                        styleSheet(rules.stream())),
                body(
                        div(className("name"), text("Inbathamizhan "), span(className("initial"), text("S"))),
                        div(className("tamil"), style(top(px(50))), text("இன்பத்")),
                        div(className("tamil"), style(top(px(205))), text("தமிழன்")),
                        div(className("italic"), style(top(px(795))), text("Currently")),
                        div(style(top(px(880))), text("B.Tech CSE, 3rd year @ KARE")),
                        div(className("italic"), style(top(px(990))), text("Previously at")),
                        pill(1078, 0x0a0a0a, "RGreen Technologies"),
                        pill(1174, 0x28503c, "KARE ACM-W"))));
    }

    private static Node pill(int top, int color, String words) {
        return div(className("pill"), style(top(px(top)), background(hex(color))),
                text(words));
    }
}
