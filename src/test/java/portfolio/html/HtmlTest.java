package portfolio.html;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static portfolio.html.Attributes.*;
import static portfolio.html.Html.*;

import org.junit.jupiter.api.Test;
import portfolio.css.Declaration;

class HtmlTest {
    @Test
    void attributesGoInTheTagAndNodesInside() {
        assertEquals("<p class=\"intro\" id=\"first\">One<br>two</p>",
                p(className("intro"), text("One"), br(), id("first"), none(), group(text("two"))).toString());
    }

    @Test
    void wordsCannotBecomeMarkup() {
        assertEquals("<a href=\"?a=1&amp;b=&quot;&lt;&gt;\">1 &lt; 2 &amp;amp; 3</a>",
                a(href("?a=1&b=\"<>"), text("1 < 2 &amp; 3")).toString());
    }

    @Test
    void stylesAreJoined() {
        assertEquals("<div style=\"top: 1px; left: 2px\"></div>",
                div(style(new Declaration("top", "1px"), new Declaration("left", "2px"))).toString());
    }

    @Test
    void linesAreDrawnStepByStep() {
        assertEquals("M5 12l14 0L-1 3", new PathData().moveTo(5, 12).lineBy(14, 0).lineTo(-1, 3).toString());
    }
}
