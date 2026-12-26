# ClientEvent

若需要英文版请见 [English](/docs/en_US/api/client/event/ClientEvent.md)

`cn.jbge.client.event.ClientEvent extends EventObject`

提供给订阅者的客户端事件对象。`EventObject` 是 `io.github.juicefries.fct.util.EventObject`。

## 常量

`CLIENT_SUBSCRIBE_EVENT`：`registerEventType(ClientEvent.class, "Subscribe")` 得到的类型值。

## 方法

| 方法 | 说明 |
| --- | --- |
| `static ClientEvent create(Object source, Host host)` | 创建事件：类型为 `CLIENT_SUBSCRIBE_EVENT`，源为 `source`，宿主为 `host`。`host` 为 `null` 抛 `NullPointerException`。 |
| `Host host()` | 返回事件携带的宿主。 |
| `ClientEvent copy()` | 用相同的 `source` 和 `host` 创建新事件。 |

`getSource()` 由 `EventObject` 提供，返回创建时传入的 `source`。

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2026-12-26
