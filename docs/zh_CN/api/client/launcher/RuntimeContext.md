# RuntimeContext

若需要英文版请见 [English](/docs/en_US/api/client/launcher/RuntimeContext.md)

`cn.jbge.client.launcher.RuntimeContext`

客户端的运行时上下文。桌面启动入口在启动时调用 `initialize`；之后 `ConfigGroup`、`WindowHost` 等通过 `getHomePath()` 取得运行时目录。

## 常量

| 常量 | 值 |
| --- | --- |
| `DEFAULT_LOG_CONFIGURATION_FILE_PATH` | `"data/jbge-client/logging/log4j.xml"` |
| `LWJGL` | `"LWJGL-3.4.3"` |
| `LWJGL_PARAMETER_NAME` | `"org.lwjgl.system.SharedLibraryExtractPath"` |

## 初始化

`static void initialize(Class<?> launcher, String... args)`：由 `ClientEntrance.main` 调用。`launcher`、`args` 或 `args` 中的元素为 `null` 抛 `NullPointerException`。

它保存参数副本，确定运行时目录并写入 `homePath`；设置日志目录与日志配置、日志相关系统属性，写入 natives 相关系统属性，并输出启动信息。

运行时目录：

- 系统属性 `JBGE.dev` 为 `true` 时取 `user.dir`。
- 否则取 `launcher` 所在的代码位置：目录则取该目录，jar 则取其父目录；取不到时退回 `user.dir`。
- 再拼接系统属性 `JBGE.dev.summarize`（默认为空）。

## 读取

| 方法 | 说明 |
| --- | --- |
| `String getHomePath()` | 运行时目录；初始化前为 `null`。 |
| `String[] getArgs()` | 返回启动参数副本。 |
| `String getTheLogConfigFilePathFromVMP()` | 系统属性 `log4j.configurationFile` 非空白时返回它，否则返回默认日志配置路径。 |
| `Map<String, String> getNatives()` | 返回 natives 配置的不可修改副本。初始包含 `org.lwjgl.system.SharedLibraryExtractPath` → `LWJGL-3.4.3`。 |
| `String getNativesPath()` | 系统属性 `JBGE.natives.path` 未设置时把它设为 `<home>/natives`，返回该属性值。 |

## 添加 natives 配置

`static void setNatives(String nativeParameters, String name)`：把一项 natives 配置加入内部映射。任一参数为 `null` 抛 `NullPointerException`。应在 `initialize` 之前调用，初始化时才会把映射写入系统属性。

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2026-12-26
