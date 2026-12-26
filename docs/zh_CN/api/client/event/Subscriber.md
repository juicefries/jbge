# Subscriber

若需要英文版请见 [English](/docs/en_US/api/client/event/Subscriber.md)

`cn.jbge.client.event.Subscriber`（继承 `io.github.juicefries.fct.util.Listener`）

客户端事件订阅者，函数式接口。通过 [Publisher](Publisher.md) 订阅。

```java
void onNotice(ClientEvent e);
```

`Publisher.poll(ClientEvent)` 在发布时调用该方法。

`name()`：默认返回 `"Unnamed Subscriber"`，注释说明仅用于调试，非必要不要覆盖。

```java
Identifier subscription = publisher.subscribe(event -> {
    Host host = event.host();
    // ...
});
```

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2026-12-26
