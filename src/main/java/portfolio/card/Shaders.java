package portfolio.card;

import static portfolio.glsl.Functions.*;

import portfolio.glsl.Bool;
import portfolio.glsl.CubePicture;
import portfolio.glsl.DepthPicture;
import portfolio.glsl.Int;
import portfolio.glsl.M4;
import portfolio.glsl.Num;
import portfolio.glsl.Picture;
import portfolio.glsl.Shader;
import portfolio.glsl.V2;
import portfolio.glsl.V3;
import portfolio.glsl.V4;

/**
 * The programs that draw the card, its hardware and its shadow.
 *
 * The light and colour formulas, here and in RoomShaders, follow three.js,
 * which the card's materials were first tuned with:
 *
 * The MIT License
 *
 * Copyright © 2010-2026 three.js authors
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
 * THE SOFTWARE.
 */
final class Shaders {
    private Shaders() {
    }

    /** Puts the corners of a mesh in the picture, for all the programs below. */
    static final class Corners extends Shader {
        private final V3 position = in(0, new V3("position"));
        private final V3 normal = in(1, new V3("normal"));
        private final V2 picture = in(2, new V2("picture"));
        private final M4 body = uniform(new M4("body"));
        private final M4 camera = uniform(new M4("camera"));
        private final Bool nicked = uniform(new Bool("nicked"));
        private final V3 at = out(new V3("at"));
        private final V3 facing = out(new V3("facing"));
        private final V3 onCard = out(new V3("onCard"));
        private final V2 spot = out(new V2("spot"));

        @Override
        protected void main() {
            V3 p = let(position);
            when(nicked, () -> {
                // Two small dents where the welded edge has been knocked.
                Num edge = smoothstep(1.20, 1.30, abs(p.x()));
                Num nick = dent(p.y().plus(1.72).times(19)).plus(dent(p.y().minus(.7).times(28)).times(.6));
                subtract(p.x(), sign(p.x()).times(nick).times(edge).times(.0077));
            });
            set(onCard, position);
            set(spot, picture);
            set(facing, body.m3().times(normal));
            V4 world = let(body.times(v4(p, 1)));
            set(at, world.xyz());
            place(camera.times(world));
        }

        private static Num dent(Num along) {
            return exp(pow(along, 2).negative());
        }
    }

    /** Turns amounts of light into the colours of a screen. */
    private abstract static class Toned extends Shader {
        final V4 color = out(new V4("color"));

        final V3 display(V3 light) {
            V3 c = let(light);
            V3 bright = pow(c, v3(num(1).over(2.4))).times(1.055).minus(.055);
            return mix(bright, c.times(12.92), step(c, v3(.0031308)));
        }

        /** Very bright light fades to white, as on film. */
        final V3 film(V3 light) {
            V3 c = let(m3(v3(.59719, .07600, .02840), v3(.35458, .90834, .13383), v3(.04823, .01566, .83777))
                    .times(light.over(.6)));
            V3 above = c.times(c.plus(.0245786)).minus(.000090537);
            V3 below = c.times(c.times(.983729).plus(.4329510)).plus(.238081);
            return clamp(m3(v3(1.60475, -.10208, -.00327), v3(-.53108, 1.10813, -.07276), v3(-.07367, -.00605, 1.07602))
                    .times(above.over(below)), 0, 1);
        }
    }

    /** Paper, metal, fabric and clear plastic under two lights and the room. */
    static final class Surface extends Toned {
        private static final double PI = 3.14159265;

        private final V3 at = in(new V3("at"));
        private final V3 facing = in(new V3("facing"));
        private final V3 onCard = in(new V3("onCard"));
        private final V3 eye = uniform(new V3("eye"));
        private final V3 tint = uniform(new V3("tint"));
        private final Num metal = uniform(new Num("metal"));
        private final Num roughness = uniform(new Num("roughness"));
        /** 0 is solid, 1 is the clear film, 2 its welded edge. */
        private final Int kind = uniform(new Int("kind"));
        private final CubePicture surroundings = uniform(new CubePicture("surroundings"));
        private final Picture reflectance = uniform(new Picture("reflectance"));
        private final Num blurriest = uniform(new Num("blurriest"));

        @Override
        protected void main() {
            V3 v = let(normalize(eye.minus(at))), smoothNormal = let(normalize(facing)), n = let(smoothNormal);
            when(kind.is(1), () -> {
                // Real vinyl is never quite flat.
                Num x = onCard.x(), y = onCard.y();
                set(n, normalize(n.plus(v3(sin(y.times(3.1).plus(x.times(1.4))).times(.018),
                        cos(x.times(4.2).minus(y.times(1.3))).times(.011), num(0)))));
            });
            V3 bend = let(max(abs(changeAcross(smoothNormal)), abs(changeUp(smoothNormal))));
            Num rough = let(min(max(roughness, .0525).plus(largest(bend)), 1));
            Num nv = let(clamp(dot(n, v), 0, 1));

            // How much the surface reflects in all, once and more than once.
            V2 share = let(reflectance.at(v2(rough, nv)).xy());
            Num once = let(share.x().plus(share.y())), lost = num(1).minus(once);
            V3 body = let(tint.times(num(1).minus(metal))), f0 = let(mix(v3(.04), tint, metal));
            V3 single = let(f0.times(share.x()).plus(share.y()));
            V3 average = let(f0.plus(num(1).minus(f0).times(.047619)));
            V3 several = let(single.times(average).over(num(1).minus(average.times(lost))).times(lost));
            Num plain = let(share.x().times(.04).plus(share.y()));
            Num plainAverage = let(num(.96).times(.047619).plus(.04));
            Num left = let(num(1).minus(plain).minus(plain.times(plainAverage)
                    .over(num(1).minus(lost.times(plainAverage))).times(lost)));

            V3 light = let(body.times(left).times(.35).over(PI));
            Num a = let(rough.times(rough)), a2 = let(a.times(a));
            V3[] lamps = {v3(-3, 6, 7), v3(5, 2, 4)};
            V3[] powers = {v3(1, .9301, .7913).times(2.5), v3(.8070, .8714, 1).times(.7)};
            for (int i = 0; i < lamps.length; i++) {
                V3 l = let(normalize(lamps[i]));
                Num nl = let(clamp(dot(n, l), 0, 1));
                V3 h = let(normalize(l.plus(v)));
                Num nh = let(clamp(dot(n, h), 0, 1)), vh = let(clamp(dot(v, h), 0, 1));
                Num gather = num(.5).over(max(nl.times(RoomShaders.shaded(a2, nv))
                        .plus(nv.times(RoomShaders.shaded(a2, nl))), 1e-6));
                Num d = let(nh.times(nh).times(a2.minus(1)).plus(1));
                Num spread = a2.over(num(PI).times(d).times(d));
                V3 again = f0.times(num(1).over(once).minus(1)).plus(1);
                V3 mirrored = fresnel(f0, vh).times(gather).times(spread).times(again);
                V3 scattered = body.over(PI).times(num(1).minus(fresnel(v3(.04), vh)));
                add(light, powers[i].times(nl).times(mirrored.plus(scattered)));
            }
            V3 all = surroundings.at(n, blurriest).xyz().times(.65);
            V3 mirror = normalize(mix(reflect(v.negative(), n), n, rough.times(rough).times(rough).times(rough)));
            add(light, surroundings.at(mirror, rough.times(blurriest)).xyz().times(.65).times(single)
                    .plus(all.times(several.plus(body.times(left)))));

            Num alpha = let(num(1));
            when(kind.above(0), () -> {
                // The film shows only what it reflects, more so at a glancing angle,
                // and keeps bright highlights bright.
                Num least = let(pick(kind.is(1), .035, .18));
                Num glance = pow(num(1).minus(clamp(abs(dot(n, v)), 0, 1)), 5);
                set(alpha, clamp(least.plus(num(1).minus(least).times(glance)).times(1.018), 0, 1));
                Num shine = smoothstep(.9, 4, largest(light));
                set(alpha, max(alpha, shine.times(pick(kind.is(1), .34, .65))));
            });
            set(color, v4(display(film(light)), alpha));
        }

        /** Everything reflects more at a glancing angle. */
        private static V3 fresnel(V3 f0, Num facing) {
            return f0.plus(num(1).minus(f0)
                    .times(exp2(facing.times(-5.55473).minus(6.98316).times(facing))));
        }
    }

    /** A picture shown as it is, untouched by the lights. */
    static final class Print extends Toned {
        private final V2 spot = in(new V2("spot"));
        private final Picture image = uniform(new Picture("image"));
        private final Num strength = uniform(new Num("strength"));
        private final Bool toned = uniform(new Bool("toned"));

        @Override
        protected void main() {
            V4 c = let(image.at(spot));
            V3 seen = let(c.xyz());
            when(toned, () -> set(seen, film(seen)));
            set(color, v4(display(seen), c.w().times(strength)));
        }
    }

    /** Only how far away things are matters here, and that is recorded anyway. */
    static final class Depth extends Shader {
        @Override
        protected void main() {
        }
    }

    /** The wall is invisible except for the soft shadow that falls on it. */
    static final class Shadow extends Shader {
        private final V3 at = in(new V3("at"));
        private final V4 color = out(new V4("color"));
        private final DepthPicture shade = uniform(new DepthPicture("shade"));
        private final M4 lamp = uniform(new M4("lamp"));

        @Override
        protected void main() {
            V3 place = let(lamp.times(v4(at.plus(v3(0, 0, .03)), 1)).xyz().times(.5).plus(.5));
            Num lit = let(num(1));
            Bool inside = smallest(place).atLeast(0).and(largest(place).atMost(1));
            when(inside, () -> {
                // Five spots on a small disc, turned differently at each pixel.
                Num turn = let(fract(fract(dot(pixel(), v2(.06711056, .00583715))).times(52.9829189))
                        .times(6.2831853));
                set(lit, num(0));
                repeat(5, i -> {
                    Num angle = let(i.num().times(2.39996323).plus(turn));
                    Num far = sqrt(i.num().plus(.5).over(5)).times(5).over(1024);
                    V2 spot = place.xy().plus(v2(cos(angle), sin(angle)).times(far));
                    add(lit, shade.light(v3(spot, place.z().minus(.0005))).times(.2));
                });
            });
            set(color, v4(v3(0), num(1).minus(lit).times(.13)));
        }
    }
}
