package portfolio.css;

/** The words that the browser script uses too. The rest are in PageKeyword, to keep the script small. */
public enum Keyword implements Value {
    DEFAULT("default"),
    GRAB("grab"),
    GRABBING("grabbing"),
    HIDDEN("hidden"),
    LINEAR("linear"),
    NONE("none");

    private final String css;

    Keyword(String css) {
        this.css = css;
    }

    @Override
    public String toString() {
        return css;
    }
}
