# LanguageProvider

If you need the Chinese version, see [中文](/docs/zh_CN/api/core/language/LanguageProvider.md)

`cn.jbge.language.LanguageProvider` (implements `Registrable<LanguageProvider>`, `Serializable`)

Stores translations as "language → category → key → text". Translation keys are `Identifier`s, e.g. category `jbge:block` and key `jbge:air`. Lookups run in expected O(1), iteration keeps insertion order; it uses no concurrent collections and is not thread-safe.

## Fields and constructors

- `public final Identifier identifier`: provider identifier.
- `public final LanguageType defaultLanguage`: fallback language for missing translations.
- `new LanguageProvider(Identifier identifier, LanguageType defaultLanguage)`: `null` throws `NullPointerException`; an unregistered `defaultLanguage` throws `IllegalArgumentException`.
- `new LanguageProvider(Identifier identifier)`: uses `jbge:en_us` as default language.

Static `checkLanguageType(LanguageType type)`: returns `true` when the type is non-null, registered in `Registries.LANGUAGE_TYPE`, and the registered instance equals the given one.

## Writing and removal

| Method | Description |
| --- | --- |
| `put(LanguageType language, Identifier category, Identifier key, String value)` | Stores or replaces a translation, returning the old text or `null`. Any `null` argument throws `NullPointerException`. |
| `put(Identifier category, Identifier key, String value)` | Writes into the default language. |
| `remove(LanguageType language, Identifier category, Identifier key)` | Removes a translation and returns the old value or `null`. |
| `remove(Identifier category, Identifier key)` | Removes from the default language. |
| `clear()` | Removes all languages and translations. |

## Queries

| Method | Description |
| --- | --- |
| `get(LanguageType language, Identifier category, Identifier key)` | Looks up the language first; if missing and not the default, falls back to the default language; returns `null` if neither has it. |
| `get(Identifier category, Identifier key)` | Looks up in the default language. |
| `contains(LanguageType, Identifier, Identifier)` | Checks only the specified language directly, without fallback. |
| `size()` / `isEmpty()` | Total translations across languages / whether empty. |
| `languages()` | Unmodifiable view of language types with stored translations. |
| `categories(LanguageType language)` | Unmodifiable view of categories stored for that language (no fallback); empty when absent. |
| `entries(LanguageType language, Identifier category)` | Unmodifiable key-to-text view for the language/category; empty map when absent. |

Query methods throw `NullPointerException` on `null` arguments. `getIdentifier()` and `quote()` return the provider identifier and `this`.

## Loading from language files

| Method | Description |
| --- | --- |
| `loadFromFile(Identifier identifier)` | Loads with `en_us` as default language. |
| `loadFromFile(Identifier identifier, LanguageType defaultLanguage)` | Loads with the given default language. `null` throws `NullPointerException`; an unregistered default language throws `IllegalArgumentException`. |

- The identifier's namespace selects `/assets/<namespace>/lang/<language.name>.json`.
- Every language type registered in `Registries.LANGUAGE_TYPE` is tried; each still-registered type attempts its file.
- Each file must be a JSON object: category keys are `namespace:path` identifiers mapped to objects; inside each category, keys are identifiers and values must be JSON strings (non-string values make the file invalid).
- Missing files are skipped. I/O read failures or validation failures log a WARN and skip that language file without stopping other languages.

```json
{
  "jbge:block": {
    "jbge:air": "Air",
    "jbge:grass": "Grass Block"
  }
}
```

Initialization loads `/assets/jbge/lang/zh_cn.json` and `en_us.json` and registers the provider as `jbge:language_provider`.

## Author

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date-2026-12-31
