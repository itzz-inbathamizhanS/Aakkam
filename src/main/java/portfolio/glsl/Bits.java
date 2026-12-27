package portfolio.glsl;

/** Thirty-two bits. */
public final class Bits extends Value<Bits> {
    public Bits(String name) {
        super(name);
    }

    @Override
    String type() {
        return "uint";
    }

    @Override
    Bits of(String text) {
        return new Bits(text);
    }

    public Bits left(int places) {
        return new Bits("(" + text + " << " + places + ")");
    }

    public Bits right(int places) {
        return new Bits("(" + text + " >> " + places + ")");
    }

    public Bits and(int mask) {
        return new Bits("(" + text + " & 0x" + Integer.toHexString(mask) + "u)");
    }

    public Bits or(Bits other) {
        return new Bits(Numeric.join(this, " | ", other));
    }

    /** As a number from 0 up to 2 to the power 32. */
    public Num num() {
        return new Num("float(" + text + ")");
    }
}
