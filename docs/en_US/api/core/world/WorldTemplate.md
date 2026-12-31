# WorldTemplate

If you need the Chinese version, see [中文](/docs/zh_CN/api/core/world/WorldTemplate.md)

`cn.jbge.world.WorldTemplate` (`@Epb(since = "0.0.4")`, **reserved placeholder**)

A reserved data skeleton for world templates. The whole `cn.jbge.world` package is marked `@Epb`: it is only a possible reserved idea—**the world module has not been formally developed**, these types are not guaranteed to remain, and there is no world generation, chunk loading or runtime logic yet.

## Fields

| Field | Type | Description |
| --- | --- | --- |
| `identifier` | `Identifier` | Template identifier. |
| `chunkSectionSize` | `long` | Number of conventional sub-region stacks in a chunk. |
| `chunkBottomStartingHeightPoint` | `long` | Starting height of the chunk from the bottom. |
| `exceed_storage` | `boolean` | Whether out-of-range storage is allowed. |
| `exceed_limit` | `boolean` | Whether out-of-range interaction is allowed. |
| `defaultMediumGroup` | `BlockStateGroup` | Default block medium group. |

## Constructor

`protected WorldTemplate(Identifier identifier, long chunkSectionSize, long chunkBottomStartingHeightPoint, boolean exceed_storage, boolean exceed_limit, BlockStateGroup defaultMediumGroup)`:

- `null` `identifier` or `defaultMediumGroup` throws `NullPointerException`.
- `chunkSectionSize < 1` throws `IllegalArgumentException`.
- If `chunkBottomStartingHeightPoint` is not an integer multiple of `Section.SECTION_DIAMETER` via `jbge.util.MathUtil.match` (zero and negative multiples allowed), `IllegalArgumentException` is thrown.
- There are currently no subclasses or public factories; these fields exist only as placeholders for later design.

## Author

DeepSeekHarness-DeepSeek-V4.1-Flash-1214(AI)

##### Date-2026-12-31
