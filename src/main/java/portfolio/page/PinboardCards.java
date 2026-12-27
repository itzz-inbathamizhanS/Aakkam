package portfolio.page;

import static portfolio.css.Selector.cls;

import java.util.ArrayList;
import java.util.List;
import org.teavm.jso.browser.AnimationFrameCallback;
import org.teavm.jso.browser.Performance;
import org.teavm.jso.browser.Window;
import org.teavm.jso.core.JSArrayReader;
import portfolio.content.Exploration;
import portfolio.content.Exploration.Spot;
import portfolio.css.Screen;
import portfolio.web.Browser;
import portfolio.web.El;
import portfolio.web.MediaQuery;

/** Carries the cards around the board. The loop runs only while a card is moving. */
final class PinboardCards {
    static final int NONE = -1;
    private static final double FRAME = 1000.0 / 60;
    /** The pause while a pin comes out, before its card moves. */
    private static final double LIFT_TIME = 200;

    final El section;
    final El board;
    final List<PinboardCard> all = new ArrayList<>();
    /** The card in someone's hand. */
    int dragging = NONE;
    /** The card the lightbox is opening, showing or closing. */
    int viewing = NONE;
    /** Whether the lightbox is on screen, as opposed to waiting for the pin to come out. */
    boolean shown;
    boolean closing;
    private final MediaQuery phone = Browser.media(Screen.phone());
    private final MediaQuery reduced = Browser.media(Screen.calm());
    private final List<Integer> pile;
    private final AnimationFrameCallback tick = this::tick;
    private boolean running;
    private double last;

    PinboardCards(El section, List<Exploration> items) {
        this.section = section;
        board = section.find(cls("board"));
        JSArrayReader<El> elements = board.findAll(cls("card"));
        List<Spot> spots = BoardLayout.spots(items);
        for (int i = 0; i < items.size(); i++) {
            all.add(new PinboardCard(items.get(i), elements.get(i), spots.get(i).angle(), i + 1));
        }
        pile = BoardLayout.indices(items.size());
    }

    boolean phone() {
        return phone.matches();
    }

    boolean reducedMotion() {
        return reduced.matches();
    }

    BoardBody body(int index) {
        return all.get(index).body;
    }

    /** Puts a card on top of the pile. */
    void raise(int index) {
        pile.remove(Integer.valueOf(index));
        pile.add(index);
        for (int i = 0; i < pile.size(); i++) {
            all.get(pile.get(i)).drawLayer(i + 1);
        }
    }

    List<BoardPose> homes() {
        return all.stream().map(card -> card.body.home).toList();
    }

    BoardGroups measure() {
        List<BoardBox> boxes = new ArrayList<>();
        for (PinboardCard card : all) {
            El element = card.element;
            boxes.add(new BoardBox(element.offsetLeft(), element.offsetTop(),
                    element.offsetWidth(), element.offsetHeight()));
        }
        // The section clips at the edge of the screen, so the gutter is room to use too.
        double gutter = board.rect().left() - section.rect().left();
        return new BoardGroups(board.offsetWidth(), board.offsetHeight(), gutter, boxes);
    }

    /** Pulls the pin, then carries the card to its target once the pin is out. */
    void carry(int index, BoardBody.Plan plan, double delay) {
        PinboardCard card = all.get(index);
        BoardBody body = card.body;
        // The same destination again must not restart a lift, a delay or the washing out.
        if (body.plan().same(plan)) {
            return;
        }
        boolean onItsWay = body.carried;
        body.target = plan.target();
        body.dimmed = plan.dimmed();
        body.keepUp = plan.keepUp();
        body.pinned = false;
        if (reducedMotion()) {
            body.jump();
            card.drawAside(body.dimmed);
            card.pin.reset();
            card.draw();
            return;
        }
        if (!onItsWay) {
            body.startAt = Performance.now() + delay + (card.pin.isUp() ? 0 : LIFT_TIME);
            card.pin.pull(delay);
        } else if (!card.pin.isGoingUp()) {
            // The pin starts going in before the card has settled. Sent elsewhere at that point,
            // the pin turns around without stopping the card.
            card.pin.pull(0);
        }
        // A card already on its way keeps its speed and its first schedule: only where it goes changes.
        body.carried = true;
        wake();
    }

    /** Pushes the pin in, or puts it in at once when motion is reduced. */
    void pushPin(int index, double delay) {
        PinboardPin pin = all.get(index).pin;
        if (reducedMotion()) {
            pin.reset();
        } else {
            pin.push(delay);
        }
    }

    void pullPin(int index) {
        PinboardPin pin = all.get(index).pin;
        if (reducedMotion()) {
            pin.reset();
        } else {
            pin.pull(0);
        }
    }

    void wake() {
        if (!running) {
            running = true;
            last = Performance.now();
            Window.requestAnimationFrame(tick);
        }
    }

    private void tick(double now) {
        double elapsed = Math.min(4, Math.max(.1, (now - last) / FRAME));
        last = now;
        boolean moving = false;
        for (int index = 0; index < all.size(); index++) {
            // The card behind the lightbox stays put, so the place it returns to can't drift.
            if (body(index).carried && !(shown && viewing == index)) {
                moving |= move(index, now, elapsed);
            }
        }
        running = moving;
        if (moving) {
            Window.requestAnimationFrame(tick);
        }
    }

    /** Moves one card for one frame, and tells whether it has further to go. */
    private boolean move(int index, double now, double elapsed) {
        PinboardCard card = all.get(index);
        BoardBody body = card.body;
        boolean held = dragging == index;
        boolean started = now >= body.startAt;
        if (held && reducedMotion()) {
            body.hangStraight();
            card.draw();
            return true;
        }
        int steps = (int) Math.ceil(elapsed);
        for (int i = 0; i < steps; i++) {
            body.step(elapsed / steps, held, started);
        }
        boolean settled = false;
        if (started && !held) {
            card.drawAside(body.dimmed);
            if (!body.pinned && body.arrived()) {
                body.pinned = true;
                land(index);
            }
            settled = body.settled();
            if (settled) {
                body.land();
            }
        }
        card.draw();
        return !settled;
    }

    /**
     * Pushes the pin of a card that has arrived. Cards out of the way stay unpinned until they
     * come back. While a card is open the others wait too, and go in ahead of it as it closes.
     */
    private void land(int index) {
        boolean waiting = viewing != NONE && (index == viewing || !closing);
        if (!body(index).keepUp && !waiting) {
            pushPin(index, 0);
        }
    }
}
