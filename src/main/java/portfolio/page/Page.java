package portfolio.page;

/** The whole page: the head, the shared styles and every section in order. */
public final class Page {
    private static final String TITLE = "Inbathamizhan S";
    private static final String DESCRIPTION =
            "A 3rd-year CSE student venturing into Cybersecurity with a growing technisoul.";

    private Page() {
    }

    // Kyoto is used only when its files are present; Besley is the free typeface.
    static final String CSS = """
            :root {
                font-family: Kyoto, Besley, Georgia, serif;
                font-weight: 500;
                color: #080808;
                background: #fafafa;
                font-synthesis: none;
                --ease-out: cubic-bezier(.23, 1, .32, 1);
                --page-gutter: clamp(32px, 8vw, 128px);
                --name-size: 13.75vw;
            }
            * { box-sizing: border-box; }
            body { margin: 0; }
            h1, h2, p { margin: 0; font-weight: 500; }
            a { color: inherit; text-decoration: none; }
            button { font: inherit; }
            ::selection { background: var(--selection, #dcd1ff); }
            a:focus-visible { outline: 2px solid #7950ef; outline-offset: 8px; }
            html { scroll-behavior: auto; }
            .skip {
                position: fixed;
                top: 16px;
                left: 16px;
                z-index: 10;
                padding: 12px;
                background: white;
                transform: translateY(-200%);
            }
            .skip:focus { transform: none; }
            """;

    /**
     * @param fontLinks  link tags that ask for the first fonts early
     * @param fontStyles font faces, and anything that depends on which fonts there are
     */
    public static String html(String fontLinks, String fontStyles) {
        return """
                <!doctype html>
                <html lang="en" data-theme="light">
                <head>
                <meta charset="utf-8">
                <meta name="viewport" content="width=device-width, initial-scale=1">
                <meta name="text-scale" content="scale">
                <title>${title}</title>
                <meta name="description" content="${description}">
                <meta property="og:type" content="website">
                <meta property="og:title" content="${title}">
                <meta property="og:description" content="${description}">
                <link rel="icon" href="data:,">
                ${fontLinks}
                <link rel="preload" as="image" href="assets/badge-still.webp" media="(min-width: 701px)" fetchpriority="high">
                <style>
                ${styles}
                </style>
                <script src="portfolio.js" defer onload="main()"></script>
                </head>
                <body>
                <a class="skip" href="#work">Skip to work</a>
                <main>
                ${main}
                </main>
                ${footer}
                ${about}
                </body>
                </html>
                """
                .replace("${title}", text(TITLE))
                .replace("${description}", text(DESCRIPTION))
                .replace("${fontLinks}", fontLinks)
                .replace("${styles}", styles(fontStyles))
                .replace("${main}", String.join("\n", Hero.html(), Work.html(), Pinboard.html()))
                .replace("${footer}", Footer.html())
                .replace("${about}", About.html());
    }

    private static String styles(String fontStyles) {
        String all = String.join("\n", CSS, fontStyles, Hero.CSS, Work.CSS, Pinboard.CSS, Footer.CSS, About.CSS);
        // Comments and indentation are for the source, not for visitors.
        return all.replaceAll("(?s)/\\*.*?\\*/", "").replaceAll("\\s*\\n\\s*", "\n").strip();
    }

    /** Makes plain words safe to put in HTML. */
    static String text(String words) {
        return words.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}
