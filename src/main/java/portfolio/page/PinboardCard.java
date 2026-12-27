package portfolio.page;

import static portfolio.css.Properties.*;
import static portfolio.css.Selector.cls;
import static portfolio.css.Selector.tag;
import static portfolio.css.Values.url;
import static portfolio.html.Attributes.*;
import static portfolio.html.Html.*;

import org.teavm.jso.dom.events.Event;
import org.teavm.jso.dom.events.EventListener;
import portfolio.content.Exploration;
import portfolio.css.Declaration;
import portfolio.html.Html;
import portfolio.web.Browser;
import portfolio.web.El;

/** One card on the page, with its movement and its pin. Styles are written only when they change. */
final class PinboardCard {
    /** How close to the screen a card loads, in pixels. */
    private static final int NEAR_SCREEN = 600;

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
    private Declaration drawnRise = transform(BoardStyle.pinTransform(0, false));

    PinboardCard(Exploration item, El element, double angle, int layer) {
        this.item = item;
        this.element = element;
        this.layer = layer;
        media = element.find(cls("media"));
        pinElement = element.find(cls("pin"));
        body = new BoardBody(angle);
        drawnAngle = angle;
    }

    /** The video, or null for a card that is still or hasn't loaded. */
    BoardVideo video() {
        El video = item.boardVideo() == null ? null : media.find(tag("video"));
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
        Browser.style(element, transform(BoardStyle.transform(drawnX, drawnY, drawnAngle, scale)));
    }

    void drawLayer(int layer) {
        if (layer != this.layer) {
            this.layer = layer;
            Browser.style(element, zIndex(layer));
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
        int frame = pin.frame();
        Declaration rise = transform(BoardStyle.pinTransform(frame, pin.clear()));
        if (!rise.equals(drawnRise)) {
            drawnRise = rise;
            Browser.style(pinElement, rise);
        }
        if (frame != drawnFrame) {
            drawnFrame = frame;
            Browser.style(pinElement, BoardStyle.PIN_LIFT.is(BoardStyle.pinLift(frame)),
                    backgroundPosition(BoardStyle.sprite(frame)));
            Browser.style(media, boxShadow(BoardStyle.shadow(frame)));
            draw();
        }
    }

    private void load() {
        loaded = true;
        Browser.style(pinElement, backgroundImage(url(item.category().pinPicture())));
        media.classes().add("loading");
        media.addInside(img(className("poster"), src(item.poster()), alt(""), decoding("async")));
        El poster = media.find(cls("poster"));
        EventListener<Event> ready = event -> {
            poster.classes().add("ready");
            media.classes().remove("loading");
        };
        poster.addEventListener("load", ready);
        poster.addEventListener("error", ready);
        if (item.boardVideo() != null) {
            media.addInside(Html.video(src(item.boardVideo()),
                    autoplay(), muted(), loop(), playsInline(), ariaHidden(true)));
            BoardVideo video = video();
            video.mute(true);
            video.addEventListener("playing", event -> video.classes().add("ready"));
        }
    }
}
