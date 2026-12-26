# AssetsManager

If you need the Chinese version, see [中文](/docs/zh_CN/api/core/asset/AssetsManager.md)

`cn.jbge.asset.AssetsManager extends Manager`

Resource reading interface. Mods read resources through it instead of accessing the file system or class loaders directly. Paths are relative to the resource roots and use `/` as the separator.

| Method | Description |
| --- | --- |
| `InputStream open(String path) throws IOException` | Opens a resource. Returns `null` when the resource does not exist; throws `IOException` when it exists but cannot be opened. |
| `String readString(String path) throws IOException` | Reads a resource as UTF-8 text. Throws `IOException` when it does not exist or cannot be read. |
| `boolean exists(String path)` | Whether the resource exists. |
| `List<String> list(String path) throws IOException` | Lists the names of direct children of a directory, without duplicates; throws `IOException` when the directory cannot be read. |

See [DesktopAssetsManager](../../client/launcher/DesktopAssetsManager.md) for the desktop client implementation.

## authors

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date-2026-12-26
