# WindowHost

If you need the Chinese version, see [中文](/docs/zh_CN/api/client/launcher/WindowHost.md)

`cn.jbge.client.launcher.WindowHost extends Host`

A GLFW/OpenGL based window host; the current implementation of `Host`.

## Field

`public final long window`: the GLFW window handle.

## Creation

`static WindowHost build(Identifier identifier)`: a `null` `identifier` throws `NullPointerException`.

Creation steps:

1. Creates a new `LwjglConfig(true)` and sets the OpenGL context version to `3.3`, core profile, forward compatible.
2. Reads the window configuration group and applies the standard window settings.
3. Applies the hidden `WINDOW_HINTS` debug entries.
4. Creates the window, makes the context current, creates GL capabilities, binds event callbacks, and returns the `WindowHost`.

`build` does not register the host into the registry or publish events; the current startup entry registers it into `ClientRegistries.HOST` after creation.

## Window configuration

The configuration group identifier is `jbge-client:window_creation_config`. If a registered group exists it is used; otherwise a new group is created with the template from [Client.createExpectedTemplate()](../Client.md).

`build` calls `read()` once; on failure it logs an error and falls back to the expected template.

| Config path | Default | Window setting |
| --- | --- | --- |
| `window.title` | `"Java Block Game Engine"` | `LwjglConfig.setTitle` |
| `window.samples` | `0` | `WindowHint.SAMPLES` |
| `window.position.center` | `true` | `LwjglConfig.setCenter` |
| `window.position.x` | `Integer.MIN_VALUE` | `WindowHint.POSITION_X` |
| `window.position.y` | `Integer.MIN_VALUE` | `WindowHint.POSITION_Y` |
| `window.size.maximized` | `false` | `LwjglConfig.setMaximized` |
| `window.size.width` | `1280` | `LwjglConfig.setSize` |
| `window.size.height` | `720` | `LwjglConfig.setSize` |

### WINDOW_HINTS

In the section for this group in `<home>/config.json`, a `WINDOW_HINTS` object may be placed. Keys are `WindowHint` names parsed by `WindowHint.toHint(String)`, and values must be integers.

It is not part of the expected template and is not written back to the file; `WindowHost` reads this block directly from the raw configuration file. Unknown names or values that cannot be read as integers are skipped. A missing file, section or block, or a read failure, is treated as absent. `WINDOW_HINTS` is applied after the standard window settings, so a matching hint overrides the earlier setting.

## Other methods

| Method | Description |
| --- | --- |
| `Object getHandle()` | Returns the window handle (boxed as `Long`). |
| `Class<?> getHandleType()` | Returns `Long.class`. |
| `void free()` | Calls `LwjglContainer.free(window)` exactly once, enforced with CAS. |
| `boolean isFree()` | Whether `free()` has been called. |
| `void close()` | Marks the window as close-requested via CAS; it only sets the flag and does not destroy the window directly. The startup loop exits after observing the flag. |
| `boolean isClose()` | Whether close has been requested. |
| `static WindowHost check(Host host)` | A `null` `host` throws `NullPointerException`; a host that is not a `WindowHost` throws `IllegalArgumentException`; otherwise returns it. |

The built-in function `FREE_WINDOW_HOST` calls `Event.free(window)` first, then `host.free()`.
The built-in function `CLOSE_WINDOW_HOST` calls `close()`, leaving the close request to the startup loop.

## authors

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date-2026-12-26
