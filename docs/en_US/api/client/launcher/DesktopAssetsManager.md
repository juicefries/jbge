# DesktopAssetsManager

If you need the Chinese version, see [中文](/docs/zh_CN/api/client/launcher/DesktopAssetsManager.md)

`cn.jbge.client.launcher.DesktopAssetsManager` (implements `AssetsManager`)

The desktop client's resource manager. Resources are resolved in this order:

1. Files in the runtime directory.
2. Registered class loaders, with the most recently registered searched first.
3. The game's own class loader (registered first at manager creation, so it has the lowest priority).

## Constructor and fields

- `new DesktopAssetsManager(Path home)`: a `null` `home` throws `NullPointerException`.
- `Path getHome()`: returns the runtime directory.
- `void addLoader(ClassLoader loader)`: registers a class loader at the front of the list, so its resources take priority over previously registered loaders; a `null` `loader` throws `NullPointerException`.

## AssetsManager methods

| Method | Description |
| --- | --- |
| `InputStream open(String path)` | A `null` `path` throws `NullPointerException`. First looks for a regular file under the runtime directory, then asks class loaders in registration order; returns `null` if none has it. |
| `String readString(String path)` | Reads the content from `open(path)` as UTF-8; when `open` returns `null`, throws `IOException("Resource not found: ...")`. |
| `boolean exists(String path)` | `true` when a regular file exists under the runtime directory or any loader has the resource. A `null` `path` throws `NullPointerException`. |
| `List<String> list(String path)` | Merges direct child names under `path` from the runtime directory (if it is a directory) and all loaders, removes duplicates and returns them. Supports `file` and `jar` protocol class path resources. A `null` `path` throws `NullPointerException`; an unreadable directory throws `IOException`. |

`toString()` returns `DesktopAssetsManager[home]`.

## authors

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date-2026-12-26
