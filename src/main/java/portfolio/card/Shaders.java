package portfolio.card;

/**
 * The small programs that run on the graphics card. WebGL only accepts them in
 * its own language, GLSL.
 *
 * The light and colour formulas follow three.js (MIT licence, see
 * THIRD-PARTY.md), which the card's materials were first tuned with.
 */
final class Shaders {
    private Shaders() {
    }

    /** One triangle that covers the whole picture. */
    static final String FULL_SCREEN = """
            out vec2 place;
            void main() {
                vec2 corner = vec2(gl_VertexID == 1 ? 3. : -1., gl_VertexID == 2 ? 3. : -1.);
                place = corner;
                gl_Position = vec4(corner, 0., 1.);
            }
            """;

    /** The view direction for a pixel on one of the six sides of a cube picture. */
    static final String CUBE_SIDE = """
            in vec2 place;
            out vec4 color;
            uniform int side;
            vec3 direction() {
                float x = place.x, y = place.y;
                vec3 d = side == 0 ? vec3(1., -y, -x) : side == 1 ? vec3(-1., -y, x)
                    : side == 2 ? vec3(x, 1., y) : side == 3 ? vec3(x, -1., -y)
                    : side == 4 ? vec3(x, -y, 1.) : vec3(-x, -y, -1.);
                return normalize(d);
            }
            """;

    /**
     * What the card's surroundings look like from the middle: a white room with
     * a lamp, some boxes, and bright panels. Each box is its centre, size, turn
     * and brightness; a brightness of zero means it is only lit by the lamp.
     */
    static final String ROOM = CUBE_SIDE + """
            const vec3 EYE = vec3(0., 3.5, 0.);
            const vec3 LAMP = vec3(.418, 16.199, .3);
            uniform vec4 boxes[2 * BOXES];
            uniform float turns[BOXES];

            vec3 lit(vec3 at, vec3 normal) {
                vec3 to = LAMP - at;
                float far = length(to);
                float fade = clamp(1. - pow(far / 28., 4.), 0., 1.);
                return vec3(900. * fade * fade / max(far * far, .01) * max(dot(normal, to / far), 0.) * .3183 * .96);
            }

            void main() {
                vec3 ray = direction();
                vec3 middle = vec3(-.757, 13.219, .717), halfRoom = vec3(31.713, 28.305, 28.591) * .5;
                vec3 out3 = (sign(ray) * halfRoom - (EYE - middle)) / ray;
                float nearest = min(out3.x, min(out3.y, out3.z));
                vec3 wall = -sign(ray) * step(out3, vec3(nearest));
                vec3 seen = lit(EYE + ray * nearest, normalize(wall));
                for (int i = 0; i < BOXES; i++) {
                    float c = cos(turns[i]), s = sin(turns[i]);
                    mat3 back = mat3(c, 0., s, 0., 1., 0., -s, 0., c);
                    vec3 from = back * (EYE - boxes[2 * i].xyz), along = back * ray;
                    vec3 halfSize = boxes[2 * i + 1].xyz * .5;
                    vec3 enter = (-sign(along) * halfSize - from) / along, leave = (sign(along) * halfSize - from) / along;
                    float t = max(enter.x, max(enter.y, enter.z));
                    if (t > 0. && t < nearest && t <= min(leave.x, min(leave.y, leave.z))) {
                        nearest = t;
                        float brightness = boxes[2 * i].w;
                        vec3 normal = transpose(back) * (-sign(along) * step(vec3(t), enter));
                        seen = brightness > 0. ? vec3(brightness) : lit(EYE + ray * t, normalize(normal));
                    }
                }
                color = vec4(seen, 1.);
            }
            """;

    /** Evenly scattered numbers from 0 to 1, by reversing the bits of a counter. */
    private static final String SCATTER = """
            float reversed(uint bits) {
                bits = (bits << 16u) | (bits >> 16u);
                bits = ((bits & 0x55555555u) << 1u) | ((bits & 0xAAAAAAAAu) >> 1u);
                bits = ((bits & 0x33333333u) << 2u) | ((bits & 0xCCCCCCCCu) >> 2u);
                bits = ((bits & 0x0F0F0F0Fu) << 4u) | ((bits & 0xF0F0F0F0u) >> 4u);
                bits = ((bits & 0x00FF00FFu) << 8u) | ((bits & 0xFF00FF00u) >> 8u);
                return float(bits) * 2.3283064365386963e-10;
            }
            """;

    /** Blurs the room as a surface of a given roughness would reflect it. */
    static final String BLUR = CUBE_SIDE + SCATTER + """
            uniform samplerCube room;
            uniform float roughness;
            uniform float roomSize;
            const int SAMPLES = 512;

            void main() {
                vec3 n = direction();
                vec3 x = normalize(cross(abs(n.z) < .999 ? vec3(0., 0., 1.) : vec3(1., 0., 0.), n)), y = cross(n, x);
                float a = roughness * roughness, a2 = a * a, weight = 0.;
                vec3 sum = vec3(0.);
                for (int i = 0; i < SAMPLES; i++) {
                    float u = (float(i) + .5) / float(SAMPLES), angle = 6.2831853 * reversed(uint(i));
                    float c = sqrt((1. - u) / (1. + (a2 - 1.) * u)), s = sqrt(1. - c * c);
                    vec3 h = x * (s * cos(angle)) + y * (s * sin(angle)) + n * c;
                    vec3 l = reflect(-n, h);
                    float facing = dot(n, l);
                    if (facing > 0.) {
                        // Rare directions read a smaller, already averaged copy.
                        float d = c * c * (a2 - 1.) + 1., chance = a2 / (3.14159265 * d * d) * .25;
                        float share = 1. / (float(SAMPLES) * chance), texel = 12.5663706 / (6. * roomSize * roomSize);
                        sum += textureLod(room, l, max(0., .5 * log2(share / texel) + 1.)).rgb * facing;
                        weight += facing;
                    }
                }
                color = vec4(sum / weight, 1.);
            }
            """;

    /**
     * A small table: across is roughness, up is how squarely the surface is
     * seen. It holds how much light a surface reflects in all, as a share of
     * its own colour (red) plus a part that is always white (green).
     */
    static final String REFLECTANCE = SCATTER + """
            in vec2 place;
            out vec4 color;
            const int SAMPLES = 1024;
            void main() {
                vec2 spot = place * .5 + .5;
                float a = spot.x * spot.x, a2 = a * a, nv = spot.y;
                vec3 v = vec3(sqrt(1. - nv * nv), 0., nv);
                vec2 sum = vec2(0.);
                for (int i = 0; i < SAMPLES; i++) {
                    float u = (float(i) + .5) / float(SAMPLES), angle = 6.2831853 * reversed(uint(i));
                    float c = sqrt((1. - u) / (1. + (a2 - 1.) * u)), s = sqrt(1. - c * c);
                    vec3 h = vec3(s * cos(angle), s * sin(angle), c);
                    float vh = max(dot(v, h), 0.), nl = 2. * vh * h.z - nv;
                    if (nl > 0.) {
                        float seen = 2. * nl * vh / (c * (nl * sqrt(a2 + (1. - a2) * nv * nv)
                            + nv * sqrt(a2 + (1. - a2) * nl * nl)));
                        float glance = pow(1. - vh, 5.);
                        sum += vec2(1. - glance, glance) * seen;
                    }
                }
                color = vec4(sum / float(SAMPLES), 0., 1.);
            }
            """;

    static final String VERTEX = """
            layout(location = 0) in vec3 position;
            layout(location = 1) in vec3 normal;
            layout(location = 2) in vec2 picture;
            uniform mat4 body, camera;
            uniform bool nicked;
            out vec3 at, facing, onCard;
            out vec2 spot;
            void main() {
                vec3 p = position;
                if (nicked) {
                    // Two small dents where the welded edge has been knocked.
                    float edge = smoothstep(1.20, 1.30, abs(p.x));
                    float nick = exp(-pow((p.y + 1.72) * 19., 2.)) + .6 * exp(-pow((p.y - .7) * 28., 2.));
                    p.x -= sign(p.x) * nick * edge * .0077;
                }
                onCard = position;
                spot = picture;
                facing = mat3(body) * normal;
                vec4 world = body * vec4(p, 1.);
                at = world.xyz;
                gl_Position = camera * world;
            }
            """;

    private static final String TONE = """
            vec3 display(vec3 c) {
                return mix(1.055 * pow(c, vec3(1. / 2.4)) - .055, c * 12.92, vec3(lessThanEqual(c, vec3(.0031308))));
            }
            vec3 film(vec3 c) {
                c = mat3(.59719, .07600, .02840, .35458, .90834, .13383, .04823, .01566, .83777) * (c / .6);
                c = (c * (c + .0245786) - .000090537) / (c * (.983729 * c + .4329510) + .238081);
                c = mat3(1.60475, -.10208, -.00327, -.53108, 1.10813, -.07276, -.07367, -.00605, 1.07602) * c;
                return clamp(c, 0., 1.);
            }
            """;

    /** Paper, metal, fabric and clear plastic under two lights and the room. */
    static final String SURFACE = TONE + """
            in vec3 at, facing, onCard;
            out vec4 color;
            uniform vec3 eye, tint;
            uniform float metal, roughness;
            // 0 is solid, 1 is the clear film, 2 its welded edge.
            uniform int kind;
            uniform samplerCube surroundings;
            uniform sampler2D reflectance;
            uniform float blurriest;
            const float PI = 3.14159265;

            vec3 fresnel(vec3 f0, float facing) {
                return f0 + (1. - f0) * exp2((-5.55473 * facing - 6.98316) * facing);
            }

            void main() {
                vec3 v = normalize(eye - at), smoothNormal = normalize(facing), n = smoothNormal;
                if (kind == 1) {
                    // Real vinyl is never quite flat.
                    n = normalize(n + vec3(.018 * sin(onCard.y * 3.1 + onCard.x * 1.4),
                        .011 * cos(onCard.x * 4.2 - onCard.y * 1.3), 0.));
                }
                vec3 bend = max(abs(dFdx(smoothNormal)), abs(dFdy(smoothNormal)));
                float rough = min(max(roughness, .0525) + max(bend.x, max(bend.y, bend.z)), 1.);
                float nv = clamp(dot(n, v), 0., 1.);

                // How much the surface reflects in all, once and more than once.
                vec2 share = texture(reflectance, vec2(rough, nv)).rg;
                float once = share.x + share.y;
                vec3 body = tint * (1. - metal), f0 = mix(vec3(.04), tint, metal);
                vec3 single = f0 * share.x + share.y;
                vec3 average = f0 + (1. - f0) * .047619;
                vec3 several = single * average / (1. - (1. - once) * average) * (1. - once);
                float plain = .04 * share.x + share.y, plainAverage = .04 + .96 * .047619;
                float left = 1. - plain - plain * plainAverage / (1. - (1. - once) * plainAverage) * (1. - once);

                vec3 light = body * left * .35 / PI;
                float a = rough * rough, a2 = a * a;
                for (int i = 0; i < 2; i++) {
                    vec3 l = i == 0 ? normalize(vec3(-3., 6., 7.)) : normalize(vec3(5., 2., 4.));
                    vec3 power = i == 0 ? 2.5 * vec3(1., .9301, .7913) : .7 * vec3(.8070, .8714, 1.);
                    float nl = clamp(dot(n, l), 0., 1.);
                    vec3 h = normalize(l + v);
                    float nh = clamp(dot(n, h), 0., 1.), vh = clamp(dot(v, h), 0., 1.);
                    float gather = .5 / max(nl * sqrt(a2 + (1. - a2) * nv * nv) + nv * sqrt(a2 + (1. - a2) * nl * nl), 1e-6);
                    float d = nh * nh * (a2 - 1.) + 1., spread = a2 / (PI * d * d);
                    light += power * nl * (fresnel(f0, vh) * gather * spread * (1. + f0 * (1. / once - 1.))
                        + body / PI * (1. - fresnel(vec3(.04), vh)));
                }
                vec3 all = textureLod(surroundings, n, blurriest).rgb * .65;
                vec3 mirror = normalize(mix(reflect(-v, n), n, rough * rough * rough * rough));
                light += textureLod(surroundings, mirror, rough * blurriest).rgb * .65 * single
                    + all * (several + body * left);

                float alpha = 1.;
                if (kind > 0) {
                    // The film shows only what it reflects, more so at a glancing angle,
                    // and keeps bright highlights bright.
                    float least = kind == 1 ? .035 : .18;
                    alpha = clamp((least + (1. - least) * pow(1. - clamp(abs(dot(n, v)), 0., 1.), 5.)) * 1.018, 0., 1.);
                    float energy = max(light.r, max(light.g, light.b));
                    alpha = max(alpha, smoothstep(.9, 4., energy) * (kind == 1 ? .34 : .65));
                }
                color = vec4(display(film(light)), alpha);
            }
            """;

    /** A picture shown as it is, untouched by the lights. */
    static final String PICTURE = TONE + """
            in vec2 spot;
            out vec4 color;
            uniform sampler2D image;
            uniform float strength;
            uniform bool toned;
            void main() {
                vec4 c = texture(image, spot);
                color = vec4(display(toned ? film(c.rgb) : c.rgb), c.a * strength);
            }
            """;

    static final String DEPTH = """
            void main() {
            }
            """;

    /** The wall is invisible except for the soft shadow that falls on it. */
    static final String SHADOW = """
            in vec3 at;
            out vec4 color;
            uniform highp sampler2DShadow shade;
            uniform mat4 lamp;
            void main() {
                vec3 place = (lamp * vec4(at + vec3(0., 0., .03), 1.)).xyz * .5 + .5;
                float lit = 1.;
                if (all(greaterThanEqual(place.xy, vec2(0.))) && all(lessThanEqual(place, vec3(1.)))) {
                    // Five spots on a small disc, turned differently at each pixel.
                    float turn = 6.2831853 * fract(52.9829189 * fract(dot(gl_FragCoord.xy, vec2(.06711056, .00583715))));
                    lit = 0.;
                    for (int i = 0; i < 5; i++) {
                        float angle = float(i) * 2.39996323 + turn, far = sqrt((float(i) + .5) / 5.) * 5. / 1024.;
                        lit += .2 * texture(shade, vec3(place.xy + far * vec2(cos(angle), sin(angle)), place.z - .0005));
                    }
                }
                color = vec4(0., 0., 0., .13 * (1. - lit));
            }
            """;
}
