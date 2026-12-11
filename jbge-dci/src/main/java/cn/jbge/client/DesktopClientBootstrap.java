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

import cn.jbge.api.ModInfo;
import cn.jbge.api.ModLoader;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.swing.JOptionPane;
import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * <h2>Desktop client bootstrap</h2>
 *
 * <p>
 *     Finds the mod loader that is currently in use and starts it.
 *     <br>
 *     The runtime directory is scanned first: every jar in {@code <home>/ModLoader}
 *     that contains a {@code data/<mod id>/mod_loader.json} is a candidate,
 *     and at most one loader is loaded. If no usable jar is found, the loader
 *     that ships with the desktop client is used instead.
 *     <br>
 *     The index in {@code <home>/mods/index.json} records which loader is active
 *     and which mods were loaded, so the choice is visible on the next start.
 * </p>
 *
 * @author juicefries
 * @since 0.0.1
 */
public final class DesktopClientBootstrap {

    /**
     * The directory holding replaceable mod loader jars.
     * @since 0.0.1
     */
    public static final String MOD_LOADER_DIRECTORY = "ModLoader";

    /**
     * The file listing disabled mod loader jars.
     * @since 0.0.1
     */
    public static final String MOD_LOADER_CONFIG = "loader.json";

    private static final String LOADER_JSON_PATTERN = "data/[^/]+/mod_loader\\.json";
    private static final String BUILT_IN_SOURCE = "builtin";
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final Logger log = LogManager.getLogger(DesktopClientBootstrap.class);

    private DesktopClientBootstrap() {

    }

    /**
     * Load every mod through the active mod loader.
     *
     * @param assets the desktop assets manager.
     * @param home   the runtime directory.
     * @since 0.0.1
     */
    public static void bootstrap(DesktopAssetsManager assets, Path home) {
        try {
            LoaderCandidate candidate = resolveLoader(assets, home);
            ModLoader loader = createLoader(candidate);
            LoaderInfo info = candidate.info();
            log.info("Mod loader in use: {}@{} ({}, {}).",
                    info.getName(), info.getVersion(), info.getSource(), info.getEntrance());

            List<ModInfo> mods = loader.load(assets, home);
            writeIndex(home, info, mods);
            log.info("Mod loading finished, {} mod(s) initialized.", mods.size());
        } catch (ModLoadException e) {
            log.error("Mod loading failed: {}", e.getMessage(), e);
            showError(e.getMessage());
            System.exit(1);
        } catch (RuntimeException e) {
            log.error("Unexpected failure while loading mods.", e);
            showError("Unexpected failure while loading mods: " + e.getMessage());
            System.exit(1);
        }
    }

    private static LoaderCandidate resolveLoader(DesktopAssetsManager assets, Path home) {
        Path loaderDirectory = home.resolve(MOD_LOADER_DIRECTORY);
        try {
            Files.createDirectories(loaderDirectory);
        } catch (IOException e) {
            throw new ModLoadException("Unable to create the mod loader directory: " + loaderDirectory, e);
        }

        Set<String> disabled = readDisabledLoaders(loaderDirectory);
        for (Path jar : listLoaderJars(loaderDirectory)) {
            String fileName = jar.getFileName().toString();
            if (disabled.contains(fileName)) {
                log.info("Mod loader jar is disabled: {}", fileName);
                continue;
            }
            LoaderDescriptor descriptor = readLoaderDescriptor(jar);
            if (descriptor == null) {
                log.warn("No mod_loader.json found in {}, skipped.", fileName);
                continue;
            }
            ClassLoader classLoader;
            try {
                classLoader = new URLClassLoader(new URL[]{jar.toUri().toURL()},
                        DesktopClientBootstrap.class.getClassLoader());
            } catch (IOException e) {
                throw new ModLoadException("Unable to open the mod loader jar: " + fileName, e);
            }
            assets.addLoader(classLoader);
            LoaderInfo info = new LoaderInfo(
                    descriptor.name == null || descriptor.name.isBlank() ? fileName : descriptor.name.trim(),
                    descriptor.version == null ? "" : descriptor.version.trim(),
                    "ModLoader/" + fileName,
                    descriptor.entrance.trim()
            );
            return new LoaderCandidate(info, classLoader);
        }

        LoaderCandidate builtIn = findBuiltInLoader(assets);
        if (builtIn == null) {
            throw new ModLoadException("No mod loader was found. Put a mod loader jar into "
                    + loaderDirectory + " or restore the built-in one.");
        }
        return builtIn;
    }

    private static Set<String> readDisabledLoaders(Path loaderDirectory) {
        Path configFile = loaderDirectory.resolve(MOD_LOADER_CONFIG);
        if (!Files.isRegularFile(configFile)) {
            return Set.of();
        }
        try {
            LoaderConfig config = GSON.fromJson(Files.readString(configFile, StandardCharsets.UTF_8), LoaderConfig.class);
            if (config == null || config.disabled == null) {
                return Set.of();
            }
            return new HashSet<>(config.disabled);
        } catch (IOException e) {
            throw new ModLoadException("Unable to read " + configFile + ".", e);
        }
    }

    private static List<Path> listLoaderJars(Path loaderDirectory) {
        try (Stream<Path> stream = Files.list(loaderDirectory)) {
            List<Path> jars = new ArrayList<>();
            stream.filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".jar"))
                    .sorted()
                    .forEach(jars::add);
            return jars;
        } catch (IOException e) {
            throw new ModLoadException("Unable to scan the mod loader directory: " + loaderDirectory, e);
        }
    }

    private static LoaderCandidate findBuiltInLoader(DesktopAssetsManager assets) {
        List<String> directories;
        try {
            directories = new ArrayList<>(assets.list("data"));
        } catch (IOException e) {
            throw new ModLoadException("Unable to scan the built-in mod loaders.", e);
        }
        directories.sort(Comparator.naturalOrder());
        for (String directory : directories) {
            String path = "data/" + directory + "/mod_loader.json";
            if (!assets.exists(path)) {
                continue;
            }
            LoaderDescriptor descriptor;
            try {
                descriptor = GSON.fromJson(assets.readString(path), LoaderDescriptor.class);
            } catch (IOException e) {
                throw new ModLoadException("Unable to read the built-in mod loader description: " + path, e);
            }
            if (descriptor == null || descriptor.entrance == null || descriptor.entrance.isBlank()) {
                continue;
            }
            LoaderInfo info = new LoaderInfo(
                    descriptor.name == null || descriptor.name.isBlank() ? directory : descriptor.name.trim(),
                    descriptor.version == null ? "" : descriptor.version.trim(),
                    BUILT_IN_SOURCE,
                    descriptor.entrance.trim()
            );
            return new LoaderCandidate(info, null);
        }
        return null;
    }

    private static LoaderDescriptor readLoaderDescriptor(Path jar) {
        try (ZipFile zip = new ZipFile(jar.toFile())) {
            List<String> entries = zip.stream()
                    .map(ZipEntry::getName)
                    .filter(name -> name.matches(LOADER_JSON_PATTERN))
                    .sorted()
                    .toList();
            if (entries.isEmpty()) {
                return null;
            }
            try (InputStream stream = zip.getInputStream(zip.getEntry(entries.get(0)))) {
                return GSON.fromJson(new String(stream.readAllBytes(), StandardCharsets.UTF_8), LoaderDescriptor.class);
            }
        } catch (IOException e) {
            throw new ModLoadException("Unable to read the mod loader description from " + jar.getFileName(), e);
        }
    }

    private static ModLoader createLoader(LoaderCandidate candidate) {
        LoaderInfo info = candidate.info();
        ClassLoader classLoader = candidate.classLoader() == null
                ? DesktopClientBootstrap.class.getClassLoader() : candidate.classLoader();
        Class<?> type;
        try {
            type = Class.forName(info.getEntrance(), true, classLoader);
        } catch (ClassNotFoundException e) {
            throw new ModLoadException("Mod loader entry point not found: " + info.getEntrance(), e);
        }
        if (!ModLoader.class.isAssignableFrom(type)) {
            throw new ModLoadException("The mod loader entry point " + info.getEntrance()
                    + " does not implement ModLoader.");
        }
        try {
            return (ModLoader) type.getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException e) {
            throw new ModLoadException("Unable to create the mod loader " + info.getEntrance(), e);
        }
    }

    private static void writeIndex(Path home, LoaderInfo loaderInfo, List<ModInfo> mods) {
        ModIndex index = new ModIndex();
        index.setLoader(loaderInfo);
        index.setMods(mods);
        String json = GSON.toJson(index);

        Path modsDirectory = home.resolve("mods");
        try {
            Files.createDirectories(modsDirectory);
        } catch (IOException e) {
            throw new ModLoadException("Unable to create the mods directory: " + modsDirectory, e);
        }
        Path indexFile = modsDirectory.resolve("index.json");
        try {
            String old = Files.exists(indexFile) ? Files.readString(indexFile, StandardCharsets.UTF_8).trim() : null;
            if (!json.equals(old)) {
                Files.writeString(indexFile, json + System.lineSeparator(), StandardCharsets.UTF_8);
                log.info("Mod index updated: {}", indexFile);
            } else {
                log.info("Mod index is up to date: {}", indexFile);
            }
        } catch (IOException e) {
            throw new ModLoadException("Unable to write the mod index: " + indexFile, e);
        }
    }

    private static void showError(String message) {
        if (GraphicsEnvironment.isHeadless()) {
            return;
        }
        JOptionPane.showMessageDialog(null,
                "JBGE failed to start because the mods could not be loaded.\n\n"
                        + message
                        + "\n\nInstall the missing mod and try again.",
                "JBGE", JOptionPane.ERROR_MESSAGE);
    }

    private record LoaderCandidate(LoaderInfo info, ClassLoader classLoader) {

    }

    private static final class LoaderDescriptor {
        private String name;
        private String version;
        private String entrance;
    }

    private static final class LoaderConfig {
        private List<String> disabled;
    }
}
