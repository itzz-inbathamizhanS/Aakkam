package portfolio.css;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static portfolio.css.Properties.left;
import static portfolio.css.Properties.opacity;
import static portfolio.css.Rule.media;
import static portfolio.css.Rule.rule;
import static portfolio.css.Selector.any;
import static portfolio.css.Selector.cls;
import static portfolio.css.Selector.self;
import static portfolio.css.Selector.tag;
import static portfolio.css.Values.max;
import static portfolio.css.Values.percent;
import static portfolio.css.Values.px;

import org.junit.jupiter.api.Test;

class CssTest {
    @Test
    void sumsKeepTheirOrder() {
        Variable lift = new Variable("lift");
        assertEquals("calc(41px + 3px * var(--lift))", px(41).plus(px(3).times(lift)).toString());
        assertEquals("calc((100% - 250px) / 2)", percent(100).minus(px(250)).over(2).toString());
        assertEquals("calc(100% - (4px + 1px))", percent(100).minus(px(4).plus(px(1))).toString());
        assertEquals("max(0px, 100% - 8px)", max(px(0), percent(100).minus(px(8))).toString());
    }

    @Test
    void rulesNest() {
        Rule card = rule(cls("card"),
                left(px(-.5)).important(),
                rule(any(self().hover(), cls("open").then(tag("b"))), opacity(1)),
                media(Screen.phone().and(Screen.calm()), opacity(.25)));
        assertEquals("""
                .card {
                left: -0.5px !important;
                &:hover, .open b {
                opacity: 1;
                }
                @media (max-width: 700px) and (prefers-reduced-motion: reduce) {
                opacity: 0.25;
                }
                }""", card.toString());
    }
}
