# Publishers

If you need the Chinese version, see [中文](/docs/zh_CN/api/client/event/Publishers.md)

`cn.jbge.client.event.Publishers` (`@ApiSign.InternalApi(since = "0.0.3")`)

Internal helper entry points for publishers; currently used by the client initialization and polling flow.

| Method | Description |
| --- | --- |
| `Publisher createAndRegister(Identifier identifier, boolean disposable)` | Creates a publisher and registers it into `ClientRegistries.PUBLISHER`; an existing identifier throws `IllegalArgumentException`, and a `null` `identifier` throws `NullPointerException`. |
| `Publisher createAndRegister(Identifier identifier)` | Same as above with `disposable = false`. |
| `Identifier hostCreationCompletedSubscribe(Subscriber subscriber)` | Subscribes to `Client.HOST_CREATION_COMPLETED` and returns the generated subscription identifier; a `null` `subscriber` throws `NullPointerException`. |

## authors

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date-2026-12-26
