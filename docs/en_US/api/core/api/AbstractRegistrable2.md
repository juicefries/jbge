# AbstractRegistrable2

If you need the Chinese version, see [中文](/docs/zh_CN/api/core/api/AbstractRegistrable2.md)

`cn.jbge.api.AbstractRegistrable2` (abstract class extending `AbstractRegistrable`, since 0.0.5)

An abstract base class with an identifier that is visible to subclasses and can be reassigned. The constructor rejects `null` and writes the identifier into a `protected` field; `getIdentifier()` returns the field's current value.

## Field

| Field | Description |
| --- | --- |
| `protected Identifier identifier` | Subclass-visible identifier field; **not final**, so subclasses may assign a new value and change the registration identifier. |

## Constructor

| Constructor | Description |
| --- | --- |
| `protected AbstractRegistrable2(Identifier identifier)` | Initializes the field with the given identifier; throws `NullPointerException` if `identifier` is `null`. |

## Methods

| Method | Description |
| --- | --- |
| `Identifier getIdentifier()` | Returns the current value of the `identifier` field, which a subclass may have changed. |

## Notes

- It extends `AbstractRegistrable` and therefore implements `Registrable2<AbstractRegistrable>`; `quote()` and `oneself()` return `AbstractRegistrable`, not the concrete subclass type.
- This is one of three optional abstract base classes. The author does not recommend preferring them; implementing the interface directly is usually clearer.

## Author

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date-2026-12-31
