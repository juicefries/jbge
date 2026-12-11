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

package cn.jbge.api;

public enum FieldType {
    String(String.class,"None"),
    Int(int.class,0),
    Float(float.class,0.0f),
    Bool(boolean.class,false),
    Keyword(Keyword.class, cn.jbge.api.Keyword.None),
    Color(ColorRGBA.class,ColorRGBA.NONE),
    Structure(Structure.class,null),
    Action(Action.class, cn.jbge.api.Action.None);

    public final Class<?> type;

    public final Object none;

    FieldType(Class<?> type, Object none) {
        this.type = type;
        this.none = none;
    }

    public Class<?> getType() {
        return type;
    }

    public Object getNone() {
        return none;
    }

    public static void checkParameterMatching(FieldType type, Object defaultValue) {
        if (type == FieldType.Int) {
            if (!(defaultValue instanceof Integer)) {
                throw new IllegalArgumentException("Parameter type mismatch!");
            }
        }
        if (type == FieldType.Color) {
            if (!(defaultValue instanceof ColorRGBA)) {
                throw new IllegalArgumentException("Parameter type mismatch!");
            }
        }
        if (type == FieldType.Float) {
            if (!(defaultValue instanceof Float)) {
                throw new IllegalArgumentException("Parameter type mismatch!");
            }
        }
        if (type == FieldType.Keyword) {
            if (!(defaultValue instanceof Keyword)) {
                throw new IllegalArgumentException("Parameter type mismatch!");
            }
        }
        if (type == FieldType.String) {
            if (!(defaultValue instanceof String)) {
                throw new IllegalArgumentException("Parameter type mismatch!");
            }
        }
        if (type == FieldType.Bool) {
            if (!(defaultValue instanceof Boolean)) {
                throw new IllegalArgumentException("Parameter type mismatch!");
            }
        }
    }

}
