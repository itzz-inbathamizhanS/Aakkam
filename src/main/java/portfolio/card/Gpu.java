package portfolio.card;

import org.teavm.jso.typedarrays.Float32Array;
import org.teavm.jso.typedarrays.Int32Array;
import org.teavm.jso.webgl.WebGL2RenderingContext;
import org.teavm.jso.webgl.WebGLBuffer;
import org.teavm.jso.webgl.WebGLProgram;
import org.teavm.jso.webgl.WebGLShader;
import org.teavm.jso.webgl.WebGLVertexArrayObject;

/** Puts programs and triangles on the graphics card. */
final class Gpu {
    /** Without these, some phones and tablets calculate too coarsely for the reflections. */
    private static final String START = """
            #version 300 es
            precision highp float;
            precision highp int;
            precision highp sampler2D;
            precision highp samplerCube;
            """;

    private final WebGL2RenderingContext gl;

    Gpu(WebGL2RenderingContext gl) {
        this.gl = gl;
    }

    WebGLProgram program(String vertex, String fragment) {
        WebGLProgram program = gl.createProgram();
        gl.attachShader(program, shader(gl.VERTEX_SHADER, vertex));
        gl.attachShader(program, shader(gl.FRAGMENT_SHADER, fragment));
        gl.linkProgram(program);
        if (!gl.getProgramParameterb(program, gl.LINK_STATUS)) {
            throw new IllegalStateException("Program: " + gl.getProgramInfoLog(program));
        }
        return program;
    }

    private WebGLShader shader(int type, String source) {
        WebGLShader shader = gl.createShader(type);
        gl.shaderSource(shader, START + source);
        gl.compileShader(shader);
        if (!gl.getShaderParameterb(shader, gl.COMPILE_STATUS)) {
            throw new IllegalStateException("Shader: " + gl.getShaderInfoLog(shader));
        }
        return shader;
    }

    Triangles upload(Mesh mesh) {
        WebGLVertexArrayObject layout = gl.createVertexArray();
        gl.bindVertexArray(layout);
        buffer(mesh.vertices(), gl.STATIC_DRAW);
        int bytes = Mesh.STRIDE * 4;
        gl.vertexAttribPointer(0, 3, gl.FLOAT, false, bytes, 0);
        gl.vertexAttribPointer(1, 3, gl.FLOAT, false, bytes, 12);
        gl.vertexAttribPointer(2, 2, gl.FLOAT, false, bytes, 24);
        for (int i = 0; i < 3; i++) {
            gl.enableVertexAttribArray(i);
        }
        return new Triangles(layout, indices(mesh.indices()));
    }

    /** A strap, whose points are sent again for every frame. */
    MovingTriangles upload(Ribbon ribbon) {
        WebGLVertexArrayObject layout = gl.createVertexArray();
        gl.bindVertexArray(layout);
        WebGLBuffer positions = buffer(ribbon.positions, gl.DYNAMIC_DRAW);
        gl.vertexAttribPointer(0, 3, gl.FLOAT, false, 0, 0);
        WebGLBuffer normals = buffer(ribbon.normals, gl.DYNAMIC_DRAW);
        gl.vertexAttribPointer(1, 3, gl.FLOAT, false, 0, 0);
        gl.enableVertexAttribArray(0);
        gl.enableVertexAttribArray(1);
        return new MovingTriangles(ribbon, positions, normals, new Triangles(layout, indices(ribbon.indices)));
    }

    private WebGLBuffer buffer(float[] values, int use) {
        WebGLBuffer buffer = gl.createBuffer();
        gl.bindBuffer(gl.ARRAY_BUFFER, buffer);
        gl.bufferData(gl.ARRAY_BUFFER, Float32Array.fromJavaArray(values), use);
        return buffer;
    }

    private int indices(int[] indices) {
        gl.bindBuffer(gl.ELEMENT_ARRAY_BUFFER, gl.createBuffer());
        gl.bufferData(gl.ELEMENT_ARRAY_BUFFER, Int32Array.fromJavaArray(indices), gl.STATIC_DRAW);
        return indices.length;
    }

    final class Triangles {
        private final WebGLVertexArrayObject layout;
        private final int count;

        private Triangles(WebGLVertexArrayObject layout, int count) {
            this.layout = layout;
            this.count = count;
        }

        void draw() {
            gl.bindVertexArray(layout);
            gl.drawElements(gl.TRIANGLES, count, gl.UNSIGNED_INT, 0);
        }
    }

    final class MovingTriangles {
        final Triangles triangles;
        private final Ribbon ribbon;
        private final WebGLBuffer positions, normals;

        private MovingTriangles(Ribbon ribbon, WebGLBuffer positions, WebGLBuffer normals, Triangles triangles) {
            this.ribbon = ribbon;
            this.positions = positions;
            this.normals = normals;
            this.triangles = triangles;
        }

        void send() {
            gl.bindBuffer(gl.ARRAY_BUFFER, positions);
            gl.bufferSubData(gl.ARRAY_BUFFER, 0, Float32Array.fromJavaArray(ribbon.positions));
            gl.bindBuffer(gl.ARRAY_BUFFER, normals);
            gl.bufferSubData(gl.ARRAY_BUFFER, 0, Float32Array.fromJavaArray(ribbon.normals));
        }
    }
}
