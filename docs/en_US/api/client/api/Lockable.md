# Lockable

If you need the Chinese version, see [中文](/docs/zh_CN/api/client/api/Lockable.md)

`cn.jbge.client.api.Lockable`

Interface for objects with a lock state. `ConfigGroup.Block` implements it.

| Method | Description |
| --- | --- |
| `void lockout()` | Enters the locked state. |
| `boolean isLockout()` | Whether the object is currently locked. |
| `default void checkLockout()` | Throws `IllegalStateException` when locked. |
| `default void checkNotLocked()` | Throws `IllegalStateException` when **not** locked. |

The names of `checkLockout()` and `checkNotLocked()` point opposite to what their words suggest: the former requires "not yet locked", the latter requires "already locked".

## authors

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date-2026-12-26
