package portfolio.page;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.stream.Collectors;
import org.teavm.jso.browser.Window;
import org.teavm.jso.core.JSArrayReader;
import org.teavm.jso.dom.events.EventListener;
import portfolio.content.Profile;
import portfolio.web.Browser;
import portfolio.web.El;
import portfolio.web.Pointer;

/**
 * The About panel. It slides in from the left, or on phones up from the bottom,
 * where its header can also be dragged down to close it.
 */
public final class About {
    private static final int NO_POINTER = -1;

    static final String CSS = """
            /* overflow: clip, not hidden. Opening moves the focus inside, and hidden
               content can still be scrolled to reach it. */
            .about {
                --ease-drawer: cubic-bezier(.32, .72, 0, 1);
                position: fixed;
                inset: 0;
                width: 100vw;
                height: 100dvh;
                max-width: none;
                max-height: none;
                margin: 0;
                padding: 0;
                border: 0;
                overflow: clip;
                background-color: rgb(0 0 0 / 0);
                transition: background-color .4s ease;

                &.shown { background-color: rgb(0 0 0 / .12); }
                &::backdrop { background: none; }
                /* The three parts spread over the full height, so the last list sits at
                   the bottom; on short screens they stack and scroll. */
                .panel {
                    position: absolute;
                    top: 0;
                    left: 0;
                    bottom: 0;
                    display: flex;
                    flex-direction: column;
                    width: min(520px, 100vw);
                    padding: clamp(32px, 5vh, 56px) 56px;
                    overflow-y: auto;
                    overscroll-behavior: contain;
                    background: #fff;
                    font-weight: 400;
                    transform: translateX(-100%);
                    transition: transform .45s var(--ease-out);
                }
                &.shown .panel { transform: none; }
                .body {
                    flex: 1;
                    display: flex;
                    flex-direction: column;
                    justify-content: space-between;
                    gap: clamp(24px, 4vh, 40px);
                }
                .grab { display: none; }
                header { display: flex; align-items: flex-start; justify-content: space-between; margin-bottom: 32px; }
                h2 { font-size: 48px; font-weight: 400; line-height: 1.1; letter-spacing: -.02em; }
                .close {
                    display: grid;
                    place-items: center;
                    width: 40px;
                    height: 40px;
                    margin: 2px -8px 0 0;
                    padding: 0;
                    border: 0;
                    border-radius: 999px;
                    background: none;
                    color: #080808;
                    cursor: pointer;
                    transition: background .15s ease;
                }
                .close:hover { background: #f2f1f4; }
                .close:focus-visible { outline: 2px solid #7950ef; outline-offset: 2px; }
                .bio p { font-size: 16px; line-height: 1.6; color: #5b5864; text-wrap: pretty; }
                .bio p + p { margin-top: 16px; }
                h3 { font-size: 16px; font-weight: 500; margin: 0 0 4px; }
                .experience { list-style: none; margin: 0; padding: 0; }
                .experience li {
                    display: grid;
                    grid-template-columns: 136px 1fr;
                    gap: 2px 16px;
                    padding: 14px 0;
                    border-bottom: 1px solid #eceaf0;
                    font-size: 15px;
                    line-height: 1.4;
                }
                .years { grid-row: 1 / 3; color: #77747f; font-variant-numeric: tabular-nums; }
                .company { color: #080808; }
                .role { grid-column: 2; color: #77747f; }
                .certifications li { display: block; }

                /* Phones: a bottom sheet with a quick start and a long, soft landing,
                   for opening, closing and settling after a drag. */
                @media (max-width: 700px) {
                    & { transition: background-color 500ms var(--ease-drawer); }
                    &.shown { background-color: rgb(0 0 0 / .18); }
                    .panel {
                        top: auto;
                        right: 0;
                        width: auto;
                        max-height: calc(100dvh - 48px);
                        padding: 0;
                        overflow: visible;
                        border-radius: 16px 16px 0 0;
                        box-shadow: 0 -8px 32px rgb(0 0 0 / .08);
                        transform: translateY(100%);
                        transition: transform 500ms var(--ease-drawer);
                        will-change: transform;
                    }
                    /* White below the sheet, so pulling it up never shows a gap. */
                    .panel::after {
                        content: '';
                        position: absolute;
                        top: 100%;
                        left: 0;
                        right: 0;
                        height: 120px;
                        background: #fff;
                    }
                    &.shown .panel { transform: translateY(0); }
                    .drag { touch-action: none; user-select: none; -webkit-user-select: none; }
                    .grab { display: grid; place-items: center; height: 28px; }
                    .grab span { width: 36px; height: 5px; border-radius: 999px; background: #dcdae0; }
                    header { align-items: center; margin-bottom: 0; padding: 0 24px 16px; }
                    h2 { font-size: 38px; }
                    .close { margin: 0 -8px 0 0; }
                    .body {
                        flex: 1 1 auto;
                        min-height: 0;
                        justify-content: flex-start;
                        gap: 28px;
                        padding: 0 24px max(32px, env(safe-area-inset-bottom));
                        overflow-y: auto;
                        overscroll-behavior: contain;
                    }
                    .experience li { grid-template-columns: 112px 1fr; gap: 2px 12px; font-size: 14px; }
                }
                @media (prefers-reduced-motion: reduce) {
                    &, .panel { transition: none; }
                }
                /* Reduced motion on phones: the sheet fades in where it is. */
                @media (max-width: 700px) and (prefers-reduced-motion: reduce) {
                    & { transition: background-color 200ms ease; }
                    .panel { opacity: 0; transition: opacity 200ms ease; }
                    .panel, &.shown .panel { transform: none; }
                    &.shown .panel { opacity: 1; }
                }
            }
            """;

    private final El dialog = Browser.find(".about");
    private final El panel = dialog.find(".panel");
    private boolean open;
    private int closing;

    private int pointer = NO_POINTER;
    private double startY;
    private double offset;
    private final Deque<Sample> samples = new ArrayDeque<>();

    /** Where the finger was, and when. */
    private record Sample(double y, double time) {
    }

    private About() {
    }

    static String html() {
        String jobs = Profile.EXPERIENCE.stream().map(job -> """
                <li>
                <span class="years">%s</span>
                <span class="company">%s</span>
                <span class="role">%s</span>
                </li>""".formatted(Page.text(job.years()), Page.text(job.company()), Page.text(job.role())))
                .collect(Collectors.joining("\n"));
        String certifications = Profile.CERTIFICATIONS.stream()
                .map(name -> "<li>" + Page.text(name) + "</li>")
                .collect(Collectors.joining("\n"));
        return """
                <dialog class="about" aria-labelledby="about-title">
                <div class="panel">
                <div class="drag">
                <div class="grab" aria-hidden="true"><span></span></div>
                <header>
                <h2 id="about-title">About</h2>
                <button type="button" class="close" aria-label="Close"><svg viewBox="0 0 24 24" width="24" height="24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" aria-hidden="true"><path d="M18 6 6 18M6 6l12 12"/></svg></button>
                </header>
                </div>
                <div class="body">
                <div class="bio">
                <p>I am Inbathamizhan S, a 3rd-year B.Tech CSE student at KARE, Madurai. I build security tools, most of them with my team, Iravora Void.</p>
                </div>
                <section aria-labelledby="experience-title">
                <h3 id="experience-title">Experience</h3>
                <ol class="experience">
                %s
                </ol>
                </section>
                <section aria-labelledby="certifications-title">
                <h3 id="certifications-title">Certifications</h3>
                <ul class="experience certifications">
                %s
                </ul>
                </section>
                </div>
                </div>
                </dialog>""".formatted(jobs, certifications);
    }

    public static void start() {
        new About().listen();
    }

    private void listen() {
        JSArrayReader<El> buttons = Browser.find(".hero").findAll(".more");
        for (int i = 0; i < buttons.getLength(); i++) {
            buttons.get(i).addEventListener("click", e -> open());
        }
        dialog.addEventListener("cancel", e -> {
            e.preventDefault();
            close();
        });
        dialog.addEventListener("click", e -> {
            if (e.getTarget() == dialog) {
                close();
            }
        });
        panel.addEventListener("transitionend", e -> {
            if (e.getTarget() == panel) {
                finishClosing();
            }
        });

        El closeButton = dialog.find(".close");
        closeButton.addEventListener("click", e -> close());
        // Pressing the button must not start a drag.
        closeButton.addEventListener("pointerdown", e -> e.stopPropagation());

        El handle = dialog.find(".drag");
        handle.addEventListener("pointerdown", (EventListener<Pointer>) e -> grab(handle, e));
        handle.addEventListener("pointermove", (EventListener<Pointer>) this::drag);
        handle.addEventListener("pointerup", (EventListener<Pointer>) this::release);
        handle.addEventListener("pointercancel", (EventListener<Pointer>) this::release);
    }

    private void open() {
        if (open || dialog.isOpen()) {
            return;
        }
        open = true;
        dialog.showModal();
        Browser.find("html").style().setProperty("overflow", "hidden");
        // Makes the browser settle the closed position, so there is one to slide from.
        panel.rect();
        Window.requestAnimationFrame(time -> Browser.show(dialog, "shown", open));
    }

    /** Slides the panel out; the dialog itself closes once that has finished. */
    private void close() {
        if (!open) {
            return;
        }
        open = false;
        Browser.show(dialog, "shown", false);
        if (Browser.reducedMotion()) {
            finishClosing();
        } else {
            // In case the slide never runs, for example in a background tab.
            closing = Window.setTimeout(this::finishClosing, 600);
        }
    }

    private void finishClosing() {
        if (open || !dialog.isOpen()) {
            return;
        }
        Window.clearTimeout(closing);
        dialog.close();
        Browser.find("html").style().removeProperty("overflow");
    }

    private void grab(El handle, Pointer e) {
        if (pointer != NO_POINTER || e.button() > 0 || !Browser.phone()) {
            return;
        }
        pointer = e.id();
        startY = e.y();
        offset = 0;
        samples.clear();
        samples.add(new Sample(e.y(), e.time()));
        handle.setPointerCapture(pointer);
        panel.style().setProperty("transition", "none");
        dialog.style().setProperty("transition", "none");
    }

    /** The sheet follows the finger down, and resists more and more when pulled up. */
    private void drag(Pointer e) {
        if (e.id() != pointer) {
            return;
        }
        samples.add(new Sample(e.y(), e.time()));
        while (samples.size() > 2 && e.time() - samples.getFirst().time() > 100) {
            samples.removeFirst();
        }
        double distance = e.y() - startY;
        offset = distance >= 0 ? distance : -6 * Math.sqrt(-distance);
        double shade = .18 * (1 - Math.max(offset, 0) / panel.offsetHeight());
        panel.style().setProperty("transform", "translateY(" + offset + "px)");
        dialog.style().setProperty("background-color", "rgb(0 0 0 / " + Math.round(shade * 1000) / 1000.0 + ")");
    }

    /**
     * Past a quarter of its height, or on a flick, the sheet closes; otherwise it
     * settles back. Clearing the inline styles lets the normal transition carry on
     * from wherever the finger let go.
     */
    private void release(Pointer e) {
        if (e.id() != pointer) {
            return;
        }
        pointer = NO_POINTER;
        panel.style().removeProperty("transition");
        panel.style().removeProperty("transform");
        dialog.style().removeProperty("transition");
        dialog.style().removeProperty("background-color");
        if (offset > panel.offsetHeight() / 4.0 || (offset > 0 && flickSpeed(e.time()) > .4)) {
            close();
        }
    }

    /** Speed over the last tenth of a second, in px/ms. A drag that has stopped is no flick. */
    private double flickSpeed(double now) {
        Sample first = samples.getFirst();
        Sample last = samples.getLast();
        return now - last.time() > 100 ? 0 : (last.y() - first.y()) / Math.max(last.time() - first.time(), 1);
    }
}
