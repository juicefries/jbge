# Reloadable

若需要英文版请见 [English](/docs/en_US/api/core/asset/Reloadable.md)

`cn.jbge.asset.Reloadable`（函数式接口）

可重新加载数据的统一契约，通常表示从文件或环境中心重新读取数据。调用方通过 `reload()` 触发重新加载。

```java
void reload() throws ReloadFailureException;
```

`reload()` 声明抛出 [ReloadFailureException](ReloadFailureException.md)；具体实现类可以决定何时抛出。建议调用方用 `try` 包裹并处理异常。

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2026-12-31
