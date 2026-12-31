# Reloadable

If you need the Chinese version, see [中文](/docs/zh_CN/api/core/asset/Reloadable.md)

`cn.jbge.asset.Reloadable` (functional interface)

A unified contract for reloadable data, usually meaning re-reading data from a file or environment. Callers invoke `reload()` to trigger a reload.

```java
void reload() throws ReloadFailureException;
```

`reload()` declares [ReloadFailureException](ReloadFailureException.md); implementations decide when to throw it. Callers are advised to wrap calls in `try` and handle the exception.

## Author

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date-2026-12-31
