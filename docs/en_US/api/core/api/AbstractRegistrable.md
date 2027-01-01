# AbstractRegistrable

If you need the Chinese version, see [中文](/docs/zh_CN/api/core/api/AbstractRegistrable.md)

`cn.jbge.api.AbstractRegistrable` (abstract class implementing `Registrable2<AbstractRegistrable>`, since 0.0.5)

The minimal abstract registrable base class. It stores and manages no identifier and only provides a protected no-argument constructor. Subclasses must implement `Identifier getIdentifier()` themselves; whether and how the identifier is stored as a field is left to the subclass.

## Constructor

| Constructor | Description |
| --- | --- |
| `protected AbstractRegistrable()` | For subclasses; initializes no state. |

## Notes

- It implements `Registrable2<AbstractRegistrable>`, so the inherited `quote()` and `oneself()` methods return the static type `AbstractRegistrable`, not the concrete subclass type. If the registered value should keep the concrete subclass type, implement `Registrable2<YourOwnType>` directly.
- This is one of three optional abstract base classes. The author does not recommend preferring them; implementing the interface directly is usually clearer.

## Author

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date-2026-12-31
