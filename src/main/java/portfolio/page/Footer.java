package portfolio.page;

/** The closing words and the contact links. */
public final class Footer {
    private Footer() {
    }

    static final String CSS = """
            .footer {
                display: flex;
                flex-wrap: wrap;
                justify-content: space-between;
                align-items: flex-start;
                gap: 64px;
                padding: 88px var(--page-gutter) 96px;
                background: #fafafa;

                h2 { font-weight: 400; font-size: 48px; line-height: 1.22; letter-spacing: -.02em; }
                p {
                    width: max-content;
                    max-width: 100%;
                    padding-top: 18px;
                    font-weight: 400;
                    font-size: 16px;
                    line-height: 1.55;
                }
                .contact-line { display: block; white-space: nowrap; }
                /* The link itself stays still while its pill moves. The padding makes it
                   easier to hit, and the negative margin keeps the line spacing. */
                .social {
                    display: inline-block;
                    position: relative;
                    padding: 4px 3px;
                    margin: -4px -3px;
                    line-height: 1.2;
                    border-radius: 999px;
                    white-space: nowrap;
                }
                .social-pill {
                    display: inline-block;
                    padding: 1px 9px 2px;
                    border-radius: 999px;
                    color: #fff;
                    pointer-events: none;
                    transform-origin: center;
                    transition: transform 180ms var(--ease-out), opacity 180ms ease;
                }
                .linkedin { background: #1400ff; }
                .github { background: #000; }
                .email { background: #f3742b; }
                .social:focus-visible { outline-offset: 3px; }
                @media (hover: hover) and (pointer: fine) {
                    .social:hover .social-pill { transform: scale(.95) rotate(-1deg); opacity: .85; }
                }
                @media (prefers-reduced-motion: reduce) {
                    .social-pill { transition: opacity 180ms ease; }
                    .social:hover .social-pill { transform: none; }
                }
                @media (max-width: 600px) {
                    & { padding: 56px 24px 64px; gap: 32px; }
                    h2 { font-size: 32px; line-height: 1.2; max-width: 100%; text-wrap: balance; }
                    h2 br { display: none; }
                    p { width: 100%; padding-top: 0; }
                    .contact-line { display: inline; white-space: normal; }
                }
            }
            """;

    static String html() {
        return """
                <footer class="footer">
                <h2>If it is meant to be, <br>it will happen</h2>
                <p>
                <span class="contact-line">I build security tools, most of them with my team,</span>
                <span class="contact-line">Iravora Void. Find me on %s or %s,</span>
                <span class="contact-line">or send me an email at %s.</span>
                </p>
                </footer>""".formatted(
                profile("https://www.linkedin.com/in/inbathamizhans", "linkedin", "LinkedIn"),
                profile("https://github.com/itzz-inbathamizhanS", "github", "GitHub"),
                "<a class=\"social\" href=\"mailto:itzz.inba05@gmail.com\">"
                        + "<span class=\"social-pill email\">itzz.inba05@gmail.com</span></a>");
    }

    private static String profile(String link, String style, String name) {
        return "<a class=\"social\" href=\"%s\" target=\"_blank\" rel=\"noopener noreferrer\"><span class=\"social-pill %s\">%s</span></a>"
                .formatted(link, style, name);
    }
}
