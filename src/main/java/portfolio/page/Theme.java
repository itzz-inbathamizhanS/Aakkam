package portfolio.page;

import portfolio.css.Variable;

/** The named values that the written styles share. */
public final class Theme {
    static final Variable EASE_OUT = new Variable("ease-out");
    static final Variable EASE_DRAWER = new Variable("ease-drawer");
    static final Variable PAGE_GUTTER = new Variable("page-gutter");
    /** The size of the big name. */
    public static final Variable NAME_SIZE = new Variable("name-size");
    static final Variable SELECTION = new Variable("selection");
    /** The colour of a preview that holds a plain fact. */
    static final Variable FACT = new Variable("fact");
    static final Variable BOARD_HEIGHT = new Variable("board-height");

    private Theme() {
    }
}
