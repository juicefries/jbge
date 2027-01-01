# AbstractRegistrable

若需要英文版请见 [English](/docs/en_US/api/core/api/AbstractRegistrable.md)

`cn.jbge.api.AbstractRegistrable`（抽象类，实现 `Registrable2<AbstractRegistrable>`，自 0.0.5 起）

最简单的抽象可注册基类，不保存也不管理标识符，只提供一个受保护的无参构造器。子类必须自行实现 `Identifier getIdentifier()`；是否把标识符保存为字段、如何保存，都由子类决定。

## 构造器

| 构造器 | 说明 |
| --- | --- |
| `protected AbstractRegistrable()` | 供子类调用，不设置任何状态。 |

## 注意

- 它实现的是 `Registrable2<AbstractRegistrable>`，继承得到的 `quote()` 与 `oneself()` 返回静态类型 `AbstractRegistrable`，而不是具体子类类型。如果要把登记值保留为具体子类类型，应直接实现 `Registrable2<自身类型>`。
- 这是三个可选抽象基类之一；作者不推荐优先使用它们，直接实现接口通常更清楚。

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2026-12-31
