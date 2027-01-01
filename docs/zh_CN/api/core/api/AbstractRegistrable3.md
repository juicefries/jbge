# AbstractRegistrable3

若需要英文版请见 [English](/docs/en_US/api/core/api/AbstractRegistrable3.md)

`cn.jbge.api.AbstractRegistrable3`（抽象类，继承 `AbstractRegistrable`，自 0.0.5 起）

带公共、固定标识符的抽象基类。标识符保存在 `public final` 字段中，由构造器一次性写入，`getIdentifier()` 返回同一个值。

## 字段

| 字段 | 说明 |
| --- | --- |
| `public final Identifier identifier` | 公开且固定的标识符字段；构造后引用不可重新赋值，也不会为 `null`。 |

## 构造器

| 构造器 | 说明 |
| --- | --- |
| `protected AbstractRegistrable3(Identifier identifier)` | 用给定标识符初始化；`identifier` 为 `null` 时抛 `NullPointerException`。 |

## 方法

| 方法 | 说明 |
| --- | --- |
| `Identifier getIdentifier()` | 返回构造时传入的固定 `identifier`。 |

## 注意

- 它继承自 `AbstractRegistrable`，因此实现的是 `Registrable2<AbstractRegistrable>`，`quote()` 与 `oneself()` 返回的是 `AbstractRegistrable` 而不是具体子类类型。
- 这是三个可选抽象基类之一；作者不推荐优先使用它们，直接实现接口通常更清楚。

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2026-12-31
