# ConfigGroup

If you need the Chinese version, see [中文](/docs/zh_CN/api/client/api/ConfigGroup.md)

`cn.jbge.client.api.ConfigGroup` (implements `Registrable<ConfigGroup>`)

A configuration group, corresponding to one top-level section in `<home>/config.json`. The section name is `identifier.toString()`, and the file looks like:

```json
{
  "example-mod:settings": {
    "volume": 0.8,
    "window": { "width": 1280, "height": 720 }
  }
}
```

Every value in the configuration is a [ConfigValue](ConfigValue.md), and every object is a [ConfigBlock](ConfigBlock.md).

## Constants

- `CONFIG_GROUP_FILE_NAME` = `"config"`, corresponding to the file `config.json`.
- `EXPECTED_TEMPLATE` = `"ExpectedTemplate"`, `READ_CACHE` = `"ReadCache"`, `MODIFY_CACHE` = `"ModifyCache"`: suggested Block names.

## Constructor and fields

```java
new ConfigGroup(Identifier identifier, Block expectedTemplate)
```

- A `null` `identifier` or `expectedTemplate` throws `NullPointerException`.
- `expectedTemplate` must have had `lockout()` called on it, otherwise `IllegalStateException` is thrown.
- If `expectedTemplate.name` is not `ExpectedTemplate`, only a warning is logged.
- After construction, `modifyCache` points to `expectedTemplate`.

Public fields: `identifier`, `expectedTemplate`. `getIdentifier()` and `getExpectedTemplate()` return them; `oneself()` and `quote()` return `this`.

## Caches

- `expectedTemplate`: the expected template. Used when reading to fill missing values, correct types, and provide defaults.
- `readCache`: the result of the last read or write. `getReadCache()` returns `null` before the first successful `read()` / `write()`; the returned Block is locked.
- `modifyCache`: the content used when writing; initially `expectedTemplate`.

`setModifyCache(Block modifyCache)`: replaces `modifyCache`. A `null` argument throws `NullPointerException`; the passed Block must already be locked, otherwise `IllegalStateException` is thrown.

`syncFromField()`: takes a copy of `modifyCache`, and if a `readCache` exists, overwrites values with the same names using values from `readCache`; sets the result as `modifyCache` and returns it.

`syncFromFile()`: takes a copy of `modifyCache`, calls `read()`, overwrites values with the same names using the read result, sets the result as `modifyCache` and returns it.

## read()

`Block read() throws IOException`: reads the section for this group from `config.json`, merges it with the expected template, returns the result, and updates `readCache`. The returned Block is locked. Does not modify `modifyCache`.

Merge rules:

| Template value | Value in config file | Result |
| --- | --- | --- |
| `Block` | JSON object | Recursively merged |
| `Block` | Missing or not a JSON object | Template Block is used |
| `String` | JSON string | Config value is used |
| `Boolean` | JSON boolean | Config value is used |
| `Number` | JSON number | Converted according to the template number type and used: `Integer` / `Long` / `Double` / `Float` take the corresponding value; other `Number` types use `getAsNumber()` |
| Other primitive | Missing, array, non-primitive, or type mismatch | Template value is used |

Extra keys in the config that are not in the template do not enter `readCache`. If the file does not exist, the section does not exist, or the section is not a JSON object, the template is used directly and is immediately written into that section.

## write()

`Block write() throws IOException`: writes a copy of `modifyCache` (locked) into this group's section, and updates and returns that copy as the new `readCache`. Does not modify `modifyCache`.

- Other sections in the file are left unchanged.
- Keys in this section that are absent from the written content are preserved. When a key exists on both sides and both values are JSON objects, extra nested keys are preserved recursively; on conflicting keys, the written value wins.
- Strings are written as UTF-8 and JSON is pretty-printed.

`read()` and `write()` read and write under the same file lock to avoid interleaved modification.

## Example

```java
Block template = Block.buildExpectedTemplateBlock();
template.put("volume", 0.8f);

Block window = new Block("window");
window.put("width", 1280);
window.put("height", 720);
window.lockout();
template.put(window);

template.lockout();

ConfigGroup group = new ConfigGroup(
        Identifier.withNamespace("example-mod", "settings"), template);
ClientRegistries.CONFIG_GROUP.register(group);

Block read = group.read();
float volume = ((Number) read.get("volume").getValue()).floatValue();

Block modify = group.syncFromField();
modify.put("volume", 0.5f);
group.write();
```

## authors

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date-2026-12-26
