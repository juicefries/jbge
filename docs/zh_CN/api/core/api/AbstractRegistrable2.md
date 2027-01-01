# AbstractRegistrable2

若需要英文版请见 [English](/docs/en_US/api/core/api/AbstractRegistrable2.md)

`cn.jbge.api.AbstractRegistrable2`（抽象类，继承 `AbstractRegistrable`，自 0.0.5 起）

带子类可见、可重新赋值的标识符的抽象基类。构造时校验标识符非空并写入 `protected` 字段；`getIdentifier()` 返回该字段的当前值。

## 字段

| 字段 | 说明 |
| --- | --- |
| `protected Identifier identifier` | 子类可见的标识符字段，**不是 final**；子类可以直接赋新值来改变登记标识。 |

## 构造器

| 构造器 | 说明 |
| --- | --- |
| `protected AbstractRegistrable2(Identifier identifier)` | 用给定标识符初始化；`identifier` 为 `null` 时抛 `NullPointerException`。 |

## 方法

| 方法 | 说明 |
| --- | --- |
| `Identifier getIdentifier()` | 返回当前 `identifier` 字段的值，可能已被子类修改。 |

## 注意

- 它继承自 `AbstractRegistrable`，因此实现的是 `Registrable2<AbstractRegistrable>`，`quote()` 与 `oneself()` 返回的是 `AbstractRegistrable` 而不是具体子类类型。
- 这是三个可选抽象基类之一；作者不推荐优先使用它们，直接实现接口通常更清楚。

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2026-12-31
