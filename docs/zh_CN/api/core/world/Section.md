# Section

若需要英文版请见 [English](/docs/en_US/api/core/world/Section.md)

`cn.jbge.world.Section`（`@Epb(since = "0.0.4")`，**预留占位**）

区块内子区域的预留占位类型，世界模块尚未正式开发；当前仅定义两个常量。

| 常量 | 说明 |
| --- | --- |
| `public final static int SECTION_DIAMETER` | `Region.SIZE`（来自 fct-util）。 |
| `public final static int SECTION_VOLUME` | `Region.VOLUME`。 |

`Section` 没有实例方法或字段，不参与实际世界存储。`BlockModel` 的 `MAXIMUM_RANGE_DIAMETER` 与 `WorldTemplate` 的高度校验引用 `SECTION_DIAMETER`。

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2026-12-31
