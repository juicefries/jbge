# AbstractRegistrable3

If you need the Chinese version, see [中文](/docs/zh_CN/api/core/api/AbstractRegistrable3.md)

`cn.jbge.api.AbstractRegistrable3` (abstract class extending `AbstractRegistrable`, since 0.0.5)

An abstract base class with a public, fixed identifier. The identifier is stored in a `public final` field initialized once by the constructor, and `getIdentifier()` returns that same value.

## Field

| Field | Description |
| --- | --- |
| `public final Identifier identifier` | Public, fixed identifier field; the reference cannot be reassigned after construction and is never `null`. |

## Constructor

| Constructor | Description |
| --- | --- |
| `protected AbstractRegistrable3(Identifier identifier)` | Initializes the field with the given identifier; throws `NullPointerException` if `identifier` is `null`. |

## Methods

| Method | Description |
| --- | --- |
| `Identifier getIdentifier()` | Returns the fixed `identifier` passed to the constructor. |

## Notes

- It extends `AbstractRegistrable` and therefore implements `Registrable2<AbstractRegistrable>`; `quote()` and `oneself()` return `AbstractRegistrable`, not the concrete subclass type.
- This is one of three optional abstract base classes. The author does not recommend preferring them; implementing the interface directly is usually clearer.

## Author

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date-2026-12-31
