package cn.jbge.client.launcher;

import cn.jbge.api.Identifier;
import cn.jbge.block.Block;
import io.github.juicefries.fct.lwjgl.DrawingState;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.system.MemoryUtil;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Small OpenGL 3.3 renderer used by the temporary launcher demo. It renders
 * block models from the JBGE registries and leaves all real world/render
 * architecture for later.
 */
final class SimpleVoxelRenderer {

    private static final Logger log = LogManager.getLogger(SimpleVoxelRenderer.class);
    private static final int STRIDE_BYTES = BlockMeshFactory.FLOATS_PER_VERTEX * Float.BYTES;

    private final DrawingState drawingState;
    private final Map<Identifier, Map<String, float[]>> blockTemplates = new LinkedHashMap<>();
    private final Map<String, Integer> textureIds = new LinkedHashMap<>();
    private final List<WorldMesh> worldMeshes = new ArrayList<>();

    private final int program;
    private final int mvpLocation;
    private final int textureLocation;
    private final int overlayProgram;
    private final int overlayPixelSizeLocation;
    private final int overlayVao;
    private final int overlayVbo;
    private final int overlayVertexCount;

    private boolean closed;

    SimpleVoxelRenderer(DrawingState drawingState, Collection<Block> palette, SimpleVoxelWorld world) {
        this.drawingState = drawingState;
        for (Block block : palette) {
            blockTemplates.put(block.getIdentifier(), BlockMeshFactory.build(block.getModel()));
        }
        this.program = createProgram(worldVertexShader(), worldFragmentShader(), "world");
        this.mvpLocation = GL20.glGetUniformLocation(program, "uMVP");
        this.textureLocation = GL20.glGetUniformLocation(program, "uTexture");
        if (mvpLocation < 0 || textureLocation < 0) {
            throw new IllegalStateException("World shader uniforms were not found!");
        }

        this.overlayProgram = createProgram(overlayVertexShader(), overlayFragmentShader(), "overlay");
        this.overlayPixelSizeLocation = GL20.glGetUniformLocation(overlayProgram, "uPixelSize");
        if (overlayPixelSizeLocation < 0) {
            throw new IllegalStateException("Overlay shader uniform was not found!");
        }
        float[] crosshair = crosshairVertices();
        MeshHandles overlay = createOverlayMesh(crosshair);
        this.overlayVao = overlay.vao();
        this.overlayVbo = overlay.vbo();
        this.overlayVertexCount = crosshair.length / 2;

        rebuild(world);
        log.info("Temporary voxel renderer initialized with {} block template(s).", blockTemplates.size());
    }

    void rebuild(SimpleVoxelWorld world) {
        deleteWorldMeshes();
        Map<String, FloatBuilder> groups = new LinkedHashMap<>();
        for (int y = 0; y < world.sizeY(); y++) {
            for (int z = 0; z < world.sizeZ(); z++) {
                for (int x = 0; x < world.sizeX(); x++) {
                    Block block = world.get(x, y, z);
                    if (block == null) {
                        continue;
                    }
                    Map<String, float[]> template = blockTemplates.get(block.getIdentifier());
                    if (template == null) {
                        continue;
                    }
                    for (Map.Entry<String, float[]> entry : template.entrySet()) {
                        FloatBuilder builder = groups.computeIfAbsent(entry.getKey(), ignored -> new FloatBuilder());
                        float[] vertices = entry.getValue();
                        for (int i = 0; i < vertices.length; i += BlockMeshFactory.FLOATS_PER_VERTEX) {
                            builder.add(
                                    vertices[i] + x,
                                    vertices[i + 1] + y,
                                    vertices[i + 2] + z,
                                    vertices[i + 3],
                                    vertices[i + 4],
                                    vertices[i + 5],
                                    vertices[i + 6],
                                    vertices[i + 7]
                            );
                        }
                    }
                }
            }
        }
        for (Map.Entry<String, FloatBuilder> entry : groups.entrySet()) {
            float[] vertices = entry.getValue().toArray();
            if (vertices.length == 0) {
                continue;
            }
            int textureId = loadTexture(entry.getKey());
            MeshHandles mesh = createMesh(vertices);
            worldMeshes.add(new WorldMesh(mesh.vao(), mesh.vbo(),
                    vertices.length / BlockMeshFactory.FLOATS_PER_VERTEX, textureId));
        }
        log.debug("Voxel world mesh rebuilt: {} draw group(s).", worldMeshes.size());
    }

    void render(double eyeX, double eyeY, double eyeZ, float yaw, float pitch, int framebufferWidth, int framebufferHeight) {
        if (closed || framebufferWidth <= 0 || framebufferHeight <= 0) {
            return;
        }
        float aspect = (float) framebufferWidth / (float) framebufferHeight;
        float[] projection = perspective((float) Math.toRadians(70.0), aspect, 0.05f, 160.0f);
        float[] view = view((float) eyeX, (float) eyeY, (float) eyeZ, yaw, pitch);
        float[] mvp = multiply(projection, view);

        drawingState.save();
        try {
            drawingState.setInts(DrawingState.VIEWPORT, 0, 0, framebufferWidth, framebufferHeight);
            drawingState.setFloat(DrawingState.CLEAR_DEPTH, 1.0f);
            drawingState.setFloats(DrawingState.CLEAR_COLOR, 0.52f, 0.76f, 0.95f, 1.0f);
            drawingState.setFlag(DrawingState.DEPTH_TEST, true);
            drawingState.setFlag(DrawingState.DEPTH_MASK, true);
            drawingState.setInt(DrawingState.DEPTH_FUNC, GL11.GL_LEQUAL);
            drawingState.setFlag(DrawingState.CULL_FACE, false);
            drawingState.setFlag(DrawingState.BLEND, false);
            drawingState.setFlag(DrawingState.DITHER, false);
            drawingState.update();
            GL11.glClear(GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT);

            GL20.glUseProgram(program);
            GL20.glUniformMatrix4fv(mvpLocation, false, mvp);
            GL20.glUniform1i(textureLocation, 0);
            GL13.glActiveTexture(GL13.GL_TEXTURE0);
            for (WorldMesh mesh : worldMeshes) {
                GL11.glBindTexture(GL11.GL_TEXTURE_2D, mesh.textureId());
                GL30.glBindVertexArray(mesh.vao());
                GL11.glDrawArrays(GL11.GL_TRIANGLES, 0, mesh.vertexCount());
            }
            GL30.glBindVertexArray(0);
            GL20.glUseProgram(0);

            drawingState.setFlag(DrawingState.DEPTH_TEST, false);
            drawingState.setFlag(DrawingState.DEPTH_MASK, false);
            drawingState.update();
            GL20.glUseProgram(overlayProgram);
            GL20.glUniform2f(overlayPixelSizeLocation, 2.0f / framebufferWidth, 2.0f / framebufferHeight);
            GL30.glBindVertexArray(overlayVao);
            GL11.glDrawArrays(GL11.GL_TRIANGLES, 0, overlayVertexCount);
            GL30.glBindVertexArray(0);
            GL20.glUseProgram(0);
        } finally {
            drawingState.restore();
        }
    }

    void close() {
        if (closed) {
            return;
        }
        closed = true;
        deleteWorldMeshes();
        for (int textureId : textureIds.values()) {
            GL11.glDeleteTextures(textureId);
        }
        textureIds.clear();
        GL15.glDeleteBuffers(overlayVbo);
        GL30.glDeleteVertexArrays(overlayVao);
        GL20.glDeleteProgram(overlayProgram);
        GL20.glDeleteProgram(program);
    }

    private void deleteWorldMeshes() {
        for (WorldMesh mesh : worldMeshes) {
            GL15.glDeleteBuffers(mesh.vbo());
            GL30.glDeleteVertexArrays(mesh.vao());
        }
        worldMeshes.clear();
    }

    private MeshHandles createMesh(float[] vertices) {
        int vao = GL30.glGenVertexArrays();
        int vbo = GL15.glGenBuffers();
        GL30.glBindVertexArray(vao);
        GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, vbo);
        FloatBuffer buffer = MemoryUtil.memAllocFloat(vertices.length);
        try {
            buffer.put(vertices).flip();
            GL15.glBufferData(GL15.GL_ARRAY_BUFFER, buffer, GL15.GL_STATIC_DRAW);
        } finally {
            MemoryUtil.memFree(buffer);
        }
        GL20.glVertexAttribPointer(0, 3, GL11.GL_FLOAT, false, STRIDE_BYTES, 0L);
        GL20.glEnableVertexAttribArray(0);
        GL20.glVertexAttribPointer(1, 3, GL11.GL_FLOAT, false, STRIDE_BYTES, 3L * Float.BYTES);
        GL20.glEnableVertexAttribArray(1);
        GL20.glVertexAttribPointer(2, 2, GL11.GL_FLOAT, false, STRIDE_BYTES, 6L * Float.BYTES);
        GL20.glEnableVertexAttribArray(2);
        GL30.glBindVertexArray(0);
        GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, 0);
        return new MeshHandles(vao, vbo);
    }

    private MeshHandles createOverlayMesh(float[] vertices) {
        int vao = GL30.glGenVertexArrays();
        int vbo = GL15.glGenBuffers();
        GL30.glBindVertexArray(vao);
        GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, vbo);
        FloatBuffer buffer = MemoryUtil.memAllocFloat(vertices.length);
        try {
            buffer.put(vertices).flip();
            GL15.glBufferData(GL15.GL_ARRAY_BUFFER, buffer, GL15.GL_STATIC_DRAW);
        } finally {
            MemoryUtil.memFree(buffer);
        }
        GL20.glVertexAttribPointer(0, 2, GL11.GL_FLOAT, false, 2 * Float.BYTES, 0L);
        GL20.glEnableVertexAttribArray(0);
        GL30.glBindVertexArray(0);
        GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, 0);
        return new MeshHandles(vao, vbo);
    }

    private int loadTexture(String resourcePath) {
        Integer cached = textureIds.get(resourcePath);
        if (cached != null) {
            return cached;
        }
        BufferedImage image;
        try (InputStream input = SimpleVoxelRenderer.class.getResourceAsStream(resourcePath)) {
            if (input == null) {
                throw new IllegalStateException("Texture resource not found: " + resourcePath + " (classpath = "
                        + System.getProperty("java.class.path") + ")");
            }
            image = ImageIO.read(input);
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to read texture: " + resourcePath, exception);
        }
        if (image == null) {
            throw new IllegalStateException("Unsupported or empty texture image: " + resourcePath);
        }
        int width = image.getWidth();
        int height = image.getHeight();
        ByteBuffer pixels = MemoryUtil.memAlloc(width * height * 4);
        int textureId = GL11.glGenTextures();
        try {
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    int argb = image.getRGB(x, y);
                    pixels.put((byte) ((argb >>> 16) & 0xFF));
                    pixels.put((byte) ((argb >>> 8) & 0xFF));
                    pixels.put((byte) (argb & 0xFF));
                    pixels.put((byte) ((argb >>> 24) & 0xFF));
                }
            }
            pixels.flip();
            GL11.glBindTexture(GL11.GL_TEXTURE_2D, textureId);
            GL11.glPixelStorei(GL11.GL_UNPACK_ALIGNMENT, 1);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL11.GL_REPEAT);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL11.GL_REPEAT);
            GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA8, width, height, 0,
                    GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, pixels);
        } finally {
            MemoryUtil.memFree(pixels);
        }
        textureIds.put(resourcePath, textureId);
        log.debug("Loaded texture {} ({}x{}) as GL texture {}.", resourcePath, width, height, textureId);
        return textureId;
    }

    private static int createProgram(String vertexSource, String fragmentSource, String name) {
        int vertexShader = compileShader(GL20.GL_VERTEX_SHADER, vertexSource, name + ".vert");
        int fragmentShader = compileShader(GL20.GL_FRAGMENT_SHADER, fragmentSource, name + ".frag");
        int program = GL20.glCreateProgram();
        GL20.glAttachShader(program, vertexShader);
        GL20.glAttachShader(program, fragmentShader);
        GL20.glLinkProgram(program);
        if (GL20.glGetProgrami(program, GL20.GL_LINK_STATUS) == GL11.GL_FALSE) {
            String info = GL20.glGetProgramInfoLog(program);
            GL20.glDeleteProgram(program);
            throw new IllegalStateException("Failed to link shader program '" + name + "': " + info);
        }
        GL20.glDetachShader(program, vertexShader);
        GL20.glDetachShader(program, fragmentShader);
        GL20.glDeleteShader(vertexShader);
        GL20.glDeleteShader(fragmentShader);
        return program;
    }

    private static int compileShader(int type, String source, String name) {
        int shader = GL20.glCreateShader(type);
        GL20.glShaderSource(shader, source);
        GL20.glCompileShader(shader);
        if (GL20.glGetShaderi(shader, GL20.GL_COMPILE_STATUS) == GL11.GL_FALSE) {
            String info = GL20.glGetShaderInfoLog(shader);
            GL20.glDeleteShader(shader);
            throw new IllegalStateException("Failed to compile shader '" + name + "': " + info);
        }
        return shader;
    }

    private static float[] crosshairVertices() {
        float length = 10.0f;
        float thickness = 1.3f;
        return new float[]{
                -length, -thickness, length, -thickness, length, thickness,
                -length, -thickness, length, thickness, -length, thickness,
                -thickness, -length, thickness, -length, thickness, length,
                -thickness, -length, thickness, length, -thickness, length
        };
    }

    private static float[] perspective(float fovY, float aspect, float near, float far) {
        float f = 1.0f / (float) Math.tan(fovY * 0.5f);
        float[] matrix = new float[16];
        matrix[0] = f / aspect;
        matrix[5] = f;
        matrix[10] = (far + near) / (near - far);
        matrix[11] = -1.0f;
        matrix[14] = (2.0f * far * near) / (near - far);
        return matrix;
    }

    private static float[] view(float eyeX, float eyeY, float eyeZ, float yaw, float pitch) {
        float cosPitch = (float) Math.cos(pitch);
        float fx = (float) (Math.sin(yaw) * cosPitch);
        float fy = (float) Math.sin(pitch);
        float fz = (float) (-Math.cos(yaw) * cosPitch);
        // s = normalize(cross(f, up)), up = (0, 1, 0)
        float sx = -fz;
        float sy = 0.0f;
        float sz = fx;
        float sLen = (float) Math.sqrt(sx * sx + sz * sz);
        sx /= sLen;
        sz /= sLen;
        // u = cross(s, f)
        float ux = sy * fz - sz * fy;
        float uy = sz * fx - sx * fz;
        float uz = sx * fy - sy * fx;

        float[] matrix = new float[16];
        matrix[0] = sx;
        matrix[1] = ux;
        matrix[2] = -fx;
        matrix[3] = 0.0f;

        matrix[4] = sy;
        matrix[5] = uy;
        matrix[6] = -fy;
        matrix[7] = 0.0f;

        matrix[8] = sz;
        matrix[9] = uz;
        matrix[10] = -fz;
        matrix[11] = 0.0f;

        matrix[12] = -(sx * eyeX + sy * eyeY + sz * eyeZ);
        matrix[13] = -(ux * eyeX + uy * eyeY + uz * eyeZ);
        matrix[14] = fx * eyeX + fy * eyeY + fz * eyeZ;
        matrix[15] = 1.0f;
        return matrix;
    }

    private static float[] multiply(float[] left, float[] right) {
        float[] result = new float[16];
        for (int column = 0; column < 4; column++) {
            for (int row = 0; row < 4; row++) {
                float sum = 0.0f;
                for (int k = 0; k < 4; k++) {
                    sum += left[k * 4 + row] * right[column * 4 + k];
                }
                result[column * 4 + row] = sum;
            }
        }
        return result;
    }

    private static String worldVertexShader() {
        return """
                #version 330 core
                layout (location = 0) in vec3 aPos;
                layout (location = 1) in vec3 aNormal;
                layout (location = 2) in vec2 aUV;
                uniform mat4 uMVP;
                out vec3 vNormal;
                out vec2 vUV;
                void main() {
                    gl_Position = uMVP * vec4(aPos, 1.0);
                    vNormal = aNormal;
                    vUV = aUV;
                }
                """;
    }

    private static String worldFragmentShader() {
        return """
                #version 330 core
                in vec3 vNormal;
                in vec2 vUV;
                uniform sampler2D uTexture;
                out vec4 fragColor;
                void main() {
                    vec4 tex = texture(uTexture, vUV);
                    if (tex.a < 0.1) {
                        discard;
                    }
                    float diffuse = max(dot(normalize(vNormal), normalize(vec3(0.45, 0.85, 0.35))), 0.0);
                    float light = 0.42 + 0.58 * diffuse;
                    fragColor = vec4(tex.rgb * light, tex.a);
                }
                """;
    }

    private static String overlayVertexShader() {
        return """
                #version 330 core
                layout (location = 0) in vec2 aPos;
                uniform vec2 uPixelSize;
                void main() {
                    gl_Position = vec4(aPos * uPixelSize, 0.0, 1.0);
                }
                """;
    }

    private static String overlayFragmentShader() {
        return """
                #version 330 core
                out vec4 fragColor;
                void main() {
                    fragColor = vec4(1.0, 1.0, 1.0, 1.0);
                }
                """;
    }

    private record MeshHandles(int vao, int vbo) {
    }

    private record WorldMesh(int vao, int vbo, int vertexCount, int textureId) {
    }

    private static final class FloatBuilder {

        private float[] data = new float[4096];
        private int size;

        private void add(float... values) {
            if (size + values.length > data.length) {
                int capacity = data.length;
                while (capacity < size + values.length) {
                    capacity *= 2;
                }
                float[] larger = new float[capacity];
                System.arraycopy(data, 0, larger, 0, size);
                data = larger;
            }
            System.arraycopy(values, 0, data, size, values.length);
            size += values.length;
        }

        private float[] toArray() {
            float[] result = new float[size];
            System.arraycopy(data, 0, result, 0, size);
            return result;
        }
    }
}
