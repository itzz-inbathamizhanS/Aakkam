package portfolio.page;

import java.util.List;
import org.teavm.jso.browser.Window;
import org.teavm.jso.dom.events.EventListener;
import org.teavm.jso.dom.events.KeyboardEvent;
import portfolio.content.Category;
import portfolio.content.Exploration;
import portfolio.content.Exploration.Spot;
import portfolio.content.Explorations;
import portfolio.web.Browser;
import portfolio.web.El;

/** The "Also built" section: cards on a pinboard that can be sorted, moved around and opened. */
public final class Pinboard {
    public static final String CSS = """
            .pinboard {
                position: relative;
                padding: 56px var(--page-gutter) 32px;
                background: #fff;
                overflow: clip;
                .head {
                    position: relative;
                    z-index: 30;
                    width: 440px;
                    max-width: 100%;
                    pointer-events: none;
                }
                h2 {
                    margin-bottom: 16px;
                    font-size: 48px;
                    line-height: 1.2;
                    letter-spacing: -.02em;
                }
                p {
                    font-size: 16px;
                    line-height: 1.65;
                    letter-spacing: -.02em;
                }
                .category {
                    display: inline-block;
                    position: relative;
                    pointer-events: auto;
                    padding: 4px 3px;
                    margin: -4px -3px;
                    border: 0;
                    border-radius: 999px;
                    background: none;
                    color: inherit;
                    font: inherit;
                    line-height: 1.2;
                    white-space: nowrap;
                    cursor: pointer;
                }
                .category-pill {
                    display: inline-block;
                    padding: 1px 9px 2px;
                    border-radius: 999px;
                    color: #fff;
                    pointer-events: none;
                    transform-origin: center;
                    transition: transform 180ms var(--ease-out), opacity 180ms ease;
                }
                .category-pill.blue { background: #1400ff; }
                .category-pill.orange { background: #f3742b; }
                .category-pill.pink { background: #ec3293; }
                .category.off .category-pill { opacity: .4; }
                .category:focus-visible {
                    outline: 2px solid #7950ef;
                    outline-offset: 3px;
                }
                @media (hover: hover) and (pointer: fine) {
                    .category:hover .category-pill { transform: scale(.95) rotate(-1deg); }
                    .category:hover:active .category-pill { transform: scale(.92) rotate(-1deg); }
                }
                .category:active .category-pill { transform: scale(.92); }
                @media (prefers-reduced-motion: reduce) {
                    .category-pill { transition: opacity 180ms ease; }
                    .category:hover .category-pill,
                    .category:active .category-pill,
                    .category:hover:active .category-pill { transform: none; }
                }

                /* The board starts at the top of the section so the heading sits on it,
                   like a note pinned among the cards. */
                .board {
                    position: relative;
                    height: var(--board-height);
                    margin: -110px 0 0;
                    padding: 0;
                    list-style: none;
                }
                /* Turns around the pin, 16px below the top edge. */
                .card {
                    position: absolute;
                    width: 280px;
                    transform-origin: 50% 16px;
                    -webkit-user-select: none;
                    user-select: none;
                    transition: filter 300ms ease;
                }
                .card.portrait { width: 170px; }
                .card.square { width: 200px; }
                /* Washed toward the white board rather than made see-through, so cards
                   that overlap at the edges don't show through each other. */
                .card.aside { filter: saturate(.3) contrast(.25) brightness(1.75) blur(1px); }
                .media {
                    position: relative;
                    display: block;
                    width: 100%;
                    padding: 0;
                    border: 0;
                    border-radius: 3px;
                    overflow: hidden;
                    background: #f1f0f3;
                    cursor: pointer;
                }
                /* A soft pulse while loading, which holds off a beat so a quick load never
                   shows it. The poster then fades in, and the video over it once it plays. */
                .media.loading::before {
                    content: '';
                    position: absolute;
                    inset: 0;
                    background: #e4e3e8;
                    opacity: 0;
                    animation: card-pulse 900ms ease-in-out 240ms infinite alternate;
                }
                .media .poster, .media video {
                    width: 100%;
                    height: 100%;
                    object-fit: cover;
                    pointer-events: none;
                    opacity: 0;
                    transition: opacity 240ms ease;
                }
                .media .poster {
                    position: absolute;
                    inset: 0;
                }
                .media video {
                    display: block;
                    position: relative;
                }
                .media .poster.ready, .media video.ready { opacity: 1; }
                .held .media, .held .pin { cursor: grabbing; }
                .viewing .media { visibility: hidden; }
                .media:focus-visible {
                    outline: 2px solid #7950ef;
                    outline-offset: 3px;
                }
                /* The middle of the picture is the hole the needle goes into. */
                .pin {
                    position: absolute;
                    left: 50%;
                    top: 16px;
                    width: 120px;
                    height: 120px;
                    margin: -60px 0 0 -60px;
                    background-size: 400% 400%;
                    background-repeat: no-repeat;
                    pointer-events: none;
                    cursor: grab;
                }
                /* The picture includes empty space and shadow. Only the plastic pin and about
                   4px around it take input, and that area follows its head as the pin lifts. */
                .pin::after {
                    content: '';
                    position: absolute;
                    left: calc(41px + 3px * var(--pin-lift));
                    top: calc(35px - 12px * var(--pin-lift));
                    width: 34px;
                    height: calc(36px + 9px * var(--pin-lift));
                    border-radius: 45%;
                    pointer-events: auto;
                }

                @media (max-width: 1100px) {
                    .board { margin-top: 20px; }
                    .card { width: 220px; }
                    .card.portrait { width: 140px; }
                    .card.square { width: 160px; }
                }
                @media (prefers-reduced-motion: reduce) {
                    .media.loading::before { animation: none; }
                }
                /* A grid rather than columns: a pin sticks out above its card, and a column
                   break would cut that part off and leave it at the foot of the last column. */
                @media (max-width: 700px) {
                    padding: 32px 24px 56px;
                    h2 {
                        margin-bottom: 12px;
                        font-size: 32px;
                    }
                    .board {
                        display: grid;
                        grid-template-columns: repeat(2, minmax(0, 1fr));
                        gap: 24px 14px;
                        align-items: center;
                        height: auto;
                        margin-top: 36px;
                    }
                    .card, .card.portrait, .card.square {
                        position: relative;
                        left: auto !important;
                        top: auto !important;
                        width: 100%;
                        transform: none !important;
                    }
                    .card.hidden { display: none; }
                }
            }
            @keyframes card-pulse {
                to { opacity: 1; }
            }
            """ + Lightbox.CSS;

    private Pinboard() {
    }

    public static String html() {
        List<Exploration> items = Explorations.ALL;
        List<Spot> spots = BoardLayout.spots(items);
        StringBuilder board = new StringBuilder();
        for (int i = 0; i < items.size(); i++) {
            board.append(card(items.get(i), spots.get(i), i + 1));
        }
        return """
                <section class="pinboard" aria-labelledby="explorations-title">
                <div class="head">
                <h2 id="explorations-title">Also built</h2>
                <p>Outside those four, I have built for %s</p>
                </div>
                <ul class="board" style="--board-height: %spx">
                %s</ul>
                </section>
                """.formatted(categories(), BoardStyle.number(BoardLayout.boardHeight(items, spots)), board)
                + Lightbox.html();
    }

    public static void start() {
        PinboardCards cards = new PinboardCards(Browser.find(".pinboard"), Explorations.ALL);
        PinboardCategories categories = new PinboardCategories(cards);
        Lightbox lightbox = new Lightbox(Browser.find(".lightbox"), cards, categories::stopLeaving);
        PinboardHand hand = new PinboardHand(cards, categories::picked, lightbox::open);
        for (int index = 0; index < cards.all.size(); index++) {
            cards.all.get(index).loadWhenNear();
            hand.watch(index);
        }
        cards.board.addEventListener("click", event -> {
            if (event.getTarget() == cards.board) {
                categories.clear();
            }
        });
        Window.current().addEventListener("keydown", (EventListener<KeyboardEvent>) event -> {
            if (event.getKey().equals("Escape") && cards.viewing == PinboardCards.NONE) {
                categories.clear();
            }
        });
    }

    private static String categories() {
        StringBuilder html = new StringBuilder();
        Category[] all = Category.values();
        for (int i = 0; i < all.length; i++) {
            html.append("<button type=\"button\" class=\"category\" aria-pressed=\"false\"><span class=\"category-pill ")
                    .append(all[i].pin()).append("\">").append(all[i].label()).append("</span></button>")
                    .append(i < all.length - 2 ? ", " : i == all.length - 2 ? ", and " : ".");
        }
        return html.toString();
    }

    private static String card(Exploration item, Spot spot, int layer) {
        return """
                <li class="card %s" style="left: %s%%; top: %spx; z-index: %d; transform: %s">\
                <button type="button" class="media" aria-label="View %s" style="box-shadow: %s; aspect-ratio: %d / %d"></button> \
                <span class="pin" aria-hidden="true" style="transform: %s; --pin-lift: 0; background-position: %s"></span></li>
                """.formatted(BoardLayout.shape(item), BoardStyle.number(spot.x()), BoardStyle.number(spot.y()), layer,
                BoardStyle.transform(0, 0, spot.angle(), 1), Page.text(item.title()), BoardStyle.shadow(0),
                item.width(), item.height(), BoardStyle.pinTransform(0, false), BoardStyle.sprite(0));
    }
}
