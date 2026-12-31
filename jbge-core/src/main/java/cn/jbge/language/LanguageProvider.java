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

package cn.jbge.language;

import cn.jbge.JavaBlockGameEngine.LanguageTypes;
import cn.jbge.api.Identifier;
import cn.jbge.api.Registrable;
import cn.jbge.api.Registries;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.io.Serial;
import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.UnmodifiableView;

/**
 * <h2>A provider that stores translations grouped by language, category and key.</h2>
 *
 * <p>
 *     A translation is stored as a value in a nested map:
 *     language → category → key → text. Categories and keys are identifiers,
 *     for example {@code jbge:block} and {@code jbge:air}.
 *     <br>
 *     Missing entries fall back to {@link #defaultLanguage}. Reads and writes
 *     run in expected O(1) time, and iteration follows insertion order.
 *     <br>
 *     The provider performs no locking and is not thread-safe; translations may
 *     be added, replaced and removed dynamically.
 * </p>
 *
 * @author juicefries
 * @author DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)
 * @version 1.0
 * @since 0.0.4
 * @see LanguageType
 * @see Identifier
 * @see Serializable
 */
public final class LanguageProvider implements Registrable<LanguageProvider>, Serializable {

    @Serial
    private final static long serialVersionUID = -2015860343L;

    private static final Logger log = LogManager.getLogger(LanguageProvider.class);

    /**
     * The identifier of this provider.
     *
     * @since 0.0.4
     * @see Identifier
     */
    public final Identifier identifier;

    /**
     * The default language used when a requested translation is missing.
     *
     * @since 0.0.4
     * @see LanguageType
     */
    public final LanguageType defaultLanguage;

    /**
     * Translation key storage.
     * @since 0.0.4
     * @see LanguageType
     * @see Identifier
     */
    private final Map<LanguageType, Map<Identifier, Map<Identifier, String>>> translations = new LinkedHashMap<>();

    /**
     * Creates a language provider with the given identifier and default language.
     *
     * @param identifier the provider identifier
     * @param defaultLanguage the fallback language, which must be registered
     * @throws NullPointerException if {@code identifier} or {@code defaultLanguage} is null
     * @throws IllegalArgumentException if {@code defaultLanguage} is not registered
     * @since 0.0.4
     * @see Identifier
     * @see LanguageType
     */
    public LanguageProvider(Identifier identifier, LanguageType defaultLanguage) {
        if (identifier == null) {
            throw new NullPointerException("identifier is null!");
        }
        if (defaultLanguage == null) {
            throw new NullPointerException("defaultLanguage is null!");
        }
        if (!checkLanguageType(defaultLanguage)) {
            throw new IllegalArgumentException("Unknown language type, type: %s. ".formatted(defaultLanguage));
        }
        this.identifier = identifier;
        this.defaultLanguage = defaultLanguage;
    }

    /**
     * Creates a language provider using {@code en_us} as the default language.
     *
     * @param identifier the provider identifier
     * @throws NullPointerException if {@code identifier} is null
     * @since 0.0.4
     * @see Identifier
     */
    public LanguageProvider(Identifier identifier) {
        if (identifier == null) {
            throw new NullPointerException("identifier is null!");
        }
        this(identifier, LanguageTypes.EN_US);
    }

    /**
     * Returns the identifier of this provider.
     *
     * @return the provider identifier
     * @since 0.0.4
     * @see Identifier
     */
    @Override
    public Identifier getIdentifier() {
        return identifier;
    }

    /**
     * Returns this language provider.
     *
     * @return this language provider
     * @since 0.0.4
     */
    @Override
    public LanguageProvider quote() {
        return this;
    }

    /**
     * Checks whether the given language type is registered and matches the
     * registered entry.
     *
     * @param type the language type to check
     * @return {@code true} if the language type is known to the language registry
     * @since 0.0.4
     * @see LanguageType
     */
    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    public static boolean checkLanguageType(LanguageType type) {
        if (type == null) return false;
        var types = Registries.LANGUAGE_TYPE;
        if (!types.contains(type)) {
            return false;
        }
        return types.get(type).equals(type);
    }

    /**
     * Stores a translation for the given language, category and key.
     *
     * <p>
     *     If a translation already exists for the same language, category and key,
     *     it is replaced. The operation runs in expected O(1) time.
     * </p>
     *
     * @param language the language type
     * @param category the translation category identifier
     * @param key the content identifier within the category
     * @param value the translated text
     * @return the previous translation, or {@code null} if none was stored
     * @throws NullPointerException if any argument is null
     * @since 0.0.4
     * @see LanguageType
     * @see Identifier
     */
    public @Nullable String put(LanguageType language, Identifier category, Identifier key, String value) {
        requireNonNull(language, "language");
        requireNonNull(category, "category");
        requireNonNull(key, "key");
        requireNonNull(value, "value");

        return translations
                .computeIfAbsent(language, ignored -> new LinkedHashMap<>())
                .computeIfAbsent(category, ignored -> new LinkedHashMap<>())
                .put(key, value);
    }

    /**
     * Stores a translation in the default language.
     *
     * @param category the translation category identifier
     * @param key the content identifier within the category
     * @param value the translated text
     * @return the previous translation, or {@code null} if none was stored
     * @throws NullPointerException if any argument is null
     * @since 0.0.4
     * @see #put(LanguageType, Identifier, Identifier, String)
     * @see Identifier
     */
    public @Nullable String put(Identifier category, Identifier key, String value) {
        return put(defaultLanguage, category, key, value);
    }

    /**
     * Returns a translation for the given language, category and key.
     *
     * <p>
     *     If the requested language has no translation for the category and key,
     *     the translation is looked up in {@link #defaultLanguage} instead.
     *     The lookup runs in expected O(1) time.
     * </p>
     *
     * @param language the requested language type
     * @param category the translation category identifier
     * @param key the content identifier within the category
     * @return the translation, or {@code null} if neither the language nor the
     *         default language contains one
     * @throws NullPointerException if any argument is null
     * @since 0.0.4
     * @see LanguageType
     * @see Identifier
     */
    public @Nullable String get(LanguageType language, Identifier category, Identifier key) {
        requireNonNull(language, "language");
        requireNonNull(category, "category");
        requireNonNull(key, "key");

        String value = getDirect(language, category, key);
        if (value == null && !language.equals(defaultLanguage)) {
            value = getDirect(defaultLanguage, category, key);
        }
        return value;
    }

    /**
     * Returns a translation for the default language.
     *
     * @param category the translation category identifier
     * @param key the content identifier within the category
     * @return the translation, or {@code null} if the default language has none
     * @throws NullPointerException if any argument is null
     * @since 0.0.4
     * @see #get(LanguageType, Identifier, Identifier)
     * @see Identifier
     */
    public @Nullable String get(Identifier category, Identifier key) {
        return get(defaultLanguage, category, key);
    }

    /**
     * Checks whether a translation is stored directly for the given language,
     * category and key, without falling back to the default language.
     *
     * @param language the language type
     * @param category the translation category identifier
     * @param key the content identifier within the category
     * @return {@code true} if the translation is stored for the given language
     * @throws NullPointerException if any argument is null
     * @since 0.0.4
     * @see LanguageType
     * @see Identifier
     */
    public boolean contains(LanguageType language, Identifier category, Identifier key) {
        requireNonNull(language, "language");
        requireNonNull(category, "category");
        requireNonNull(key, "key");
        return getDirect(language, category, key) != null;
    }

    /**
     * Removes a translation for the given language, category and key.
     *
     * @param language the language type
     * @param category the translation category identifier
     * @param key the content identifier within the category
     * @return the removed translation, or {@code null} if none was stored
     * @throws NullPointerException if any argument is null
     * @since 0.0.4
     * @see LanguageType
     * @see Identifier
     */
    public @Nullable String remove(LanguageType language, Identifier category, Identifier key) {
        requireNonNull(language, "language");
        requireNonNull(category, "category");
        requireNonNull(key, "key");

        Map<Identifier, Map<Identifier, String>> byCategory = translations.get(language);
        if (byCategory == null) {
            return null;
        }
        Map<Identifier, String> byKey = byCategory.get(category);
        if (byKey == null) {
            return null;
        }
        String removed = byKey.remove(key);
        if (byKey.isEmpty()) {
            byCategory.remove(category);
        }
        if (byCategory.isEmpty()) {
            translations.remove(language);
        }
        return removed;
    }

    /**
     * Removes a translation from the default language.
     *
     * @param category the translation category identifier
     * @param key the content identifier within the category
     * @return the removed translation, or {@code null} if none was stored
     * @throws NullPointerException if any argument is null
     * @since 0.0.4
     * @see #remove(LanguageType, Identifier, Identifier)
     * @see Identifier
     */
    public @Nullable String remove(Identifier category, Identifier key) {
        return remove(defaultLanguage, category, key);
    }

    /**
     * Removes all translations from this provider.
     *
     * @since 0.0.4
     */
    public void clear() {
        translations.clear();
    }

    /**
     * Returns the total number of stored translations across all languages.
     *
     * @return the number of stored translations
     * @since 0.0.4
     */
    public int size() {
        int size = 0;
        for (Map<Identifier, Map<Identifier, String>> byCategory : translations.values()) {
            for (Map<Identifier, String> byKey : byCategory.values()) {
                size += byKey.size();
            }
        }
        return size;
    }

    /**
     * Checks whether this provider contains no translations.
     *
     * @return {@code true} if no translations are stored
     * @since 0.0.4
     */
    public boolean isEmpty() {
        return translations.isEmpty();
    }

    /**
     * Returns an unmodifiable view of the languages with stored translations,
     * in insertion order.
     *
     * @return the stored language types
     * @since 0.0.4
     * @see LanguageType
     */
    public @NotNull @UnmodifiableView Set<LanguageType> languages() {
        return Collections.unmodifiableSet(translations.keySet());
    }

    /**
     * Returns an unmodifiable view of the categories stored for a language,
     * in insertion order. The default language is not used as a fallback.
     *
     * @param language the language type
     * @return the categories stored for the language
     * @throws NullPointerException if {@code language} is null
     * @since 0.0.4
     * @see Identifier
     */
    public @NotNull Set<Identifier> categories(LanguageType language) {
        requireNonNull(language, "language");
        Map<Identifier, Map<Identifier, String>> byCategory = translations.get(language);
        if (byCategory == null) {
            return Set.of();
        }
        return Collections.unmodifiableSet(byCategory.keySet());
    }

    /**
     * Returns an unmodifiable view of the key-to-text entries stored for a
     * language and category, in insertion order.
     *
     * @param language the language type
     * @param category the translation category identifier
     * @return the stored translations for the language and category
     * @throws NullPointerException if {@code language} or {@code category} is null
     * @since 0.0.4
     * @see LanguageType
     * @see Identifier
     */
    public @NotNull Map<Identifier, String> entries(LanguageType language, Identifier category) {
        requireNonNull(language, "language");
        requireNonNull(category, "category");
        Map<Identifier, Map<Identifier, String>> byCategory = translations.get(language);
        if (byCategory == null) {
            return Map.of();
        }
        Map<Identifier, String> byKey = byCategory.get(category);
        if (byKey == null) {
            return Map.of();
        }
        return Collections.unmodifiableMap(byKey);
    }

    private @Nullable String getDirect(LanguageType language, Identifier category, Identifier key) {
        Map<Identifier, Map<Identifier, String>> byCategory = translations.get(language);
        if (byCategory == null) {
            return null;
        }
        Map<Identifier, String> byKey = byCategory.get(category);
        if (byKey == null) {
            return null;
        }
        return byKey.get(key);
    }

    private static void requireNonNull(Object value, String name) {
        if (value == null) {
            throw new NullPointerException(name + " is null!");
        }
    }

    /**
     * <h2>loadFromFile</h2>
     *
     * <p>
     *     Loads translations from the language files of the given identifier's
     *     namespace: {@code /assets/<namespace>/lang/<language>.json}. Every
     *     registered language type is checked in turn, and only files whose
     *     language type is still registered are loaded.
     *     <br>
     *     Each file must be a JSON object whose categories are identifier objects,
     *     and each category must map identifier keys to string values. A missing,
     *     malformed or unreadable file is skipped without stopping the remaining
     *     languages.
     * </p>
     *
     * @param identifier the provider identifier, whose namespace locates the language files; cannot be null
     * @param defaultLanguage the fallback language, which must be registered; cannot be null
     * @return the loaded language provider
     * @throws NullPointerException if {@code identifier} or {@code defaultLanguage} is null
     * @throws IllegalArgumentException if {@code defaultLanguage} is not registered
     * @see #loadFromFile(Identifier)
     * @since 0.0.4
     */
    public static @NotNull LanguageProvider loadFromFile(Identifier identifier, LanguageType defaultLanguage) {
        if (identifier == null) {
            throw new NullPointerException("identifier is null!");
        }
        if (defaultLanguage == null) {
            throw new NullPointerException("defaultLanguage is null!");
        }
        if (!checkLanguageType(defaultLanguage)) {
            throw new IllegalArgumentException("Unknown language type, type: %s. ".formatted(defaultLanguage));
        }

        LanguageProvider provider = new LanguageProvider(identifier, defaultLanguage);
        for (Map.Entry<Identifier, LanguageType> entry : Registries.LANGUAGE_TYPE.entrySet()) {
            LanguageType language = entry.getValue();
            if (!checkLanguageType(language)) {
                continue;
            }
            String resource = "/assets/" + identifier.id() + "/lang/" + language.name + ".json";
            try (InputStream input = LanguageProvider.class.getResourceAsStream(resource)) {
                if (input == null) {
                    continue;
                }
                String json = new String(input.readAllBytes(), StandardCharsets.UTF_8);
                JsonElement root = JsonParser.parseString(json);
                if (!root.isJsonObject()) {
                    throw new IllegalArgumentException("Language file root must be a JSON object: " + resource);
                }
                readLanguage(provider, language, root.getAsJsonObject());
            } catch (IOException | RuntimeException exception) {
                log.warn("Skipping invalid language file {}: {}", resource, exception.getMessage());
            }
        }
        return provider;

    }

    /**
     * <h2>loadFromFile</h2>
     *
     * <p>
     *     Loads translations using {@code en_us} as the default language.
     * </p>
     *
     * @param identifier the provider identifier, whose namespace locates the language files; cannot be null
     * @return the loaded language provider
     * @throws NullPointerException if {@code identifier} is null
     * @see #loadFromFile(Identifier, LanguageType)
     * @since 0.0.4
     */
    public static @NotNull LanguageProvider loadFromFile(Identifier identifier) {
        return loadFromFile(identifier,LanguageTypes.EN_US);
    }

    private static void readLanguage(LanguageProvider provider, LanguageType language, JsonObject root) {
        Map<Identifier, Map<Identifier, String>> parsed = new LinkedHashMap<>();
        for (Map.Entry<String, JsonElement> categoryEntry : root.entrySet()) {
            Identifier category = readIdentifier(categoryEntry.getKey());
            if (!categoryEntry.getValue().isJsonObject()) {
                throw new IllegalArgumentException("Translation category must be a JSON object: " + categoryEntry.getKey());
            }
            Map<Identifier, String> entries = new LinkedHashMap<>();
            for (Map.Entry<String, JsonElement> entry : categoryEntry.getValue().getAsJsonObject().entrySet()) {
                JsonElement value = entry.getValue();
                if (!value.isJsonPrimitive() || !value.getAsJsonPrimitive().isString()) {
                    throw new IllegalArgumentException("Translation value must be a JSON string: " + entry.getKey());
                }
                Identifier key = readIdentifier(entry.getKey());
                entries.put(key, value.getAsString());
            }
            parsed.put(category, entries);
        }
        for (Map.Entry<Identifier, Map<Identifier, String>> categoryEntry : parsed.entrySet()) {
            for (Map.Entry<Identifier, String> entry : categoryEntry.getValue().entrySet()) {
                provider.put(language, categoryEntry.getKey(), entry.getKey(), entry.getValue());
            }
        }
    }

    private static @NotNull Identifier readIdentifier(@NotNull String value) {
        int separator = value.indexOf(Identifier.DEFAULT_SEPARATOR);
        if (separator <= 0 || separator == value.length() - 1) {
            throw new IllegalArgumentException("Invalid translation identifier: " + value);
        }
        return Identifier.withNamespace(value.substring(0, separator), value.substring(separator + 1));
    }

}
