# Registrable

若需要英文版请见 [English](/docs/en_US/api/core/api/Registrable.md)

`cn.jbge.api.Registrable<T>`（继承 `WithIdentifier`）

可登记对象的接口。`RegistryKey.register(Registrable<T>)` 读取 `getIdentifier()` 和 `quote()` 完成登记。

| 方法 | 说明 |
| --- | --- |
| `Identifier getIdentifier()` | 登记时使用的键，来自 `WithIdentifier`。 |
| `T quote()` | 实际登记到表中的值；通常返回 `this`，也可以返回另一个对象。 |
| `default Registrable<T> oneself()` | 默认返回 `this`。 |

`getIdentifier()` 应返回固定字段，建议声明为 `final`。`RegistryKey`、`Block`、`BlockGroup`、`BlockStateGroup`、`BlockModel`、`LanguageType`、`LanguageProvider`、`ConfigGroup`、`Publisher`、`Host` 等都实现了该接口。

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2026-12-31
