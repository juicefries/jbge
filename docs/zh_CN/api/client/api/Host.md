# Host

若需要英文版请见 [English](/docs/en_US/api/client/api/Host.md)

`cn.jbge.client.api.Host`（实现 `Registrable<Host>`）

客户端宿主对象的抽象基类。函数调用和客户端事件都通过它携带具体宿主。

## 字段与构造

- `public final Identifier identifier`：宿主的标识符。
- `protected Host(Identifier identifier)`：`identifier` 为 `null` 抛 `NullPointerException`。

## 抽象方法

| 方法 | 说明 |
| --- | --- |
| `Object getHandle()` | 返回底层句柄。 |
| `Class<?> getHandleType()` | 返回句柄类型。 |
| `void free()` | 释放宿主资源。 |
| `void close()` | 请求关闭宿主；具体宿主决定如何标记与响应。 |
| `boolean isFree()` | 是否已释放。 |
| `boolean isClose()` | 是否已请求关闭。 |

## Registrable

`getIdentifier()` 返回 `identifier`；`quote()` 和 `oneself()` 返回当前宿主/自身作为 `Registrable`。

当前的实现是 [WindowHost](../launcher/WindowHost.md)。

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2026-12-31
