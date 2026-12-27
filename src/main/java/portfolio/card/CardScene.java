package portfolio.card;

import static portfolio.css.PageKeyword.ABSOLUTE;
import static portfolio.css.Properties.*;
import static portfolio.css.Selector.cls;
import static portfolio.css.Values.percent;

import java.util.ArrayList;
import java.util.List;
import org.teavm.jso.browser.Window;
import org.teavm.jso.dom.html.HTMLCanvasElement;
import org.teavm.jso.dom.html.HTMLImageElement;
import portfolio.css.Screen;
import portfolio.math.Quat;
import portfolio.math.Vec3;
import portfolio.web.Browser;
import portfolio.web.El;
import portfolio.web.MediaQuery;
import portfolio.web.Rect;
import portfolio.web.VisualViewport;

/** Moves the card and draws it, for as long as it can be seen. */
final class CardScene {
    /** The straps stay out of a box this big around the card. */
    private static final double CLEAR_X = 1.47, CLEAR_Y = 2.30, CLEAR_Z = .18;

    private final El canvas;
    private final El stage = Browser.find(cls("badge"));
    private final VisualViewport seen = Browser.visualViewport();
    private final HTMLImageElement artwork;
    private final Suspension suspension = new Suspension();
    private final Camera camera = new Camera();
    private final CardModel model = new CardModel();
    private final List<Ribbon> ribbons = new ArrayList<>();
    private final List<StrapPath> paths = new ArrayList<>();
    private final Hand hand;
    private final boolean[] reducedMotion = new boolean[1];
    private final Vec3 across = new Vec3(), local = new Vec3();

    private Renderer renderer;
    private Pane pane;
    private int settling;
    private boolean inView = true;
    private int frame = -1;
    private double lastTime;
    private double owed;

    /** The curve from a strap's anchor through its beads to where it is sewn on. */
    private final class StrapPath {
        final Suspension.Strap strap;
        final List<Vec3> points = new ArrayList<>();
        final Curve curve;
        private final Vec3 above;

        StrapPath(Suspension.Strap strap) {
            this.strap = strap;
            // The last bead sits in the seam itself, so the drawn strap skips it.
            for (int i = 0; i < strap.beads.length + 1; i++) {
                points.add(new Vec3());
            }
            curve = Curve.smooth(false, points);
            Vec3 sewn = strap.attachment;
            above = new Vec3(sewn.x + Math.signum(strap.anchor.x) * .025, sewn.y + .055, sewn.z);
        }

        void follow() {
            int last = strap.beads.length - 1;
            for (int i = 0; i < last; i++) {
                points.get(i).set(strap.beads[i].position);
            }
            suspension.yoke.toWorld(above, points.get(last));
            suspension.yoke.toWorld(strap.attachment, points.get(last + 1));
        }
    }

    CardScene(El canvas, HTMLImageElement artwork) {
        this.canvas = canvas;
        this.artwork = artwork;
        for (Suspension.Strap strap : suspension.straps) {
            ribbons.add(new Ribbon(80, .085));
            paths.add(new StrapPath(strap));
        }
        build();
        MediaQuery calm = Browser.media(Screen.calm());
        reducedMotion[0] = calm.matches();
        calm.addEventListener("change", event -> reducedMotion[0] = calm.matches());
        hand = new Hand(canvas, suspension, camera, reducedMotion);
        Browser.watchSize(stage, this::resize);
        if (seen != null) {
            seen.addEventListener("resize", event -> zoom());
            seen.addEventListener("scroll", event -> zoom());
        }
        resize();
        Browser.watchVisibility(stage, 0, visible -> {
            inView = visible;
            wakeOrRest();
        });
        Window.current().getDocument().addEventListener("visibilitychange", event -> wakeOrRest());
        if (!reducedMotion[0]) {
            suspension.card.push(new Vec3(.4, 0, .04), new Vec3(0, Suspension.REST_Y - .7, 0));
        }
        frame = Window.requestAnimationFrame(this::draw);
    }

    /** Also called when the graphics card has been reset and forgotten everything. */
    void build() {
        renderer = new Renderer(canvas.<HTMLCanvasElement>cast(), model, ribbons, artwork, suspension, camera);
        pane = null;
        resize();
    }

    /** The graphics card was reset, so there is nothing to draw with until build. */
    void lose() {
        renderer = null;
    }

    /** Fits the canvas to the stage, or to the piece of it that is seen after zooming in. */
    private void resize() {
        Rect rect = stage.rect();
        if (rect.width() == 0 || rect.height() == 0 || renderer == null) {
            return;
        }
        double pixelRatio = Window.current().getDevicePixelRatio();
        Pane wanted = Pane.whole(rect.width(), rect.height(), pixelRatio);
        if (zoomedIn()) {
            wanted = Pane.zoomed(rect.width(), rect.height(), pixelRatio, seen.scale(),
                    seen.left() - rect.left(), seen.top() - rect.top(), seen.width(), seen.height());
        }
        if (wanted == null || wanted.equals(pane)) {
            return;
        }
        pane = wanted;
        Browser.style(canvas, position(ABSOLUTE),
                left(percent(100 * pane.left() / rect.width())), top(percent(100 * pane.top() / rect.height())),
                width(percent(100 * pane.width() / rect.width())),
                height(percent(100 * pane.height() / rect.height())));
        HTMLCanvasElement element = canvas.cast();
        element.setWidth(pane.pixelsAcross());
        element.setHeight(pane.pixelsDown());
        renderer.resize(pane.pixelsAcross(), pane.pixelsDown());
        camera.resize(rect.width(), rect.height(), pane);
        // Changing the size empties the canvas; refill it before it is shown.
        renderer.draw();
    }

    private boolean zoomedIn() {
        return seen != null && seen.scale() > Pane.ZOOMED;
    }

    /** Follows a zoom: at once where the card would be cut off, otherwise when the fingers rest. */
    private void zoom() {
        Window.clearTimeout(settling);
        if (pane == null) {
            return;
        }
        Rect rect = stage.rect();
        if (pane.covers(rect.width(), rect.height(),
                seen.left() - rect.left(), seen.top() - rect.top(), seen.width(), seen.height())) {
            settling = Window.setTimeout(this::resize, 150);
        } else {
            resize();
        }
    }

    private void wakeOrRest() {
        lastTime = 0;
        owed = 0;
        if (Browser.pageHidden() || !inView) {
            if (frame != -1) {
                Window.cancelAnimationFrame(frame);
                frame = -1;
            }
            hand.letGo();
        } else if (frame == -1) {
            frame = Window.requestAnimationFrame(this::draw);
        }
    }

    private void draw(double time) {
        frame = Window.requestAnimationFrame(this::draw);
        double seconds = Math.min((time - (lastTime == 0 ? time : lastTime)) / 1000, .05);
        lastTime = time;
        owed += seconds;
        while (owed >= Suspension.STEP) {
            hand.pull();
            suspension.step(reducedMotion[0]);
            owed -= Suspension.STEP;
        }
        for (int i = 0; i < paths.size(); i++) {
            paths.get(i).follow();
            across.set(1, 0, 0).rotate(suspension.yoke.rotation);
            ribbons.get(i).update(paths.get(i).curve, across, seconds, this::keepClear);
        }
        if (renderer != null) {
            renderer.draw();
        }
    }

    /** Moves a point of a strap out of the card or the wall by the shortest way. */
    private boolean keepClear(Vec3 point) {
        boolean moved = false;
        Quat turned = suspension.card.rotation;
        suspension.card.toLocal(point, local);
        double x = CLEAR_X - Math.abs(local.x), y = CLEAR_Y - Math.abs(local.y), z = CLEAR_Z - Math.abs(local.z);
        if (x > 0 && y > 0 && z > 0) {
            if (x <= y && x <= z) {
                local.x = local.x < 0 ? -CLEAR_X : CLEAR_X;
            } else if (y <= z) {
                local.y = local.y < 0 ? -CLEAR_Y : CLEAR_Y;
            } else {
                local.z = local.z < 0 ? -CLEAR_Z : CLEAR_Z;
            }
            point.set(local).rotate(turned).add(suspension.card.position);
            moved = true;
        }
        double wall = Suspension.WALL_Z + .12;
        if (point.z < wall) {
            point.z = wall;
            moved = true;
        }
        return moved;
    }
}
