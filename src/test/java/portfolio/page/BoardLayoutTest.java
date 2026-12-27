package portfolio.page;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import portfolio.content.Exploration;
import portfolio.content.Exploration.Spot;
import portfolio.content.Explorations;

class BoardLayoutTest {
    private static final BoardPose HOME = new BoardPose(0, 0, 0, 1);

    @Test
    void boardGrowsWithItsCardsAndCanBeEmpty() {
        Exploration unplaced = new Exploration("", "", "", null, null, "", 0, 0);
        List<Exploration> items = Collections.nCopies(25, unplaced);
        List<Spot> spots = BoardLayout.spots(items);
        assertEquals(25, spots.size());
        assertTrue(spots.stream().allMatch(spot -> Double.isFinite(spot.x()) && Double.isFinite(spot.y())));
        assertTrue(spots.get(24).y() > spots.get(10).y());
        assertEquals(spots, BoardLayout.spots(items));
        assertEquals(List.of(), BoardLayout.spots(List.of()));
        assertEquals(items.size(), new HashSet<>(spots).size(), "every card has a place of its own");
    }

    @Test
    void sidesCountTheWholeBoardAndWhereCardsWereDragged() {
        List<BoardBox> boxes = IntStream.range(0, 4).mapToObj(i -> new BoardBox(i * 100, 0, 100, 100)).toList();
        List<BoardPose> homes = List.of(HOME, HOME, HOME, HOME);
        assertArrayEquals(new boolean[] {true, true, false, false}, BoardLayout.leftSide(boxes, homes));
        List<BoardPose> dragged = List.of(HOME.movedBy(500, 0), HOME, HOME, HOME);
        assertArrayEquals(new boolean[] {false, true, true, false}, BoardLayout.leftSide(boxes, dragged));
    }

    @Test
    void posesDifferWhenAnyPartDoes() {
        BoardPose pose = new BoardPose(10, 20, -4, .7);
        assertTrue(pose.same(new BoardPose(10, 20, -4, .7)));
        assertFalse(pose.same(new BoardPose(10.1, 20, -4, .7)));
        assertFalse(pose.same(new BoardPose(10, 20.1, -4, .7)));
        assertFalse(pose.same(new BoardPose(10, 20, -3.9, .7)));
        assertFalse(pose.same(new BoardPose(10, 20, -4, .8)));
    }

    @Test
    void chosenCardsMeetInTheMiddleAndTheRestLeaveTheBoard() {
        List<Exploration> items = Explorations.ALL;
        List<Spot> spots = BoardLayout.spots(items);
        List<BoardBox> boxes = IntStream.range(0, items.size()).mapToObj(i -> new BoardBox(
                spots.get(i).x() * 12, spots.get(i).y(), BoardLayout.cardWidth(items.get(i)),
                BoardLayout.cardHeight(items.get(i)))).toList();
        BoardGroups groups = new BoardGroups(1200, 540, 120, boxes);
        List<BoardPose> homes = Collections.nCopies(items.size(), HOME);
        List<Integer> chosen = groups.leftToRight(List.of(1, 2), homes);
        assertEquals(List.of(2, 1), chosen);
        BoardPose[] targets = groups.gather(chosen, homes);
        double left = boxes.get(2).centreX(targets[2]);
        double right = boxes.get(1).centreX(targets[1]);
        assertTrue(left < right);
        assertEquals(600, (left + right) / 2, .01);
        for (int parked : new int[] {0, 3, 4, 5}) {
            double x = boxes.get(parked).centreX(targets[parked]);
            assertTrue(x < 0 || x > 1200, items.get(parked).title());
            assertEquals(.7, targets[parked].scale());
        }
    }

    @Test
    void nearerCardsArePushedFurther() {
        List<BoardBox> boxes = List.of(new BoardBox(100, 0, 100, 100), new BoardBox(600, 0, 100, 100));
        BoardGroups groups = new BoardGroups(1200, 540, 120, boxes);
        BoardPose near = groups.shove(0, HOME, 0, 50, .7);
        BoardPose far = groups.shove(1, HOME, 0, 50, .7);
        assertTrue(near.x() > far.x() && far.x() > 0);
        assertEquals(0, near.y(), .001);
    }
}
