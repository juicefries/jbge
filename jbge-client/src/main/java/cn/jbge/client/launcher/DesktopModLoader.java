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

package cn.jbge.client.launcher;

import cn.jbge.api.ClientModInitializer;
import cn.jbge.api.EnvironmentType;
import cn.jbge.api.ModInfo;
import cn.jbge.api.ModInitializer;
import cn.jbge.api.ModLoader;
import cn.jbge.api.ServerModInitializer;
import cn.jbge.api.Version;
import cn.jbge.asset.AssetsManager;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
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
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * <h2>Default desktop mod loader</h2>
 *
 * <p>
 *     The default {@link ModLoader} of the desktop client. It can also be
 *     constructed for the server environment, so the server side has a common
 *     loading path when it is ready to use one.
 *     <br>
 *     It scans the built-in mods from the class path and the external mods
 *     from {@code <home>/mods/*.jar}, reads their {@code mod.json} manifests,
 *     validates the manifest fields, filters mods by {@code environment},
 *     checks the {@code jbge} compatibility range and the Java version
 *     constraint, then sorts every mod by its declared dependencies.
 *     <br>
 *     Every {@code main} entry point is called first. On a client host every
 *     {@code client} entry point is called afterwards; on a server host every
 *     {@code server} entry point is called instead. A mod may declare a string
 *     or an array of strings for each entry point.
 *     <br>
 *     A mod without any entry point is still discovered and ordered, but it
 *     is not initialized. The core mod {@link cn.jbge.JavaBlockGameEngine#MOD_ID}
 *     is always loaded first and cannot be disabled.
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
    public static final String CORE_MOD_ID = "jbge";

    /**
     * The entry point kind that runs on every side of the game.
     * @since 0.0.2
     */
    public static final String MAIN_ENTRYPOINT = ENTRYPOINT_MAIN;

    /**
     * The entry point kind that only runs on the client side.
     * @since 0.0.2
     */
    public static final String CLIENT_ENTRYPOINT = ENTRYPOINT_CLIENT;

    /**
     * The entry point kind that only runs on the server side.
     * @since 0.0.5
     */
    public static final String SERVER_ENTRYPOINT = ENTRYPOINT_SERVER;

    private static final String MOD_JSON_PATTERN = "data/[^/]+/mod\\.json";
    private static final String BUILT_IN_SOURCE = "builtin";
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final Logger log = LogManager.getLogger(DesktopModLoader.class);
    private static final Pattern JAVA_CONSTRAINT =
            Pattern.compile("(>=|<=|==|=|>|<)?\\s*(\\d+)");

    private final EnvironmentType environment;
    private final Map<String, ModRecord> recordsById = new LinkedHashMap<>();
    private final Map<String, ModManifest> manifests = new LinkedHashMap<>();

    /**
     * Creates a loader for the client environment, which initializes both the
     * {@code main} and the {@code client} entry points.
     *
     * @since 0.0.2
     */
    public DesktopModLoader() {
        this(EnvironmentType.Client);
    }

    /**
     * Creates a loader for the given physical side.
     *
     * @param clientSide whether the client side should be used instead of the
     *                   server side.
     * @since 0.0.2
     */
    public DesktopModLoader(boolean clientSide) {
        this(clientSide ? EnvironmentType.Client : EnvironmentType.Server);
    }

    /**
     * Creates a loader for a physical environment name.
     *
     * @param environment a name accepted by {@link EnvironmentType#of(String)}.
     * @since 0.0.5
     */
    public DesktopModLoader(String environment) {
        this(EnvironmentType.of(environment));
    }

    /**
     * Creates a loader for a physical environment.
     *
     * @param environment {@link EnvironmentType#Client} or
     *                    {@link EnvironmentType#Server}.
     * @since 0.0.5
     */
    public DesktopModLoader(EnvironmentType environment) {
        if (environment == null) {
            throw new NullPointerException("environment is null!");
        }
        if (environment == EnvironmentType.All) {
            throw new IllegalArgumentException("A mod loader must run on a client or server host, not All.");
        }
        this.environment = environment;
    }

    @Override
    public EnvironmentType getEnvironmentType() {
        return environment;
    }

    @Override
    public List<ModInfo> discover(AssetsManager assets, Path home) {
        Objects.requireNonNull(assets, "assets");
        Objects.requireNonNull(home, "home");
        if (!(assets instanceof DesktopAssetsManager desktopAssets)) {
            throw new ModLoadException("DesktopModLoader requires a DesktopAssetsManager.");
        }

        Map<String, ModRecord> byId = new LinkedHashMap<>();
        recordsById.clear();
        manifests.clear();
        scanBuiltInMods(assets, byId);
        scanExternalMods(desktopAssets, home, byId);

        List<ModInfo> mods = sortByDependencies(byId).stream().map(record -> record.info).toList();
        validateDependencies(byId, mods);
        StringBuilder listing = new StringBuilder();
        for (ModRecord record : byId.values()) {
            ModInfo mod = record.info;
            ModManifest manifest = record.manifest;
            listing.append(System.lineSeparator()).append("    - ").append(manifest.writtenName())
                    .append(" (").append(mod).append(", ").append(manifest.environment())
                    .append(mod.isInitialized() ? "" : ", not initialized").append(")");
            recordsById.put(mod.getId(), record);
            manifests.put(mod.getId(), manifest);
        }
        log.info("Discovered {} mod(s) for {} environment:{}", mods.size(), environmentName(), listing);
        return mods;
    }

    @Override
    public void initialize(List<ModInfo> mods) {
        Objects.requireNonNull(mods, "mods");
        List<ModRecord> ordered = new ArrayList<>();
        for (ModInfo info : mods) {
            if (info == null) {
                throw new ModLoadException("The discovered mod list contains null.");
            }
            ModRecord record = recordsById.get(info.getId());
            if (record == null) {
                throw new ModLoadException("Mod '" + info.getId()
                        + "' was not returned by the latest discover() call.");
            }
            ordered.add(record);
        }

        int order = 0;
        for (ModRecord record : ordered) {
            record.info.setOrder(order++);
        }

        runPhase(ordered, MAIN_ENTRYPOINT, ModInitializer.class);
        if (isClient()) {
            log.info("Initializing client entry points.");
            runPhase(ordered, CLIENT_ENTRYPOINT, ClientModInitializer.class);
        } else {
            log.info("Initializing server entry points.");
            runPhase(ordered, SERVER_ENTRYPOINT, ServerModInitializer.class);
        }

        String sideEntrypoint = isClient() ? CLIENT_ENTRYPOINT : SERVER_ENTRYPOINT;
        for (ModRecord record : ordered) {
            ModInfo info = record.info;
            if (info.isInitialized()) {
                continue;
            }
            if (info.getEntrypoints().isEmpty()) {
                log.warn("Mod {} has no entry point, discovered but not initialized.", info.getId());
            } else if (!info.getEntrypoints().containsKey(MAIN_ENTRYPOINT)
                    && !info.getEntrypoints().containsKey(sideEntrypoint)) {
                log.info("Mod {} has no entry points for the {} environment and is not initialized on this host.",
                        info.getId(), environmentName());
            }
        }
    }

    @Override
    public Map<String, ModManifest> getManifests() {
        return Collections.unmodifiableMap(manifests);
    }

    @Override
    public ModManifest getManifest(String modId) {
        return manifests.get(modId);
    }

    private void scanBuiltInMods(AssetsManager assets, Map<String, ModRecord> byId) {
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
            register(byId, buildRecord(json, path, null, null));
        }
    }

    private void scanExternalMods(DesktopAssetsManager assets, Path home, Map<String, ModRecord> byId) {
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
            ModRecord record = buildRecord(json, source, jar, loader);
            if (!acceptsEnvironment(record.manifest.environment(), record.info.getId(), source)) {
                continue;
            }
            assets.addLoader(loader);
            register(byId, record);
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
        } catch (IOException | RuntimeException e) {
            throw new ModLoadException("Unable to read the mod description from " + jar.getFileName() + ".", e);
        }
    }

    private ModRecord buildRecord(ModJson json, String source, Path jar, ClassLoader loader) {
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
        if (json.schemaVersion == null || json.schemaVersion != 1) {
            throw new ModLoadException("Unsupported schemaVersion in mod '" + id + "' (" + source
                    + "): expected 1, was " + json.schemaVersion + ".");
        }
        String version = normalizeString(json.version, "version", id, source, true);
        String writtenName = normalizeString(json.writtenName, "writtenName", id, source, false);
        if (writtenName == null) {
            writtenName = id;
        }
        List<String> abbreviation = normalizeStringList(json.abbreviation, "abbreviation", id, source);
        List<String> description = normalizeStringList(json.description, "description", id, source);
        List<String> authors = normalizeStringList(json.authors, "authors", id, source);
        Map<String, String> contact = normalizeStringMap(json.contact, "contact", id, source);
        Map<String, String> licenses = normalizeStringMap(json.licenses, "licenses", id, source);

        String modEnvironmentName = normalizeString(json.environment, "environment", id, source, false);
        EnvironmentType modEnvironment;
        if (modEnvironmentName == null) {
            modEnvironment = EnvironmentType.All;
        } else {
            try {
                modEnvironment = EnvironmentType.of(modEnvironmentName);
            } catch (IllegalArgumentException e) {
                throw new ModLoadException("Invalid environment '" + modEnvironmentName + "' in mod '" + id
                        + "' (" + source + "): expected '*', 'client' or 'server'.", e);
            }
        }

        Map<String, List<String>> entrypoints = new LinkedHashMap<>();
        if (json.entrypoints != null) {
            addEntrypoints(entrypoints, json.entrypoints, MAIN_ENTRYPOINT, id, source);
            addEntrypoints(entrypoints, json.entrypoints, CLIENT_ENTRYPOINT, id, source);
            addEntrypoints(entrypoints, json.entrypoints, SERVER_ENTRYPOINT, id, source);
        }

        Map<String, ModDependency> dependencies = new LinkedHashMap<>();
        String javaConstraint = null;
        if (json.depends != null) {
            for (Map.Entry<String, JsonElement> entry : json.depends.entrySet()) {
                String dependencyId = entry.getKey();
                JsonElement value = entry.getValue();
                if ("java".equals(dependencyId)) {
                    javaConstraint = normalizeString(value, "depends.java", id, source, true);
                    continue;
                }
                if (value == null || !value.isJsonObject()) {
                    throw new ModLoadException("Invalid dependency '" + dependencyId + "' in mod '" + id
                            + "' (" + source + "): expected an object with version and compatible_version.");
                }
                JsonObject object = value.getAsJsonObject();
                String requiredVersion = normalizeString(object.get("version"),
                        "depends." + dependencyId + ".version", id, source, true);
                List<String> compatible = normalizeStringList(object.get("compatible_version"),
                        "depends." + dependencyId + ".compatible_version", id, source);
                dependencies.put(dependencyId, new ModDependency(requiredVersion, compatible));
            }
        }

        ModManifest manifest = new ModManifest(
                json.schemaVersion,
                id,
                writtenName,
                abbreviation,
                version,
                description,
                authors,
                contact,
                licenses,
                modEnvironment,
                entrypoints,
                dependencies,
                javaConstraint
        );
        ModInfo info = new ModInfo(id, version, source);
        info.setEntrypoints(entrypoints);
        info.setDependencies(new ArrayList<>(dependencies.keySet()));
        return new ModRecord(info, jar, loader, manifest);
    }

    private String environmentName() {
        return environment.name().toLowerCase(Locale.ROOT);
    }

    private boolean acceptsEnvironment(EnvironmentType modEnvironment, String modId, String source) {
        boolean accepted = modEnvironment == EnvironmentType.All || modEnvironment == environment;
        if (!accepted) {
            log.debug("Skipping mod {} ({}) because its environment is '{}' and this host is '{}'.",
                    modId, source, modEnvironment.name(), environmentName());
        }
        return accepted;
    }

    private static void addEntrypoints(Map<String, List<String>> entrypoints, JsonElement all, String kind,
                                       String modId, String source) {
        if (!all.isJsonObject()) {
            throw new ModLoadException("Invalid entrypoints in mod '" + modId + "' (" + source
                    + "): expected an object.");
        }
        JsonElement element = all.getAsJsonObject().get(kind);
        if (element == null || element.isJsonNull()) {
            return;
        }
        List<String> classes = normalizeEntrypoints(element, kind, modId, source);
        if (!classes.isEmpty()) {
            entrypoints.put(kind, classes);
        }
    }

    private static List<String> normalizeEntrypoints(JsonElement element, String kind, String modId, String source) {
        List<String> classes = new ArrayList<>();
        if (element.isJsonPrimitive() && element.getAsJsonPrimitive().isString()) {
            addEntrypoint(classes, element.getAsString(), kind, modId, source);
            return classes;
        }
        if (!element.isJsonArray()) {
            throw new ModLoadException("Invalid " + kind + " entry point for mod '" + modId
                    + "' (" + source + "): expected a string or an array of strings.");
        }
        for (JsonElement item : element.getAsJsonArray()) {
            if (!item.isJsonPrimitive() || !item.getAsJsonPrimitive().isString()) {
                throw new ModLoadException("Invalid " + kind + " entry point for mod '" + modId
                        + "' (" + source + "): expected a string or an array of strings.");
            }
            addEntrypoint(classes, item.getAsString(), kind, modId, source);
        }
        return classes;
    }

    private static void addEntrypoint(List<String> classes, String raw, String kind, String modId, String source) {
        String className = raw == null ? "" : raw.trim();
        if (className.isEmpty()) {
            throw new ModLoadException("Empty " + kind + " entry point for mod '" + modId
                    + "' (" + source + ").");
        }
        if (!classes.contains(className)) {
            classes.add(className);
        }
    }

    private static String normalizeString(JsonElement element, String field, String modId, String source,
                                          boolean required) {
        if (element == null || element.isJsonNull()) {
            if (required) {
                throw new ModLoadException("Missing required field '" + field + "' in mod '" + modId
                        + "' (" + source + ").");
            }
            return null;
        }
        if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isString()) {
            throw new ModLoadException("Field '" + field + "' in mod '" + modId + "' (" + source
                    + ") must be a string.");
        }
        String value = element.getAsString().trim();
        if (required && value.isEmpty()) {
            throw new ModLoadException("Field '" + field + "' in mod '" + modId + "' (" + source
                    + ") must not be empty.");
        }
        return value;
    }

    private static String normalizeString(String value, String field, String modId, String source,
                                          boolean required) {
        if (value == null) {
            if (required) {
                throw new ModLoadException("Missing required field '" + field + "' in mod '" + modId
                        + "' (" + source + ").");
            }
            return null;
        }
        String trimmed = value.trim();
        if (required && trimmed.isEmpty()) {
            throw new ModLoadException("Field '" + field + "' in mod '" + modId + "' (" + source
                    + ") must not be empty.");
        }
        return trimmed;
    }

    private static List<String> normalizeStringList(JsonElement element, String field, String modId, String source) {
        List<String> values = new ArrayList<>();
        if (element == null || element.isJsonNull()) {
            return values;
        }
        if (element.isJsonPrimitive() && element.getAsJsonPrimitive().isString()) {
            String value = element.getAsString().trim();
            if (!value.isEmpty()) {
                values.add(value);
            }
            return values;
        }
        if (!element.isJsonArray()) {
            throw new ModLoadException("Field '" + field + "' in mod '" + modId + "' (" + source
                    + ") must be an array of strings.");
        }
        for (JsonElement item : element.getAsJsonArray()) {
            if (!item.isJsonPrimitive() || !item.getAsJsonPrimitive().isString()) {
                throw new ModLoadException("Field '" + field + "' in mod '" + modId + "' (" + source
                        + ") must be an array of strings.");
            }
            String value = item.getAsString().trim();
            if (!value.isEmpty()) {
                values.add(value);
            }
        }
        return values;
    }

    private static Map<String, String> normalizeStringMap(JsonElement element, String field, String modId,
                                                          String source) {
        Map<String, String> values = new LinkedHashMap<>();
        if (element == null || element.isJsonNull()) {
            return values;
        }
        if (!element.isJsonObject()) {
            throw new ModLoadException("Field '" + field + "' in mod '" + modId + "' (" + source
                    + ") must be an object of strings.");
        }
        for (Map.Entry<String, JsonElement> entry : element.getAsJsonObject().entrySet()) {
            JsonElement value = entry.getValue();
            if (value == null || !value.isJsonPrimitive() || !value.getAsJsonPrimitive().isString()) {
                throw new ModLoadException("Field '" + field + "." + entry.getKey() + "' in mod '" + modId
                        + "' (" + source + ") must be a string.");
            }
            values.put(entry.getKey(), value.getAsString());
        }
        return values;
    }

    private void register(Map<String, ModRecord> byId, ModRecord record) {
        String id = record.info.getId();
        if (!acceptsEnvironment(record.manifest.environment(), id, record.info.getSource())) {
            return;
        }
        ModRecord previous = byId.putIfAbsent(id, record);
        if (previous != null) {
            throw new ModLoadException("Duplicate mod id '" + id + "' (already loaded from "
                    + previous.info.getSource() + ", again from " + record.info.getSource() + ").");
        }
        log.info("Discovered mod {} ({}@{} from {}).", record.manifest.writtenName(), id,
                record.info.getVersion(), record.info.getSource());
    }

    private static List<ModRecord> sortByDependencies(Map<String, ModRecord> byId) {
        ModRecord core = byId.get(CORE_MOD_ID);
        if (core == null) {
            throw new ModLoadException("The core mod '" + CORE_MOD_ID + "' is missing for this environment.");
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

    private void validateDependencies(Map<String, ModRecord> byId, List<ModInfo> mods) {
        String runtimeVersion = Version.VERSION;
        List<String> loaderCompatible = Arrays.asList(Version.getCompatibleVersion());
        for (ModInfo info : mods) {
            ModRecord record = byId.get(info.getId());
            ModManifest manifest = record.manifest;
            if (manifest.javaConstraint() != null) {
                if (!matchesJavaConstraint(manifest.javaConstraint())) {
                    throw new ModLoadException("Mod '" + info.getId() + "' requires Java "
                            + manifest.javaConstraint() + ", but this runtime is Java "
                            + Runtime.version().feature() + ".");
                }
            }
            for (Map.Entry<String, ModDependency> entry : manifest.dependencies().entrySet()) {
                String dependencyId = entry.getKey();
                ModDependency dependency = entry.getValue();
                if (CORE_MOD_ID.equals(dependencyId)) {
                    if (!isCompatible(runtimeVersion, dependency.version(),
                            dependency.compatibleVersions(), loaderCompatible)) {
                        throw new ModLoadException("Mod '" + info.getId() + "' requires JBGE "
                                + dependency.version() + " (compatible: " + dependency.compatibleVersions()
                                + "), but this runtime is " + runtimeVersion + ".");
                    }
                } else {
                    ModRecord target = byId.get(dependencyId);
                    if (target == null) {
                        throw new ModLoadException("Mod '" + info.getId() + "' requires missing mod '"
                                + dependencyId + "'.");
                    }
                    String targetVersion = target.info.getVersion();
                    if (!isCompatible(targetVersion, dependency.version(),
                            dependency.compatibleVersions(), List.of())) {
                        throw new ModLoadException("Mod '" + info.getId() + "' requires " + dependencyId + " "
                                + dependency.version() + " (compatible: " + dependency.compatibleVersions()
                                + "), but the discovered version is " + targetVersion + ".");
                    }
                }
            }
        }
    }

    private static boolean isCompatible(String runtimeVersion, String declaredVersion,
                                        List<String> dependencyCompatible, List<String> loaderCompatible) {
        if (declaredVersion == null || runtimeVersion == null) {
            return false;
        }
        if (runtimeVersion.equals(declaredVersion)) {
            return true;
        }
        if (dependencyCompatible != null && dependencyCompatible.contains(runtimeVersion)) {
            return true;
        }
        return loaderCompatible != null && loaderCompatible.contains(declaredVersion);
    }

    private static boolean matchesJavaConstraint(String constraint) {
        String text = constraint == null ? "" : constraint.trim();
        int runtime = Runtime.version().feature();
        Matcher matcher = JAVA_CONSTRAINT.matcher(text);
        boolean found = false;
        int lastEnd = 0;
        while (matcher.find()) {
            String gap = text.substring(lastEnd, matcher.start());
            if (!gap.isBlank() && !gap.equals(",")) {
                throw new ModLoadException("Invalid Java version constraint: '" + constraint + "'.");
            }
            found = true;
            String operator = matcher.group(1) == null ? "=" : matcher.group(1);
            int version;
            try {
                version = Integer.parseInt(matcher.group(2));
            } catch (NumberFormatException e) {
                throw new ModLoadException("Invalid Java version constraint: '" + constraint + "'.");
            }
            boolean matches = switch (operator) {
                case ">=" -> runtime >= version;
                case "<=" -> runtime <= version;
                case ">" -> runtime > version;
                case "<" -> runtime < version;
                default -> runtime == version;
            };
            if (!matches) {
                return false;
            }
            lastEnd = matcher.end();
        }
        String tail = text.substring(lastEnd);
        if (!found || (!tail.isBlank() && !tail.equals(","))) {
            throw new ModLoadException("Invalid Java version constraint: '" + constraint + "'.");
        }
        return true;
    }

    private void runPhase(List<ModRecord> ordered, String kind, Class<?> requiredType) {
        for (ModRecord record : ordered) {
            List<String> classes = record.info.getEntrypoints().get(kind);
            if (classes == null || classes.isEmpty()) {
                continue;
            }
            for (String className : classes) {
                initializeEntrypoint(record, kind, className, requiredType);
            }
        }
    }

    private void initializeEntrypoint(ModRecord record, String kind, String className, Class<?> requiredType) {
        ModInfo info = record.info;
        ClassLoader loader = record.loader == null
                ? DesktopModLoader.class.getClassLoader() : record.loader;
        Class<?> type;
        try {
            type = Class.forName(className, true, loader);
        } catch (ClassNotFoundException e) {
            throw new ModLoadException("Entry point class not found: " + className
                    + " (mod " + info.getId() + ", " + kind + " entry point). "
                    + "The entry point may reference classes that are not available on this side.", e);
        }

        Object instance;
        try {
            instance = type.getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException e) {
            throw new ModLoadException("Unable to create the " + kind + " entry point "
                    + className + " of mod " + info.getId() + ".", e);
        }
        if (!requiredType.isInstance(instance)) {
            throw new ModLoadException("The " + kind + " entry point of mod " + info.getId()
                    + " does not implement " + requiredType.getSimpleName() + ": " + className + ".");
        }

        try {
            if (instance instanceof ModInitializer initializer) {
                initializer.onInitialize();
            } else if (instance instanceof ClientModInitializer initializer) {
                initializer.onInitialize();
            } else if (instance instanceof ServerModInitializer initializer) {
                initializer.onInitialize();
            }
        } catch (RuntimeException e) {
            throw new ModLoadException("Mod " + info.getId() + " failed during initialization ("
                    + kind + " entry point).", e);
        }
        info.setInitialized(true);
        log.info("Mod {} initialized ({} entry point).", info.getId(), kind);
    }

    private record ModRecord(ModInfo info, Path jar, ClassLoader loader, ModManifest manifest) {

    }

    private static final class ModJson {
        private Integer schemaVersion;
        private String id;
        private String writtenName;
        private JsonElement abbreviation;
        private String version;
        private JsonElement description;
        private JsonElement authors;
        private JsonElement contact;
        private JsonElement licenses;
        private String environment;
        private JsonElement entrypoints;
        private JsonObject depends;
    }
}
