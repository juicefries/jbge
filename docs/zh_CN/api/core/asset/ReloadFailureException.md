# ReloadFailureException

若需要英文版请见 [English](/docs/en_US/api/core/asset/ReloadFailureException.md)

`cn.jbge.asset.ReloadFailureException`（继承 `RuntimeException`，实现 `Serializable`）

重新加载资源失败时抛出的非受检异常，是 [Reloadable](Reloadable.md) 契约的失败信号。例如无法重新读取数据源、I/O 错误或内容无效。可以通过构造器传入底层原因。

## 构造器

| 构造器 | 说明 |
| --- | --- |
| `ReloadFailureException()` | 无消息、无原因。 |
| `ReloadFailureException(String message)` | 仅指定消息。 |
| `ReloadFailureException(String message, Throwable cause)` | 指定消息和原因。 |
| `ReloadFailureException(Throwable cause)` | 仅指定原因，消息取 `cause.toString()`。 |
| `protected ReloadFailureException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace)` | 子类可用，额外控制抑制开关与可写堆栈。 |

因为继承 `RuntimeException`，实现 `Reloadable.reload()` 时不需要添加受检异常声明。

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2026-12-31
