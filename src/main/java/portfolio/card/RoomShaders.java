package portfolio.card;

import static portfolio.glsl.Functions.*;

import portfolio.glsl.Bits;
import portfolio.glsl.CubePicture;
import portfolio.glsl.Int;
import portfolio.glsl.M3;
import portfolio.glsl.Num;
import portfolio.glsl.Row;
import portfolio.glsl.Shader;
import portfolio.glsl.V2;
import portfolio.glsl.V3;
import portfolio.glsl.V4;

/**
 * The programs that prepare the card's surroundings, once, before anything is
 * shown.
 *
 * The light formulas follow three.js (MIT licence, see THIRD-PARTY.md), which
 * the card's materials were first tuned with.
 */
final class RoomShaders {
    private RoomShaders() {
    }

    /** One triangle that covers the whole picture. */
    static final class FullScreen extends Shader {
        private final V2 place = out(new V2("place"));

        @Override
        protected void main() {
            set(place, v2(pick(corner().is(1), 3, -1), pick(corner().is(2), 3, -1)));
            place(v4(place, 0, 1));
        }
    }

    /** Colours the pixels of that triangle. Its middle is 0, 0 and its edges are at -1 and 1. */
    private abstract static class Pixels extends Shader {
        final V2 place = in(new V2("place"));
        final V4 color = out(new V4("color"));

        /**
         * One of many evenly scattered directions around z, closer together
         * the smoother the surface is.
         */
        final V3 scattered(Int i, int samples, Num a2) {
            Num u = let(i.num().plus(.5).over(samples)), angle = let(reversed(i.bits()).times(6.2831853));
            Num c = let(sqrt(num(1).minus(u).over(a2.minus(1).times(u).plus(1))));
            Num s = let(sqrt(num(1).minus(c.times(c))));
            return let(v3(s.times(cos(angle)), s.times(sin(angle)), c));
        }

        /** Evenly scattered numbers from 0 to 1, by reversing the bits of a counter. */
        private Num reversed(Bits counter) {
            Bits bits = let(counter);
            set(bits, bits.left(16).or(bits.right(16)));
            set(bits, bits.and(0x55555555).left(1).or(bits.and(0xAAAAAAAA).right(1)));
            set(bits, bits.and(0x33333333).left(2).or(bits.and(0xCCCCCCCC).right(2)));
            set(bits, bits.and(0x0F0F0F0F).left(4).or(bits.and(0xF0F0F0F0).right(4)));
            set(bits, bits.and(0x00FF00FF).left(8).or(bits.and(0xFF00FF00).right(8)));
            return bits.num().times(2.3283064365386963e-10);
        }
    }

    /** Colours one of the six sides of a cube picture. */
    private abstract static class CubeSide extends Pixels {
        private final Int side = uniform(new Int("side"));

        /** The view direction for a pixel. */
        final V3 direction() {
            Num x = place.x(), y = place.y(), one = num(1), back = num(-1);
            V3 d = pick(side.is(0), v3(one, y.negative(), x.negative()),
                    pick(side.is(1), v3(back, y.negative(), x),
                    pick(side.is(2), v3(x, one, y),
                    pick(side.is(3), v3(x, back, y.negative()),
                    pick(side.is(4), v3(x, y.negative(), one),
                    v3(x.negative(), y.negative(), back))))));
            return let(normalize(d));
        }
    }

    /**
     * What the card's surroundings look like from the middle: a white room with
     * a lamp, some boxes, and bright panels. Each box is its centre, size, turn
     * and brightness; a brightness of zero means it is only lit by the lamp.
     */
    static final class Room extends CubeSide {
        private final int count;
        private final Row<V4> boxes;
        private final Row<Num> turns;

        Room(int count) {
            this.count = count;
            boxes = uniforms(2 * count, new V4("boxes"));
            turns = uniforms(count, new Num("turns"));
        }

        @Override
        protected void main() {
            V3 eye = v3(0, 3.5, 0), middle = v3(-.757, 13.219, .717);
            V3 halfRoom = v3(31.713, 28.305, 28.591).times(.5);
            V3 ray = direction();
            V3 exit = let(sign(ray).times(halfRoom).minus(eye.minus(middle)).over(ray));
            Num nearest = let(smallest(exit));
            V3 wall = sign(ray).negative().times(step(exit, v3(nearest)));
            V3 seen = let(lit(eye.plus(ray.times(nearest)), normalize(wall)));
            repeat(count, i -> {
                V4 place = boxes.at(i.times(2)), size = boxes.at(i.times(2).plus(1));
                Num c = let(cos(turns.at(i))), s = let(sin(turns.at(i))), zero = num(0);
                M3 back = let(m3(v3(c, zero, s), v3(0, 1, 0), v3(s.negative(), zero, c)));
                V3 from = let(back.times(eye.minus(place.xyz()))), along = let(back.times(ray));
                V3 halfSize = let(size.xyz().times(.5));
                V3 enter = let(sign(along).negative().times(halfSize).minus(from).over(along));
                V3 leave = let(sign(along).times(halfSize).minus(from).over(along));
                Num t = let(largest(enter));
                when(t.above(0).and(t.below(nearest)).and(t.atMost(smallest(leave))), () -> {
                    set(nearest, t);
                    Num brightness = place.w();
                    V3 normal = transpose(back).times(sign(along).negative().times(step(v3(t), enter)));
                    set(seen, pick(brightness.above(0), v3(brightness),
                            lit(eye.plus(ray.times(t)), normalize(normal))));
                });
            });
            set(color, v4(seen, 1));
        }

        /** How bright the lamp makes a place. */
        private V3 lit(V3 at, V3 normal) {
            V3 to = let(v3(.418, 16.199, .3).minus(at));
            Num far = let(length(to));
            Num fade = let(clamp(num(1).minus(pow(far.over(28), 4)), 0, 1));
            return v3(num(900).times(fade).times(fade).over(max(far.times(far), .01))
                    .times(max(dot(normal, to.over(far)), 0)).times(.3183).times(.96));
        }
    }

    /** Blurs the room as a surface of a given roughness would reflect it. */
    static final class Blur extends CubeSide {
        private static final int SAMPLES = 512;

        private final CubePicture room = uniform(new CubePicture("room"));
        private final Num roughness = uniform(new Num("roughness"));
        private final Num roomSize = uniform(new Num("roomSize"));

        @Override
        protected void main() {
            V3 n = direction();
            V3 x = let(normalize(cross(pick(abs(n.z()).below(num(.999)), v3(0, 0, 1), v3(1, 0, 0)), n)));
            V3 y = let(cross(n, x));
            Num a = let(roughness.times(roughness)), a2 = let(a.times(a)), weight = let(num(0));
            V3 sum = let(v3(0));
            repeat(SAMPLES, i -> {
                V3 way = scattered(i, SAMPLES, a2);
                Num c = way.z();
                V3 h = x.times(way.x()).plus(y.times(way.y())).plus(n.times(c));
                V3 l = let(reflect(n.negative(), h));
                Num facing = let(dot(n, l));
                when(facing.above(0), () -> {
                    // Rare directions read a smaller, already averaged copy.
                    Num d = let(c.times(c).times(a2.minus(1)).plus(1));
                    Num chance = a2.over(num(3.14159265).times(d).times(d)).times(.25);
                    Num share = num(1).over(num(SAMPLES).times(chance));
                    Num texel = num(12.5663706).over(num(6).times(roomSize).times(roomSize));
                    Num level = max(log2(share.over(texel)).times(.5).plus(1), 0);
                    add(sum, room.at(l, level).xyz().times(facing));
                    add(weight, facing);
                });
            });
            set(color, v4(sum.over(weight), 1));
        }
    }

    /**
     * A small table: across is roughness, up is how squarely the surface is
     * seen. It holds how much light a surface reflects in all, as a share of
     * its own colour (red) plus a part that is always white (green).
     */
    static final class Reflectance extends Pixels {
        private static final int SAMPLES = 1024;

        @Override
        protected void main() {
            V2 spot = let(place.times(.5).plus(.5));
            Num a = let(spot.x().times(spot.x())), a2 = let(a.times(a)), nv = spot.y();
            V3 v = let(v3(sqrt(num(1).minus(nv.times(nv))), num(0), nv));
            V2 sum = let(v2(0, 0));
            repeat(SAMPLES, i -> {
                V3 h = scattered(i, SAMPLES, a2);
                Num c = h.z(), vh = let(max(dot(v, h), 0)), nl = let(num(2).times(vh).times(c).minus(nv));
                when(nl.above(0), () -> {
                    Num seen = num(2).times(nl).times(vh)
                            .over(c.times(nl.times(shaded(a2, nv)).plus(nv.times(shaded(a2, nl)))));
                    Num glance = let(pow(num(1).minus(vh), 5));
                    add(sum, v2(num(1).minus(glance), glance).times(seen));
                });
            });
            set(color, v4(sum.over(num(SAMPLES)), 0, 1));
        }
    }

    /**
     * How the tiny bumps of a rough surface get in each other's light. Used
     * once for the angle to the light and once for the angle to the eye.
     */
    static Num shaded(Num a2, Num angle) {
        return sqrt(a2.plus(num(1).minus(a2).times(angle).times(angle)));
    }
}
