package portfolio.page;

import portfolio.web.Browser;

/** The first screen: a short introduction, the big name and the ID card. */
public final class Hero {
    private Hero() {
    }

    static final String CSS = """
            .hero {
                position: relative;
                width: 100%;
                height: 100vh;
                background: #fff;
                overflow: hidden;

                .intro, .education {
                    position: absolute;
                    top: 100px;
                    font-size: 1rem;
                    line-height: 1.25;
                    letter-spacing: -.02em;
                    z-index: 3;
                    pointer-events: none;
                }
                .intro { left: var(--page-gutter); }
                .education { right: var(--page-gutter); text-align: right; }
                .more {
                    pointer-events: auto;
                    padding: 0;
                    border: 0;
                    background: none;
                    color: #8a8792;
                    font: inherit;
                    text-decoration: underline;
                    text-decoration-thickness: 1px;
                    text-underline-offset: 3px;
                    cursor: pointer;
                    transition: color .15s ease;
                }
                .more:hover { color: #080808; }
                .more:focus-visible { outline: 2px solid #7950ef; outline-offset: 3px; border-radius: 2px; }
                h1 {
                    position: absolute;
                    left: -.6vw;
                    bottom: 3vw;
                    font-size: var(--name-size);
                    line-height: 1;
                    letter-spacing: -.035em;
                    white-space: nowrap;
                }

                /* The still sits exactly where the 3D camera frames the card: its size
                   follows the height of the screen, and it is centred across. */
                .badge { position: absolute; inset: 0; z-index: 2; container-type: size; }
                .badge canvas { width: 100%; height: 100%; display: block; touch-action: pan-y; }
                .badge picture { display: contents; }
                .still {
                    position: absolute;
                    top: 0;
                    left: calc(50% - 15.6cqh);
                    width: 35.2cqh;
                    height: 88.4cqh;
                    pointer-events: none;
                    user-select: none;
                    -webkit-user-select: none;
                }
                .hidden { visibility: hidden; }
                .lanyard, .lanyard-copy { display: none; }

                @media (max-width: 700px) {
                    /* svh: sized to the screen with the browser's toolbars showing, so
                       the copy is never under them on first load. */
                    & {
                        display: flex;
                        flex-direction: column;
                        height: 100svh;
                        min-height: 520px;
                        padding: 0 24px max(36px, env(safe-area-inset-bottom));
                    }
                    /* The card already shows the name, so the heading and the desktop
                       copy step aside; the heading stays for screen readers. */
                    .intro, .education, .badge { display: none; }
                    h1 { position: absolute; width: 1px; height: 1px; overflow: hidden; clip-path: inset(50%); }
                    /* The copy takes its height and the card gets what is left above it,
                       so a short screen has a smaller card, not one hanging into the text. */
                    .lanyard {
                        display: block;
                        flex: 1 1 0;
                        min-height: 0;
                        align-self: center;
                        width: min(80vw, 340px);
                        margin-bottom: 8px;
                    }
                    .lanyard picture { display: contents; }
                    /* Pinned to the top edge, where the strap leaves the screen, and
                       swings from there. */
                    .lanyard img {
                        display: block;
                        width: 100%;
                        height: 100%;
                        object-fit: contain;
                        object-position: 50% 0;
                        transform-origin: 50% 0;
                        -webkit-tap-highlight-color: transparent;
                        user-select: none;
                        -webkit-user-select: none;
                    }
                    .lanyard-copy { display: block; position: relative; z-index: 2; }
                    .lead {
                        font-size: 28px;
                        line-height: 1.12;
                        letter-spacing: -.03em;
                        text-wrap: balance;
                        margin-bottom: 12px;
                    }
                    .meta { font-size: 16px; line-height: 1.3; letter-spacing: -.02em; color: #77747f; }
                }
            }
            """;

    /**
     * Phones and larger screens each have their own card, and the styles show one.
     * A hidden picture would still download, so each gets a blank one instead on
     * the screens that don't show it.
     */
    static String html() {
        return """
                <section class="hero" aria-label="Introduction">
                <p class="intro">A 3rd-year CSE student venturing<br>into Cybersecurity. ${more}</p>
                <p class="education">Currently studying B.Tech CSE<br>at KARE, Madurai</p>
                <h1>Inbathamizhan</h1>
                <div class="lanyard">
                <picture>
                <source media="(min-width: 701px)" srcset="${blank}">
                <img src="assets/badge-lanyard.webp" alt="Inbathamizhan S, ID badge on a lanyard" width="900" height="1997" fetchpriority="high">
                </picture>
                </div>
                <div class="lanyard-copy">
                <p class="lead">A CSE student venturing into Cybersecurity.</p>
                <p class="meta">Currently studying B.Tech CSE, 3rd year, at KARE, Madurai. ${more}</p>
                </div>
                <div class="badge">
                <picture>
                <source media="(max-width: 700px)" srcset="${blank}">
                <img class="still" src="assets/badge-still.webp" alt="Inbathamizhan S, ID badge" width="704" height="1768" fetchpriority="high" decoding="async">
                </picture>
                <canvas class="hidden" data-state="loading" aria-label="ID badge on a lanyard: Inbathamizhan S, B.Tech CSE, 3rd year at KARE. Previously at RGreen Technologies and KARE ACM-W. Drag to move it."></canvas>
                </div>
                </section>"""
                .replace("${more}", "<button type=\"button\" class=\"more\" aria-haspopup=\"dialog\">[more]</button>")
                .replace("${blank}", "data:image/gif;base64,R0lGODlhAQABAAAAACH5BAEKAAEALAAAAAABAAEAAAICTAEAOw==");
    }

    public static void start() {
        new Sway(Browser.find(".lanyard img"));
    }
}
