# Fields

If you need the Chinese version, see [中文](/docs/zh_CN/api/core/api/Fields.md)

`cn.jbge.api.Fields`

A table of build-time placeholder constants and field references used with the [BuildTimeFill](BuildTimeFill.md) annotation and with `mod.json` / `mod_loader.json`. The class cannot be instantiated; it only provides static constants.

## Constants

| Constant | Placeholder | Build-time meaning |
| --- | --- | --- |
| `VERSION` | `${version}` | Current project version; currently `0.0.5`. |
| `COMPATIBLES` | `${compatibles}` | Current JBGE compatible version list; currently empty. |
| `MOD_ID` | `${mod_id}` | Current module's mod ID (read from that module's `mod.json`). |
| `JAVA` | `${java}` | Build JDK major version; currently `25`. |

`MOD_ID` carries `@ApiStatus.Experimental` and `@ApiSign.NotRecommended(since = "0.0.5")`; the other constants do not.

## Usage

### On Java fields

```java
@BuildTimeFill(Fields.VERSION)
public final static String VERSION = "";

@BuildTimeFill(Fields.COMPATIBLES)
private final static String[] compatibles = {};
```

- `VERSION`, `JAVA` and `MOD_ID` correspond to `String` fields;
- `COMPATIBLES` corresponds to a `String[]` field; the build leaves fields of any other type unassigned;
- the constant value (for example `${compatibles}`) is the text used as the field reference by the filler to substitute the actual value.

### In JSON

```json
{
  "version": "${version}",
  "depends": {
    "java": ">=${java}",
    "jbge": {
      "version": "${version}",
      "compatible_version": ["${compatibles}"]
    }
  }
}
```

- `${version}`, `${java}` and `${mod_id}` are plain text replacements;
- when `${compatibles}` appears as an array element, that element is removed and the compatible versions are inserted; other existing elements are kept and duplicates removed;
- the compatible version list comes from `jbgeCompatibleVersions` in the root build script and is currently empty.

## authors

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date: 2027-01-01
