package portfolio.page;

import java.util.function.BooleanSupplier;
import java.util.function.IntConsumer;
import org.teavm.jso.dom.events.EventListener;
import org.teavm.jso.dom.events.KeyboardEvent;
import portfolio.web.Browser;
import portfolio.web.Pointer;

/**
 * Lets people move cards, with a mouse from anywhere on the card or with the arrow keys.
 * A press that doesn't travel is a click, and opens the card instead.
 */
final class PinboardHand {
    /** A press that travels further than this is a drag. */
    private static final double DRAG_THRESHOLD = 4;
    private static final double NUDGE = 16;

    private final PinboardCards cards;
    private final BooleanSupplier categoryPicked;
    private final IntConsumer open;
    private int pressed = PinboardCards.NONE;
    private int pointer;
    private double lastX;
    private double lastY;
    private double lastTime;
    private boolean dragged;

    PinboardHand(PinboardCards cards, BooleanSupplier categoryPicked, IntConsumer open) {
        this.cards = cards;
        this.categoryPicked = categoryPicked;
        this.open = open;
    }

    void watch(int index) {
        PinboardCard card = cards.all.get(index);
        card.element.addEventListener("pointerdown", (EventListener<Pointer>) event -> down(event, index));
        card.element.addEventListener("pointermove", (EventListener<Pointer>) event -> move(event, index));
        card.element.addEventListener("pointerup", event -> up(index));
        card.element.addEventListener("pointercancel", event -> up(index));
        card.media.addEventListener("click", event -> click(index));
        card.media.addEventListener("keydown", (EventListener<KeyboardEvent>) event -> nudge(event, index));
    }

    private void down(Pointer event, int index) {
        // The click after a drag doesn't always reach the button, because the card has captured
        // the pointer, so the flag is cleared here too.
        dragged = false;
        if (event.button() != 0 || event.type().equals("touch") || categoryPicked.getAsBoolean()
                || cards.viewing != PinboardCards.NONE || cards.phone()) {
            return;
        }
        pressed = index;
        pointer = event.id();
        lastX = event.x();
        lastY = event.y();
    }

    private void move(Pointer event, int index) {
        if (pressed == index && cards.dragging == PinboardCards.NONE
                && Math.hypot(event.x() - lastX, event.y() - lastY) > DRAG_THRESHOLD) {
            pickUp(event, index);
        }
        if (cards.dragging != index) {
            return;
        }
        // The loop draws the card, at most once a frame however often the mouse reports.
        cards.body(index).drag(event.x() - lastX, event.y() - lastY, Math.max(1, event.time() - lastTime));
        lastX = event.x();
        lastY = event.y();
        lastTime = event.time();
    }

    private void pickUp(Pointer event, int index) {
        PinboardCard card = cards.all.get(index);
        card.element.setPointerCapture(pointer);
        cards.dragging = index;
        lastTime = event.time() - 16;
        cards.raise(index);
        Browser.show(card.element, "held", true);
        card.body.lift();
        cards.pullPin(index);
        cards.wake();
    }

    private void up(int index) {
        pressed = PinboardCards.NONE;
        if (cards.dragging != index) {
            return;
        }
        PinboardCard card = cards.all.get(index);
        cards.dragging = PinboardCards.NONE;
        dragged = true;
        Browser.show(card.element, "held", false);
        card.body.drop();
        if (cards.reducedMotion()) {
            card.body.jump();
            card.draw();
            cards.pushPin(index, 0);
        } else {
            cards.wake();
        }
    }

    private void click(int index) {
        if (dragged) {
            dragged = false;
        } else {
            open.accept(index);
        }
    }

    private void nudge(KeyboardEvent event, int index) {
        double dx = 0;
        double dy = 0;
        switch (event.getKey()) {
            case "ArrowLeft" -> dx = -NUDGE;
            case "ArrowRight" -> dx = NUDGE;
            case "ArrowUp" -> dy = -NUDGE;
            case "ArrowDown" -> dy = NUDGE;
            default -> {
                return;
            }
        }
        if (categoryPicked.getAsBoolean()) {
            return;
        }
        event.preventDefault();
        BoardBody body = cards.body(index);
        body.home = body.home.movedBy(dx, dy);
        cards.carry(index, BoardBody.Plan.to(body.home), 0);
    }
}
