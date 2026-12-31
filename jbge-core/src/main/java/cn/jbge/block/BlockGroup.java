/*
 * The MIT License (MIT)
 *
 * Copyright (c) 2026 juicefries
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
 *
 */

package cn.jbge.block;

import cn.jbge.api.Identifier;
import cn.jbge.api.Lockable;
import cn.jbge.api.Registrable;
import io.github.juicefries.fct.sign.Copyable;
import io.github.juicefries.fct.util.Lock;
import java.io.Serial;
import java.io.Serializable;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * <h2>BlockGroup</h2>
 *
 * <p>
 *     An ordered collection of blocks, keyed by their identifiers.
 *     <br>
 *     Blocks keep their insertion order and duplicate identifiers are ignored.
 *     <br>
 *     Read operations are lock-free, while write operations are synchronized on
 *     {@code writeLock}.
 *     <br>
 *     After {@link #lockout()} is called, write operations throw {@link IllegalStateException}.
 * </p>
 *
 * @since 0.0.4
 * @version 1.0
 * @see Block
 * @see Lockable
 * @see Copyable
 * @see Registrable
 * @see Identifier
 * @author juicefries
 * @author DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)
 */
public final class BlockGroup implements Iterable<Block>, Copyable, Registrable<BlockGroup>, Lockable, Serializable {

    @Serial
    private final static long serialVersionUID = 777L;

    /**
     * The identifier of this block group.
     * @since 0.0.4
     * @see Identifier
     */
    public final Identifier identifier;

    /**
     * Lockout flag.
     * @since 0.0.4
     */
    private final AtomicBoolean lockout = new AtomicBoolean(false);

    /**
     * Blocks indexed by identifier.
     * @since 0.0.4
     * @see Identifier
     * @see Block
     */
    private final Map<Identifier, Block> blocksById = new LinkedHashMap<>();

    /**
     * Blocks in insertion order.
     * @since 0.0.4
     * @see Block
     */
    private final List<Block> orderedBlocks = new ArrayList<>();

    /**
     * Write lock, used to synchronize write operations.
     * @since 0.0.4
     * @see Lock
     */
    private final Lock writeLock = Lock.build(BlockGroup.class,"WriteLock");

    /**
     * <h2>BlockGroup</h2>
     *
     * <p>
     *     Creates an empty, unlocked block group.
     * </p>
     *
     * @param identifier the group identifier, cannot be {@code null}
     * @throws NullPointerException if {@code identifier} is {@code null}
     * @since 0.0.4
     * @see Identifier
     */
    public BlockGroup(Identifier identifier) {
        if (identifier == null) {
            throw new NullPointerException("identifier is null!");
        }
        this.identifier = identifier;
    }

    /**
     * <h2>BlockGroup</h2>
     *
     * <p>
     *     Creates an unlocked block group containing the supplied blocks.
     *     <br>
     *     Blocks are added in the iteration order of the collection.
     *     <br>
     *     A block whose identifier already exists is ignored.
     * </p>
     *
     * @param identifier the group identifier, cannot be {@code null}
     * @param blocks the initial blocks, cannot be {@code null}
     * @throws NullPointerException if {@code identifier}, {@code blocks} or any block is {@code null}
     * @since 0.0.4
     * @see Identifier
     * @see Block
     */
    public BlockGroup(Identifier identifier, Collection<? extends Block> blocks) {
        if (identifier == null) {
            throw new NullPointerException("identifier is null!");
        }
        if (blocks == null) {
            throw new NullPointerException("blocks is null!");
        }
        this.identifier = identifier;
        addAll(blocks);
    }

    /**
     * <h2>add</h2>
     *
     * <p>
     *     Adds a block if no block with the same identifier is already present.
     *     <br>
     *     An existing block with the same identifier is kept and the new block is ignored.
     *     <br>
     *     To write is synchronized on {@code writeLock}.
     * </p>
     *
     * @param block the block to add, cannot be {@code null}
     * @return {@code true} if the block was added, otherwise {@code false}
     * @throws IllegalStateException if this group has been locked
     * @throws NullPointerException if {@code block} is {@code null}
     * @since 0.0.4
     * @see Block
     */
    public boolean add(Block block) {
        checkLockout();
        if (block == null) {
            throw new NullPointerException("block is null!");
        }
        Identifier blockId = block.getIdentifier();
        synchronized (writeLock) {
            if (blocksById.containsKey(blockId)) {
                return false;
            }
            blocksById.put(blockId, block);
            orderedBlocks.add(block);
            return true;
        }
    }

    /**
     * <h2>addAll</h2>
     *
     * <p>
     *     Adds all blocks from the supplied collection in iteration order.
     *     <br>
     *     Blocks with identifiers that already exist are ignored.
     *     <br>
     *     The whole operation is synchronized on {@code writeLock}.
     * </p>
     *
     * @param blocks the blocks to add, cannot be {@code null}
     * @return {@code true} if at least one block was added, otherwise {@code false}
     * @throws IllegalStateException if this group has been locked
     * @throws NullPointerException if {@code blocks} or any block is {@code null}
     * @since 0.0.4
     * @see Block
     */
    public boolean addAll(Collection<? extends Block> blocks) {
        checkLockout();
        if (blocks == null) {
            throw new NullPointerException("blocks is null!");
        }
        boolean changed = false;
        synchronized (writeLock) {
            for (Block block : blocks) {
                if (add(block)) changed = true;
            }
        }
        return changed;
    }

    /**
     * <h2>get</h2>
     *
     * <p>
     *     Gets the block associated with the specified identifier.
     *     <br>
     *     This is a lock-free lookup.
     * </p>
     *
     * @param identifier the block identifier, cannot be {@code null}
     * @return the matching block, or {@code null} if no block with that identifier exists
     * @throws NullPointerException if {@code identifier} is {@code null}
     * @since 0.0.4
     * @see Identifier
     */
    public @Nullable Block get(Identifier identifier) {
        if (identifier == null) {
            throw new NullPointerException("identifier is null!");
        }
        return blocksById.get(identifier);
    }

    /**
     * <h2>get</h2>
     *
     * <p>
     *     Gets the block at the specified position in insertion order.
     *     <br>
     *     This is a lock-free lookup.
     * </p>
     *
     * @param index the zero-based index of the block
     * @return the block at the specified position
     * @throws IndexOutOfBoundsException if the index is out of range
     * @since 0.0.4
     */
    public @NotNull Block get(int index) {
        return orderedBlocks.get(index);
    }

    /**
     * <h2>contains</h2>
     *
     * <p>
     *     Checks whether this group contains a block with the specified identifier.
     *     <br>
     *     This is a lock-free lookup, and {@code null} is treated as absent.
     * </p>
     *
     * @param identifier the block identifier; {@code null} is treated as absent
     * @return {@code true} if a block with that identifier exists, otherwise {@code false}
     * @since 0.0.4
     * @see Identifier
     */
    public boolean contains(Identifier identifier) {
        return identifier != null && blocksById.containsKey(identifier);
    }

    /**
     * <h2>size</h2>
     *
     * <p>
     *     Returns the number of blocks in this group.
     *     <br>
     *     This is a lock-free read.
     * </p>
     *
     * @return the number of blocks
     * @since 0.0.4
     */
    public int size() {
        return orderedBlocks.size();
    }

    /**
     * <h2>isEmpty</h2>
     *
     * <p>
     *     Checks whether this group contains no blocks.
     * </p>
     *
     * @return {@code true} if this group is empty, otherwise {@code false}
     * @since 0.0.4
     */
    public boolean isEmpty() {
        return size() == 0;
    }

    /**
     * <h2>isNonEmpty</h2>
     *
     * <p>
     *     Checks whether this group contains at least one block.
     * </p>
     *
     * @return {@code true} if this group contains blocks, otherwise {@code false}
     * @since 0.0.4
     */
    public boolean isNonEmpty() {
        return size() > 0;
    }

    /**
     * <h2>copy</h2>
     *
     * <p>
     *     Returns a shallow copy of this group.
     *     <br>
     *     The copy has the same identifier and contains the same blocks in the same order.
     *     <br>
     *     The copy is unlocked, even if this group has been locked.
     * </p>
     *
     * @return an unlocked copy of this group
     * @since 0.0.4
     */
    @Override
    public @NotNull BlockGroup copy() {
        return new BlockGroup(identifier, orderedBlocks);
    }

    /**
     * <h2>iterator</h2>
     *
     * <p>
     *     Returns an unmodifiable iterator over the blocks in insertion order.
     *     <br>
     *     The iterator does not support removal.
     *     <br>
     *     This is a lock-free read.
     * </p>
     *
     * @return an unmodifiable iterator over the blocks in insertion order
     * @since 0.0.4
     * @see Block
     */
    @Override
    public @NotNull Iterator<Block> iterator() {
        return Collections.unmodifiableList(orderedBlocks).iterator();
    }

    /**
     * <h2>quote</h2>
     *
     * <p>
     *     Returns this block group.
     * </p>
     *
     * @return this block group
     * @since 0.0.4
     */
    @Override
    public BlockGroup quote() {
        return this;
    }

    /**
     * <h2>oneself</h2>
     *
     * <p>
     *     Returns this block group as a {@link Registrable}.
     * </p>
     *
     * @return this block group
     * @since 0.0.4
     */
    @Override
    public Registrable<BlockGroup> oneself() {
        return this;
    }

    /**
     * <h2>getIdentifier</h2>
     *
     * <p>
     *     Returns the identifier of this block group.
     * </p>
     *
     * @return the group identifier
     * @since 0.0.4
     * @see Identifier
     */
    @Override
    public Identifier getIdentifier() {
        return identifier;
    }

    /**
     * <h2>lockout</h2>
     *
     * <p>
     *     Locks this group so that write operations are rejected.
     *     <br>
     *     Calling this method more than once has no additional effect.
     * </p>
     *
     * @since 0.0.4
     */
    @Override
    public void lockout() {
        lockout.compareAndSet(false,true);
    }

    /**
     * <h2>isLockout</h2>
     *
     * <p>
     *     Checks whether this group has been locked.
     * </p>
     *
     * @return {@code true} if this group is locked, otherwise {@code false}
     * @since 0.0.4
     */
    @Override
    public boolean isLockout() {
        return lockout.get();
    }

    /**
     * <h2>equals</h2>
     *
     * <p>
     *     Compares this block group with another object.
     *     <br>
     *     Two block groups are equal when they have the same identifier and contain the
     *     same blocks in the same order.
     *     <br>
     *     The lock state is not part of equality.
     * </p>
     *
     * @param object the object to compare with
     * @return {@code true} if the object is a block group with the same identifier and ordered blocks, otherwise {@code false}
     * @since 0.0.4
     */
    @Override
    public boolean equals(Object object) {
        if (!(object instanceof BlockGroup that)) return false;
        return Objects.equals(identifier, that.identifier)
                && Objects.equals(orderedBlocks, that.orderedBlocks);
    }

    /**
     * <h2>hashCode</h2>
     *
     * <p>
     *     Returns the hash code derived from the identifier and the ordered blocks.
     *     <br>
     *     The hash code is consistent with {@link #equals(Object)}.
     * </p>
     *
     * @return the hash code of this block group
     * @see #equals(Object)
     * @since 0.0.4
     */
    @Override
    public int hashCode() {
        return Objects.hash(identifier, orderedBlocks);
    }

    /**
     * <h2>toString</h2>
     *
     * <p>
     *     Returns a string representation of this block group.
     *     <br>
     *     The representation includes the identifier, the ordered blocks and the lock state.
     * </p>
     *
     * @return the string representation of this block group
     * @since 0.0.4
     */
    @Override
    public String toString() {
        return "BlockGroup{" + "identifier=" + identifier + ", blocks=" + orderedBlocks + ", lockout=" + isLockout() + '}';
    }

}
