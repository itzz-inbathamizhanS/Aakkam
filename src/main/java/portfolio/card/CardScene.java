package portfolio.card;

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

/** Moves the card and draws it, for as long as it can be seen. */
final class CardScene {
    /** The straps stay out of a box this big around the card. */
    private static final double CLEAR_X = 1.47, CLEAR_Y = 2.30, CLEAR_Z = .18;

    private final El canvas;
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
        Browser.watchSize(canvas, this::resize);
        resize();
        Browser.watchVisibility(canvas, 0, visible -> {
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
        resize();
    }

    /** The graphics card was reset, so there is nothing to draw with until build. */
    void lose() {
        renderer = null;
    }

    private void resize() {
        Rect rect = canvas.rect();
        if (rect.width() == 0 || rect.height() == 0 || renderer == null) {
            return;
        }
        // Ordinary screens draw at 1.5 too: at 1 the thin plastic edges and the
        // small print break up into dots.
        double sharpness = Math.min(Math.max(Window.current().getDevicePixelRatio(), 1.5), 2);
        int width = (int) (rect.width() * sharpness), height = (int) (rect.height() * sharpness);
        HTMLCanvasElement element = canvas.cast();
        element.setWidth(width);
        element.setHeight(height);
        renderer.resize(width, height);
        camera.resize(rect.width(), rect.height());
        // Changing the size empties the canvas; refill it before it is shown.
        renderer.draw();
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
