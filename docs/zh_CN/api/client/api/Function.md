# Function

若需要英文版请见 [English](/docs/en_US/api/client/api/Function.md)

`cn.jbge.client.api.Function`（函数式接口）

客户端全局函数接口。注册和调用都通过 `ClientRegistries.FUNCTION` 进行。

```java
void onInvoke(Host host);
```

## 注册与调用

| 方法 | 说明 |
| --- | --- |
| `Function.register(Identifier identifier, Function function)` | 登记到 `ClientRegistries.FUNCTION`。任一参数为 `null` 抛 `NullPointerException`；同一标识符重复登记抛 `IllegalStateException`。 |
| `Function.invoke(Identifier identifier, Host host)` | 找到并调用函数。标识符或宿主为 `null` 抛 `NullPointerException`；标识符不存在抛 `IllegalArgumentException`；取到的函数为 `null` 抛 `NullPointerException`。函数自身抛出的异常会直接传给调用方。 |
| `Function.clientHostInvoke(Identifier identifier)` | 标记为 `NotRecommended`。从 `ClientRegistries.HOST` 取 `jbge-client:window_host` 宿主并调用 `invoke`；`identifier` 为 `null` 抛 `NullPointerException`；宿主不存在抛 `IllegalArgumentException`；函数不存在抛 `IllegalArgumentException`。 |

## 内置函数

`Client.onInitialize` 会登记以下函数，标识符均在 `jbge-client` 命名空间下，宿主必须是 `WindowHost`：

| 标识符路径 | 作用 |
| --- | --- |
| `hide_window_host` | 隐藏窗口。 |
| `show_window_host` | 显示窗口。 |
| `free_window_host` | 先隐藏窗口，再调用 `Event.free(window)` 和 `host.free()`。 |
| `ime_open` | 开启窗口的 IME 状态。 |
| `ime_off` | 关闭窗口的 IME 状态。 |
| `close_window_host` | 调用 `WindowHost.close()` 设置关闭标志。 |
| `publishers_poll` | 处理待发布的 `ClientRegistries.PUBLISHER` 条目，逐个调用 `Publisher.poll`。 |

对应的标识符常量在 `Client.Functions` 中，如 `Client.Functions.HIDE_WINDOW_HOST`、`Client.Functions.CLOSE_WINDOW_HOST`。

```java
Function.register(Identifier.withNamespace("example-mod", "example"),
        host -> System.out.println(host.getIdentifier()));

Function.invoke(Identifier.withNamespace("example-mod", "example"), host);
```

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2026-12-31
