# WorldTemplate

若需要英文版请见 [English](/docs/en_US/api/core/world/WorldTemplate.md)

`cn.jbge.world.WorldTemplate`（`@Epb(since = "0.0.4")`，**预留占位**）

世界模板的预留占位数据结构。整个 `cn.jbge.world` 包标记为 `@Epb`，表示目前只是可能采用的预留思路：**世界模块尚未正式开发**，这些类型不保证保留，也没有实际的世界生成、区块加载或运行时逻辑。

## 字段

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `identifier` | `Identifier` | 模板标识符。 |
| `chunkSectionSize` | `long` | 一个区块内子区域的常规堆叠数量。 |
| `chunkBottomStartingHeightPoint` | `long` | 世界的区块起始高度位置（从底部计算）。 |
| `exceed_storage` | `boolean` | 是否越界存储。 |
| `exceed_limit` | `boolean` | 是否越界交互。 |
| `defaultMediumGroup` | `BlockStateGroup` | 默认方块介质组。 |

## 构造

`protected WorldTemplate(Identifier identifier, long chunkSectionSize, long chunkBottomStartingHeightPoint, boolean exceed_storage, boolean exceed_limit, BlockStateGroup defaultMediumGroup)`：

- `identifier` 或 `defaultMediumGroup` 为 `null` 抛 `NullPointerException`。
- `chunkSectionSize < 1` 抛 `IllegalArgumentException`。
- `chunkBottomStartingHeightPoint` 不是 `jbge.util.MathUtil.match(Section.SECTION_DIAMETER, ...)` 的整数倍（允许 0 与负倍数）时抛 `IllegalArgumentException`。
- 目前没有子类或公开工厂；这些字段只是供后续设计使用的占位。

## 作者

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### 日期-2026-12-31
