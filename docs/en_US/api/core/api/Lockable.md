# Lockable

If you need the Chinese version, see [中文](/docs/zh_CN/api/core/api/Lockable.md)

`cn.jbge.api.Lockable`

An interface with an irreversible lock state. `RegistryKey`, `BlockProperties`, `BlockGroup`, `BlockStateGroup` and `ConfigGroup.Block` implement it.

| Method | Description |
| --- | --- |
| `void lockout()` | Enters the locked state; repeated calls have no extra effect. |
| `boolean isLockout()` | Whether currently locked. |
| `default void checkLockout()` | Asserts **not locked**: throws `IllegalStateException` when locked. |
| `default void checkNotLocked()` | Asserts **locked**: throws `IllegalStateException` when not locked. |

The check methods read literally by name: they throw when the named state does not hold. Implementations may override them; `BlockProperties` and `ConfigGroup.Block` currently match the default behavior.

## Author

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date-2026-12-31
