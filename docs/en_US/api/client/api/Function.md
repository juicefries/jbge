# Function

If you need the Chinese version, see [中文](/docs/zh_CN/api/client/api/Function.md)

`cn.jbge.client.api.Function` (functional interface)

Client global function interface. Registration and invocation go through `ClientRegistries.FUNCTION`.

```java
void onInvoke(Host host);
```

## Registration and invocation

| Method | Description |
| --- | --- |
| `Function.register(Identifier identifier, Function function)` | Registers in `ClientRegistries.FUNCTION`. A `null` argument throws `NullPointerException`; a duplicate identifier throws `IllegalStateException`. |
| `Function.invoke(Identifier identifier, Host host)` | Finds and invokes a function. `null` identifier or host throws `NullPointerException`; an unknown identifier throws `IllegalArgumentException`; a `null` retrieved function throws `NullPointerException`. Exceptions thrown by the function propagate to the caller. |
| `Function.clientHostInvoke(Identifier identifier)` | Marked `NotRecommended`. Gets the `jbge-client:window_host` host from `ClientRegistries.HOST` and calls `invoke`; a `null` identifier throws `NullPointerException`; an unknown function or missing host throws `IllegalArgumentException`. |

## Built-in functions

`Client.onInitialize` registers these functions in the `jbge-client` namespace; the host must be a `WindowHost`:

| Identifier path | Purpose |
| --- | --- |
| `hide_window_host` | Hides the window. |
| `show_window_host` | Shows the window. |
| `free_window_host` | Hides the window, then calls `Event.free(window)` and `host.free()`. |
| `ime_open` | Enables window IME. |
| `ime_off` | Disables window IME. |
| `close_window_host` | Calls `WindowHost.close()` to set the close flag. |
| `publishers_poll` | Polls pending `ClientRegistries.PUBLISHER` entries via `Publisher.poll`. |

Constants for these identifiers live in `Client.Functions`, e.g. `Client.Functions.HIDE_WINDOW_HOST` and `Client.Functions.CLOSE_WINDOW_HOST`.

```java
Function.register(Identifier.withNamespace("example-mod", "example"),
        host -> System.out.println(host.getIdentifier()));

Function.invoke(Identifier.withNamespace("example-mod", "example"), host);
```

## Author

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date-2026-12-31
