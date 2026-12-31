# WindowHost

若需要英文版请见 [English](/docs/en_US/api/client/launcher/WindowHost.md)

`cn.jbge.client.launcher.WindowHost extends Host`

基于 GLFW/OpenGL 的窗口宿主，`Host` 的当前实现。

## 字段

`public final long window`：GLFW 窗口句柄。

## 创建

`static WindowHost build(Identifier identifier)`：`identifier` 为 `null` 抛 `NullPointerException`。

创建过程：

1. 新建 `LwjglConfig(true)`，设置 OpenGL 上下文版本 `3.3`、核心模式（core profile）、向前兼容（forward compatible）。
2. 读取窗口配置组并应用标准窗口设置。
3. 应用隐藏的 `WINDOW_HINTS` 调试项。
4. 创建窗口，把上下文设为当前上下文，创建 GL 能力，绑定事件回调，返回 `WindowHost`。

`build` 不负责把宿主登记到注册表或发布事件；当前启动入口会在创建后把它登记到 `ClientRegistries.HOST`。

## 窗口配置

配置组标识符为 `jbge-client:window_creation_config`。存在已登记的配置组时使用它，否则新建一组，使用 [Client.createExpectedTemplate()](../Client.md) 的模板。

`build` 调用一次 `read()`；读取失败时记录错误，并退回预期模板。

| 配置路径 | 默认值 | 对应的窗口设置 |
| --- | --- | --- |
| `window.title` | `"Java Block Game Engine"` | `LwjglConfig.setTitle` |
| `window.samples` | `0` | `WindowHint.SAMPLES` |
| `window.position.center` | `true` | `LwjglConfig.setCenter` |
| `window.position.x` | `Integer.MIN_VALUE` | `WindowHint.POSITION_X` |
| `window.position.y` | `Integer.MIN_VALUE` | `WindowHint.POSITION_Y` |
| `window.size.maximized` | `false` | `LwjglConfig.setMaximized` |
| `window.size.width` | `1280` | `LwjglConfig.setSize` |
| `window.size.height` | `720` | `LwjglConfig.setSize` |

### WINDOW_HINTS

`<home>/config.json` 中本组对应的段里，可以放一个 `WINDOW_HINTS` 对象，键是 `WindowHint` 名称（由 `WindowHint.toHint(String)` 解析），值必须是整数。

它不在预期模板里，也不会被写回文件；`WindowHost` 直接从原始配置文件读取这个块。未知名称或无法按整数读取的值会被跳过，文件、段或块缺失以及读取失败都按没有处理。`WINDOW_HINTS` 在标准窗口设置之后应用，因此同名项会覆盖前面的设置。

## 其他方法

| 方法 | 说明 |
| --- | --- |
| `Object getHandle()` | 返回窗口句柄（包装为 `Long`）。 |
| `Class<?> getHandleType()` | 返回 `Long.class`。 |
| `void free()` | 通过 CAS 保证只调用一次 `LwjglContainer.free(window)`。 |
| `boolean isFree()` | 是否已调用 `free()`。 |
| `void close()` | 通过 CAS 把窗口标记为已请求关闭；只设置标志，不直接销毁窗口。启动循环检查到该标志后退出。 |
| `boolean isClose()` | 是否已请求关闭。 |
| `static WindowHost check(Host host)` | `host` 为 `null` 抛 `NullPointerException`；不是 `WindowHost` 抛 `IllegalArgumentException`；否则返回该对象。 |

内置函数 `FREE_WINDOW_HOST` 会先调用 `Event.free(window)`，再调用 `host.free()`。
内置函数 `CLOSE_WINDOW_HOST` 会调用 `close()`，把关闭请求留给启动循环处理。

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2026-12-26
