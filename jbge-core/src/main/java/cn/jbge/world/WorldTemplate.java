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
import cn.jbge.block.BlockStateGroup;
import cn.jbge.util.MathUtil;
import io.github.juicefries.fct.util.Region;

@Epb(since = "0.0.4")
@Deprecated(since = "0.0.5",forRemoval = true)
public class WorldTemplate {

    public final Identifier identifier;

    // 一个区块内子区域的常规堆叠数量
    public final long chunkSectionSize;

    // 世界的区块起始高度位置，从底部开始计算
    public final long chunkBottomStartingHeightPoint;

    // 越界存储
    public final boolean exceed_storage;

    // 越界交互
    public final boolean exceed_limit;

    // 默认方块介质组
    public final BlockStateGroup defaultMediumGroup;

    protected WorldTemplate(Identifier identifier,
                            long chunkSectionSize, long chunkBottomStartingHeightPoint,
                            boolean exceed_storage, boolean exceed_limit,
                            BlockStateGroup defaultMediumGroup
    ) {
        if (identifier == null) {
            throw new NullPointerException("identifier is null!");
        }
        if (chunkSectionSize < 1) {
            throw new IllegalArgumentException("The minimum number of conventional stacks in a sub-region of a block is 1!");
        }
        if (!MathUtil.match(Section.SECTION_DIAMETER, chunkBottomStartingHeightPoint)) {
            throw new IllegalArgumentException("The chunk bottom starting height point must be a multiple of " + Region.SIZE + "!");
        }
        if (defaultMediumGroup == null) {
            throw new NullPointerException("defaultMediumGroup is null!");
        }
        if (!defaultMediumGroup.isLockout()) {
            throw new IllegalArgumentException("defaultMediumGroup is not locked!");
        }
        this.identifier = identifier;
        this.chunkSectionSize = chunkSectionSize;
        this.chunkBottomStartingHeightPoint = chunkBottomStartingHeightPoint;
        this.exceed_storage = exceed_storage;
        this.exceed_limit = exceed_limit;
        this.defaultMediumGroup = defaultMediumGroup;
    }


}
