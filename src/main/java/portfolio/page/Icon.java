package portfolio.page;

import static portfolio.html.Attributes.*;
import static portfolio.html.Svg.*;

import portfolio.html.Node;
import portfolio.html.PathData;

/** The small line drawings on the buttons, on a grid of 24 by 24. */
final class Icon {
    private Icon() {
    }

    static Node cross(int size, double strokeWidth) {
        return svg(viewBox(0, 0, 24, 24), width(size), height(size), fill("none"), stroke("currentColor"),
                strokeWidth(strokeWidth), strokeLinecap("round"), ariaHidden(true),
                path(d(new PathData().moveTo(6, 6).lineTo(18, 18).moveTo(18, 6).lineTo(6, 18))));
    }

    static Node arrow() {
        return svg(viewBox(0, 0, 24, 24), width(16), height(16), fill("none"), stroke("currentColor"),
                strokeWidth(2), strokeLinecap("round"), strokeLinejoin("round"), ariaHidden(true),
                path(d(new PathData().moveTo(5, 12).lineBy(14, 0).moveTo(13, 6).lineBy(6, 6).lineBy(-6, 6))));
    }
}
