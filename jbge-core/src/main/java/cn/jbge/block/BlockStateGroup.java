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
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * <h2>BlockStateGroup</h2>
 *
 * <p>
 *     An ordered collection of block states, keyed by the identifier of the
 *     state's block.
 *     <br>
 *     States keep their insertion order and duplicate block identifiers are
 *     ignored; the first state registered for a block is kept.
 *     <br>
 *     Read operations are lock-free, while write operations are synchronized on
 *     {@code writeLock}.
 *     <br>
 *     After {@link #lockout()} is called, write operations throw {@link IllegalStateException}.
 * </p>
 *
 * @since 0.0.4
 * @version 1.0
 * @see BlockState
 * @see BlockGroup
 * @see Lockable
 * @see Copyable
 * @see Registrable
 * @see Identifier
 * @author juicefries
 * @author DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)
 */
public final class BlockStateGroup implements Iterable<BlockState>, Copyable, Registrable<BlockStateGroup>, Lockable, Serializable {

    @Serial
    private final static long serialVersionUID = 778L;

    /**
     * The identifier of this block state group.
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
     * Block states indexed by the identifier of their block.
     * @since 0.0.4
     * @see Identifier
     * @see BlockState
     */
    private final Map<Identifier, BlockState> statesById = new LinkedHashMap<>();

    /**
     * Block states in insertion order.
     * @since 0.0.4
     * @see BlockState
     */
    private final List<BlockState> orderedStates = new ArrayList<>();

    /**
     * Write lock, used to synchronize write operations.
     * @since 0.0.4
     * @see Lock
     */
    private final Lock writeLock = Lock.build(BlockStateGroup.class, "WriteLock");

    /**
     * <h2>BlockStateGroup</h2>
     *
     * <p>
     *     Creates an empty, unlocked block state group.
     * </p>
     *
     * @param identifier the group identifier, cannot be {@code null}
     * @throws NullPointerException if {@code identifier} is {@code null}
     * @since 0.0.4
     * @see Identifier
     */
    public BlockStateGroup(Identifier identifier) {
        if (identifier == null) {
            throw new NullPointerException("identifier is null!");
        }
        this.identifier = identifier;
    }

    /**
     * <h2>BlockStateGroup</h2>
     *
     * <p>
     *     Creates an unlocked block state group containing the supplied states.
     *     <br>
     *     States are added in the iteration order of the collection.
     *     <br>
     *     A state whose block identifier already exists is ignored.
     * </p>
     *
     * @param identifier the group identifier, cannot be {@code null}
     * @param states the initial block states, cannot be {@code null}
     * @throws NullPointerException if {@code identifier}, {@code states} or any state is {@code null}
     * @since 0.0.4
     * @see Identifier
     * @see BlockState
     */
    public BlockStateGroup(Identifier identifier, Collection<? extends BlockState> states) {
        if (identifier == null) {
            throw new NullPointerException("identifier is null!");
        }
        if (states == null) {
            throw new NullPointerException("states is null!");
        }
        this.identifier = identifier;
        addAll(states);
    }

    /**
     * <h2>add</h2>
     *
     * <p>
     *     Adds a block state if no state for the same block identifier is
     *     already present.
     *     <br>
     *     An existing state with the same block identifier is kept and the new
     *     state is ignored.
     *     <br>
     *     To write is synchronized on {@code writeLock}.
     * </p>
     *
     * @param state the block state to add, cannot be {@code null}
     * @return {@code true} if the state was added, otherwise {@code false}
     * @throws IllegalStateException if this group has been locked
     * @throws NullPointerException if {@code state} is {@code null}
     * @since 0.0.4
     * @see BlockState
     */
    public boolean add(BlockState state) {
        checkLockout();
        if (state == null) {
            throw new NullPointerException("state is null!");
        }
        Identifier stateId = state.getBlock().getIdentifier();
        synchronized (writeLock) {
            if (statesById.containsKey(stateId)) {
                return false;
            }
            statesById.put(stateId, state);
            orderedStates.add(state);
            return true;
        }
    }

    /**
     * <h2>addAll</h2>
     *
     * <p>
     *     Adds all block states from the supplied collection in iteration order.
     *     <br>
     *     States whose block identifiers already exist are ignored.
     *     <br>
     *     The whole operation is synchronized on {@code writeLock}.
     * </p>
     *
     * @param states the block states to add, cannot be {@code null}
     * @return {@code true} if at least one state was added, otherwise {@code false}
     * @throws IllegalStateException if this group has been locked
     * @throws NullPointerException if {@code states} or any state is {@code null}
     * @since 0.0.4
     * @see BlockState
     */
    public boolean addAll(Collection<? extends BlockState> states) {
        checkLockout();
        if (states == null) {
            throw new NullPointerException("states is null!");
        }
        boolean changed = false;
        synchronized (writeLock) {
            for (BlockState state : states) {
                if (add(state)) changed = true;
            }
        }
        return changed;
    }

    /**
     * <h2>get</h2>
     *
     * <p>
     *     Gets the block state associated with the specified block identifier.
     *     <br>
     *     This is a lock-free lookup.
     * </p>
     *
     * @param identifier the block identifier, cannot be {@code null}
     * @return the matching block state, or {@code null} if no state for that identifier exists
     * @throws NullPointerException if {@code identifier} is {@code null}
     * @since 0.0.4
     * @see Identifier
     */
    public @Nullable BlockState get(Identifier identifier) {
        if (identifier == null) {
            throw new NullPointerException("identifier is null!");
        }
        return statesById.get(identifier);
    }

    /**
     * <h2>get</h2>
     *
     * <p>
     *     Gets the block state at the specified position in insertion order.
     *     <br>
     *     This is a lock-free lookup.
     * </p>
     *
     * @param index the zero-based index of the block state
     * @return the block state at the specified position
     * @throws IndexOutOfBoundsException if the index is out of range
     * @since 0.0.4
     */
    public @NotNull BlockState get(int index) {
        return orderedStates.get(index);
    }

    /**
     * <h2>contains</h2>
     *
     * <p>
     *     Checks whether this group contains a block state with the specified
     *     block identifier.
     *     <br>
     *     This is a lock-free lookup, and {@code null} is treated as absent.
     * </p>
     *
     * @param identifier the block identifier; {@code null} is treated as absent
     * @return {@code true} if a state for that identifier exists, otherwise {@code false}
     * @since 0.0.4
     * @see Identifier
     */
    public boolean contains(Identifier identifier) {
        return identifier != null && statesById.containsKey(identifier);
    }

    /**
     * <h2>size</h2>
     *
     * <p>
     *     Returns the number of block states in this group.
     *     <br>
     *     This is a lock-free read.
     * </p>
     *
     * @return the number of block states
     * @since 0.0.4
     */
    public int size() {
        return orderedStates.size();
    }

    /**
     * <h2>isEmpty</h2>
     *
     * <p>
     *     Checks whether this group contains no block states.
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
     *     Checks whether this group contains at least one block state.
     * </p>
     *
     * @return {@code true} if this group contains block states, otherwise {@code false}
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
     *     The copy has the same identifier and contains the same block states in
     *     the same order.
     *     <br>
     *     The copy is unlocked, even if this group has been locked.
     * </p>
     *
     * @return an unlocked copy of this group
     * @since 0.0.4
     */
    @Override
    public @NotNull BlockStateGroup copy() {
        return new BlockStateGroup(identifier, orderedStates);
    }

    /**
     * <h2>iterator</h2>
     *
     * <p>
     *     Returns an unmodifiable iterator over the block states in insertion
     *     order.
     *     <br>
     *     The iterator does not support removal.
     *     <br>
     *     This is a lock-free read.
     * </p>
     *
     * @return an unmodifiable iterator over the block states in insertion order
     * @since 0.0.4
     * @see BlockState
     */
    @Override
    public @NotNull Iterator<BlockState> iterator() {
        return Collections.unmodifiableList(orderedStates).iterator();
    }

    /**
     * <h2>quote</h2>
     *
     * <p>
     *     Returns this block state group.
     * </p>
     *
     * @return this block state group
     * @since 0.0.4
     */
    @Override
    public BlockStateGroup quote() {
        return this;
    }

    /**
     * <h2>oneself</h2>
     *
     * <p>
     *     Returns this block state group as a {@link Registrable}.
     * </p>
     *
     * @return this block state group
     * @since 0.0.4
     */
    @Override
    public Registrable<BlockStateGroup> oneself() {
        return this;
    }

    /**
     * <h2>getIdentifier</h2>
     *
     * <p>
     *     Returns the identifier of this block state group.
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
        lockout.compareAndSet(false, true);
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
     *     Compares this block state group with another object.
     *     <br>
     *     Two block state groups are equal when they have the same identifier and
     *     contain the same block states in the same order.
     *     <br>
     *     The lock state is not part of equality.
     * </p>
     *
     * @param object the object to compare with
     * @return {@code true} if the object is a block state group with the same identifier and ordered states, otherwise {@code false}
     * @since 0.0.4
     */
    @Override
    public boolean equals(Object object) {
        if (!(object instanceof BlockStateGroup that)) return false;
        return Objects.equals(identifier, that.identifier)
                && Objects.equals(orderedStates, that.orderedStates);
    }

    /**
     * <h2>hashCode</h2>
     *
     * <p>
     *     Returns the hash code derived from the identifier and the ordered
     *     block states.
     *     <br>
     *     The hash code is consistent with {@link #equals(Object)}.
     * </p>
     *
     * @return the hash code of this block state group
     * @see #equals(Object)
     * @since 0.0.4
     */
    @Override
    public int hashCode() {
        return Objects.hash(identifier, orderedStates);
    }

    /**
     * <h2>toString</h2>
     *
     * <p>
     *     Returns a string representation of this block state group.
     *     <br>
     *     The representation includes the identifier, the ordered block states
     *     and the lock state.
     * </p>
     *
     * @return the string representation of this block state group
     * @since 0.0.4
     */
    @Override
    public String toString() {
        return "BlockStateGroup{" + "identifier=" + identifier + ", states=" + orderedStates + ", lockout=" + isLockout() + '}';
    }

}
