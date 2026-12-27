package portfolio.content;

/** What an exploration is about. Each category puts its cards up with its own pin colour. */
public enum Category {
    SAFE("security and trust", "blue"),
    LAB("research", "orange"),
    PLAY("play", "pink");

    private final String label;
    private final String pin;

    Category(String label, String pin) {
        this.label = label;
        this.pin = pin;
    }

    public String label() {
        return label;
    }

    public String pin() {
        return pin;
    }

    /** The sheet with every frame of this category's pin. */
    public String pinPicture() {
        return "explorations/pins/" + pin + ".webp";
    }
}
