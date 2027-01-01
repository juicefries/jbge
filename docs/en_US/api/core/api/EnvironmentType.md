# EnvironmentType

If you need the Chinese version, see [中文](/docs/zh_CN/api/core/api/EnvironmentType.md)

`cn.jbge.api.EnvironmentType`

An enum representing the environment of a mod or loader, used by manifest `environment` fields, loader host types and entry point phase checks.

## Enum constants

| Constant | Names returned by `getNames()` | Meaning |
| --- | --- | --- |
| `All` | `all`, `All`, `ALL`, `*` | No environment restriction; loadable by any host. |
| `Client` | `client`, `Client`, `CLIENT` | Physical client. |
| `Server` | `server`, `Server`, `SERVER` | Physical dedicated server. |

Manifests should use `*`, `client` or `server`; the other names are aliases.

## Methods

```java
public String[] getNames();
public boolean match(String string);
public static EnvironmentType of(String type);
public static EnvironmentType of(EnvironmentType type);
```

- `getNames()`: returns a copy of the names array; modifying it does not affect the enum constant.
- `match(String string)`: exact-matches one of the constant's names; returns `false` for `null` or no match.
- `of(String type)`: checks names in `All`, `Client`, `Server` order and returns the matching constant; `null` throws `NullPointerException`, and an unknown name throws `IllegalArgumentException("No matching type found!")`. Matching is case-sensitive and uses the exact spellings in the table.
- `of(EnvironmentType type)`: returns `All` for `null`, otherwise returns the argument unchanged.

A host environment cannot be `All`: `DesktopModLoader(EnvironmentType)` rejects `All` and accepts only `Client` or `Server`. The default loader parses a manifest's `environment` with `EnvironmentType.of(String)`, defaulting to `All`.

## authors

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date: 2027-01-01
