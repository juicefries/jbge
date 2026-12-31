# Host

If you need the Chinese version, see [中文](/docs/zh_CN/api/client/api/Host.md)

`cn.jbge.client.api.Host` (implements `Registrable<Host>`)

Abstract base class for client host objects. Function calls and client events carry the concrete host through it.

## Field and constructor

- `public final Identifier identifier`: host identifier.
- `protected Host(Identifier identifier)`: a `null` identifier throws `NullPointerException`.

## Abstract methods

| Method | Description |
| --- | --- |
| `Object getHandle()` | Returns the underlying handle. |
| `Class<?> getHandleType()` | Returns the handle type. |
| `void free()` | Releases host resources. |
| `void close()` | Requests closing the host; concrete hosts decide how to mark and respond. |
| `boolean isFree()` | Whether already freed. |
| `boolean isClose()` | Whether close has been requested. |

## Registrable

`getIdentifier()` returns `identifier`; `quote()` and `oneself()` return the host/itself as `Registrable`.

The current implementation is [WindowHost](../launcher/WindowHost.md).

## Author

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date-2026-12-31
