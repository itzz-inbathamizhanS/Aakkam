package portfolio.css;

import java.util.Locale;

/** The words that only the written page uses. */
public enum PageKeyword implements Value {
    ABSOLUTE,
    ALTERNATE,
    AUTO,
    BALANCE,
    BASELINE,
    BLOCK,
    BORDER_BOX,
    CENTER,
    CLIP,
    COLUMN,
    CONTAIN,
    CONTENTS,
    COVER,
    EASE,
    EASE_IN_OUT,
    FIXED,
    FLEX,
    FLEX_START,
    GRID,
    INFINITE,
    INHERIT,
    INLINE,
    INLINE_BLOCK,
    INLINE_FLEX,
    ISOLATE,
    ITALIC,
    LEFT,
    MANDATORY,
    MAX_CONTENT,
    NO_REPEAT,
    NORMAL,
    NOWRAP,
    PADDING_BOX,
    PAN_Y,
    POINTER,
    PRETTY,
    RELATIVE,
    RIGHT,
    SERIF,
    SIZE,
    SOLID,
    SPACE_BETWEEN,
    START,
    SWAP,
    TABULAR_NUMS,
    TRANSPARENT,
    UNDERLINE,
    VISIBLE,
    WHITE,
    WRAP,
    X,
    ZOOM_OUT;

    @Override
    public String toString() {
        return name().toLowerCase(Locale.ROOT).replace('_', '-');
    }
}
