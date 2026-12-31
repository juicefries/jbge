# Client

If you need the Chinese version, see [中文](/docs/zh_CN/api/client/Client.md)

`cn.jbge.client.Client` (annotated `@ModEntry`, implements `ClientModInitializer`)

Built-in client entry point. Initialization registers the window config group, built-in publishers and built-in functions.

## Constant

`MOD_ID` = `"jbge-client"`, same as `ClientRegistries.CLIENT_DEFAULT_NAMESPACE`.

## Initialization

`onInitialize()`:

1. Creates the default window configuration template and constructs a `ConfigGroup` with identifier `jbge-client:window_creation_config`, registering it in `ClientRegistries.CONFIG_GROUP`.
2. Creates and registers publishers `jbge-client:host_creation_completed` and `jbge-client:reload_resources` via `Client.Publishers.createAndRegister`.
3. Subscribes to `host_creation_completed` (built-in example log subscription).
4. Registers window, IME, publisher-polling and close-window functions in `ClientRegistries.FUNCTION`.

## Nested class Functions

`Client.Functions` (a utility class marked `Uninitialized`) stores function identifiers and the internal invocation hook:

| Constant | Identifier path | Purpose |
| --- | --- | --- |
| `HIDE_WINDOW_HOST` | `hide_window_host` | Hides the window. |
| `SHOW_WINDOW_HOST` | `show_window_host` | Shows the window. |
| `FREE_WINDOW_HOST` | `free_window_host` | Hides the window, then calls `Event.free(window)` and `host.free()`. |
| `IME_OPEN` | `ime_open` | Enables window IME. |
| `IME_OFF` | `ime_off` | Disables window IME. |
| `CLOSE_WINDOW_HOST` | `close_window_host` | Calls `WindowHost.close()` to mark the window as close-requested; the startup loop checks this flag and exits. |
| `PUBLISHERS_POLL` | `publishers_poll` | Iterates `ClientRegistries.PUBLISHER` and calls `poll` on publishers with a pending publication mark. |

- `FUNCTION_INVOKE`: internal `Lock`.
- `invoke(Identifier identifier)` (`InternalApi`): invokes the function against the fixed `jbge-client:window_host` host, equivalent to `Function.clientHostInvoke(identifier)`; a `null` identifier throws `NullPointerException`.

The host for these built-in functions must be a `WindowHost`. `PUBLISHERS_POLL` skips publishers that are publishing or already consumed, polls each individually, and logs/catches exceptions so one publisher cannot block the loop.

## Nested class Publishers

`Client.Publishers` (`@ApiSign.InternalApi`):

| Constant / method | Description |
| --- | --- |
| `RELOAD_RESOURCES` | `jbge-client:reload_resources`. |
| `HOST_CREATION_COMPLETED` | `jbge-client:host_creation_completed`. |
| `get(Identifier identifier)` | Gets the publisher from `ClientRegistries.PUBLISHER`, or `null`; a `null` identifier throws `NullPointerException`. |
| `createAndRegister(Identifier identifier, boolean disposable)` | Creates and registers a publisher; an existing identifier throws `IllegalArgumentException`, `null` throws `NullPointerException`. |
| `createAndRegister(Identifier identifier)` | Same with `disposable=false`. |
| `hostCreationCompletedSubscribe(Subscriber subscriber)` | Subscribes to `HOST_CREATION_COMPLETED` and returns the generated subscription identifier; returns `null` when the publisher has not been created; a `null` subscriber throws `NullPointerException`. |

## Methods

| Method | Description |
| --- | --- |
| `getWindowCreationConfigGroup()` | Gets `jbge-client:window_creation_config` from `ClientRegistries.CONFIG_GROUP`; returns `null` if absent. |
| `createExpectedTemplate()` | Returns a newly created, locked default window configuration template. |
| `withClientNamespace(String path)` (`InternalApi`) | Creates an identifier in the `jbge-client` namespace; a `null` path throws `NullPointerException`. |

Default window configuration template:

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

These fields are read by [WindowHost](launcher/WindowHost.md) when creating the window.

## Rendering status

The client is currently only at the **test rendering** stage: temporary demo code in the launcher package verifies window events, mouse/keyboard input and basic 3D drawing. There is no formal renderer, scene system or public rendering API yet; this documentation covers only established client APIs and does not treat temporary demo code as official interfaces.

## Author

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date-2026-12-31
