# ReloadFailureException

If you need the Chinese version, see [中文](/docs/zh_CN/api/core/asset/ReloadFailureException.md)

`cn.jbge.asset.ReloadFailureException` (extends `RuntimeException`, implements `Serializable`)

An unchecked exception thrown when reloading a resource fails. It is the failure signal of the [Reloadable](Reloadable.md) contract, e.g. when the source cannot be reread, an I/O error occurs or the content is invalid. A lower-level cause can be supplied.

## Constructors

| Constructor | Description |
| --- | --- |
| `ReloadFailureException()` | No message, no cause. |
| `ReloadFailureException(String message)` | Message only. |
| `ReloadFailureException(String message, Throwable cause)` | Message and cause. |
| `ReloadFailureException(Throwable cause)` | Cause only; message is `cause.toString()`. |
| `protected ReloadFailureException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace)` | For subclasses; also controls suppression and writable stack trace. |

Because it extends `RuntimeException`, implementing `Reloadable.reload()` does not require a checked exception declaration.

## Author

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date-2026-12-31
