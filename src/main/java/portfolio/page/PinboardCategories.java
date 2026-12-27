package portfolio.page;

import static portfolio.css.Selector.cls;

import java.util.ArrayList;
import java.util.List;
import org.teavm.jso.browser.Window;
import org.teavm.jso.core.JSArrayReader;
import org.teavm.jso.dom.events.EventListener;
import portfolio.content.Category;
import portfolio.css.Screen;
import portfolio.web.Browser;
import portfolio.web.El;
import portfolio.web.MediaQuery;
import portfolio.web.Pointer;

/** The categories in the heading. Pointing at one previews it, and a click locks it. */
final class PinboardCategories {
    /** Going to a neighbouring category shouldn't send every card home on the way. */
    private static final int LEAVE_DELAY = 160;

    private final PinboardCards cards;
    private final JSArrayReader<El> buttons;
    private final MediaQuery hover = Browser.media(Screen.mouse());
    private Category active;
    private Category locked;
    private int leaving;

    PinboardCategories(PinboardCards cards) {
        this.cards = cards;
        buttons = cards.section.findAll(cls("category"));
        for (Category category : Category.values()) {
            El button = buttons.get(category.ordinal());
            button.addEventListener("pointerenter", (EventListener<Pointer>) event -> {
                if (locked == null && event.type().equals("mouse") && hover.matches()) {
                    focus(category);
                }
            });
            button.addEventListener("pointerleave", (EventListener<Pointer>) event -> {
                if (event.type().equals("mouse")) {
                    leave();
                }
            });
            button.addEventListener("blur", event -> leave());
            button.addEventListener("click", event -> lock(locked == category ? null : category));
        }
    }

    boolean picked() {
        return active != null;
    }

    void clear() {
        lock(null);
    }

    /** Keeps the picked category while a card opens. */
    void stopLeaving() {
        Window.clearTimeout(leaving);
    }

    private void lock(Category category) {
        locked = category;
        for (Category each : Category.values()) {
            buttons.get(each.ordinal()).setAttribute("aria-pressed", String.valueOf(each == locked));
        }
        focus(category);
    }

    private void leave() {
        stopLeaving();
        if (locked == null) {
            leaving = Window.setTimeout(() -> focus(null), LEAVE_DELAY);
        }
    }

    /** Gathers the cards of a category in the middle, or sends every card home for null. */
    private void focus(Category category) {
        stopLeaving();
        if (category == active || cards.viewing != PinboardCards.NONE) {
            return;
        }
        active = category;
        for (Category each : Category.values()) {
            Browser.show(buttons.get(each.ordinal()), "off", active != null && active != each);
        }
        List<Integer> chosen = new ArrayList<>();
        for (int index = 0; index < cards.all.size(); index++) {
            PinboardCard card = cards.all.get(index);
            boolean matches = card.item.category() == category;
            Browser.show(card.element, "hidden", category != null && !matches);
            if (matches) {
                chosen.add(index);
            }
        }
        if (cards.phone()) {
            return;
        }
        if (category == null) {
            sendHome();
        } else if (cards.reducedMotion()) {
            for (int index = 0; index < cards.all.size(); index++) {
                boolean dimmed = !chosen.contains(index);
                cards.carry(index, new BoardBody.Plan(cards.body(index).home, dimmed, false), 0);
            }
        } else {
            gather(chosen);
        }
    }

    private void sendHome() {
        for (int index = 0; index < cards.all.size(); index++) {
            cards.carry(index, BoardBody.Plan.to(cards.body(index).home), index * 30);
        }
    }

    private void gather(List<Integer> matching) {
        BoardGroups groups = cards.measure();
        List<BoardPose> homes = cards.homes();
        List<Integer> chosen = groups.leftToRight(matching, homes);
        BoardPose[] targets = groups.gather(chosen, homes);
        chosen.forEach(cards::raise);
        int waiting = 0;
        for (int index = 0; index < targets.length; index++) {
            int rank = chosen.indexOf(index);
            boolean aside = rank < 0;
            double delay = aside ? waiting++ * 30 : 70 + rank * 45;
            cards.carry(index, new BoardBody.Plan(targets[index], aside, aside), delay);
        }
    }
}
