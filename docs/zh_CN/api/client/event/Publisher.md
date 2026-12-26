# Publisher

若需要英文版请见 [English](/docs/en_US/api/client/event/Publisher.md)

`cn.jbge.client.event.Publisher`（实现 `Registrable<Publisher>`）

向订阅者发布客户端事件。发布是惰性的：`publish()` 只做标记，真正的通知发生在 `poll(ClientEvent)`。

## 字段与构造

- `public final Identifier identifier`：发布者标识符。
- `public final boolean disposableConsumption`：是否为一次性发布者。

| 构造器 | 说明 |
| --- | --- |
| `Publisher(Identifier identifier, boolean disposable)` | `identifier` 为 `null` 抛 `NullPointerException`。 |
| `Publisher(Identifier identifier)` | 可重复发布，`disposable = false`。 |

## 订阅

| 方法 | 说明 |
| --- | --- |
| `Subscriber subscribe(Identifier identifier, Subscriber subscriber)` | 用指定标识符订阅并返回 `subscriber`。任一参数为 `null` 抛 `NullPointerException`；标识符已被占用抛 `IllegalArgumentException`。 |
| `Identifier subscribe(Subscriber subscriber)` | 生成订阅标识符并订阅，返回该标识符。`subscriber` 为 `null` 抛 `NullPointerException`。生成规则：命名空间取发布者标识符的 `id()`，路径为 `publisher_<发布者 path>_<n>`，`n` 从 0 开始每次递增。 |
| `Subscriber unsubscribe(Identifier identifier)` | 取消订阅并返回被移除的订阅者。`identifier` 为 `null` 抛 `NullPointerException`；不存在抛 `IllegalArgumentException`。 |
| `boolean contains(Identifier identifier)` | 指定标识符是否已有订阅。`identifier` 为 `null` 抛 `NullPointerException`。 |

## 发布与轮询

`publish()`：把发布者标记为待发布，不立即通知。在下一次 `poll` 之前的多次 `publish()` 会合并为一次通知。

`poll(ClientEvent event)`：处理待发布的事件。

- 已有通知正在进行，或当前没有待发布标记时，直接返回。
- 一次性发布者第一次执行通知时会被标记为已消费（`consumed`）；之后 `poll` 不再通知。
- 对订阅者做一次快照后逐个调用 `onNotice(event)`。
- 单个订阅者抛出的异常会被记录，不会中断其余订阅者的通知。
- 通知结束后清除进行中状态。

## 状态

| 方法 | 说明 |
| --- | --- |
| `isDisposableConsumption()` | 是否为一次性发布者。 |
| `isConsumed()` | 一次性发布者是否已被消费；可重复发布者始终返回 `false`。 |
| `isPublish()` | 是否有待发布标记。 |
| `isPublishing()` | 是否正在通知。 |

`getIdentifier()` 返回标识符，`quote()` 返回 `this`，`toString()` 返回 `Publisher[identifier]`。

## 自动轮询

客户端启动入口在每轮事件处理后调用 `Client.Functions.PUBLISHERS_POLL`，它遍历 `ClientRegistries.PUBLISHER` 中的条目并逐个 `poll`。自定义发布者要进入这个轮询，需要登记到 `ClientRegistries.PUBLISHER`；可用 [Publishers](Publishers.md) 的 `createAndRegister` 一步完成创建和登记。不登记的发布者仍可手动调用 `poll`。

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2026-12-26
