package portfolio.page;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.teavm.jso.core.JSArrayReader;
import org.teavm.jso.dom.css.CSSStyleDeclaration;
import portfolio.css.Declaration;
import portfolio.css.Property;
import portfolio.web.El;
import portfolio.web.Motion;

class BoardMotionTest {
    private static final Map<String, String> FLYING = Map.of(
            "transform", "matrix(0.8, 0, 0, 0.8, 60, 20)", "box-shadow", "0px 20px 40px black");

    @Test
    void stoppedAnimationsHoldWhatWasShowing() {
        boolean[] running = {true};
        Map<String, String> written = new HashMap<>();
        Motion motion = fake(Motion.class, (self, method, args) -> {
            running[0] = false;
            return null;
        });
        JSArrayReader<?> motions = fake(JSArrayReader.class,
                (self, method, args) -> method.getName().equals("getLength") ? (Object) 1 : motion);
        CSSStyleDeclaration style = fake(CSSStyleDeclaration.class,
                (self, method, args) -> written.put((String) args[0], (String) args[1]));
        El element = fake(El.class, (self, method, args) -> method.getName().equals("style") ? style : motions);
        // As in a browser, stopping the animation puts the element back at once.
        CSSStyleDeclaration showing = fake(CSSStyleDeclaration.class, (self, method, args) ->
                written.getOrDefault(args[0], running[0] ? FLYING.get(args[0]) : "none"));

        Declaration[] held =
                LightboxMotion.freeze(element, showing, Property.TRANSFORM, Property.BOX_SHADOW);

        assertFalse(running[0]);
        assertArrayEquals(new Declaration[] {
            new Declaration("transform", FLYING.get("transform")),
            new Declaration("box-shadow", FLYING.get("box-shadow"))}, held);
        assertEquals(FLYING, written);
        assertEquals(FLYING.get("transform"), showing.getPropertyValue("transform"));
    }

    @Test
    void savedPlanKeepsWhatWasIntended() {
        BoardBody body = new BoardBody(0);
        body.target = new BoardPose(-150, 90, -5, .7);
        body.dimmed = true;
        BoardBody.Plan saved = body.plan();
        body.target = new BoardPose(400, 90, -5, .7);
        body.dimmed = false;
        body.keepUp = true;
        assertEquals(new BoardBody.Plan(new BoardPose(-150, 90, -5, .7), true, false), saved);
    }

    @Test
    void springGlidesToItsTargetWithoutWobbling() {
        BoardBody body = new BoardBody(3);
        body.target = new BoardPose(300, -100, -2, .7);
        body.carried = true;
        int frames = 0;
        while (!body.settled() && frames < 600) {
            body.step(1, false, true);
            assertTrue(body.x < 303, "passes its target by less than 1%");
            frames++;
        }
        assertTrue(frames < 180, "settles within three seconds");
        body.land();
        assertEquals(new BoardPose(300, -100, -2, .7), new BoardPose(body.x, body.y, body.angle, body.scale));
        assertFalse(body.carried);
    }

    @Test
    void droppedCardsStayWhereTheyAreAndNearlyStraight() {
        BoardBody body = new BoardBody(3);
        body.lift();
        body.drag(80, 20, 5);
        for (int i = 0; i < 8; i++) {
            body.step(1, true, true);
        }
        assertTrue(body.angle > 3, "swings with the hand");
        body.angle = 20;
        body.drop();
        assertEquals(new BoardPose(80, 20, 8, 1), body.home);
        assertEquals(body.home, body.target);
    }

    private static <T> T fake(Class<T> type, InvocationHandler handler) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] {type}, handler));
    }
}
