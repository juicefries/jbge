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

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * <h2>Fill in the fields when constructing.</h2>
 *
 * <p>
 *     Used to fill fields with actual values during construction.
 *     <br>
 *     After marking the corresponding fields, they are handled during the build phase, filling in the corresponding actual values.
 *     <br>
 *     Only valid for string padding.
 *     <br>
 *     The specific values that can be used to fill in the fields can refer to the string constants provided by {@link Fields}.
 * </p>
 *
 * @since 0.0.5
 * @version 1.0
 * @author juicefries
 * @apiNote If no matching existing corresponding field type is found,
 *     no replacement will be made, and no errors will be generated.
 *     <br>
 *     It is recommended to directly reference the static constants provided by {@link Fields}, to avoid typos.
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(value = {ElementType.FIELD})
public @interface BuildTimeFill {

    /**
     * The fields that need to be replaced during the construction period.
     * @return Return the field references required during build time.
     * @since 0.0.5
     * @see Fields
     */
    String value();

}
