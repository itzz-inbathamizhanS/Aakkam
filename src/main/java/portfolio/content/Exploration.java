package portfolio.content;

/**
 * One card on the pinboard. It shows its poster. A moving card also has a small looping
 * video for the board and a larger one for the lightbox; both are null on a still card.
 * Without a spot, the board finds room for the card by itself.
 */
public record Exploration(String title, String note, String link, Spot spot, Category category,
                          String poster, int width, int height, String boardVideo, String fullVideo) {
    public Exploration(String title, String note, String link, Spot spot, Category category,
                       String poster, int width, int height) {
        this(title, note, link, spot, category, poster, width, height, null, null);
    }

    public Exploration withVideos(String boardVideo, String fullVideo) {
        return new Exploration(title, note, link, spot, category, poster, width, height, boardVideo, fullVideo);
    }

    /** Where a card hangs: x in percent of the board, y in pixels, and its tilt in degrees. */
    public record Spot(double x, double y, double angle) {
    }
}
