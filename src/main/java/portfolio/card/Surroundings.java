package portfolio.card;

import org.teavm.jso.webgl.WebGL2RenderingContext;
import org.teavm.jso.webgl.WebGLFramebuffer;
import org.teavm.jso.webgl.WebGLProgram;
import org.teavm.jso.webgl.WebGLTexture;

/** The studio the card hangs in, seen only as reflections on the metal and plastic. */
final class Surroundings {
    /** The blurriest usable copy: 256 pixels wide, halved six times. */
    static final int BLURRIEST = 6;

    private static final int SIZE = 256;
    private static final int LEVELS = 9;
    private static final int TABLE_SIZE = 16;

    /** Centre, size, turn around the vertical, brightness. Room and boxes as in three.js's RoomEnvironment. */
    private static final double[][] BOXES = {
        {-10.906, 2.009, 1.846, 2.328, 7.905, 4.651, -.195, 0},
        {-5.607, -.754, -.758, 1.970, 1.534, 3.955, .994, 0},
        {6.167, .857, 7.803, 3.927, 6.285, 3.687, .561, 0},
        {-2.017, .018, 6.124, 2.002, 4.566, 2.064, .333, 0},
        {2.291, -.756, -2.621, 1.546, 1.552, 1.496, -.286, 0},
        {-2.193, -.369, -5.547, 3.875, 3.487, 2.986, .516, 0},
        {-16.116, 14.37, 8.208, .1, 2.428, 2.739, 0, 50},
        {-16.109, 18.021, -8.207, .1, 2.425, 2.751, 0, 50},
        {14.904, 12.198, -1.832, .15, 4.265, 6.331, 0, 17},
        {-.462, 8.89, 14.520, 4.38, 5.441, .088, 0, 43},
        {3.235, 11.486, -12.541, 2.5, 2, .1, 0, 20},
        {0, 20, 0, 1, .1, 1, 0, 100},
        // Strip lights and a dark flag, as for a product photo, so that the
        // clear plastic has something to reflect.
        {-3, 1, 3, 1, 7, .03, .55, 5},
        {3, 1, 3, 1.5, 7, .03, -.55, .015},
        {.8, 1, 4, .28, 6, .03, -.2, 7},
    };

    private final WebGL2RenderingContext gl;
    private final WebGLTexture result;
    private final WebGLTexture reflectance;

    Surroundings(WebGL2RenderingContext gl, Gpu gpu) {
        this.gl = gl;
        WebGLFramebuffer frame = gl.createFramebuffer();
        gl.bindFramebuffer(gl.FRAMEBUFFER, frame);
        gl.bindVertexArray(null);
        gl.disable(gl.DEPTH_TEST);
        gl.disable(gl.CULL_FACE);
        gl.disable(gl.BLEND);

        WebGLTexture room = cube();
        WebGLProgram draw = gpu.program(new RoomShaders.FullScreen(), new RoomShaders.Room(BOXES.length));
        gl.useProgram(draw);
        float[] boxes = new float[BOXES.length * 8], turns = new float[BOXES.length];
        for (int i = 0; i < BOXES.length; i++) {
            double[] box = BOXES[i];
            for (int j = 0; j < 3; j++) {
                boxes[i * 8 + j] = (float) box[j];
                boxes[i * 8 + 4 + j] = (float) box[3 + j];
            }
            boxes[i * 8 + 3] = (float) box[7];
            turns[i] = (float) box[6];
        }
        gl.uniform4fv(gl.getUniformLocation(draw, "boxes"), boxes);
        gl.uniform1fv(gl.getUniformLocation(draw, "turns"), turns);
        sides(draw, room, 0);
        gl.bindTexture(gl.TEXTURE_CUBE_MAP, room);
        gl.generateMipmap(gl.TEXTURE_CUBE_MAP);

        result = cube();
        WebGLProgram blur = gpu.program(new RoomShaders.FullScreen(), new RoomShaders.Blur());
        gl.useProgram(blur);
        gl.uniform1f(gl.getUniformLocation(blur, "roomSize"), SIZE);
        for (int level = 0; level <= BLURRIEST; level++) {
            gl.uniform1f(gl.getUniformLocation(blur, "roughness"), Math.max(level / (float) BLURRIEST, .1f));
            gl.bindTexture(gl.TEXTURE_CUBE_MAP, room);
            sides(blur, result, level);
        }
        reflectance = gl.createTexture();
        WebGLProgram measure = gpu.program(new RoomShaders.FullScreen(), new RoomShaders.Reflectance());
        measureReflectance(measure);
        gl.bindFramebuffer(gl.FRAMEBUFFER, null);
        gl.deleteFramebuffer(frame);
        gl.deleteTexture(room);
        gl.deleteProgram(draw);
        gl.deleteProgram(blur);
        gl.deleteProgram(measure);
    }

    private void measureReflectance(WebGLProgram program) {
        gl.bindTexture(gl.TEXTURE_2D, reflectance);
        gl.texStorage2D(gl.TEXTURE_2D, 1, gl.RGBA16F, TABLE_SIZE, TABLE_SIZE);
        gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_MIN_FILTER, gl.LINEAR);
        gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_WRAP_S, gl.CLAMP_TO_EDGE);
        gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_WRAP_T, gl.CLAMP_TO_EDGE);
        gl.framebufferTexture2D(gl.FRAMEBUFFER, gl.COLOR_ATTACHMENT0, gl.TEXTURE_2D, reflectance, 0);
        gl.viewport(0, 0, TABLE_SIZE, TABLE_SIZE);
        gl.useProgram(program);
        gl.drawArrays(gl.TRIANGLES, 0, 3);
    }

    private WebGLTexture cube() {
        WebGLTexture texture = gl.createTexture();
        gl.bindTexture(gl.TEXTURE_CUBE_MAP, texture);
        gl.texStorage2D(gl.TEXTURE_CUBE_MAP, LEVELS, gl.RGBA16F, SIZE, SIZE);
        gl.texParameteri(gl.TEXTURE_CUBE_MAP, gl.TEXTURE_MIN_FILTER, gl.LINEAR_MIPMAP_LINEAR);
        gl.texParameteri(gl.TEXTURE_CUBE_MAP, gl.TEXTURE_MAG_FILTER, gl.LINEAR);
        return texture;
    }

    private void sides(WebGLProgram program, WebGLTexture target, int level) {
        gl.viewport(0, 0, SIZE >> level, SIZE >> level);
        for (int side = 0; side < 6; side++) {
            gl.framebufferTexture2D(gl.FRAMEBUFFER, gl.COLOR_ATTACHMENT0,
                    gl.TEXTURE_CUBE_MAP_POSITIVE_X + side, target, level);
            gl.uniform1i(gl.getUniformLocation(program, "side"), side);
            gl.drawArrays(gl.TRIANGLES, 0, 3);
        }
    }

    /** The room goes in the first place for pictures and the table in the second. */
    void bind() {
        gl.bindTexture(gl.TEXTURE_CUBE_MAP, result);
        gl.activeTexture(gl.TEXTURE1);
        gl.bindTexture(gl.TEXTURE_2D, reflectance);
        gl.activeTexture(gl.TEXTURE0);
    }
}
