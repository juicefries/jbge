package cn.jbge.client.launcher;

import cn.jbge.JavaBlockGameEngine.BlockIDs;
import cn.jbge.api.Identifier;
import cn.jbge.api.Registries;
import cn.jbge.block.Block;
import cn.jbge.block.BlockModel;
import io.github.juicefries.fct.lwjgl.DrawingState;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.system.MemoryStack;

import java.nio.DoubleBuffer;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * Temporary first-person voxel demo, implemented directly in the launcher
 * package while the reserved {@code cn.jbge.world} package stays a placeholder.
 * It reads renderable blocks from {@link Registries#BLOCK}, explicitly skips
 * the model-placeholder block, renders a small hard-coded terrain, and lets
 * the player walk/fly, break blocks and place the selected registered block.
 */
final class SimpleVoxelScene implements AutoCloseable {

    private static final Logger log = LogManager.getLogger(SimpleVoxelScene.class);

    private static final int WORLD_SIZE_X = 24;
    private static final int WORLD_SIZE_Y = 12;
    private static final int WORLD_SIZE_Z = 24;
    private static final float EYE_HEIGHT = 1.62f;
    private static final float PLAYER_HALF_WIDTH = 0.3f;
    private static final float PLAYER_HEIGHT = 1.8f;
    private static final float WALK_SPEED = 4.4f;
    private static final float SPRINT_SPEED = 6.4f;
    private static final float FLY_SPEED = 8.0f;
    private static final float JUMP_SPEED = 8.0f;
    private static final float GRAVITY = 24.0f;
    private static final float MOUSE_SENSITIVITY = 0.0022f;
    private static final double REACH = 6.0;
    private static final double COLLISION_EPSILON = 1.0e-4;

    private final long window;
    private final DrawingState drawingState;
    private final List<Block> palette = new ArrayList<>();
    private final SimpleVoxelWorld world;
    private final SimpleVoxelRenderer renderer;

    private double playerX;
    private double playerY;
    private double playerZ;
    private double velocityX;
    private double velocityY;
    private double velocityZ;
    private float yaw;
    private float pitch;
    private boolean onGround;
    private boolean flying;
    private boolean lastFlyKey;
    private boolean lastLeftMouse;
    private boolean lastRightMouse;
    private boolean firstMouse = true;
    private double lastMouseX;
    private double lastMouseY;
    private long lastFrameNanos;
    private int selectedIndex;

    SimpleVoxelScene(long window, DrawingState drawingState) {
        this.window = window;
        this.drawingState = drawingState;
        collectPalette();
        if (palette.isEmpty()) {
            throw new IllegalStateException("No renderable, non-placeholder blocks are registered!");
        }
        this.world = buildWorld();
        this.renderer = new SimpleVoxelRenderer(drawingState, palette, world);
        spawnPlayer();

        GLFW.glfwSwapInterval(1);
        GLFW.glfwSetInputMode(window, GLFW.GLFW_CURSOR, GLFW.GLFW_CURSOR_DISABLED);
        if (GLFW.glfwRawMouseMotionSupported()) {
            GLFW.glfwSetInputMode(window, GLFW.GLFW_RAW_MOUSE_MOTION, GLFW.GLFW_TRUE);
        }
        updateWindowTitle();
        log.info("Temporary 3D scene initialized. Renderable registered blocks: {} (model placeholder excluded).",
                palette.stream().map(Block::getIdentifier).toList());
    }

    private void collectPalette() {
        for (Map.Entry<Identifier, Block> entry : Registries.BLOCK.entrySet()) {
            Block block = entry.getValue();
            if (block == null) {
                continue;
            }
            if (BlockIDs.MODEL_PLACEHOLDER_BLOCK.equals(block.getIdentifier())) {
                continue;
            }
            BlockModel model = block.getModel();
            if (model == null || model.elements.isEmpty()) {
                continue;
            }
            palette.add(block);
        }
        palette.sort(Comparator
                .comparingInt((Block block) -> blockOrder(block.getIdentifier().path()))
                .thenComparing(block -> block.getIdentifier().toString()));
    }

    private static int blockOrder(String path) {
        return switch (path) {
            case "grass" -> 0;
            case "dirt" -> 1;
            default -> 2;
        };
    }

    private Block paletteBlock(String path, Block fallback) {
        for (Block block : palette) {
            if (block.getIdentifier().path().equals(path)) {
                return block;
            }
        }
        return fallback;
    }

    private SimpleVoxelWorld buildWorld() {
        Block grass = paletteBlock("grass", palette.getFirst());
        Block dirt = paletteBlock("dirt", palette.getLast());
        SimpleVoxelWorld result = new SimpleVoxelWorld(WORLD_SIZE_X, WORLD_SIZE_Y, WORLD_SIZE_Z);
        for (int x = 0; x < WORLD_SIZE_X; x++) {
            for (int z = 0; z < WORLD_SIZE_Z; z++) {
                double wave = 1.6 * Math.sin(x * 0.32)
                        + 1.2 * Math.cos(z * 0.27)
                        + 0.9 * Math.sin((x + z) * 0.35);
                int top = (int) Math.round(4.0 + wave);
                top = Math.max(2, Math.min(WORLD_SIZE_Y - 2, top));
                for (int y = 0; y < top; y++) {
                    result.set(x, y, z, y == top - 1 ? grass : dirt);
                }
            }
        }
        return result;
    }

    private void spawnPlayer() {
        int spawnX = WORLD_SIZE_X / 2;
        int spawnZ = WORLD_SIZE_Z - 3;
        int topY = world.highestSolidY(spawnX, spawnZ);
        playerX = spawnX + 0.5;
        playerZ = spawnZ + 0.5;
        playerY = (topY < 0 ? 8.0 : topY + 1.0) + 0.001;
        yaw = 0.0f;
        pitch = -0.12f;
        velocityX = 0.0;
        velocityY = 0.0;
        velocityZ = 0.0;
        onGround = true;
        flying = false;
        selectedIndex = 0;
    }

    void frame() {
        long now = System.nanoTime();
        double delta = lastFrameNanos == 0L ? 1.0 / 60.0 : (now - lastFrameNanos) / 1e9;
        lastFrameNanos = now;
        delta = Math.max(1.0 / 240.0, Math.min(delta, 0.05));

        boolean focused = GLFW.glfwGetWindowAttrib(window, GLFW.GLFW_FOCUSED) == GLFW.GLFW_TRUE;
        handleMouseLook(focused);
        handleMovement((float) delta);
        handleSelection();
        handleMouseActions(focused);

        int[] size = getFramebufferSize();
        renderer.render(playerX, playerY + EYE_HEIGHT, playerZ, yaw, pitch, size[0], size[1]);
    }

    private void handleMouseLook(boolean focused) {
        if (!focused) {
            firstMouse = true;
            return;
        }
        double[] position = getCursorPosition();
        if (firstMouse) {
            lastMouseX = position[0];
            lastMouseY = position[1];
            firstMouse = false;
            return;
        }
        double dx = position[0] - lastMouseX;
        double dy = position[1] - lastMouseY;
        lastMouseX = position[0];
        lastMouseY = position[1];
        yaw += (float) dx * MOUSE_SENSITIVITY;
        pitch -= (float) dy * MOUSE_SENSITIVITY;
        pitch = Math.max(-1.5f, Math.min(1.5f, pitch));
    }

    private void handleMovement(float delta) {
        boolean space = isKeyDown(GLFW.GLFW_KEY_SPACE);
        boolean shift = isKeyDown(GLFW.GLFW_KEY_LEFT_SHIFT) || isKeyDown(GLFW.GLFW_KEY_RIGHT_SHIFT);
        boolean flyKey = isKeyDown(GLFW.GLFW_KEY_F);
        if (flyKey && !lastFlyKey) {
            flying = !flying;
            velocityY = 0.0;
            log.info("Fly mode: {}", flying);
        }
        lastFlyKey = flyKey;

        float forward = (isKeyDown(GLFW.GLFW_KEY_W) ? 1.0f : 0.0f)
                - (isKeyDown(GLFW.GLFW_KEY_S) ? 1.0f : 0.0f);
        float strafe = (isKeyDown(GLFW.GLFW_KEY_D) ? 1.0f : 0.0f)
                - (isKeyDown(GLFW.GLFW_KEY_A) ? 1.0f : 0.0f);
        float sinYaw = (float) Math.sin(yaw);
        float cosYaw = (float) Math.cos(yaw);
        float wishX = sinYaw * forward + cosYaw * strafe;
        float wishZ = -cosYaw * forward + sinYaw * strafe;
        float length = (float) Math.sqrt(wishX * wishX + wishZ * wishZ);
        if (length > 1.0e-5f) {
            wishX /= length;
            wishZ /= length;
        }
        float speed = flying ? FLY_SPEED : (shift ? SPRINT_SPEED : WALK_SPEED);
        velocityX = wishX * speed;
        velocityZ = wishZ * speed;

        if (flying) {
            velocityY = (space ? 1.0 : 0.0) - (shift ? 1.0 : 0.0);
            velocityY *= FLY_SPEED;
            onGround = false;
        } else {
            if (space && onGround) {
                velocityY = JUMP_SPEED;
                onGround = false;
            }
            velocityY -= GRAVITY * delta;
            if (velocityY < -45.0) {
                velocityY = -45.0;
            }
        }

        double dx = velocityX * delta;
        double dy = velocityY * delta;
        double dz = velocityZ * delta;

        double nextX = playerX + dx;
        if (!collides(nextX, playerY, playerZ)) {
            playerX = nextX;
        } else {
            velocityX = 0.0;
        }
        double nextZ = playerZ + dz;
        if (!collides(playerX, playerY, nextZ)) {
            playerZ = nextZ;
        } else {
            velocityZ = 0.0;
        }
        double nextY = playerY + dy;
        if (!collides(playerX, nextY, playerZ)) {
            playerY = nextY;
            if (dy < 0.0) {
                onGround = false;
            }
        } else {
            if (dy < 0.0) {
                onGround = true;
            }
            velocityY = 0.0;
        }

        if (playerY < -10.0) {
            spawnPlayer();
        }
    }

    private void handleSelection() {
        int count = Math.min(9, palette.size());
        for (int i = 0; i < count; i++) {
            if (isKeyDown(GLFW.GLFW_KEY_1 + i) && selectedIndex != i) {
                selectedIndex = i;
                updateWindowTitle();
            }
        }
    }

    private void handleMouseActions(boolean focused) {
        if (!focused) {
            lastLeftMouse = isMouseDown(GLFW.GLFW_MOUSE_BUTTON_LEFT);
            lastRightMouse = isMouseDown(GLFW.GLFW_MOUSE_BUTTON_RIGHT);
            return;
        }
        boolean left = isMouseDown(GLFW.GLFW_MOUSE_BUTTON_LEFT);
        boolean right = isMouseDown(GLFW.GLFW_MOUSE_BUTTON_RIGHT);
        if (left && !lastLeftMouse) {
            breakTarget();
        }
        if (right && !lastRightMouse) {
            placeTarget();
        }
        lastLeftMouse = left;
        lastRightMouse = right;
    }

    private void breakTarget() {
        BlockHit hit = pick();
        if (hit == null) {
            return;
        }
        Block broken = world.get(hit.x, hit.y, hit.z);
        if (broken == null) {
            return;
        }
        world.set(hit.x, hit.y, hit.z, null);
        renderer.rebuild(world);
        log.debug("Broke block {} at ({}, {}, {}).", broken.getIdentifier(), hit.x, hit.y, hit.z);
    }

    private void placeTarget() {
        BlockHit hit = pick();
        if (hit == null) {
            return;
        }
        int x = hit.previousX;
        int y = hit.previousY;
        int z = hit.previousZ;
        if (!world.inBounds(x, y, z) || world.get(x, y, z) != null || intersectsPlayer(x, y, z)) {
            return;
        }
        Block placed = palette.get(selectedIndex);
        world.set(x, y, z, placed);
        renderer.rebuild(world);
        log.debug("Placed block {} at ({}, {}, {}).", placed.getIdentifier(), x, y, z);
    }

    private BlockHit pick() {
        double originX = playerX;
        double originY = playerY + EYE_HEIGHT;
        double originZ = playerZ;
        double cosPitch = Math.cos(pitch);
        double dirX = Math.sin(yaw) * cosPitch;
        double dirY = Math.sin(pitch);
        double dirZ = -Math.cos(yaw) * cosPitch;

        int x = (int) Math.floor(originX);
        int y = (int) Math.floor(originY);
        int z = (int) Math.floor(originZ);
        int previousX = x;
        int previousY = y;
        int previousZ = z;

        int stepX;
        int stepY;
        int stepZ;
        double tDeltaX;
        double tDeltaY;
        double tDeltaZ;
        double tMaxX;
        double tMaxY;
        double tMaxZ;

        if (dirX > 0.0) {
            stepX = 1;
            tDeltaX = 1.0 / dirX;
            tMaxX = ((x + 1.0) - originX) / dirX;
        } else if (dirX < 0.0) {
            stepX = -1;
            tDeltaX = -1.0 / dirX;
            tMaxX = (originX - x) / -dirX;
        } else {
            stepX = 0;
            tDeltaX = Double.POSITIVE_INFINITY;
            tMaxX = Double.POSITIVE_INFINITY;
        }
        if (dirY > 0.0) {
            stepY = 1;
            tDeltaY = 1.0 / dirY;
            tMaxY = ((y + 1.0) - originY) / dirY;
        } else if (dirY < 0.0) {
            stepY = -1;
            tDeltaY = -1.0 / dirY;
            tMaxY = (originY - y) / -dirY;
        } else {
            stepY = 0;
            tDeltaY = Double.POSITIVE_INFINITY;
            tMaxY = Double.POSITIVE_INFINITY;
        }
        if (dirZ > 0.0) {
            stepZ = 1;
            tDeltaZ = 1.0 / dirZ;
            tMaxZ = ((z + 1.0) - originZ) / dirZ;
        } else if (dirZ < 0.0) {
            stepZ = -1;
            tDeltaZ = -1.0 / dirZ;
            tMaxZ = (originZ - z) / -dirZ;
        } else {
            stepZ = 0;
            tDeltaZ = Double.POSITIVE_INFINITY;
            tMaxZ = Double.POSITIVE_INFINITY;
        }

        for (int i = 0; i < 512; i++) {
            double distance = Math.min(tMaxX, Math.min(tMaxY, tMaxZ));
            if (distance > REACH || !Double.isFinite(distance)) {
                break;
            }
            previousX = x;
            previousY = y;
            previousZ = z;
            if (tMaxX <= tMaxY && tMaxX <= tMaxZ) {
                x += stepX;
                tMaxX += tDeltaX;
            } else if (tMaxY <= tMaxZ) {
                y += stepY;
                tMaxY += tDeltaY;
            } else {
                z += stepZ;
                tMaxZ += tDeltaZ;
            }
            if (world.get(x, y, z) != null) {
                return new BlockHit(x, y, z, previousX, previousY, previousZ);
            }
        }
        return null;
    }

    private boolean collides(double x, double y, double z) {
        if (x - PLAYER_HALF_WIDTH < 0.0 || x + PLAYER_HALF_WIDTH > world.sizeX()
                || z - PLAYER_HALF_WIDTH < 0.0 || z + PLAYER_HALF_WIDTH > world.sizeZ()
                || y < 0.0) {
            return true;
        }
        int minX = (int) Math.floor(x - PLAYER_HALF_WIDTH + COLLISION_EPSILON);
        int maxX = (int) Math.floor(x + PLAYER_HALF_WIDTH - COLLISION_EPSILON);
        int minY = (int) Math.floor(y + COLLISION_EPSILON);
        int maxY = (int) Math.floor(y + PLAYER_HEIGHT - COLLISION_EPSILON);
        int minZ = (int) Math.floor(z - PLAYER_HALF_WIDTH + COLLISION_EPSILON);
        int maxZ = (int) Math.floor(z + PLAYER_HALF_WIDTH - COLLISION_EPSILON);
        for (int blockY = minY; blockY <= maxY; blockY++) {
            for (int blockZ = minZ; blockZ <= maxZ; blockZ++) {
                for (int blockX = minX; blockX <= maxX; blockX++) {
                    if (world.get(blockX, blockY, blockZ) != null) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private boolean intersectsPlayer(int blockX, int blockY, int blockZ) {
        double minX = playerX - PLAYER_HALF_WIDTH;
        double maxX = playerX + PLAYER_HALF_WIDTH;
        double minY = playerY;
        double maxY = playerY + PLAYER_HEIGHT;
        double minZ = playerZ - PLAYER_HALF_WIDTH;
        double maxZ = playerZ + PLAYER_HALF_WIDTH;
        return blockX + 1.0 > minX + COLLISION_EPSILON
                && blockX < maxX - COLLISION_EPSILON
                && blockY + 1.0 > minY + COLLISION_EPSILON
                && blockY < maxY - COLLISION_EPSILON
                && blockZ + 1.0 > minZ + COLLISION_EPSILON
                && blockZ < maxZ - COLLISION_EPSILON;
    }

    private void updateWindowTitle() {
        String selected = palette.get(selectedIndex).name();
        GLFW.glfwSetWindowTitle(window,
                "JBGE 3D demo | WASD move | Mouse look | Space jump/up | Shift sprint/down | F fly | LMB break | RMB place | 1-"
                        + Math.min(9, palette.size()) + " select | " + selected);
    }

    private boolean isKeyDown(int key) {
        return GLFW.glfwGetKey(window, key) == GLFW.GLFW_PRESS;
    }

    private boolean isMouseDown(int button) {
        return GLFW.glfwGetMouseButton(window, button) == GLFW.GLFW_PRESS;
    }

    private double[] getCursorPosition() {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            DoubleBuffer x = stack.mallocDouble(1);
            DoubleBuffer y = stack.mallocDouble(1);
            GLFW.glfwGetCursorPos(window, x, y);
            return new double[]{x.get(0), y.get(0)};
        }
    }

    private int[] getFramebufferSize() {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            IntBuffer width = stack.mallocInt(1);
            IntBuffer height = stack.mallocInt(1);
            GLFW.glfwGetFramebufferSize(window, width, height);
            return new int[]{width.get(0), height.get(0)};
        }
    }

    @Override
    public void close() {
        renderer.close();
        GLFW.glfwSetInputMode(window, GLFW.GLFW_CURSOR, GLFW.GLFW_CURSOR_NORMAL);
        if (GLFW.glfwRawMouseMotionSupported()) {
            GLFW.glfwSetInputMode(window, GLFW.GLFW_RAW_MOUSE_MOTION, GLFW.GLFW_FALSE);
        }
        log.info("Temporary 3D scene closed.");
    }

    private record BlockHit(int x, int y, int z, int previousX, int previousY, int previousZ) {
    }
}
