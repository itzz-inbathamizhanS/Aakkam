package portfolio.card;

import java.util.ArrayList;
import java.util.List;
import org.teavm.jso.dom.html.HTMLCanvasElement;
import org.teavm.jso.dom.html.HTMLImageElement;
import org.teavm.jso.webgl.WebGL2RenderingContext;
import org.teavm.jso.webgl.WebGLContextAttributes;
import org.teavm.jso.webgl.WebGLFramebuffer;
import org.teavm.jso.webgl.WebGLProgram;
import org.teavm.jso.webgl.WebGLTexture;
import org.teavm.jso.webgl.WebGLUniformLocation;
import portfolio.glsl.Shader;
import portfolio.math.Mat4;
import portfolio.math.Quat;
import portfolio.math.Vec3;

/** Draws the card, its hardware, the straps and their shadow on a see-through canvas. */
final class Renderer {
    private static final int SHADOW_SIZE = 1024;
    private static final int TEXTURE_MAX_ANISOTROPY_EXT = 0x84FE;
    private static final int MAX_TEXTURE_MAX_ANISOTROPY_EXT = 0x84FF;

    private static final double[] WHITE = {1, 1, 1}, WELD = {.2346, .2623, .2462}, METAL = {.6654, .6939, .6724};
    private static final double[] PAPER = {.8632, .8308, .7379}, PAPER_BACK = {.855, .8228, .7379};
    private static final double[] FABRIC = {.0296, .0395, .0262}, THREAD = {.1845, .2051, .1384};

    private final WebGL2RenderingContext gl;
    private final Suspension suspension;
    private final Camera camera;

    private final Program surface, picture, depth, shadow;
    private final Surroundings surroundings;
    private final WebGLTexture shade;
    private final WebGLFramebuffer shadeFrame;
    private final WebGLTexture print, wear;

    private final Gpu.Triangles wall;
    private final Gpu.Triangles paper, front, rear, seams, bubbles, wearSheet, printSheet, paperBack;
    private final Gpu.Triangles clasp, eye, fold, stitches;
    private final List<Gpu.MovingTriangles> straps = new ArrayList<>();

    private final float[] still = Mat4.place(new float[16], new Vec3(), new Quat());
    private final float[] atCard = new float[16], atClasp = new float[16];
    private final float[] atEye = new float[16], atYoke = new float[16];
    private final float[] lamp = Mat4.lamp(new float[16], new Vec3(-3, 6, 7), -8, 8, -7, 9, .1, 25);
    private int width, height;

    /** A program and the names of the values it takes. */
    private final class Program {
        final WebGLProgram program;
        final WebGLUniformLocation body, camera;

        Program(Gpu gpu, Shader fragment) {
            program = gpu.program(new Shaders.Corners(), fragment);
            body = at("body");
            camera = at("camera");
        }

        WebGLUniformLocation at(String name) {
            return gl.getUniformLocation(program, name);
        }

        void use(float[] view) {
            gl.useProgram(program);
            gl.uniformMatrix4fv(camera, false, view);
        }

        void draw(Gpu.Triangles triangles, float[] place) {
            gl.uniformMatrix4fv(body, false, place);
            triangles.draw();
        }
    }

    private final WebGLUniformLocation tint, metal, roughness, kind, nicked, strength, toned;

    Renderer(HTMLCanvasElement canvas, CardModel model, List<Ribbon> ribbons, HTMLImageElement artwork,
            Suspension suspension, Camera camera) {
        this.suspension = suspension;
        this.camera = camera;
        WebGLContextAttributes options = WebGLContextAttributes.create();
        options.setAlpha(true);
        options.setAntialias(true);
        gl = canvas.getContext("webgl2", options).cast();
        if (gl == null || gl.getExtension("EXT_color_buffer_float") == null
                && gl.getExtension("EXT_color_buffer_half_float") == null) {
            throw new IllegalStateException("This browser can't draw the 3D card");
        }
        Gpu gpu = new Gpu(gl);
        surroundings = new Surroundings(gl, gpu);
        surface = new Program(gpu, new Shaders.Surface());
        picture = new Program(gpu, new Shaders.Print());
        depth = new Program(gpu, new Shaders.Depth());
        shadow = new Program(gpu, new Shaders.Shadow());
        tint = surface.at("tint");
        metal = surface.at("metal");
        roughness = surface.at("roughness");
        kind = surface.at("kind");
        nicked = surface.at("nicked");
        strength = picture.at("strength");
        toned = picture.at("toned");
        gl.useProgram(surface.program);
        gl.uniform1f(surface.at("blurriest"), Surroundings.BLURRIEST);
        gl.uniform1i(surface.at("reflectance"), 1);
        gl.useProgram(shadow.program);
        gl.uniformMatrix4fv(shadow.at("lamp"), false, lamp);

        shade = gl.createTexture();
        shadeFrame = gl.createFramebuffer();
        prepareShade();
        print = texture();
        gl.texImage2D(gl.TEXTURE_2D, 0, gl.SRGB8_ALPHA8, gl.RGBA, gl.UNSIGNED_BYTE, artwork);
        finishTexture();
        wear = texture();
        gl.texImage2D(gl.TEXTURE_2D, 0, gl.SRGB8_ALPHA8, gl.RGBA, gl.UNSIGNED_BYTE, Wear.draw());
        finishTexture();

        wall = gpu.upload(Shapes.rectangle(100, 100).move(0, 0, Suspension.WALL_Z));
        paper = gpu.upload(model.paper);
        front = gpu.upload(model.front);
        rear = gpu.upload(model.rear);
        seams = gpu.upload(model.seams);
        bubbles = gpu.upload(model.bubbles);
        wearSheet = gpu.upload(model.wear);
        printSheet = gpu.upload(model.print);
        paperBack = gpu.upload(model.paperBack);
        clasp = gpu.upload(model.clasp);
        eye = gpu.upload(model.eye);
        fold = gpu.upload(model.fold);
        stitches = gpu.upload(model.stitches);
        for (Ribbon ribbon : ribbons) {
            straps.add(gpu.upload(ribbon));
        }
        // Colours are blended as usual, coverage adds up, for the page underneath.
        gl.blendFuncSeparate(gl.SRC_ALPHA, gl.ONE_MINUS_SRC_ALPHA, gl.ONE, gl.ONE_MINUS_SRC_ALPHA);
        gl.depthFunc(gl.LEQUAL);
        gl.polygonOffset(-1, 0);
        gl.clearColor(0, 0, 0, 0);
    }

    private void prepareShade() {
        gl.bindTexture(gl.TEXTURE_2D, shade);
        gl.texStorage2D(gl.TEXTURE_2D, 1, gl.DEPTH_COMPONENT24, SHADOW_SIZE, SHADOW_SIZE);
        gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_MIN_FILTER, gl.LINEAR);
        gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_MAG_FILTER, gl.LINEAR);
        gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_WRAP_S, gl.CLAMP_TO_EDGE);
        gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_WRAP_T, gl.CLAMP_TO_EDGE);
        gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_COMPARE_MODE, gl.COMPARE_REF_TO_TEXTURE);
        gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_COMPARE_FUNC, gl.LEQUAL);
        gl.bindFramebuffer(gl.FRAMEBUFFER, shadeFrame);
        gl.framebufferTexture2D(gl.FRAMEBUFFER, gl.DEPTH_ATTACHMENT, gl.TEXTURE_2D, shade, 0);
        gl.bindFramebuffer(gl.FRAMEBUFFER, null);
    }

    private WebGLTexture texture() {
        WebGLTexture texture = gl.createTexture();
        gl.bindTexture(gl.TEXTURE_2D, texture);
        gl.pixelStorei(gl.UNPACK_FLIP_Y_WEBGL, 1);
        return texture;
    }

    private void finishTexture() {
        gl.generateMipmap(gl.TEXTURE_2D);
        gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_MIN_FILTER, gl.LINEAR_MIPMAP_LINEAR);
        gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_WRAP_S, gl.CLAMP_TO_EDGE);
        gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_WRAP_T, gl.CLAMP_TO_EDGE);
        // Keeps the small print sharp when the card is turned.
        if (gl.getExtension("EXT_texture_filter_anisotropic") != null) {
            gl.texParameterf(gl.TEXTURE_2D, TEXTURE_MAX_ANISOTROPY_EXT,
                    gl.getParameterf(MAX_TEXTURE_MAX_ANISOTROPY_EXT));
        }
    }

    void resize(int width, int height) {
        this.width = width;
        this.height = height;
    }

    void draw() {
        Mat4.place(atCard, suspension.card.position, suspension.card.rotation);
        Mat4.place(atClasp, suspension.clasp.position, suspension.clasp.rotation);
        Mat4.place(atEye, suspension.eye.position, suspension.eye.rotation);
        Mat4.place(atYoke, suspension.yoke.position, suspension.yoke.rotation);
        for (Gpu.MovingTriangles strap : straps) {
            strap.send();
        }
        gl.enable(gl.DEPTH_TEST);
        gl.enable(gl.CULL_FACE);
        gl.disable(gl.BLEND);
        gl.depthMask(true);
        drawShade();
        gl.viewport(0, 0, width, height);
        gl.clear(gl.COLOR_BUFFER_BIT | gl.DEPTH_BUFFER_BIT);
        drawSolids();
        gl.enable(gl.BLEND);
        gl.depthMask(false);
        gl.bindTexture(gl.TEXTURE_2D, shade);
        shadow.use(camera.matrix);
        shadow.draw(wall, still);
        drawPlastic();
        // A clear only reaches the depth buffer while writing to it is allowed.
        gl.depthMask(true);
    }

    /** Records how far the lamp's light gets, for the shadow on the wall. */
    private void drawShade() {
        gl.bindFramebuffer(gl.FRAMEBUFFER, shadeFrame);
        gl.viewport(0, 0, SHADOW_SIZE, SHADOW_SIZE);
        gl.clear(gl.DEPTH_BUFFER_BIT);
        gl.cullFace(gl.FRONT);
        depth.use(lamp);
        depth.draw(paper, atCard);
        depth.draw(clasp, atClasp);
        depth.draw(eye, atEye);
        depth.draw(fold, atYoke);
        for (Gpu.MovingTriangles strap : straps) {
            depth.draw(strap.triangles, still);
        }
        gl.cullFace(gl.BACK);
        gl.bindFramebuffer(gl.FRAMEBUFFER, null);
    }

    private void material(double[] color, double metalness, double rough, int which) {
        gl.uniform3f(tint, (float) color[0], (float) color[1], (float) color[2]);
        gl.uniform1f(metal, (float) metalness);
        gl.uniform1f(roughness, (float) rough);
        gl.uniform1i(kind, which);
        gl.uniform1i(nicked, which == 2 ? 1 : 0);
    }

    private void drawSolids() {
        surface.use(camera.matrix);
        surroundings.bind();
        gl.uniform3f(surface.at("eye"), (float) camera.eye.x, (float) camera.eye.y, (float) camera.eye.z);
        material(PAPER, 0, .88, 0);
        surface.draw(paper, atCard);
        material(PAPER_BACK, 0, .9, 0);
        surface.draw(paperBack, atCard);
        material(METAL, 1, .2, 0);
        surface.draw(clasp, atClasp);
        surface.draw(eye, atEye);
        material(FABRIC, 0, .9, 0);
        surface.draw(fold, atYoke);
        for (Gpu.MovingTriangles strap : straps) {
            surface.draw(strap.triangles, still);
        }
        material(THREAD, 0, 1, 0);
        surface.draw(stitches, atYoke);
        material(WHITE, 0, .015, 0);
        surface.draw(bubbles, atCard);

        picture.use(camera.matrix);
        gl.uniform1f(strength, 1);
        gl.uniform1i(toned, 0);
        gl.bindTexture(gl.TEXTURE_2D, print);
        picture.draw(printSheet, atCard);
    }

    private void drawPlastic() {
        surface.use(camera.matrix);
        material(WELD, 1, .018, 2);
        surface.draw(seams, atCard);
        material(WHITE, 1, .012, 1);
        surface.draw(rear, atCard);
        surface.draw(front, atCard);

        picture.use(camera.matrix);
        gl.uniform1f(strength, .2f);
        gl.uniform1i(toned, 1);
        gl.bindTexture(gl.TEXTURE_2D, wear);
        gl.enable(gl.POLYGON_OFFSET_FILL);
        picture.draw(wearSheet, atCard);
        gl.disable(gl.POLYGON_OFFSET_FILL);
    }
}
