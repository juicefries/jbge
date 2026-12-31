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
import io.github.juicefries.fct.util.Lock;
import java.io.Serial;
import java.io.Serializable;
import java.util.function.Consumer;
import org.jspecify.annotations.NonNull;

public final class BlockState implements Serializable {

    @Serial
    private final static long serialVersionUID = 8848L;

    public final Block block;
    public final BlockModel model;
    volatile BlockProperties properties;
    private final Lock propertiesSettingsLock;

    {
        var name = "PropertiesSettingsLock";
        propertiesSettingsLock = Lock.build(BlockState.class,name);
    }

    public BlockState(Block block,BlockProperties properties,BlockModel model) {
        if (block == null) {
            throw new NullPointerException("block is null!");
        }
        if (properties == null) {
            throw new NullPointerException("properties is null!");
        }
        if (model == null) {
            throw new NullPointerException("model is null!");
        }
        this.block = block;
        this.properties = properties;
        this.model = model;
    }

    public void propertiesSettings(Consumer<BlockProperties> consumer) {
        if (consumer == null) {
            throw new NullPointerException("consumer is null!");
        }
        synchronized (propertiesSettingsLock) {
            consumer.accept(properties);
            if (properties.isLockout()) {
                properties = properties.copy();
            }
        }
    }

    public Block getBlock() {
        return block;
    }

    public @NonNull BlockProperties getProperties() {
        return properties.copy();
    }

    public BlockModel getModel() {
        return model;
    }

    public Identifier getIdentifier() {
        return block.getIdentifier();
    }

}
