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

import cn.jbge.asset.AssetsManager;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/**
 * <h2>Mod loader</h2>
 *
 * <p>
 *     The public entry point of a mod loader.
 *     <br>
 *     A mod loader is specified by {@code data/<mod id>/mod_loader.json}
 *     and is replaced as a whole, so at most one loader is active at a time.
 *     <br>
 *     The loader discovers the built-in mods and the mods directory,
 *     validates their manifests, resolves the dependency order and initializes
 *     every mod entry point for the current host environment.
 *     <br>
 *     Loading is split into {@link #discover(AssetsManager, Path)} and
 *     {@link #initialize(List)}. The former only reads and validates manifests;
 *     the latter runs entry points. {@link #load(AssetsManager, Path)} is the
 *     convenience method that does both.
 *     <br>
 *     Entry points are initialized in phases: every {@code main} entry point
 *     is called first, then every {@code client} entry point on a client host
 *     or every {@code server} entry point on a server host.
 *     <br>
 *     A mod without a declared entry point is still discovered and ordered,
 *     but it is never initialized. What entry points can be used on a host is
 *     described by the mod manifest's {@code environment} field.
 * </p>
 *
 * @author juicefries
 * @since 0.0.1
 */
public interface ModLoader {

    /**
     * The entry point kind that runs on every host environment.
     * @since 0.0.5
     */
    String ENTRYPOINT_MAIN = "main";

    /**
     * The entry point kind that only runs on a client host.
     * @since 0.0.5
     */
    String ENTRYPOINT_CLIENT = "client";

    /**
     * The entry point kind that only runs on a server host.
     * @since 0.0.5
     */
    String ENTRYPOINT_SERVER = "server";

    /**
     * A dependency declared by a mod manifest.
     *
     * @param version             the version the mod was built against.
     * @param compatibleVersions additional versions the mod can load with.
     * @since 0.0.5
     */
    record ModDependency(String version, List<String> compatibleVersions) {

        public ModDependency {
            version = version == null ? "" : version;
            compatibleVersions = compatibleVersions == null ? List.of() : List.copyOf(compatibleVersions);
        }
    }

    /**
     * The validated content of a {@code mod.json} manifest.
     *
     * @param schemaVersion  the manifest schema version.
     * @param id             the mod id.
     * @param writtenName    the display name.
     * @param abbreviation   alternative names.
     * @param version        the packaged mod version.
     * @param description    the description lines.
     * @param authors        the authors.
     * @param contact        contact links.
     * @param licenses       license entries.
     * @param environment    the allowed host environment type.
     * @param entrypoints    entry point classes, keyed by entry point kind.
     * @param dependencies   mod dependencies, excluding the {@code java} constraint.
     * @param javaConstraint the required Java version constraint, or {@code null}.
     * @since 0.0.5
     */
    record ModManifest(
            int schemaVersion,
            String id,
            String writtenName,
            List<String> abbreviation,
            String version,
            List<String> description,
            List<String> authors,
            Map<String, String> contact,
            Map<String, String> licenses,
            EnvironmentType environment,
            Map<String, List<String>> entrypoints,
            Map<String, ModDependency> dependencies,
            String javaConstraint
    ) {

        public ModManifest {
            abbreviation = abbreviation == null ? List.of() : List.copyOf(abbreviation);
            description = description == null ? List.of() : List.copyOf(description);
            authors = authors == null ? List.of() : List.copyOf(authors);
            contact = contact == null ? Map.of() : Map.copyOf(contact);
            licenses = licenses == null ? Map.of() : Map.copyOf(licenses);
            environment = environment == null ? EnvironmentType.All : environment;
            entrypoints = entrypoints == null ? Map.of() : Map.copyOf(entrypoints);
            dependencies = dependencies == null ? Map.of() : Map.copyOf(dependencies);
        }
    }

    /**
     * Discover and validate every mod that is applicable to the host,
     * resolve the dependency order, but do not initialize any entry point.
     *
     * @param assets the assets manager, used for reading every resource.
     * @param home   the runtime directory of the game.
     * @return every discovered mod, in load order.
     * @throws RuntimeException when the mods cannot be loaded.
     * @since 0.0.5
     */
    List<ModInfo> discover(AssetsManager assets, Path home);

    /**
     * Initialize the discovered mods for this loader's host environment.
     *
     * @param mods the mods returned by {@link #discover(AssetsManager, Path)}.
     * @throws RuntimeException when an entry point cannot be initialized.
     * @since 0.0.5
     */
    void initialize(List<ModInfo> mods);

    /**
     * Discover and initialize every mod of the game.
     *
     * @param assets the assets manager, used for reading every resource.
     * @param home   the runtime directory of the game.
     * @return every discovered mod, in load order.
     * @throws RuntimeException when the mods cannot be loaded.
     * @since 0.0.1
     */
    default List<ModInfo> load(AssetsManager assets, Path home) {
        List<ModInfo> mods = discover(assets, home);
        initialize(mods);
        return mods;
    }

    /**
     * The physical environment this loader is running on.
     *
     * @return {@link EnvironmentType#Client} or {@link EnvironmentType#Server}.
     * @since 0.0.5
     */
    default EnvironmentType getEnvironmentType() {
        return EnvironmentType.Client;
    }

    /**
     * @return whether this loader is running on a client host.
     * @since 0.0.5
     */
    default boolean isClient() {
        return getEnvironmentType() == EnvironmentType.Client;
    }

    /**
     * @return whether this loader is running on a server host.
     * @since 0.0.5
     */
    default boolean isServer() {
        return getEnvironmentType() == EnvironmentType.Server;
    }

    /**
     * Returns the manifests discovered by the most recent discovery.
     *
     * @return manifests keyed by mod id.
     * @since 0.0.5
     */
    default Map<String, ModManifest> getManifests() {
        return Map.of();
    }

    /**
     * Returns the manifest of a discovered mod.
     *
     * @param modId the mod id.
     * @return the manifest, or {@code null} when the mod was not discovered.
     * @since 0.0.5
     */
    default ModManifest getManifest(String modId) {
        return getManifests().get(modId);
    }
}
