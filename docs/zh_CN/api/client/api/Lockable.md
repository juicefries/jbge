# Lockable

若需要英文版请见 [English](/docs/en_US/api/client/api/Lockable.md)

`cn.jbge.client.api.Lockable`

带锁定状态的接口。`ConfigGroup.Block` 实现了它。

| 方法 | 说明 |
| --- | --- |
| `void lockout()` | 进入锁定状态。 |
| `boolean isLockout()` | 当前是否已锁定。 |
| `default void checkLockout()` | 已锁定时抛 `IllegalStateException`。 |
| `default void checkNotLocked()` | **未**锁定时抛 `IllegalStateException`。 |

`checkLockout()` 与 `checkNotLocked()` 的命名方向和字面意思相反：前者要求“尚未锁定”，后者要求“已经锁定”。

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2026-12-26
