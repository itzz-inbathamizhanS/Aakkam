package portfolio.css;

/** A value that is already written out. */
record Text(String text) implements Value {
    @Override
    public String toString() {
        return text;
    }

    /** Whole numbers go without a point. */
    static String of(double number) {
        int whole = (int) number;
        return whole == number ? String.valueOf(whole) : String.valueOf(number);
    }

    static String join(String separator, Value... values) {
        StringBuilder text = new StringBuilder();
        for (Value value : values) {
            text.append(text.length() == 0 ? "" : separator).append(value);
        }
        return text.toString();
    }
}
