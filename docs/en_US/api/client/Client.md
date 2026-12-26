# Client

If you need the Chinese version, see [中文](/docs/zh_CN/api/client/Client.md)

`cn.jbge.client.Client` (annotated with `@ModEntry`, implements `ClientModInitializer`)

The built-in client entry. On initialization it registers the window configuration group and built-in functions, and creates the built-in publisher.

## Constants

| Constant | Value / Type | Description |
| --- | --- | --- |
| `MOD_ID` | `"jbge-client"` | Same as `ClientRegistries.CLIENT_DEFAULT_NAMESPACE`. |
| `HOST_CREATION_COMPLETED_ID` | `Identifier`, `jbge-client:host_creation_completed` | Identifier of the host creation completed event. |
| `HOST_CREATION_COMPLETED` | `Publisher` | A one-shot publisher (`disposableConsumption = true`); the startup entry publishes and polls it once after the window host has been created and registered. |

Subscribing to `HOST_CREATION_COMPLETED`:

```java
Identifier id = Client.HOST_CREATION_COMPLETED.subscribe(event -> {
    Host host = event.host();
    // ...
});
```

`Publishers.hostCreationCompletedSubscribe(Subscriber)` also subscribes and returns the generated subscription identifier.

## Methods

| Method | Description |
| --- | --- |
| `getWindowCreationConfigGroup()` | Gets `jbge-client:window_creation_config` from `ClientRegistries.CONFIG_GROUP`; returns `null` when absent. |
| `createExpectedTemplate()` | Returns a newly created, locked default window configuration template. |

Structure of the default window configuration template:

| Path | Default value |
| --- | --- |
| `window.title` | `"Java Block Game Engine"` |
| `window.samples` | `0` |
| `window.position.center` | `true` |
| `window.position.x` | `Integer.MIN_VALUE` |
| `window.position.y` | `Integer.MIN_VALUE` |
| `window.size.maximized` | `false` |
| `window.size.width` | `1280` |
| `window.size.height` | `720` |

These fields are read when [WindowHost](launcher/WindowHost.md) creates the window.

## Built-in functions

`Client.onInitialize` registers the following identifiers into `ClientRegistries.FUNCTION`; the host passed to these functions must be a `WindowHost`:

| `Client.Functions` constant | Identifier path | Effect |
| --- | --- | --- |
| `HIDE_WINDOW_HOST` | `hide_window_host` | Hides the window. |
| `SHOW_WINDOW_HOST` | `show_window_host` | Shows the window. |
| `FREE_WINDOW_HOST` | `free_window_host` | Hides the window, calls `Event.free(window)`, then `host.free()`. |
| `IME_OPEN` | `ime_open` | Enables IME. |
| `IME_OFF` | `ime_off` | Disables IME. |
| `PUBLISHERS_POLL` | `publishers_poll` | Polls pending publishers in `ClientRegistries.PUBLISHER`. |

`Functions.invoke(Identifier)` and `Client.withClientNamespace(String)` are marked `InternalApi` for engine internal use; `Functions.FUNCTION_INVOKE` is an internally used lock.

## authors

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date-2026-12-26
