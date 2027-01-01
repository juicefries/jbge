# Registrable

若需要英文版请见 [English](/docs/en_US/api/core/api/Registrable.md)

`cn.jbge.api.Registrable<T>`（继承 `WithIdentifier`，`@ApiStatus.Experimental`，自 0.0.3 起）

可登记对象的接口。`RegistryKey.register(Registrable<T>)` 会读取 `getIdentifier()` 作为登记键，读取 `quote()` 作为真正写入注册表的值。

| 方法 | 说明 |
| --- | --- |
| `Identifier getIdentifier()` | 登记时使用的键，来自 `WithIdentifier`。 |
| `T quote()` | 实际登记到表中的值；通常返回 `this`，也可以返回另一个对象。 |
| `default Registrable<T> oneself()` | 默认返回 `this`；`Registrable2` 覆写为返回具体自类型。 |

`getIdentifier()` 应返回固定字段，建议声明为 `final`，并在对象生命周期内保持不变。常见实现包括 `RegistryKey`、`Block`、`BlockGroup`、`BlockStateGroup`、`BlockModel`、`LanguageType`、`LanguageProvider`、`ConfigGroup`、`Publisher`、`Host` 等。

## 实现方式

- 直接实现 `Registrable<T>`：需要自己实现 `quote()`（以及按需覆写 `oneself()`），适合登记值不是对象本身，或想完全控制返回类型的情况。
- 实现 [Registrable2](Registrable2.md)：适合 `T` 是对象自身类型的场景，默认提供返回自身的 `quote()` 与 `oneself()`，省掉样板代码。
- 继承 [AbstractRegistrable](AbstractRegistrable.md)、[AbstractRegistrable2](AbstractRegistrable2.md) 或 [AbstractRegistrable3](AbstractRegistrable3.md)：三个可选的抽象基类，分别提供“不管理标识符”“子类可见的可变标识符”“公开固定的标识符”三种方案。作者不推荐优先使用这三个抽象类，直接实现接口通常更清楚。

该接口标记为 `@ApiStatus.Experimental`。

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2026-12-31
