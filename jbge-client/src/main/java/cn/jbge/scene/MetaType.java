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

package cn.jbge.scene;

import cn.jbge.api.ColorRGBA;
import cn.jbge.api.Keyword;

public enum MetaType {
    String(String.class,"None"),
    // 尺寸、圆角、字号
    Int(int.class,0),
    // 布局比例 0.25 / 0.75、透明度、缩放
    Float(float.class,0.0f),
    // 开关
    Bool(boolean.class,false),
    // 裸词：panel、None、click；usl 里 key/component_type/jump 目标都在用
    Keyword(Keyword.class, cn.jbge.api.Keyword.None),
    // 如果不想把颜色归进 Int，就单列一个，解析规则不同（#AARRGGBB / 0x...）
    Color(ColorRGBA.class,ColorRGBA.NONE);

    public final Class<?> type;

    public final Object none;

    MetaType(Class<?> type,Object none) {
        this.type = type;
        this.none = none;
    }

    public Class<?> getType() {
        return type;
    }

    public Object getNone() {
        return none;
    }

    public static void checkParameterMatching(MetaType type, Object defaultValue) {
        if (type == MetaType.Int) {
            if (!(defaultValue instanceof Integer)) {
                throw new IllegalArgumentException("Parameter type mismatch!");
            }
        }
        if (type == MetaType.Color) {
            if (!(defaultValue instanceof ColorRGBA)) {
                throw new IllegalArgumentException("Parameter type mismatch!");
            }
        }
        if (type == MetaType.Float) {
            if (!(defaultValue instanceof Float)) {
                throw new IllegalArgumentException("Parameter type mismatch!");
            }
        }
        if (type == MetaType.Keyword) {
            if (!(defaultValue instanceof Keyword)) {
                throw new IllegalArgumentException("Parameter type mismatch!");
            }
        }
        if (type == MetaType.String) {
            if (!(defaultValue instanceof String)) {
                throw new IllegalArgumentException("Parameter type mismatch!");
            }
        }
        if (type == MetaType.Bool) {
            if (!(defaultValue instanceof Boolean)) {
                throw new IllegalArgumentException("Parameter type mismatch!");
            }
        }
    }

}
