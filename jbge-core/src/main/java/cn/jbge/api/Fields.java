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

import io.github.juicefries.fct.sign.ApiSign;
import io.github.juicefries.fct.sign.Uninitialized;
import org.jetbrains.annotations.ApiStatus;

/**
 * <h2>Fields that need to be replaced during construction.</h2>
 *
 * <p>
 *     Only provide the string parameters required for the {@link BuildTimeFill} annotation.
 *     <br>
 *     For certain special files like {@code mod.json}, you can directly fill in the reference values of the corresponding fields.
 * </p>
 *
 * @since 0.0.5
 * @version 1.0
 * @author juicefries
 * @see BuildTimeFill
 */
public final class Fields implements Uninitialized {

    /**
     * Replace the reference used during build-time annotations with the specific version of JBGE required.
     * @since 0.0.5
     * @see BuildTimeFill
     */
    public final static String VERSION = "${version}";

    /**
     * During construction, the annotated string array field will be replaced with previous JBGE versions that are compatible with the current JBGE.
     * <p>
     *     For the annotated string array field, you can assign it {@code null} or {@code new String[0]},
     *     or it can also be written directly as {@code {}}.
     *     The replacement should be a complete replacement directly,
     *     please do not write any other values.
     *     <br>
     *     During construction, it will be directly filled with the corresponding string array content, rather than being referenced.
     *     <br>
     *     If it is a JSON file, the corresponding elements will be added to the array without overwriting the previously added elements, and elements will not be added repeatedly.
     * </p>
     *
     * @since 0.0.5
     * @see BuildTimeFill
     */
    public final static String COMPATIBLES = "${compatibles}";

    /**
     * When building, replace the corresponding string with the corresponding mod ID
     * @since 0.0.5
     * @see BuildTimeFill
     */
    @ApiStatus.Experimental
    @ApiSign.NotRecommended(since = "0.0.5")
    public final static String MOD_ID = "${mod_id}";

    /**
     * It will automatically be replaced with the string {@code {current Java version number}} during the build.
     * @since 0.0.5
     * @see BuildTimeFill
     */
    public final static String JAVA = "${java}";

    private Fields() {

    }

}
