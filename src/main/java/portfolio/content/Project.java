package portfolio.content;

import java.util.List;

/** One of the large projects. It always has three previews. */
public record Project(String name, String slug, String link, String date, String description,
                      List<Preview> previews) {

    public sealed interface Preview permits Picture, Fact {
    }

    /** A screenshot, 890 x 676. */
    public record Picture(String file) implements Preview {
    }

    /** A coloured card with a plain fact, for work without screenshots. The colour is 0xRRGGBB. */
    public record Fact(String big, String small, int color) implements Preview {
    }
}
