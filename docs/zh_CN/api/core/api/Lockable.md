# Lockable

若需要英文版请见 [English](/docs/en_US/api/core/api/Lockable.md)

`cn.jbge.api.Lockable`

带不可逆锁定状态的接口。`RegistryKey`、`BlockProperties`、`BlockGroup`、`BlockStateGroup` 以及 `ConfigGroup.Block` 实现了它。

| 方法 | 说明 |
| --- | --- |
| `void lockout()` | 进入锁定状态；重复调用无额外效果。 |
| `boolean isLockout()` | 当前是否已锁定。 |
| `default void checkLockout()` | 断言当前**未锁定**：已锁定时抛 `IllegalStateException`。 |
| `default void checkNotLocked()` | 断言当前**已锁定**：未锁定时抛 `IllegalStateException`。 |

两个检查方法的命名按字面理解即可：名称指出要检查的状态，不满足该状态时抛异常。实现类可以覆盖它们，目前 `BlockProperties` 与 `ConfigGroup.Block` 的覆盖行为与默认实现一致。

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2026-12-31
