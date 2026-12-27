package portfolio.card;

import static portfolio.css.Values.rgb;

import org.teavm.jso.browser.Window;
import org.teavm.jso.canvas.CanvasRenderingContext2D;
import org.teavm.jso.dom.html.HTMLCanvasElement;

/**
 * A see-through picture of the marks that handling leaves on a card holder.
 * Most sit near the welds; the window stays clear. Always comes out the same.
 */
final class Wear {
    static final int WIDTH = 1024, HEIGHT = 1536;

    private long seed = 617;

    private Wear() {
    }

    private double random() {
        seed = (seed * 1664525 + 1013904223) & 0xFFFFFFFFL;
        return seed / 4294967296.0;
    }

    static HTMLCanvasElement draw() {
        HTMLCanvasElement canvas = Window.current().getDocument().createElement("canvas").cast();
        canvas.setWidth(WIDTH);
        canvas.setHeight(HEIGHT);
        CanvasRenderingContext2D pen = canvas.getContext("2d").cast();
        Wear wear = new Wear();
        wear.specks(pen);
        wear.scratches(pen);
        return canvas;
    }

    private void specks(CanvasRenderingContext2D pen) {
        for (int i = 0; i < 950; i++) {
            double x = random() * WIDTH, y = random() * HEIGHT;
            double edge = Math.min(Math.min(x, WIDTH - x), Math.min(y, HEIGHT - y));
            if (edge > 60 && !(y > 165 && y < 244) && random() > .09) {
                continue;
            }
            double radius = .3 + random() * 2.1;
            boolean dark = random() > .55;
            double strength = .12 + random() * .38;
            pen.setFillStyle((dark ? rgb(70, 66, 53, strength) : rgb(255, 255, 246, strength)).toString());
            pen.beginPath();
            double across = radius * (.45 + random());
            pen.ellipse(x, y, radius, across, random() * Math.PI, 0, Math.PI * 2);
            pen.fill();
        }
    }

    private void scratches(CanvasRenderingContext2D pen) {
        for (int i = 0; i < 28; i++) {
            double x = random() > .5 ? 25 + random() * 45 : 954 + random() * 40;
            double y = 250 + random() * 1220;
            pen.setStrokeStyle(rgb(240, 242, 230, .1 + random() * .2).toString());
            pen.setLineWidth(.35 + random() * .55);
            pen.beginPath();
            pen.moveTo(x, y);
            double bend = random() * 5, end = random() * 7;
            pen.quadraticCurveTo(x + bend, y + 12, x + end, y + 15 + random() * 38);
            pen.stroke();
        }
    }
}
