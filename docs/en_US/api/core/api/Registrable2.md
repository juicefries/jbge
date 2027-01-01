# Registrable2

If you need the Chinese version, see [中文](/docs/zh_CN/api/core/api/Registrable2.md)

`cn.jbge.api.Registrable2<T extends Registrable2<T>>` (extends `Registrable<T>`, since 0.0.5)

A self-typed convenience extension of `Registrable` for classes that are their own registered values. The recursive type parameter makes both `quote()` and `oneself()` return the concrete implementing class, avoiding the repeated "return this" boilerplate in every implementation.

## Type parameter

- `T`: the implementing class itself and must implement `Registrable2<T>`. For example: `public final class Foo implements Registrable2<Foo>`.

## Methods

| Method | Description |
| --- | --- |
| `default T oneself()` | Returns the result of `quote()`; by default that is the object itself. |
| `default T quote()` | Returns `this` through the unchecked `(T) this` cast; implementations may override it to return another value. |

## Notes

- The default `quote()` cast has no runtime type check and relies entirely on the implementation putting its own type into the generic argument. A wrong type argument can lead to a `ClassCastException` at the call site.
- This interface is optional: implementing `Registrable<T>` directly works as well. The three abstract base classes are also only conveniences, and the author does not recommend preferring them.

## Author

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date-2026-12-31
