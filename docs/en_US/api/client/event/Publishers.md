# Publishers

If you need the Chinese version, see [中文](/docs/zh_CN/api/client/event/Publishers.md)

`cn.jbge.client.Client.Publishers` (`@ApiSign.InternalApi(since = "0.0.3")`)

Internal helper entry points for publishers, used by `Client.onInitialize` and the polling flow.

## Built-in identifiers

- `RELOAD_RESOURCES`: `jbge-client:reload_resources`
- `HOST_CREATION_COMPLETED`: `jbge-client:host_creation_completed`

## Methods

| Method | Description |
| --- | --- |
| `Publisher get(Identifier identifier)` | Gets a publisher from `ClientRegistries.PUBLISHER`, or `null`; a `null` identifier throws `NullPointerException`. |
| `Publisher createAndRegister(Identifier identifier, boolean disposable)` | Creates and registers a publisher in `ClientRegistries.PUBLISHER`; an existing identifier throws `IllegalArgumentException`, a `null` identifier throws `NullPointerException`. |
| `Publisher createAndRegister(Identifier identifier)` | Same with `disposable = false`. |
| `Identifier hostCreationCompletedSubscribe(Subscriber subscriber)` | Subscribes to the `Client.Publishers.HOST_CREATION_COMPLETED` publisher and returns the generated identifier; returns `null` if the publisher does not exist yet; a `null` subscriber throws `NullPointerException`. |

Example:

```java
Identifier id = Client.Publishers.hostCreationCompletedSubscribe(event -> {
    Host host = event.host();
    // ...
});
```

## Author

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date-2026-12-31
