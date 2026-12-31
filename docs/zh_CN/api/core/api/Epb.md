# Epb

若需要英文版请见 [English](/docs/en_US/api/core/api/Epb.md)

`cn.jbge.api.Epb`（标记注解）

Experimental placeholder bit：实验性预留占位标记，用于标明字段、方法、类型等属于**预留阶段**的内容。预留阶段的内容不会正式使用，只是可能采用的思路，不保证保留。

## 属性

`since()`：引入该预留占位内容的版本号，默认空字符串。可用 `@Epb(since = "0.0.4")` 标注。

## 元信息

- `@Documented`、`@Retention(RUNTIME)`
- 目标：`TYPE`、`FIELD`、`PACKAGE`、`TYPE_USE`、`PARAMETER`、`CONSTRUCTOR`

当前 `cn.jbge.world` 包整体带有 `@Epb(since = "0.0.4")`，详见[世界包预留占位](../world/WorldTemplate.md)。

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2026-12-31
