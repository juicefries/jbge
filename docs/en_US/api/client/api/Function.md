# Function

If you need the Chinese version, see [中文](/docs/zh_CN/api/client/api/Function.md)

`cn.jbge.client.api.Function`

Client global function interface; a single-method functional interface. Registration and invocation both go through `ClientRegistries.FUNCTION`.

```java
void onInvoke(Host host);
```

## Registration and invocation

| Method | Description |
| --- | --- |
| `Function.register(Identifier identifier, Function function)` | Registers into `ClientRegistries.FUNCTION`. A `null` argument throws `NullPointerException`; registering the same identifier twice throws `IllegalStateException`. |
| `Function.invoke(Identifier identifier, Host host)` | Finds and calls the function. A `null` identifier or host throws `NullPointerException`; an absent identifier throws `IllegalArgumentException`; a retrieved function that is `null` throws `NullPointerException`. Exceptions thrown by the function propagate directly to the caller. |
| `Function.clientHostInvoke(Identifier identifier)` | Marked `NotRecommended`. Takes the host with identifier `jbge-client:window_host` from `ClientRegistries.HOST` and calls `invoke`; a missing function throws `IllegalArgumentException`, a missing host throws `NullPointerException`. |

## Built-in functions

`Client.onInitialize` registers the following functions. Their identifiers are in the `jbge-client` namespace, and the host must be a `WindowHost`:

| Identifier path | Effect |
| --- | --- |
| `hide_window_host` | Hides the window. |
| `show_window_host` | Shows the window. |
| `free_window_host` | Hides the window first, then calls `Event.free(window)` and `host.free()`. |
| `ime_open` | Enables the window IME state. |
| `ime_off` | Disables the window IME state. |
| `publishers_poll` | Processes pending entries in `ClientRegistries.PUBLISHER`, calling `Publisher.poll` for each. |

The matching identifier constants live in `Client.Functions`, for example `Client.Functions.HIDE_WINDOW_HOST`.

```java
Function.register(Identifier.withNamespace("example-mod", "example"),
        host -> System.out.println(host.getIdentifier()));

Function.invoke(Identifier.withNamespace("example-mod", "example"), host);
```

## authors

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date-2026-12-26
