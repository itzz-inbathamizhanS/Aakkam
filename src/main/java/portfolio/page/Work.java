package portfolio.page;

import java.util.stream.Collectors;
import org.teavm.jso.core.JSArrayReader;
import portfolio.content.Project;
import portfolio.content.Project.Fact;
import portfolio.content.Project.Picture;
import portfolio.content.Project.Preview;
import portfolio.content.Projects;
import portfolio.web.Browser;
import portfolio.web.El;

/** The large projects: rows with previews on hover, or swipeable strips on phones. */
public final class Work {
    /** Space between two pictures of a strip; the same number is in the styles. */
    private static final int STRIP_GAP = 8;
    private static final int NONE = -1;

    static final String CSS = """
            .work {
                padding: 104px 0 136px;
                overflow: clip;
                scroll-margin-top: 48px;

                .project {
                    position: relative;
                    display: flex;
                    align-items: center;
                    min-height: 280px;
                    border-top: 1px solid #eaeaea;
                    padding: 40px var(--page-gutter);
                    isolation: isolate;
                }
                .project::before {
                    content: '';
                    position: absolute;
                    inset: 0;
                    background: white;
                    opacity: 0;
                    z-index: -1;
                    transition: opacity 180ms ease;
                }
                .project.active { z-index: 10; }
                .project.active::before { opacity: 1; }
                .label { position: relative; width: 340px; max-width: 100%; }
                .copy { padding: 8px 0; transition: opacity 180ms ease, filter 180ms ease; }
                h2 { font-size: 48px; line-height: 1.2; letter-spacing: -.02em; margin-bottom: 16px; }
                p { font-size: 16px; line-height: 1.28; letter-spacing: -.02em; }
                p + p { margin-top: 12px; }
                .date { opacity: .5; }
                .muted .copy { opacity: .35; filter: blur(4px); }
                .previews {
                    position: absolute;
                    z-index: 20;
                    left: calc(var(--page-gutter) + 376px);
                    right: var(--page-gutter);
                    top: 50%;
                    height: 190px;
                    transform: translateY(-50%);
                    pointer-events: none;
                }
                .preview {
                    position: absolute;
                    width: 250px;
                    height: 190px;
                    object-fit: cover;
                    background: #fff;
                    background-clip: padding-box;
                    border: 1px solid rgb(0 0 0 / .1);
                    border-radius: 4px;
                    opacity: 0;
                    transform: translateY(64px) rotate(0) scale(.95);
                    transition: transform 250ms var(--ease-out), opacity 160ms ease;
                }
                .fact {
                    display: flex;
                    flex-direction: column;
                    justify-content: space-between;
                    padding: 18px;
                    background: var(--fact) !important;
                    color: #fff;
                    text-align: left;
                    line-height: 1.25;
                    letter-spacing: -.02em;
                }
                .fact b { font-size: 56px; font-weight: 500; line-height: 1; }
                .preview-0 { right: calc(2 * max(0px, min(225px, (100% - 250px) / 2))); top: 0; }
                .preview-1 { right: max(0px, min(225px, (100% - 250px) / 2)); top: 8px; }
                .preview-2 { right: 0; top: 8px; }
                .active .preview { opacity: 1; }
                .active .preview-0 { transform: translateY(0) rotate(-8deg); }
                .active .preview-1 { transform: translateY(0) rotate(10deg); transition-delay: 35ms; }
                .active .preview-2 { transform: translateY(0) rotate(-7.2deg); transition-delay: 70ms; }
                .project:focus-visible { outline-offset: -5px; }
                .project:focus-visible .preview { transition: none; }
                @media (prefers-reduced-motion: reduce) {
                    .preview { transition: opacity 160ms ease; transform: none !important; }
                    .active .preview { transition-delay: 0ms; }
                }
                .entry { display: none; }

                @media (max-width: 700px) {
                    & { padding: 24px 0 40px; }
                    .project { display: none; }
                    .entry { display: block; padding: 40px 0 44px; border-top: 1px solid #eaeaea; }
                    .entry:last-child { border-bottom: 1px solid #eaeaea; }
                    header {
                        display: flex;
                        align-items: baseline;
                        justify-content: space-between;
                        gap: 16px;
                        padding: 0 24px;
                        margin-bottom: 20px;
                    }
                    h2 { font-size: 32px; margin-bottom: 0; }
                    .date { white-space: nowrap; }
                    .strip {
                        display: flex;
                        gap: 8px;
                        overflow-x: auto;
                        scroll-snap-type: x mandatory;
                        scroll-padding-inline: 24px;
                        padding: 0 24px;
                        overscroll-behavior-x: contain;
                        scrollbar-width: none;
                    }
                    .strip::-webkit-scrollbar { display: none; }
                    .slide {
                        flex: 0 0 calc(100% - 56px);
                        scroll-snap-align: start;
                        -webkit-tap-highlight-color: transparent;
                    }
                    .slide :is(img, .fact) { width: 100%; aspect-ratio: 890 / 676; border-radius: 4px; }
                    .slide img {
                        display: block;
                        height: auto;
                        object-fit: cover;
                        background: #fff;
                        background-clip: padding-box;
                        border: 1px solid rgb(0 0 0 / .1);
                    }
                    .dots { display: flex; gap: 6px; padding: 14px 24px 0; }
                    .dots span {
                        width: 6px;
                        height: 6px;
                        border-radius: 999px;
                        background: #080808;
                        opacity: .15;
                        transition: opacity 200ms ease, width 250ms var(--ease-out);
                    }
                    .dots .on { width: 16px; opacity: .8; }
                    .description { padding: 0 24px; margin-top: 20px; line-height: 1.38; }
                    .read {
                        display: inline-flex;
                        align-items: center;
                        gap: 6px;
                        margin: 16px 24px 0;
                        padding: 8px 14px 9px;
                        border-radius: 999px;
                        background: #080808;
                        color: #fff;
                        font-size: 15px;
                        letter-spacing: -.01em;
                        transition: transform 160ms var(--ease-out);
                    }
                    .read:active { transform: scale(.97); }
                }
                @media (max-width: 700px) and (prefers-reduced-motion: reduce) {
                    .dots span { transition: none; }
                }
            }
            """;

    private JSArrayReader<El> rows;
    private int hovered = NONE;
    private int focused = NONE;

    private Work() {
    }

    /** Phones can't hover, so every project is there twice and the styles show one kind. */
    static String html() {
        return "<section class=\"work\" id=\"work\" aria-label=\"Selected work\">\n"
                + Projects.ALL.stream().map(Work::row).collect(Collectors.joining("\n")) + "\n"
                + Projects.ALL.stream().map(Work::entry).collect(Collectors.joining("\n"))
                + "\n</section>";
    }

    private static String row(Project project) {
        StringBuilder previews = new StringBuilder();
        for (int i = 0; i < project.previews().size(); i++) {
            previews.append(preview(project.previews().get(i), "preview preview-" + i, ""));
        }
        return """
                <a class="project" href="${link}" target="_blank" rel="noopener">
                <div class="label"><div class="copy">
                <h2>${name}</h2>
                <p>${description}</p>
                <p class="date">${date}</p>
                </div></div>
                <div class="previews" aria-hidden="true">${previews}</div>
                </a>""".replace("${previews}", previews).transform(html -> fill(html, project));
    }

    private static String entry(Project project) {
        StringBuilder slides = new StringBuilder();
        StringBuilder dots = new StringBuilder();
        for (int i = 0; i < project.previews().size(); i++) {
            String alt = i == 0 ? project.name() + " preview" : "";
            slides.append("<a class=\"slide\" href=\"${link}\" target=\"_blank\" rel=\"noopener\" tabindex=\"-1\" aria-hidden=\"")
                    .append(i > 0).append("\">")
                    .append(preview(project.previews().get(i), "", alt)).append("</a>");
            dots.append(i == 0 ? "<span class=\"on\"></span>" : "<span></span>");
        }
        return """
                <article class="entry" aria-labelledby="${slug}-title">
                <header>
                <h2 id="${slug}-title"><a href="${link}" target="_blank" rel="noopener">${name}</a></h2>
                <p class="date">${date}</p>
                </header>
                <div class="strip">${slides}</div>
                <div class="dots" aria-hidden="true">${dots}</div>
                <p class="description">${description}</p>
                <a class="read" href="${link}" target="_blank" rel="noopener">See the project <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M5 12h14M13 6l6 6-6 6"/></svg></a>
                </article>""".replace("${slides}", slides).replace("${dots}", dots)
                .transform(html -> fill(html, project));
    }

    private static String fill(String html, Project project) {
        return html.replace("${link}", Page.text(project.link()))
                .replace("${slug}", project.slug())
                .replace("${name}", Page.text(project.name()))
                .replace("${date}", Page.text(project.date()))
                .replace("${description}", Page.text(project.description()));
    }

    private static String preview(Preview preview, String className, String alt) {
        if (preview instanceof Fact fact) {
            return "<div class=\"%s\" style=\"--fact: %s\"><b>%s</b><span>%s</span></div>".formatted(
                    ("fact " + className).strip(), fact.color(), Page.text(fact.big()), Page.text(fact.small()));
        }
        String classes = className.isEmpty() ? "" : " class=\"" + className + "\"";
        return "<img%s src=\"%s\" alt=\"%s\" width=\"890\" height=\"676\" loading=\"lazy\" decoding=\"async\">"
                .formatted(classes, Page.text(((Picture) preview).file()), Page.text(alt));
    }

    public static void start() {
        new Work().listen();
    }

    private void listen() {
        El work = Browser.find(".work");
        rows = work.findAll(".project");
        for (int i = 0; i < rows.getLength(); i++) {
            int index = i;
            El row = rows.get(i);
            row.addEventListener("pointerenter", e -> {
                if (Browser.matches("(hover: hover) and (pointer: fine)")) {
                    hovered = index;
                    highlight();
                }
            });
            row.addEventListener("pointerleave", e -> {
                hovered = NONE;
                highlight();
            });
            row.addEventListener("focus", e -> {
                focused = index;
                highlight();
            });
            row.addEventListener("blur", e -> {
                focused = NONE;
                highlight();
            });
        }
        JSArrayReader<El> entries = work.findAll(".entry");
        for (int i = 0; i < entries.getLength(); i++) {
            El strip = entries.get(i).find(".strip");
            JSArrayReader<El> dots = entries.get(i).findAll(".dots span");
            strip.addEventListener("scroll", e -> mark(strip, dots));
        }
    }

    /** Shows the previews of one project and softens the others. */
    private void highlight() {
        int active = hovered != NONE ? hovered : focused;
        for (int i = 0; i < rows.getLength(); i++) {
            Browser.show(rows.get(i), "active", i == active);
            Browser.show(rows.get(i), "muted", active != NONE && i != active);
        }
    }

    /** Marks the dot of the picture that the strip has stopped at. */
    private static void mark(El strip, JSArrayReader<El> dots) {
        long current = Math.round(strip.scrollLeft() / (strip.find(".slide").offsetWidth() + STRIP_GAP));
        for (int i = 0; i < dots.getLength(); i++) {
            Browser.show(dots.get(i), "on", i == current);
        }
    }
}
