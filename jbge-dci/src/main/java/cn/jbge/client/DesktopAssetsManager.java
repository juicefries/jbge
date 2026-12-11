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

package cn.jbge.client;

import cn.jbge.asset.AssetsManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NonNull;

import java.io.IOException;
import java.io.InputStream;
import java.net.JarURLConnection;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.jar.JarFile;
import java.util.stream.Stream;

/**
 * <h2>Desktop assets manager</h2>
 *
 * <p>
 *     The default {@link AssetsManager} implementation of the desktop client.
 *     <br>
 *     Resources are resolved in this order: the runtime directory,
 *     then the registered class loaders (the most recently added one first),
 *     then the class path of the game itself.
 *     <br>
 *     Mods never touch the file system directly; they go through this manager,
 *     so the platform differences stay in one place.
 * </p>
 *
 * @author juicefries
 * @since 0.0.1
 */
public final class DesktopAssetsManager implements AssetsManager {

    private static final Logger log = LogManager.getLogger(DesktopAssetsManager.class);

    private final Path home;

    private final List<ClassLoader> loaders = new ArrayList<>();

    public DesktopAssetsManager(@NonNull Path home) {
        this.home = Objects.requireNonNull(home, "home");
        this.loaders.add(DesktopAssetsManager.class.getClassLoader());
    }

    /**
     * Get the runtime directory.
     *
     * @return the runtime directory.
     * @since 0.0.1
     */
    public @NonNull Path getHome() {
        return home;
    }

    /**
     * Register a class loader, so its resources can be read through this manager.
     *
     * <p>
     *     The most recently registered loader is searched first, so a mod jar
     *     can override the resources of the built-in content.
     * </p>
     *
     * @param loader the class loader to register.
     * @since 0.0.1
     */
    public void addLoader(@NonNull ClassLoader loader) {
        Objects.requireNonNull(loader, "loader");
        loaders.add(0, loader);
    }

    @Override
    public InputStream open(String path) throws IOException {
        Objects.requireNonNull(path, "path");
        Path file = home.resolve(path);
        if (Files.isRegularFile(file)) {
            return Files.newInputStream(file);
        }
        for (ClassLoader loader : loaders) {
            InputStream stream = loader.getResourceAsStream(path);
            if (stream != null) {
                return stream;
            }
        }
        return null;
    }

    @Override
    public String readString(String path) throws IOException {
        try (InputStream stream = open(path)) {
            if (stream == null) {
                throw new IOException("Resource not found: " + path);
            }
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    @Override
    public boolean exists(String path) {
        Objects.requireNonNull(path, "path");
        if (Files.isRegularFile(home.resolve(path))) {
            return true;
        }
        for (ClassLoader loader : loaders) {
            if (loader.getResource(path) != null) {
                return true;
            }
        }
        return false;
    }

    @Override
    public List<String> list(String path) throws IOException {
        Objects.requireNonNull(path, "path");
        Set<String> names = new LinkedHashSet<>();

        Path directory = home.resolve(path);
        if (Files.isDirectory(directory)) {
            try (Stream<Path> children = Files.list(directory)) {
                children.map(child -> child.getFileName().toString()).forEach(names::add);
            }
        }

        for (ClassLoader loader : loaders) {
            Enumeration<URL> urls = loader.getResources(path);
            while (urls.hasMoreElements()) {
                URL url = urls.nextElement();
                if ("file".equals(url.getProtocol())) {
                    collectFromDirectory(url, names, path);
                } else if ("jar".equals(url.getProtocol())) {
                    collectFromJar(url, names, path);
                }
            }
        }

        return List.copyOf(names);
    }

    private static void collectFromDirectory(@NonNull URL url, @NonNull Set<String> names,
                                             @NonNull String path) throws IOException {
        try {
            URI uri = url.toURI();
            Path directory = Path.of(uri);
            if (!Files.isDirectory(directory)) {
                return;
            }
            try (Stream<Path> children = Files.list(directory)) {
                children.map(child -> child.getFileName().toString()).forEach(names::add);
            }
        } catch (URISyntaxException e) {
            log.warn("Unable to list directory resource: {}", url, e);
        }
    }

    private static void collectFromJar(@NonNull URL url, @NonNull Set<String> names,
                                       @NonNull String path) throws IOException {
        JarURLConnection connection = (JarURLConnection) url.openConnection();
        connection.setUseCaches(false);
        String prefix = path.endsWith("/") ? path : path + "/";
        List<String> found = new ArrayList<>();
        try (JarFile jar = connection.getJarFile()) {
            jar.stream().map(entry -> entry.getName()).forEach(name -> {
                if (!name.startsWith(prefix)) {
                    return;
                }
                String rest = name.substring(prefix.length());
                if (rest.isEmpty()) {
                    return;
                }
                int slash = rest.indexOf('/');
                String child = slash >= 0 ? rest.substring(0, slash) : rest;
                if (!child.isEmpty()) {
                    found.add(child);
                }
            });
        }
        names.addAll(found);
    }

    @Contract(pure = true)
    @Override
    public String toString() {
        return "DesktopAssetsManager[" + home + "]";
    }
}
