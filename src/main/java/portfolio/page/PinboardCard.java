package portfolio.page;

import org.teavm.jso.dom.css.CSSStyleDeclaration;
import org.teavm.jso.dom.events.Event;
import org.teavm.jso.dom.events.EventListener;
import portfolio.content.Exploration;
import portfolio.web.Browser;
import portfolio.web.El;

/** One card on the page, with its movement and its pin. Styles are written only when they change. */
final class PinboardCard {
    private static final String NEAR_SCREEN = "600px 0px";

    final Exploration item;
    final El element;
    final El media;
    final El pinElement;
    final BoardBody body;
    final PinboardPin pin = new PinboardPin(this::drawPin);
    private boolean loaded;
    private boolean aside;
    private int layer;
    private double drawnX;
    private double drawnY;
    private double drawnAngle;
    private double drawnScale = 1;
    private int drawnFrame;
    private String drawnRise = BoardStyle.pinTransform(0, false);

    PinboardCard(Exploration item, El element, double angle, int layer) {
        this.item = item;
        this.element = element;
        this.layer = layer;
        media = element.find(".media");
        pinElement = element.find(".pin");
        body = new BoardBody(angle);
        drawnAngle = angle;
    }

    /** The video, or null for a card that is still or hasn't loaded. */
    BoardVideo video() {
        El video = item.boardVideo() == null ? null : media.find("video");
        return video == null ? null : video.cast();
    }

    /**
     * Nothing on a card is requested until it comes near the screen, so the board never competes
     * with the badge and the work, or holds up the page's load event.
     */
    void loadWhenNear() {
        Browser.watchVisibility(element, NEAR_SCREEN, near -> {
            if (near && !loaded) {
                load();
            }
            BoardVideo video = video();
            if (video == null) {
                return;
            }
            // A video stops decoding once it is well off screen.
            if (near) {
                video.play().catchError(reason -> null);
            } else {
                video.pause();
            }
        });
    }

    void draw() {
        double scale = body.scale * BoardStyle.lift(pin.frame());
        if (body.x == drawnX && body.y == drawnY && body.angle == drawnAngle && scale == drawnScale) {
            return;
        }
        drawnX = body.x;
        drawnY = body.y;
        drawnAngle = body.angle;
        drawnScale = scale;
        element.style().setProperty("transform", BoardStyle.transform(drawnX, drawnY, drawnAngle, scale));
    }

    void drawLayer(int layer) {
        if (layer != this.layer) {
            this.layer = layer;
            element.style().setProperty("z-index", String.valueOf(layer));
        }
    }

    /** Washes the card out while another category is picked. */
    void drawAside(boolean aside) {
        if (aside != this.aside) {
            this.aside = aside;
            Browser.show(element, "aside", aside);
        }
    }

    private void drawPin() {
        CSSStyleDeclaration style = pinElement.style();
        int frame = pin.frame();
        String rise = BoardStyle.pinTransform(frame, pin.clear());
        if (!rise.equals(drawnRise)) {
            drawnRise = rise;
            style.setProperty("transform", rise);
        }
        if (frame != drawnFrame) {
            drawnFrame = frame;
            style.setProperty("--pin-lift", BoardStyle.pinLift(frame));
            style.setProperty("background-position", BoardStyle.sprite(frame));
            media.style().setProperty("box-shadow", BoardStyle.shadow(frame));
            draw();
        }
    }

    private void load() {
        loaded = true;
        pinElement.style().setProperty("background-image", "url(" + item.category().pinPicture() + ")");
        media.classes().add("loading");
        media.insertHtml("beforeend", "<img class=\"poster\" src=\"" + item.poster() + "\" alt=\"\" decoding=\"async\">");
        El poster = media.find(".poster");
        EventListener<Event> ready = event -> {
            poster.classes().add("ready");
            media.classes().remove("loading");
        };
        poster.addEventListener("load", ready);
        poster.addEventListener("error", ready);
        if (item.boardVideo() != null) {
            media.insertHtml("beforeend", "<video src=\"" + item.boardVideo()
                    + "\" autoplay muted loop playsinline aria-hidden=\"true\"></video>");
            BoardVideo video = video();
            video.mute(true);
            video.addEventListener("playing", event -> video.classes().add("ready"));
        }
    }
}
