package portfolio.page;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Works out where cards go when a category is picked or a card is lifted off the board.
 * The gutter is the space between the board and the edge of the screen.
 */
record BoardGroups(double width, double height, double gutter, List<BoardBox> boxes) {
    /** Where the needle goes into a card, from its top edge. Cards hang and swing from here. */
    static final double PIN_Y = 16;
    private static final double ASIDE_SCALE = .7;
    private static final double ASIDE_SHOWN = .35;

    /** The cards of a category from left to right, the order that also decides the sides. */
    List<Integer> leftToRight(List<Integer> cards, List<BoardPose> homes) {
        List<Integer> sorted = new ArrayList<>(cards);
        sorted.sort(Comparator.comparingDouble(index -> boxes.get(index).centreX(homes.get(index))));
        return sorted;
    }

    /** Gathers the chosen cards in the middle and parks the rest at the edges. */
    BoardPose[] gather(List<Integer> chosen, List<BoardPose> homes) {
        BoardPose[] targets = park(homes);
        double reach = 0;
        for (int index = 0; index < boxes.size(); index++) {
            if (!chosen.contains(index)) {
                reach = Math.max(reach, boxes.get(index).width() * ASIDE_SCALE * (ASIDE_SHOWN + .16) + 14);
            }
        }
        double room = Math.max(1, width - 2 * Math.max(60, reach - gutter + 32));
        double gap = Math.min(32, room / Math.max(1, chosen.size() * 2));
        List<Row> rows = rows(chosen, room, gap);
        double total = gap * Math.max(0, rows.size() - 1);
        for (Row row : rows) {
            total += row.height;
        }
        double top = height * .52 - total / 2;
        int rank = 0;
        for (Row row : rows) {
            double left = (width - row.width) / 2;
            for (int index : row.cards) {
                BoardBox box = boxes.get(index);
                double tilt = rank++ % 2 == 0 ? -1.5 : 1.5;
                targets[index] = place(box, left, top + (row.height - box.height()) / 2, 1, tilt);
                left += box.width() + gap;
            }
            top += row.height + gap;
        }
        return targets;
    }

    /**
     * Pushes a card straight away from a point, the way a card being picked up shoves its
     * neighbours: the nearer it is, the further it goes.
     */
    BoardPose shove(int index, BoardPose from, double originX, double originY, double squash) {
        BoardBox box = boxes.get(index);
        double dx = box.centreX(from) - originX;
        double dy = (box.top() + from.y() + box.height() / 2 - originY) / squash;
        double distance = Math.hypot(dx, dy);
        if (distance == 0) {
            distance = 1;
        }
        double push = 120 + 220 * Math.max(0, 1 - distance / 900);
        return new BoardPose(from.x() + dx / distance * push, from.y() + dy / distance * squash * push,
                from.angle() + (dx < 0 ? -5 : 5), from.scale());
    }

    private BoardPose[] park(List<BoardPose> homes) {
        BoardPose[] targets = new BoardPose[boxes.size()];
        boolean[] left = BoardLayout.leftSide(boxes, homes);
        for (boolean side : new boolean[] {true, false}) {
            List<Integer> group = new ArrayList<>();
            for (int index = 0; index < left.length; index++) {
                if (left[index] == side) {
                    group.add(index);
                }
            }
            parkSide(group, side, targets);
        }
        return targets;
    }

    private void parkSide(List<Integer> group, boolean left, BoardPose[] targets) {
        if (group.isEmpty()) {
            return;
        }
        group.sort(Comparator.comparingDouble(index -> boxes.get(index).top()));
        // The heading is in the way at the top left.
        double first = left ? 230 : 10;
        double spare = height - first;
        for (int index : group) {
            spare -= boxes.get(index).height() * ASIDE_SCALE;
        }
        double gap = Math.min(40, spare / group.size());
        double y = first + Math.max(0, jitter(group.get(0), 1, 20));
        for (int index : group) {
            BoardBox box = boxes.get(index);
            double shown = ASIDE_SHOWN + index % 3 * .08;
            double scaled = box.width() * ASIDE_SCALE;
            double x = left ? -gutter - scaled * (1 - shown) : width + gutter - scaled * shown;
            double tilt = 4 + index * 5 % 9;
            targets[index] = place(box, x + jitter(index, 2, 14), y, ASIDE_SCALE, left ? -tilt : tilt);
            y += box.height() * ASIDE_SCALE + gap + jitter(index, 3, Math.max(0, gap / 3));
        }
    }

    /** Fits the cards by wrapping them onto more rows rather than by shrinking them. */
    private List<Row> rows(List<Integer> cards, double room, double gap) {
        List<Row> rows = new ArrayList<>();
        Row row = null;
        for (int index : cards) {
            BoardBox box = boxes.get(index);
            if (row == null || row.width + gap + box.width() > room) {
                row = new Row();
                rows.add(row);
            }
            row.width += (row.cards.isEmpty() ? 0 : gap) + box.width();
            row.height = Math.max(row.height, box.height());
            row.cards.add(index);
        }
        return rows;
    }

    /** The pose that puts a card's top left corner somewhere, given that it shrinks around its pin. */
    private static BoardPose place(BoardBox box, double left, double top, double scale, double angle) {
        return new BoardPose(left - box.left() - box.width() / 2 * (1 - scale),
                top - box.top() - PIN_Y * (1 - scale), angle, scale);
    }

    /** Looks random, but is always the same for a card, so layouts don't change between hovers. */
    private static double jitter(int index, int salt, double range) {
        return (index * 73 + salt * 31) % 97 / 97.0 * range * 2 - range;
    }

    private static final class Row {
        final List<Integer> cards = new ArrayList<>();
        double width;
        double height;
    }
}
