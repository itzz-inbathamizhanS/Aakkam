package portfolio.build;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Writes card-print.html, the design printed on the ID card. A picture of that
 * page, 900 x 1320 at twice the size, is static/assets/badge-artwork.png.
 */
public final class CardPrint {
    private static final String HTML = """
            <!doctype html>
            <meta charset="utf-8">
            <title>ID card print</title>
            <style>
            @font-face { font-family: K; src: url(${fonts}/PPKyoto-Regular.woff); font-weight: 400; }
            @font-face { font-family: K; src: url(${fonts}/PPKyoto-RegularItalic.woff); font-style: italic; }
            @font-face { font-family: K; src: url(${fonts}/PPKyoto-Medium.woff); font-weight: 500; }
            @font-face { font-family: Besley; src: url(${fonts}/besley-latin-400-normal.woff2); font-weight: 400; }
            @font-face { font-family: Besley; src: url(${fonts}/besley-latin-400-italic.woff2); font-style: italic; }
            @font-face { font-family: Besley; src: url(${fonts}/besley-latin-500-normal.woff2); font-weight: 500; }
            body {
                margin: 0;
                position: relative;
                width: 900px;
                height: 1320px;
                background: #fcfcfc;
                font: 400 47px K, Besley, Georgia, serif;
                color: #111;
                letter-spacing: -.02em;
            }
            div { position: absolute; left: 70px; line-height: 1; white-space: nowrap; }
            .first { top: 42px; left: 62px; font-weight: 500; font-size: 285px; letter-spacing: -.04em; color: #0a0a0a; }
            .second { top: 262px; left: 66px; font-weight: 500; font-size: 146px; letter-spacing: -.035em; color: #1400ff; }
            .italic { font-style: italic; }
            .pill {
                left: 68px;
                box-sizing: border-box;
                height: 78px;
                padding: 14px 32px 0;
                border-radius: 99px;
                color: #fff;
                font-weight: 500;
                font-size: 46px;
            }
            </style>
            <div class="first">Inba</div>
            <div class="second">thamizhan</div>
            <div class="italic" style="top: 795px">Currently</div>
            <div style="top: 880px">B.Tech CSE, 3rd year @ KARE</div>
            <div class="italic" style="top: 990px">Previously at</div>
            <div class="pill" style="top: 1078px; background: #0a0a0a">RGreen Technologies</div>
            <div class="pill" style="top: 1174px; background: #28503c">KARE ACM-W</div>
            """;

    private CardPrint() {
    }

    /** Takes the folder with the pictures and fonts, and the folder to write into. */
    public static void main(String[] args) throws IOException {
        Path fonts = Path.of(args[0], "fonts").toAbsolutePath().normalize();
        Path folder = Path.of(args[1]).toAbsolutePath().normalize();
        Files.createDirectories(folder);
        Path page = folder.resolve("card-print.html");
        Files.writeString(page, HTML.replace("${fonts}", fonts.toUri().toString().replaceAll("/$", "")));
        System.out.println("Wrote " + page);
    }
}
