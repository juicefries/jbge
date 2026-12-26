# Registrable

若需要英文版请见 [English](/docs/en_US/api/core/api/Registrable.md)

`cn.jbge.api.Registrable<T>`（`@ApiStatus.Experimental`）

可登记对象的接口。`RegistryKey.register(Registrable<T>)` 会读取这两个方法完成登记。

| 方法 | 说明 |
| --- | --- |
| `Identifier getIdentifier()` | 登记时使用的键。 |
| `T quote()` | 实际登记到表中的值。 |
| `oneself()` | 默认返回 `this`。 |

[Host](../../client/api/Host.md) 和 [Publisher](../../client/event/Publisher.md) 实现了该接口。

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2026-12-26
