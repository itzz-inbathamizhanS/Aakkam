package portfolio.page;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;
import portfolio.content.Exploration;
import portfolio.content.Exploration.Spot;

/** Decides where the cards rest. */
final class BoardLayout {
    private static final double WIDTH = 1280;
    private static final double GAP = 22;
    private static final double STEP = 24;
    private static final double MIN_HEIGHT = 540;
    private static final double[] TILTS = {-3, 2, -3, 0, 2};

    private BoardLayout() {
    }

    /** The shape of a card, which is also its class name. */
    static String shape(Exploration item) {
        if (item.height() > item.width() * 1.1) {
            return "portrait";
        }
        return item.width() > item.height() * 1.1 ? "landscape" : "square";
    }

    static double cardWidth(Exploration item) {
        return switch (shape(item)) {
            case "portrait" -> 170;
            case "landscape" -> 280;
            default -> 200;
        };
    }

    static double cardHeight(Exploration item) {
        double width = item.width() > 0 ? item.width() : 4;
        double height = item.height() > 0 ? item.height() : 3;
        return cardWidth(item) * height / width;
    }

    /**
     * Gives every card a spot. Cards without one of their own go in the highest gap that fits
     * around the heading and the other cards, instead of in rows as tall as their tallest card.
     */
    static List<Spot> spots(List<Exploration> items) {
        List<BoardBox> taken = new ArrayList<>();
        taken.add(new BoardBox(0, -20, 440, 170));
        Spot[] spots = new Spot[items.size()];
        // Tall cards go first, so they can't be stranded below shorter ones.
        List<Integer> order = indices(items.size());
        order.sort(Comparator.comparingDouble(index -> -cardHeight(items.get(index))));
        for (int index : order) {
            Exploration item = items.get(index);
            double width = cardWidth(item);
            double height = cardHeight(item);
            Spot spot = item.spot();
            if (spot == null) {
                BoardBox gap = highestGap(taken, width, height);
                spot = new Spot(gap.left() / WIDTH * 100, gap.top(), TILTS[index % TILTS.length]);
            }
            taken.add(new BoardBox(spot.x() / 100 * WIDTH, spot.y(), width, height));
            spots[index] = spot;
        }
        return List.of(spots);
    }

    static double boardHeight(List<Exploration> items, List<Spot> spots) {
        double height = MIN_HEIGHT;
        for (int i = 0; i < items.size(); i++) {
            height = Math.max(height, spots.get(i).y() + cardHeight(items.get(i)) + 24);
        }
        return height;
    }

    /**
     * Tells which cards step aside to the left; the others go right. Uses the whole board,
     * never what a category leaves over, so a card keeps its side while categories change.
     */
    static boolean[] leftSide(List<BoardBox> boxes, List<BoardPose> homes) {
        List<Integer> order = indices(boxes.size());
        order.sort(Comparator.comparingDouble(index -> boxes.get(index).centreX(homes.get(index))));
        boolean[] left = new boolean[boxes.size()];
        for (int index : order.subList(0, boxes.size() / 2)) {
            left[index] = true;
        }
        return left;
    }

    static List<Integer> indices(int count) {
        return new ArrayList<>(IntStream.range(0, count).boxed().toList());
    }

    private static BoardBox highestGap(List<BoardBox> taken, double width, double height) {
        BoardBox best = null;
        int steps = (int) ((WIDTH - width) / STEP);
        for (int i = 0; i <= steps + 1; i++) {
            double x = i <= steps ? i * STEP : WIDTH - width;
            BoardBox box = dropInto(taken, new BoardBox(x, 0, width, height));
            if (best == null || box.top() < best.top()) {
                best = box;
            }
        }
        return best;
    }

    /** Moves the box down until it is clear of everything already there. */
    private static BoardBox dropInto(List<BoardBox> taken, BoardBox box) {
        while (true) {
            double lowest = Double.NEGATIVE_INFINITY;
            for (BoardBox other : taken) {
                if (box.overlaps(other, GAP)) {
                    lowest = Math.max(lowest, other.bottom() + GAP);
                }
            }
            if (lowest == Double.NEGATIVE_INFINITY) {
                return box;
            }
            box = new BoardBox(box.left(), lowest, box.width(), box.height());
        }
    }
}
