package cn.jbge.client.launcher;

import cn.jbge.block.Block;

/**
 * Minimal hard-coded voxel grid used by the temporary launcher scene.
 * <p>
 * This is intentionally part of the launcher package for now. The reserved
 * {@code cn.jbge.world} package is not involved.
 */
final class SimpleVoxelWorld {

    private final int sizeX;
    private final int sizeY;
    private final int sizeZ;
    private final Block[] blocks;

    SimpleVoxelWorld(int sizeX, int sizeY, int sizeZ) {
        if (sizeX <= 0 || sizeY <= 0 || sizeZ <= 0) {
            throw new IllegalArgumentException("World dimensions must be positive!");
        }
        this.sizeX = sizeX;
        this.sizeY = sizeY;
        this.sizeZ = sizeZ;
        this.blocks = new Block[sizeX * sizeY * sizeZ];
    }

    int sizeX() {
        return sizeX;
    }

    int sizeY() {
        return sizeY;
    }

    int sizeZ() {
        return sizeZ;
    }

    boolean inBounds(int x, int y, int z) {
        return x >= 0 && x < sizeX && y >= 0 && y < sizeY && z >= 0 && z < sizeZ;
    }

    Block get(int x, int y, int z) {
        if (!inBounds(x, y, z)) {
            return null;
        }
        return blocks[index(x, y, z)];
    }

    void set(int x, int y, int z, Block block) {
        if (!inBounds(x, y, z)) {
            return;
        }
        blocks[index(x, y, z)] = block;
    }

    int highestSolidY(int x, int z) {
        if (x < 0 || x >= sizeX || z < 0 || z >= sizeZ) {
            return -1;
        }
        for (int y = sizeY - 1; y >= 0; y--) {
            if (get(x, y, z) != null) {
                return y;
            }
        }
        return -1;
    }

    private int index(int x, int y, int z) {
        return (y * sizeZ + z) * sizeX + x;
    }
}
