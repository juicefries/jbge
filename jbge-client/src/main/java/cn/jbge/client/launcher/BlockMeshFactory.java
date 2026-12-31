package cn.jbge.client.launcher;

import cn.jbge.block.BlockModel;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Converts a {@link BlockModel} into local-space triangle vertex data grouped
 * by texture resource path. Vertices are laid out as:
 * {@code position.xyz, normal.xyz, uv.xy} (8 floats).
 */
final class BlockMeshFactory {

    static final int FLOATS_PER_VERTEX = 8;

    private BlockMeshFactory() {
    }

    static Map<String, float[]> build(BlockModel model) {
        Map<String, FloatBuilder> groups = new LinkedHashMap<>();
        for (BlockModel.Element element : model.elements) {
            for (Map.Entry<String, BlockModel.Face> faceEntry : element.faces().entrySet()) {
                String direction = faceEntry.getKey();
                BlockModel.Face face = faceEntry.getValue();
                float[][] corners = faceCorners(direction, element);
                if (corners == null) {
                    continue;
                }
                BlockModel.TextureDefinition texture = model.getFaceTexture(face);
                if (texture == null) {
                    continue;
                }
                float nx = normalX(direction);
                float ny = normalY(direction);
                float nz = normalZ(direction);
                if (element.rotation() != null) {
                    rotatePositions(corners, element.rotation());
                    float[] normal = rotateVector(nx, ny, nz, element.rotation());
                    nx = normal[0];
                    ny = normal[1];
                    nz = normal[2];
                }

                float u1 = 0.0f;
                float v1 = 0.0f;
                float u2 = 1.0f;
                float v2 = 1.0f;
                if (face.uv() != null) {
                    u1 = face.uv().u1();
                    v1 = face.uv().v1();
                    u2 = face.uv().u2();
                    v2 = face.uv().v2();
                }
                float[][] uvs = uvCorners(u1, v1, u2, v2, face.rotation());
                FloatBuilder builder = groups.computeIfAbsent(texture.resourcePath(), ignored -> new FloatBuilder());
                // Top-left, top-right, bottom-right, bottom-left.
                int[] triangleOrder = {0, 1, 2, 0, 2, 3};
                for (int corner : triangleOrder) {
                    float[] p = corners[corner];
                    float[] uv = uvs[corner];
                    builder.add(p[0], p[1], p[2], nx, ny, nz, uv[0], uv[1]);
                }
            }
        }
        Map<String, float[]> result = new LinkedHashMap<>();
        for (Map.Entry<String, FloatBuilder> entry : groups.entrySet()) {
            result.put(entry.getKey(), entry.getValue().toArray());
        }
        return result;
    }

    private static float[][] faceCorners(String direction, BlockModel.Element element) {
        float x0 = element.from().x();
        float y0 = element.from().y();
        float z0 = element.from().z();
        float x1 = element.to().x();
        float y1 = element.to().y();
        float z1 = element.to().z();
        return switch (direction) {
            case "up" -> new float[][]{
                    {x0, y1, z0}, {x1, y1, z0}, {x1, y1, z1}, {x0, y1, z1}
            };
            case "down" -> new float[][]{
                    {x0, y0, z1}, {x1, y0, z1}, {x1, y0, z0}, {x0, y0, z0}
            };
            case "north" -> new float[][]{
                    {x1, y1, z0}, {x0, y1, z0}, {x0, y0, z0}, {x1, y0, z0}
            };
            case "south" -> new float[][]{
                    {x0, y1, z1}, {x1, y1, z1}, {x1, y0, z1}, {x0, y0, z1}
            };
            case "west" -> new float[][]{
                    {x0, y1, z0}, {x0, y1, z1}, {x0, y0, z1}, {x0, y0, z0}
            };
            case "east" -> new float[][]{
                    {x1, y1, z1}, {x1, y1, z0}, {x1, y0, z0}, {x1, y0, z1}
            };
            default -> null;
        };
    }

    private static float normalX(String direction) {
        return switch (direction) {
            case "west" -> -1.0f;
            case "east" -> 1.0f;
            default -> 0.0f;
        };
    }

    private static float normalY(String direction) {
        return switch (direction) {
            case "down" -> -1.0f;
            case "up" -> 1.0f;
            default -> 0.0f;
        };
    }

    private static float normalZ(String direction) {
        return switch (direction) {
            case "north" -> -1.0f;
            case "south" -> 1.0f;
            default -> 0.0f;
        };
    }

    private static float[][] uvCorners(float u1, float v1, float u2, float v2, int rotation) {
        float[][] uvs = {
                {u1, v1},
                {u2, v1},
                {u2, v2},
                {u1, v2}
        };
        if (rotation == 0) {
            return uvs;
        }
        float centerU = (u1 + u2) * 0.5f;
        float centerV = (v1 + v2) * 0.5f;
        float halfU = (u2 - u1) * 0.5f;
        float halfV = (v2 - v1) * 0.5f;
        if (halfU == 0.0f || halfV == 0.0f) {
            return uvs;
        }
        int quarterTurns = (rotation / 90) % 4;
        for (float[] uv : uvs) {
            float x = (uv[0] - centerU) / halfU;
            float y = (uv[1] - centerV) / halfV;
            for (int i = 0; i < quarterTurns; i++) {
                float nx = -y;
                float ny = x;
                x = nx;
                y = ny;
            }
            uv[0] = centerU + x * halfU;
            uv[1] = centerV + y * halfV;
        }
        return uvs;
    }

    private static void rotatePositions(float[][] corners, BlockModel.Rotation rotation) {
        float[] origin = {
                rotation.origin().x(),
                rotation.origin().y(),
                rotation.origin().z()
        };
        double radians = Math.toRadians(rotation.angle());
        float cos = (float) Math.cos(radians);
        float sin = (float) Math.sin(radians);
        for (float[] p : corners) {
            float x = p[0] - origin[0];
            float y = p[1] - origin[1];
            float z = p[2] - origin[2];
            float rx;
            float ry;
            float rz;
            switch (rotation.axis()) {
                case "x" -> {
                    rx = x;
                    ry = y * cos - z * sin;
                    rz = y * sin + z * cos;
                }
                case "y" -> {
                    rx = x * cos + z * sin;
                    ry = y;
                    rz = -x * sin + z * cos;
                }
                case "z" -> {
                    rx = x * cos - y * sin;
                    ry = x * sin + y * cos;
                    rz = z;
                }
                default -> throw new IllegalArgumentException("Unsupported rotation axis: " + rotation.axis());
            }
            p[0] = rx + origin[0];
            p[1] = ry + origin[1];
            p[2] = rz + origin[2];
        }
    }

    private static float[] rotateVector(float x, float y, float z, BlockModel.Rotation rotation) {
        double radians = Math.toRadians(rotation.angle());
        float cos = (float) Math.cos(radians);
        float sin = (float) Math.sin(radians);
        return switch (rotation.axis()) {
            case "x" -> new float[]{x, y * cos - z * sin, y * sin + z * cos};
            case "y" -> new float[]{x * cos + z * sin, y, -x * sin + z * cos};
            case "z" -> new float[]{x * cos - y * sin, x * sin + y * cos, z};
            default -> throw new IllegalArgumentException("Unsupported rotation axis: " + rotation.axis());
        };
    }

    private static final class FloatBuilder {

        private float[] data = new float[256];
        private int size;

        private void add(float... values) {
            ensure(values.length);
            System.arraycopy(values, 0, data, size, values.length);
            size += values.length;
        }

        private void ensure(int extra) {
            if (size + extra <= data.length) {
                return;
            }
            int capacity = data.length;
            while (capacity < size + extra) {
                capacity *= 2;
            }
            float[] larger = new float[capacity];
            System.arraycopy(data, 0, larger, 0, size);
            data = larger;
        }

        private float[] toArray() {
            float[] result = new float[size];
            System.arraycopy(data, 0, result, 0, size);
            return result;
        }
    }
}
