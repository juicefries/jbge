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

package cn.jbge.asset;

import io.github.juicefries.fct.sign.Manager;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

/**
 * <h2>Assets manager</h2>
 *
 * <p>
 *     The unified resource entry for mods and the engine itself.
 *     <br>
 *     Mods read resources through this manager instead of touching
 *     the file system or the class loader directly, so they do not need
 *     to care about the platform or about where the resource is stored.
 * </p>
 *
 * <p>
 *     All paths are relative to the resource roots and use {@code /}
 *     as the separator, for example {@code data/jbge-client/mod.json}.
 * </p>
 *
 * @author juicefries
 * @since 0.0.1
 */
public interface AssetsManager extends Manager {

    /**
     * Open a resource as a stream.
     *
     * @param path the resource path, relative to the resource roots.
     * @return an input stream for the resource, or {@code null} when it does not exist.
     * @throws IOException when the resource exists but cannot be opened.
     * @since 0.0.1
     */
    InputStream open(String path) throws IOException;

    /**
     * Read a resource as UTF-8 text.
     *
     * @param path the resource path, relative to the resource roots.
     * @return the content of the resource.
     * @throws IOException when the resource does not exist or cannot be read.
     * @since 0.0.1
     */
    String readString(String path) throws IOException;

    /**
     * Check whether a resource exists.
     *
     * @param path the resource path, relative to the resource roots.
     * @return {@code true} when the resource exists.
     * @since 0.0.1
     */
    boolean exists(String path);

    /**
     * List the entries directly under a directory.
     *
     * @param path the directory path, relative to the resource roots.
     * @return the names of the direct children, without duplicates.
     * @throws IOException when the directory cannot be read.
     * @since 0.0.1
     */
    List<String> list(String path) throws IOException;
}
