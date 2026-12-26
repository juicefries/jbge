# Subscriber

If you need the Chinese version, see [中文](/docs/zh_CN/api/client/event/Subscriber.md)

`cn.jbge.client.event.Subscriber` (extends `io.github.juicefries.fct.util.Listener`)

A client event subscriber; a functional interface. Subscribe through a [Publisher](Publisher.md).

```java
void onNotice(ClientEvent e);
```

`Publisher.poll(ClientEvent)` calls this method when delivering the event.

`name()`: returns `"Unnamed Subscriber"` by default; the source notes it is only for debugging and should not be overridden unless necessary.

```java
Identifier subscription = publisher.subscribe(event -> {
    Host host = event.host();
    // ...
});
```

## authors

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date-2026-12-26
