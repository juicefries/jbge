# ClientEvent

If you need the Chinese version, see [中文](/docs/zh_CN/api/client/event/ClientEvent.md)

`cn.jbge.client.event.ClientEvent extends EventObject`

The client event object passed to subscribers. `EventObject` is `io.github.juicefries.fct.util.EventObject`.

## Constant

`CLIENT_SUBSCRIBE_EVENT`: the type value obtained from `registerEventType(ClientEvent.class, "Subscribe")`.

## Methods

| Method | Description |
| --- | --- |
| `static ClientEvent create(Object source, Host host)` | Creates an event with type `CLIENT_SUBSCRIBE_EVENT`, source `source`, and host `host`. A `null` `host` throws `NullPointerException`. |
| `Host host()` | Returns the host carried by the event. |
| `ClientEvent copy()` | Creates a new event with the same `source` and `host`. |

`getSource()` is provided by `EventObject` and returns the `source` passed at creation.

## authors

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date-2026-12-26
