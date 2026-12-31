# Publishers

若需要英文版请见 [English](/docs/en_US/api/client/event/Publishers.md)

`cn.jbge.client.Client.Publishers`（`@ApiSign.InternalApi(since = "0.0.3")`）

发布者相关的内部辅助入口，`Client.onInitialize` 与轮询流程使用。

## 内置标识符

- `RELOAD_RESOURCES`：`jbge-client:reload_resources`
- `HOST_CREATION_COMPLETED`：`jbge-client:host_creation_completed`

## 方法

| 方法 | 说明 |
| --- | --- |
| `Publisher get(Identifier identifier)` | 从 `ClientRegistries.PUBLISHER` 取发布者，不存在返回 `null`；`identifier` 为 `null` 抛 `NullPointerException`。 |
| `Publisher createAndRegister(Identifier identifier, boolean disposable)` | 创建发布者并登记到 `ClientRegistries.PUBLISHER`；标识符已存在时抛 `IllegalArgumentException`，`identifier` 为 `null` 抛 `NullPointerException`。 |
| `Publisher createAndRegister(Identifier identifier)` | 同上，`disposable = false`。 |
| `Identifier hostCreationCompletedSubscribe(Subscriber subscriber)` | 订阅 `Client.Publishers.HOST_CREATION_COMPLETED` 对应的发布者并返回生成的订阅标识符；发布者尚未创建时返回 `null`；`subscriber` 为 `null` 抛 `NullPointerException`。 |

订阅 `hostCreationCompleted` 的示例：

```java
Identifier id = Client.Publishers.hostCreationCompletedSubscribe(event -> {
    Host host = event.host();
    // ...
});
```

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2026-12-31
