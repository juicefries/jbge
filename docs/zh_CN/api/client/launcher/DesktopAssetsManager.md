# DesktopAssetsManager

若需要英文版请见 [English](/docs/en_US/api/client/launcher/DesktopAssetsManager.md)

`cn.jbge.client.launcher.DesktopAssetsManager`（实现 `AssetsManager`）

桌面客户端的资源管理器。资源按以下顺序解析：

1. 运行时目录中的文件。
2. 已登记的类加载器，后登记的优先。
3. 游戏自身的类加载器（创建管理器时最先登记，优先级最低）。

## 构造与字段

- `new DesktopAssetsManager(Path home)`：`home` 为 `null` 抛 `NullPointerException`。
- `Path getHome()`：返回运行时目录。
- `void addLoader(ClassLoader loader)`：登记类加载器，插入到列表最前，因此它的资源优先于之前登记的加载器；`loader` 为 `null` 抛 `NullPointerException`。

## AssetsManager 方法

| 方法 | 说明 |
| --- | --- |
| `InputStream open(String path)` | `path` 为 `null` 抛 `NullPointerException`。先找运行时目录下的普通文件，再按登记顺序向类加载器取资源；都没有返回 `null`。 |
| `String readString(String path)` | 按 UTF-8 读取 `open(path)` 的内容；`open` 返回 `null` 时抛 `IOException("Resource not found: ...")`。 |
| `boolean exists(String path)` | 运行时目录存在该普通文件，或任一加载器能找到资源时为 `true`。`path` 为 `null` 抛 `NullPointerException`。 |
| `List<String> list(String path)` | 合并运行时目录（若为目录）与所有加载器下该路径的直接子项名称，去重后返回；支持 `file` 与 `jar` 协议的类路径资源。`path` 为 `null` 抛 `NullPointerException`，目录无法读取时抛 `IOException`。 |

`toString()` 返回 `DesktopAssetsManager[home]`。

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2026-12-26
