package portfolio.page;

import static portfolio.css.Properties.transform;
import static portfolio.css.Values.deg;
import static portfolio.css.Values.rotate;

import org.teavm.jso.browser.Window;
import portfolio.css.Screen;
import portfolio.web.Browser;
import portfolio.web.El;
import portfolio.web.MediaQuery;

/**
 * Lets the phone's card swing a little when it is tapped or the page scrolls: a
 * damped spring that settles back to hanging straight. It only runs while the
 * card is moving, and people who prefer less motion see it hang still.
 */
final class Sway {
    /** Sets how fast it swings: a long lanyard is slow. */
    private static final double STIFFNESS = 30;
    private static final double DAMPING = 5;
    private static final double SCROLL_FORCE = .12;
    private static final double TAP_FORCE = 14;
    private static final double MAX_SPEED = 40;

    private final El image;
    private final MediaQuery reducedMotion = Browser.media(Screen.calm());
    private double angle;
    private double speed;
    private double lastScroll = Window.current().getScrollY();
    private double lastTime;
    private boolean moving;

    Sway(El image) {
        this.image = image;
        image.addEventListener("pointerdown", e -> push(TAP_FORCE));
        Window.current().addEventListener("scroll", e -> scrolled());
        reducedMotion.addEventListener("change", e -> draw());
        draw();
    }

    private void scrolled() {
        double scroll = Window.current().getScrollY();
        double distance = scroll - lastScroll;
        lastScroll = scroll;
        if (scroll < Window.current().getInnerHeight() && Browser.phone()) {
            push(-distance * SCROLL_FORCE);
        }
    }

    private void push(double force) {
        if (reducedMotion.matches()) {
            return;
        }
        speed = Math.max(-MAX_SPEED, Math.min(MAX_SPEED, speed + force));
        if (!moving) {
            moving = true;
            lastTime = 0;
            Window.requestAnimationFrame(this::step);
        }
    }

    private void step(double time) {
        double seconds = lastTime == 0 ? 0 : Math.min((time - lastTime) / 1000, .032);
        lastTime = time;
        speed += (-STIFFNESS * angle - DAMPING * speed) * seconds;
        angle += speed * seconds;
        if (Math.abs(angle) < .01 && Math.abs(speed) < .01) {
            angle = 0;
            speed = 0;
            moving = false;
        } else {
            Window.requestAnimationFrame(this::step);
        }
        draw();
    }

    private void draw() {
        double degrees = reducedMotion.matches() ? 0 : Math.round(angle * 1000) / 1000.0;
        Browser.style(image, transform(rotate(deg(degrees))));
    }
}
