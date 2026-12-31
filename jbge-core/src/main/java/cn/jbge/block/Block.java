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
import cn.jbge.api.Registrable;
import cn.jbge.api.WithIdentifier;
import java.io.Serial;
import java.io.Serializable;

public final class Block implements Registrable<Block>, WithIdentifier, Serializable {

    @Serial
    private final static long serialVersionUID = 1145141919810L;

    public final Identifier identifier;
    public final BlockProperties defaultProperties;
    public final BlockModel model;

    public Block(Identifier identifier,BlockProperties defaultProperties,BlockModel model) {
        if (identifier == null) {
            throw new NullPointerException("identifier is null!");
        }
        if (defaultProperties == null) {
            throw new NullPointerException("defaultProperties is null!");
        }
        if (model == null) {
            throw new NullPointerException("blockModel is null!");
        }

        if (!defaultProperties.isLockout()) {
            throw new IllegalStateException("The passed-in default block properties have not been locked yet!");
        }
        this.identifier = identifier;
        this.defaultProperties = defaultProperties;
        this.model = model;
    }

    @Override
    public Identifier getIdentifier() {
        return identifier;
    }

    public BlockProperties getDefaultProperties() {
        return defaultProperties;
    }

    public BlockModel getModel() {
        return model;
    }

    @Override
    public Block quote() {
        return this;
    }

    @Override
    public String toString() {
        return getIdentifier().toString();
    }

    public String name() {
        return getIdentifier().path();
    }

}
