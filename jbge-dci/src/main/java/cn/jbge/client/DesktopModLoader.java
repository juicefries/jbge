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
import cn.jbge.api.ModInitializer;
import cn.jbge.api.ModLoader;
import cn.jbge.asset.AssetsManager;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * <h2>Default desktop mod loader</h2>
 *
 * <p>
 *     The default {@link ModLoader} of the desktop client.
 *     <br>
 *     It scans the built-in mods from the class path and the external mods
 *     from {@code <home>/mods/*.jar}, sorts every mod by its declared
 *     dependencies, then initializes them in that order.
 *     <br>
 *     The core mod {@code java-block-game-engine} is always loaded first
 *     and cannot be disabled.
 * </p>
 *
 * @author juicefries
 * @since 0.0.1
 */
public class DesktopModLoader implements ModLoader {

    /**
     * The id of the core mod, which is always loaded first.
     * @since 0.0.1
     */
    public static final String CORE_MOD_ID = "java-block-game-engine";

    private static final String MOD_JSON_PATTERN = "data/[^/]+/mod\\.json";
    private static final String BUILT_IN_SOURCE = "builtin";
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final Logger log = LogManager.getLogger(DesktopModLoader.class);

    public DesktopModLoader() {

    }

    @Override
    public List<ModInfo> load(AssetsManager assets, Path home) {
        Objects.requireNonNull(assets, "assets");
        Objects.requireNonNull(home, "home");
        if (!(assets instanceof DesktopAssetsManager desktopAssets)) {
            throw new ModLoadException("DesktopModLoader requires a DesktopAssetsManager.");
        }

        Map<String, ModRecord> byId = new LinkedHashMap<>();
        scanBuiltInMods(assets, byId);
        scanExternalMods(desktopAssets, home, byId);

        List<ModRecord> ordered = sortByDependencies(byId);
        initializeMods(ordered);

        List<ModInfo> mods = ordered.stream().map(record -> record.info).toList();
        StringBuilder listing = new StringBuilder();
        for (ModInfo mod : mods) {
            listing.append(System.lineSeparator()).append("    - ").append(mod);
        }
        log.info("Loaded {} mod(s):{}", mods.size(), listing);
        return mods;
    }

    private static void scanBuiltInMods(AssetsManager assets, Map<String, ModRecord> byId) {
        List<String> directories;
        try {
            directories = new ArrayList<>(assets.list("data"));
        } catch (IOException e) {
            throw new ModLoadException("Unable to scan the built-in mods.", e);
        }
        directories.sort(Comparator.naturalOrder());
        for (String directory : directories) {
            String path = "data/" + directory + "/mod.json";
            if (!assets.exists(path)) {
                continue;
            }
            ModJson json;
            try {
                json = GSON.fromJson(assets.readString(path), ModJson.class);
            } catch (Exception e) {
                throw new ModLoadException("Unable to read built-in mod description: " + path, e);
            }
            register(byId, buildRecord(json, BUILT_IN_SOURCE, null, null));
        }
    }

    private static void scanExternalMods(DesktopAssetsManager assets, Path home, Map<String, ModRecord> byId) {
        Path modsDirectory = home.resolve("mods");
        try {
            Files.createDirectories(modsDirectory);
        } catch (IOException e) {
            throw new ModLoadException("Unable to create the mods directory: " + modsDirectory, e);
        }

        List<Path> jars;
        try (Stream<Path> stream = Files.list(modsDirectory)) {
            jars = stream.filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".jar"))
                    .sorted()
                    .toList();
        } catch (IOException e) {
            throw new ModLoadException("Unable to scan the mods directory: " + modsDirectory, e);
        }

        if (jars.isEmpty()) {
            log.info("No external mod jars found in {}.", modsDirectory);
            return;
        }

        for (Path jar : jars) {
            String source = "mods/" + jar.getFileName();
            ModJson json = readModJsonFromJar(jar);
            if (json == null) {
                log.warn("No mod.json found in {}, skipped.", jar.getFileName());
                continue;
            }
            ClassLoader loader;
            try {
                loader = new URLClassLoader(new URL[]{jar.toUri().toURL()}, DesktopModLoader.class.getClassLoader());
            } catch (IOException e) {
                throw new ModLoadException("Unable to open mod jar: " + jar.getFileName(), e);
            }
            assets.addLoader(loader);
            register(byId, buildRecord(json, source, jar, loader));
        }
    }

    private static ModJson readModJsonFromJar(Path jar) {
        try (ZipFile zip = new ZipFile(jar.toFile())) {
            List<String> entries = zip.stream()
                    .map(ZipEntry::getName)
                    .filter(name -> name.matches(MOD_JSON_PATTERN))
                    .sorted()
                    .toList();
            if (entries.isEmpty()) {
                return null;
            }
            if (entries.size() > 1) {
                log.warn("Multiple mod.json entries found in {}, using {}.", jar.getFileName(), entries.get(0));
            }
            try (InputStream stream = zip.getInputStream(zip.getEntry(entries.get(0)))) {
                return GSON.fromJson(new String(stream.readAllBytes(), StandardCharsets.UTF_8), ModJson.class);
            }
        } catch (IOException e) {
            throw new ModLoadException("Unable to read the mod description from " + jar.getFileName(), e);
        }
    }

    private static ModRecord buildRecord(ModJson json, String source, Path jar, ClassLoader loader) {
        if (json == null) {
            throw new ModLoadException("Empty mod description from " + source + ".");
        }
        String rawId = json.id;
        String id = rawId == null ? null : rawId.trim();
        if (id == null || id.isEmpty()) {
            throw new ModLoadException("Missing mod id in " + source + ".");
        }
        if (!id.equals(rawId)) {
            log.warn("Mod id contains surrounding whitespace, using '{}' (source: {}).", id, source);
        }
        String entrypoint = json.entrypoints == null || json.entrypoints.main == null
                ? null : json.entrypoints.main.trim();
        if (entrypoint == null || entrypoint.isEmpty()) {
            throw new ModLoadException("Missing main entry point for mod '" + id + "' (" + source + ").");
        }
        String version = json.version == null ? "" : json.version.trim();

        ModInfo info = new ModInfo(id, version, entrypoint, source);
        List<String> dependencies = new ArrayList<>();
        if (json.depends != null && json.depends.libs != null) {
            for (Lib lib : json.depends.libs) {
                if (lib != null && lib.id != null && !lib.id.isBlank()) {
                    dependencies.add(lib.id.trim());
                }
            }
        }
        info.setDependencies(dependencies);
        return new ModRecord(info, jar, loader);
    }

    private static void register(Map<String, ModRecord> byId, ModRecord record) {
        String id = record.info.getId();
        ModRecord previous = byId.putIfAbsent(id, record);
        if (previous != null) {
            throw new ModLoadException("Duplicate mod id '" + id + "' (already loaded from "
                    + previous.info.getSource() + ", again from " + record.info.getSource() + ").");
        }
        log.info("Discovered mod {}@{} ({}).", id, record.info.getVersion(), record.info.getSource());
    }

    private static List<ModRecord> sortByDependencies(Map<String, ModRecord> byId) {
        ModRecord core = byId.get(CORE_MOD_ID);
        if (core == null) {
            throw new ModLoadException("The core mod '" + CORE_MOD_ID + "' is missing.");
        }

        List<ModRecord> discovered = new ArrayList<>(byId.values());
        List<ModRecord> ordered = new ArrayList<>();
        Set<String> placed = new HashSet<>();
        ordered.add(core);
        placed.add(CORE_MOD_ID);

        while (ordered.size() < discovered.size()) {
            boolean progress = false;
            for (ModRecord record : discovered) {
                String id = record.info.getId();
                if (placed.contains(id) || !missingDependencies(record, byId).isEmpty()) {
                    continue;
                }
                if (placed.containsAll(record.info.getDependencies())) {
                    ordered.add(record);
                    placed.add(id);
                    progress = true;
                }
            }
            if (!progress) {
                List<String> problems = new ArrayList<>();
                for (ModRecord record : discovered) {
                    String id = record.info.getId();
                    if (placed.contains(id)) {
                        continue;
                    }
                    List<String> missing = missingDependencies(record, byId);
                    if (!missing.isEmpty()) {
                        problems.add(id + " needs " + missing);
                    }
                }
                if (!problems.isEmpty()) {
                    throw new ModLoadException("Missing mod dependency: " + String.join("; ", problems) + ".");
                }
                List<String> remaining = discovered.stream()
                        .map(record -> record.info.getId())
                        .filter(id -> !placed.contains(id))
                        .toList();
                throw new ModLoadException("Mod dependency cycle detected: " + String.join(" -> ", remaining) + ".");
            }
        }
        return ordered;
    }

    private static List<String> missingDependencies(ModRecord record, Map<String, ModRecord> byId) {
        List<String> missing = new ArrayList<>();
        for (String dependency : record.info.getDependencies()) {
            if (!byId.containsKey(dependency)) {
                missing.add(dependency);
            }
        }
        return missing;
    }

    private static void initializeMods(List<ModRecord> ordered) {
        int order = 0;
        for (ModRecord record : ordered) {
            ModInfo info = record.info;
            info.setOrder(order++);
            log.info("Initializing mod {}@{} ...", info.getId(), info.getVersion());

            ClassLoader loader = record.loader == null
                    ? DesktopModLoader.class.getClassLoader() : record.loader;
            Class<?> type;
            try {
                type = Class.forName(info.getEntrypoint(), true, loader);
            } catch (ClassNotFoundException e) {
                throw new ModLoadException("Entry point not found: " + info.getEntrypoint()
                        + " (mod " + info.getId() + ").", e);
            }

            Object instance;
            try {
                instance = type.getDeclaredConstructor().newInstance();
            } catch (ReflectiveOperationException e) {
                throw new ModLoadException("Unable to create the entry point of mod " + info.getId() + ".", e);
            }
            if (!(instance instanceof ModInitializer initializer)) {
                throw new ModLoadException("The entry point of mod " + info.getId()
                        + " does not implement ModInitializer.");
            }

            try {
                initializer.onInitialize();
            } catch (Exception e) {
                throw new ModLoadException("Mod " + info.getId() + " failed during initialization.", e);
            }
            log.info("Mod {} initialized.", info.getId());
        }
    }

    private record ModRecord(ModInfo info, Path jar, ClassLoader loader) {

    }

    private static final class ModJson {
        private String id;
        private String version;
        private Entrypoints entrypoints;
        private Depends depends;
    }

    private static final class Entrypoints {
        private String main;
    }

    private static final class Depends {
        private List<Lib> libs;
    }

    private static final class Lib {
        private String id;
        private String version;
        private int schemaVersion;
    }
}
