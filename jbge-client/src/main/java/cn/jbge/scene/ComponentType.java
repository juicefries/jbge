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
import cn.jbge.api.Identifier;
import cn.jbge.api.Keyword;
import io.github.juicefries.fct.sign.ApiSign;
import io.github.juicefries.fct.util.LinkedHashSheet;
import io.github.juicefries.fct.util.Sheet;

import java.util.Objects;

public abstract class ComponentType {

    public final static String Name = "name";
    public final static String Style = "style";
    public final static String Key = "key";

    // key type value
    private final Sheet<String,MetaType,Object> meta = new LinkedHashSheet<>();

    private final Identifier identifier;

    protected ComponentType(Identifier identifier) {
        if (identifier == null) {
            throw new NullPointerException("identifier is null!");
        }
        this.identifier = identifier;
        writeDefaultParameters();
    }

    protected void writeDefaultParameters() {
        writeDefaultKey(Name,MetaType.String);
        writeDefaultKey(Style,"jbge_start_menu_style");
        writeDefaultKey(Key,MetaType.Keyword);
    }

    @ApiSign.NotRecommended(since = "0.0.1")
    protected void writeDefaultKey(String key,MetaType type,Object defaultValue) {
        checkKey(key, type);
        // 将null替换为类型的none值
        Object value = Objects.requireNonNullElse(defaultValue, type.none);
        // 参数写入sheet里都是obj这里不需要转参数，检查就行了
        MetaType.checkParameterMatching(type, value);
        // 写入值
        meta.put(key, type, value);
    }

    protected void writeDefaultKey(String key,int defaultValue) {
        checkKey(key);
        writeDefaultKey(key,MetaType.Int,defaultValue);
    }

    protected void writeDefaultKey(String key,boolean defaultValue) {
        checkKey(key);
        writeDefaultKey(key,MetaType.Bool,defaultValue);
    }

    protected void writeDefaultKey(String key,float defaultValue) {
        checkKey(key);
        writeDefaultKey(key,MetaType.Float,defaultValue);
    }

    protected void writeDefaultKey(String key, Keyword defaultValue) {
        checkKey(key);
        writeDefaultKey(key,MetaType.Keyword,defaultValue);
    }

    protected void writeDefaultKey(String key, ColorRGBA defaultValue) {
        checkKey(key);
        writeDefaultKey(key,MetaType.Color,defaultValue);
    }

    protected void writeDefaultKey(String key, String defaultValue) {
        checkKey(key);
        writeDefaultKey(key,MetaType.String,defaultValue);
    }

    protected void writeDefaultKey(String key,MetaType type) {
        checkKey(key, type);
        writeDefaultKey(key,type,type.none);
    }

    public Identifier getIdentifier() {
        return identifier;
    }

    private static void checkKey(String key) {
        if (key == null) {
            throw new NullPointerException("key is null!");
        }
        if (key.isBlank()) {
            throw new IllegalArgumentException("The key cannot be an empty string or consist only of spaces!");
        }
    }

    private static void checkKey(String key,MetaType type) {
        checkKey(key);
        if (type== null) {
            throw new NullPointerException("t is null!");
        }
    }

    @Override
    public String toString() {
        return identifier.toString();
    }
}
