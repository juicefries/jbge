# Registrable2

若需要英文版请见 [English](/docs/en_US/api/core/api/Registrable2.md)

`cn.jbge.api.Registrable2<T extends Registrable2<T>>`（继承 `Registrable<T>`，自 0.0.5 起）

`Registrable` 的自类型化便利扩展，适合“登记到注册表的值就是对象自身”的实现。递归类型参数让 `quote()` 和 `oneself()` 的返回类型都是实现类自己，因此不必在每个实现里重复写返回 `this` 的样板代码。

## 类型参数

- `T`：实现类自身的类型，必须实现 `Registrable2<T>`。例如：`public final class Foo implements Registrable2<Foo>`。

## 方法

| 方法 | 说明 |
| --- | --- |
| `default T oneself()` | 返回 `quote()` 的结果；默认就是对象自身。 |
| `default T quote()` | 通过 `(T) this` 未检查强转返回自身；可在实现类中覆写以返回其他值。 |

## 注意

- 默认 `quote()` 的强转没有运行时类型校验，完全依赖实现类把自身类型正确写进泛型参数；写错时调用处可能抛出 `ClassCastException`。
- 这是可选接口：直接实现 `Registrable<T>` 也完全可以；三个抽象基类同样只是便利方案，作者不推荐优先使用。

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2026-12-31
