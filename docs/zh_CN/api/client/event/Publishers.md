# Publishers

若需要英文版请见 [English](/docs/en_US/api/client/event/Publishers.md)

`cn.jbge.client.event.Publishers`（`@ApiSign.InternalApi(since = "0.0.3")`）

发布者相关的内部辅助入口，当前客户端初始化与轮询流程在使用。

| 方法 | 说明 |
| --- | --- |
| `Publisher createAndRegister(Identifier identifier, boolean disposable)` | 创建发布者并登记到 `ClientRegistries.PUBLISHER`；标识符已存在时抛 `IllegalArgumentException`，`identifier` 为 `null` 抛 `NullPointerException`。 |
| `Publisher createAndRegister(Identifier identifier)` | 同上，`disposable = false`。 |
| `Identifier hostCreationCompletedSubscribe(Subscriber subscriber)` | 订阅 `Client.HOST_CREATION_COMPLETED`，返回生成的订阅标识符；`subscriber` 为 `null` 抛 `NullPointerException`。 |

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2026-12-26
