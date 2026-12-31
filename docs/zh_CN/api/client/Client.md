# Client

若需要英文版请见 [English](/docs/en_US/api/client/Client.md)

`cn.jbge.client.Client`（标注 `@ModEntry`，实现 `ClientModInitializer`）

客户端内置入口。初始化时登记窗口配置组、内置发布者与内置函数。

## 常量

`MOD_ID` = `"jbge-client"`，与 `ClientRegistries.CLIENT_DEFAULT_NAMESPACE` 相同。

## 初始化

`onInitialize()` 依次：

1. 创建默认窗口配置模板，并以 `jbge-client:window_creation_config` 构造 [ConfigGroup](api/ConfigGroup.md)，登记到 `ClientRegistries.CONFIG_GROUP`。
2. 通过 `Client.Publishers.createAndRegister` 创建并登记 `jbge-client:host_creation_completed` 与 `jbge-client:reload_resources` 两个发布者。
3. 订阅 `host_creation_completed`（内置示例日志订阅）。
4. 向 `ClientRegistries.FUNCTION` 登记窗口、IME、发布者轮询与关闭窗口函数。

## 内部类 Functions

`Client.Functions`（实现 `Uninitialized` 标记的工具类）保存函数标识符与内部调用入口：

| 常量 | 标识符路径 | 作用 |
| --- | --- | --- |
| `HIDE_WINDOW_HOST` | `hide_window_host` | 隐藏窗口。 |
| `SHOW_WINDOW_HOST` | `show_window_host` | 显示窗口。 |
| `FREE_WINDOW_HOST` | `free_window_host` | 先隐藏窗口，再调用 `Event.free(window)` 与 `host.free()`。 |
| `IME_OPEN` | `ime_open` | 开启窗口 IME。 |
| `IME_OFF` | `ime_off` | 关闭窗口 IME。 |
| `CLOSE_WINDOW_HOST` | `close_window_host` | 调用 `WindowHost.close()`，把窗口标记为关闭；当前由启动循环检查该标志并退出。 |
| `PUBLISHERS_POLL` | `publishers_poll` | 遍历 `ClientRegistries.PUBLISHER`，对有待发布标记的发布者调用 `poll`。 |

- `FUNCTION_INVOKE`：内部使用的 `Lock`。
- `invoke(Identifier identifier)`（`InternalApi`）：对固定的 `jbge-client:window_host` 宿主调用对应函数，等价于 `Function.clientHostInvoke(identifier)`；`identifier` 为 `null` 抛 `NullPointerException`。

以上函数的宿主必须是 [WindowHost](launcher/WindowHost.md)。`PUBLISHERS_POLL` 遍历时跳过正在发布、已消费的一次性发布者等不可发布项；逐个 `poll` 并捕获日志异常，避免一个发布者阻塞轮询。

## 内部类 Publishers

`Client.Publishers`（`@ApiSign.InternalApi`）：

| 常量 / 方法 | 说明 |
| --- | --- |
| `RELOAD_RESOURCES` | `jbge-client:reload_resources`。 |
| `HOST_CREATION_COMPLETED` | `jbge-client:host_creation_completed`。 |
| `get(Identifier identifier)` | 从 `ClientRegistries.PUBLISHER` 取发布者，不存在返回 `null`；`null` 参数抛 `NullPointerException`。 |
| `createAndRegister(Identifier identifier, boolean disposable)` | 创建 `Publisher` 并登记；标识符已存在抛 `IllegalArgumentException`，`null` 抛 `NullPointerException`。 |
| `createAndRegister(Identifier identifier)` | 同上，`disposable=false`。 |
| `hostCreationCompletedSubscribe(Subscriber subscriber)` | 对 `HOST_CREATION_COMPLETED` 发布者订阅并返回生成的订阅标识符；发布者尚未创建时返回 `null`；`subscriber` 为 `null` 抛 `NullPointerException`。 |

## 方法

| 方法 | 说明 |
| --- | --- |
| `getWindowCreationConfigGroup()` | 从 `ClientRegistries.CONFIG_GROUP` 取 `jbge-client:window_creation_config`；不存在返回 `null`。 |
| `createExpectedTemplate()` | 返回一份新创建的、已锁定的默认窗口配置模板。 |
| `withClientNamespace(String path)`（`InternalApi`） | 使用 `jbge-client` 命名空间创建标识符；`path` 为 `null` 抛 `NullPointerException`。 |

默认窗口配置模板：

| 路径 | 默认值 |
| --- | --- |
| `window.title` | `"Java Block Game Engine"` |
| `window.samples` | `0` |
| `window.position.center` | `true` |
| `window.position.x` | `Integer.MIN_VALUE` |
| `window.position.y` | `Integer.MIN_VALUE` |
| `window.size.maximized` | `false` |
| `window.size.width` | `1280` |
| `window.size.height` | `720` |

这些字段在 [WindowHost](launcher/WindowHost.md) 创建窗口时读取。

## 渲染状态

当前客户端只是**测试渲染**：启动包内有临时演示代码用于验证窗口事件、鼠标键盘输入与基本 3D 绘制，并没有正式编写渲染器、场景系统或对应的公共 API。本文档只记录已确定的客户端 API，不把临时演示内容当作正式接口。

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2026-12-31
