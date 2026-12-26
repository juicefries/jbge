# ModLoader

若需要英文版请见 [English](/docs/en_US/api/core/api/ModLoader.md)

`cn.jbge.api.ModLoader`

模组加载器接口。

```java
List<ModInfo> load(AssetsManager assets, Path home);
```

通过 `assets` 读取资源，`home` 是运行时目录，返回按加载顺序排列的模组信息。加载失败时抛出 `RuntimeException`。

默认的桌面加载器与加载规则见[模组加载器](../../mod/ModuleLoader.md)。

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2026-12-26
