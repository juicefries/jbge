# RuntimeContext

If you need the Chinese version, see [中文](/docs/zh_CN/api/client/launcher/RuntimeContext.md)

`cn.jbge.client.launcher.RuntimeContext`

The runtime context of the client. The desktop startup entry calls `initialize` at startup; afterwards `ConfigGroup`, `WindowHost` and others obtain the runtime directory through `getHomePath()`.

## Constants

| Constant | Value |
| --- | --- |
| `DEFAULT_LOG_CONFIGURATION_FILE_PATH` | `"data/jbge-client/logging/log4j.xml"` |
| `LWJGL` | `"LWJGL-3.4.3"` |
| `LWJGL_PARAMETER_NAME` | `"org.lwjgl.system.SharedLibraryExtractPath"` |

## Initialization

`static void initialize(Class<?> launcher, String... args)`: called by `ClientEntrance.main`. A `null` `launcher`, a `null` `args`, or a `null` element in `args` throws `NullPointerException`.

It stores a copy of the arguments, determines the runtime directory and writes it to `homePath`, sets the log directory and log configuration and log-related system properties, writes the natives-related system properties, and outputs startup information.

Runtime directory:

- When system property `JBGE.dev` is `true`, uses `user.dir`.
- Otherwise uses the location of the code source of `launcher`: the directory itself if it is a directory, or the jar's parent directory if it is a jar; falls back to `user.dir` when unavailable.
- Appends system property `JBGE.dev.summarize` (empty by default).

## Reading

| Method | Description |
| --- | --- |
| `String getHomePath()` | The runtime directory; `null` before initialization. |
| `String[] getArgs()` | Returns a copy of the startup arguments. |
| `String getTheLogConfigFilePathFromVMP()` | Returns system property `log4j.configurationFile` when non-blank, otherwise the default log configuration path. |
| `Map<String, String> getNatives()` | Returns an unmodifiable copy of the natives configuration. Initially contains `org.lwjgl.system.SharedLibraryExtractPath` → `LWJGL-3.4.3`. |
| `String getNativesPath()` | When system property `JBGE.natives.path` is unset, sets it to `<home>/natives` and returns the property value. |

## Adding natives configuration

`static void setNatives(String nativeParameters, String name)`: adds an entry to the internal natives map. A `null` argument throws `NullPointerException`. It should be called before `initialize`, because only initialization writes the mapping into system properties.

## authors

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date-2026-12-26
