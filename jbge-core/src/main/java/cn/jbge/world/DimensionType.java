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

package cn.jbge.world;

import cn.jbge.api.Epb;
import cn.jbge.api.Identifier;
import cn.jbge.api.PropertiesMap;
import cn.jbge.api.Registrable2;
import cn.jbge.light.LightLevel;
import java.io.Serial;
import java.io.Serializable;

public final class DimensionType implements Registrable2<DimensionType>, Serializable {

    @Serial
    private final static long serialVersionUID = 13L;


    Identifier identifier;

    short sectionCount;

    long chunkBottomY;

    boolean exceed_limit;

    // 越界存储
    @Epb(since = "0.0.5")
    boolean exceed_storage = false;

    LightLevel sceneBrightness;

    PropertiesMap map;

    public DimensionType() {

    }

    // ========================= GET =========================


    public short getSectionCount() {
        return sectionCount;
    }

    public long getChunkBottomY() {
        return chunkBottomY;
    }

    @Override
    public Identifier getIdentifier() {
        return identifier;
    }

    public String name() {
        return getIdentifier().path();
    }

    @Override
    public String toString() {
        return name();
    }


}
