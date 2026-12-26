# Client

若需要英文版请见 [English](/docs/en_US/api/client/Client.md)

`cn.jbge.client.Client`（标注 `@ModEntry`，实现 `ClientModInitializer`）

客户端内置入口。初始化时登记窗口配置组、内置函数，并创建内置发布者。

## 常量

| 常量 | 值 / 类型 | 说明 |
| --- | --- | --- |
| `MOD_ID` | `"jbge-client"` | 与 `ClientRegistries.CLIENT_DEFAULT_NAMESPACE` 相同。 |
| `HOST_CREATION_COMPLETED_ID` | `Identifier`，`jbge-client:host_creation_completed` | 宿主创建完成事件的标识符。 |
| `HOST_CREATION_COMPLETED` | `Publisher` | 一次性发布者（`disposableConsumption = true`），在窗口宿主创建并注册后由启动入口发布和轮询一次。 |

`HOST_CREATION_COMPLETED` 的订阅方式：

```java
Identifier id = Client.HOST_CREATION_COMPLETED.subscribe(event -> {
    Host host = event.host();
    // ...
});
```

也可以用 `Publishers.hostCreationCompletedSubscribe(Subscriber)` 订阅并取得生成的订阅标识符。

## 方法

| 方法 | 说明 |
| --- | --- |
| `getWindowCreationConfigGroup()` | 从 `ClientRegistries.CONFIG_GROUP` 取 `jbge-client:window_creation_config`；不存在时返回 `null`。 |
| `createExpectedTemplate()` | 返回一份新创建的、已锁定的默认窗口配置模板。 |

默认窗口配置模板的结构：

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

## 内置函数

`Client.onInitialize` 向 `ClientRegistries.FUNCTION` 登记以下标识符，函数接收的宿主必须是 `WindowHost`：

| `Client.Functions` 常量 | 标识符路径 | 作用 |
| --- | --- | --- |
| `HIDE_WINDOW_HOST` | `hide_window_host` | 隐藏窗口。 |
| `SHOW_WINDOW_HOST` | `show_window_host` | 显示窗口。 |
| `FREE_WINDOW_HOST` | `free_window_host` | 隐藏窗口，调用 `Event.free(window)`，再调用 `host.free()`。 |
| `IME_OPEN` | `ime_open` | 开启 IME。 |
| `IME_OFF` | `ime_off` | 关闭 IME。 |
| `PUBLISHERS_POLL` | `publishers_poll` | 轮询 `ClientRegistries.PUBLISHER` 中待发布的发布者。 |

`Functions.invoke(Identifier)` 与 `Client.withClientNamespace(String)` 标记为 `InternalApi`，供引擎内部使用；`Functions.FUNCTION_INVOKE` 是内部使用的锁。

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2026-12-26
