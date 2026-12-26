# AssetsManager

若需要英文版请见 [English](/docs/en_US/api/core/asset/AssetsManager.md)

`cn.jbge.asset.AssetsManager extends Manager`

资源读取接口。模组通过它读取资源，不直接访问文件系统或类加载器。路径相对资源根，使用 `/` 分隔。

| 方法 | 说明 |
| --- | --- |
| `InputStream open(String path) throws IOException` | 打开资源；资源不存在返回 `null`；存在但无法打开时抛 `IOException`。 |
| `String readString(String path) throws IOException` | 按 UTF-8 读取为字符串；资源不存在或读取失败抛 `IOException`。 |
| `boolean exists(String path)` | 资源是否存在。 |
| `List<String> list(String path) throws IOException` | 列出目录下的直接子项名称，不重复；目录无法读取抛 `IOException`。 |

桌面客户端的实现见 [DesktopAssetsManager](../../client/launcher/DesktopAssetsManager.md)。

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2026-12-26
